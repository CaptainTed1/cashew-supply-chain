package com.cashew.inventory;

import com.cashew.batches.BatchStatus;
import com.cashew.order.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Repository;

@Repository
public class InventoryRepository {

  /** Only RECEIVED batches count as on-hand inventory. */
  private static final String RECEIVED = BatchStatus.RECEIVED.name();

  /** Batches still on the way — not yet in inventory. */
  private static final List<String> INCOMING_STATUSES =
      List.of(BatchStatus.ORDERED.name(), BatchStatus.IN_TRANSIT.name());

  /** Order statuses that consume inventory (fulfilled / in progress). ORDERED does not. */
  private static final List<String> FULFILLED_STATUSES =
      List.of(OrderStatus.IN_TRANSIT.name(), OrderStatus.DELIVERED.name());

  private static final String ORDERED = OrderStatus.ORDERED.name();

  @PersistenceContext private EntityManager em;

  /** Grouped quantity for a single cashew type — the shared shape of every aggregate below. */
  record CashewTypeQty(Long id, String name, double qty) {}

  /**
   * On-hand stock grouped by supplier + cashew type. Purchase-origin view (where the cashews came
   * from); counts only RECEIVED batches and is NOT net of customer assignments, since assignments
   * are not tied to a supplier.
   */
  public List<InventoryView> getCurrentInventory(Long userId) {
    return em.createQuery(
            "SELECT new com.cashew.inventory.InventoryView("
                + "pb.supplier.name, "
                + "CONCAT('', pb.cashewType.id), "
                + "pb.cashewType.name, "
                + "SUM(pb.quantityKg)) "
                + "FROM PurchaseBatch pb "
                + "WHERE pb.user.id = :userId AND pb.status = :received "
                + "GROUP BY pb.supplier.name, pb.cashewType.id, pb.cashewType.name "
                + "ORDER BY pb.supplier.name, pb.cashewType.id",
            InventoryView.class)
        .setParameter("userId", userId)
        .setParameter("received", RECEIVED)
        .getResultList();
  }

  /**
   * Net available stock per cashew type = received batches minus the quantity consumed by fulfilled
   * orders (IN_TRANSIT/DELIVERED). This is the authoritative "what is on hand" number and may go
   * negative (a deficit) — a cashew type with consumed quantity but no received batches still
   * surfaces as a negative row.
   */
  public List<InventoryView> getInventoryByCashewType(Long userId) {
    return mergeNetInventory(receivedByCashewType(userId), consumedByCashewType(userId));
  }

  /**
   * Incoming stock not yet in inventory: batches that are ORDERED or IN_TRANSIT, grouped by
   * supplier + cashew type.
   */
  public List<InventoryView> getIncomingInventory(Long userId) {
    return em.createQuery(
            "SELECT new com.cashew.inventory.InventoryView("
                + "pb.supplier.name, "
                + "CONCAT('', pb.cashewType.id), "
                + "pb.cashewType.name, "
                + "SUM(pb.quantityKg)) "
                + "FROM PurchaseBatch pb "
                + "WHERE pb.user.id = :userId AND pb.status IN :incoming "
                + "GROUP BY pb.supplier.name, pb.cashewType.id, pb.cashewType.name "
                + "ORDER BY pb.supplier.name, pb.cashewType.id",
            InventoryView.class)
        .setParameter("userId", userId)
        .setParameter("incoming", INCOMING_STATUSES)
        .getResultList();
  }

  /**
   * Outgoing stock leaving via customer orders that are IN_TRANSIT or DELIVERED, grouped by cashew
   * type. This is the quantity reflected as a deduction in the net-available view.
   */
  public List<InventoryView> getOutgoingInventory(Long userId) {
    return em.createQuery(
            "SELECT new com.cashew.inventory.InventoryView("
                + "null, "
                + "CONCAT('', oi.cashewType.id), "
                + "oi.cashewType.name, "
                + "SUM(oi.quantityKg)) "
                + "FROM CustomerOrderItem oi "
                + "WHERE oi.order.user.id = :userId AND oi.order.status IN :fulfilled "
                + "GROUP BY oi.cashewType.id, oi.cashewType.name "
                + "ORDER BY oi.cashewType.id",
            InventoryView.class)
        .setParameter("userId", userId)
        .setParameter("fulfilled", FULFILLED_STATUSES)
        .getResultList();
  }

  /**
   * Deficit report for outstanding (ORDERED) demand per cashew type: how much is still ordered but
   * not yet fulfilled, how much is available now, and how much more is required to fulfill it.
   * Three grouped queries (ordered/received/consumed), not one per row.
   */
  public List<OrderDeficitView> getOrderDeficit(Long userId) {
    return computeDeficits(
        orderedByCashewType(userId),
        toQtyMap(receivedByCashewType(userId)),
        toQtyMap(consumedByCashewType(userId)));
  }

  // --- Grouped aggregates (one query each) ---

  private List<CashewTypeQty> receivedByCashewType(Long userId) {
    return toQtyList(
        em.createQuery(
                "SELECT pb.cashewType.id, pb.cashewType.name, SUM(pb.quantityKg) FROM PurchaseBatch pb "
                    + "WHERE pb.user.id = :userId AND pb.status = :received "
                    + "GROUP BY pb.cashewType.id, pb.cashewType.name",
                Object[].class)
            .setParameter("userId", userId)
            .setParameter("received", RECEIVED)
            .getResultList());
  }

  private List<CashewTypeQty> consumedByCashewType(Long userId) {
    return toQtyList(
        em.createQuery(
                "SELECT oi.cashewType.id, oi.cashewType.name, SUM(oi.quantityKg) FROM CustomerOrderItem oi "
                    + "WHERE oi.order.user.id = :userId AND oi.order.status IN :fulfilled "
                    + "GROUP BY oi.cashewType.id, oi.cashewType.name",
                Object[].class)
            .setParameter("userId", userId)
            .setParameter("fulfilled", FULFILLED_STATUSES)
            .getResultList());
  }

  private List<CashewTypeQty> orderedByCashewType(Long userId) {
    return toQtyList(
        em.createQuery(
                "SELECT oi.cashewType.id, oi.cashewType.name, SUM(oi.quantityKg) FROM CustomerOrderItem oi "
                    + "WHERE oi.order.user.id = :userId AND oi.order.status = :ordered "
                    + "GROUP BY oi.cashewType.id, oi.cashewType.name "
                    + "ORDER BY oi.cashewType.id",
                Object[].class)
            .setParameter("userId", userId)
            .setParameter("ordered", ORDERED)
            .getResultList());
  }

  // --- Pure merge math (no EntityManager; unit-testable directly) ---

  private static List<CashewTypeQty> toQtyList(List<Object[]> rows) {
    List<CashewTypeQty> out = new ArrayList<>();
    for (Object[] row : rows) {
      out.add(
          new CashewTypeQty(
              ((Number) row[0]).longValue(), (String) row[1], ((Number) row[2]).doubleValue()));
    }
    return out;
  }

  static Map<Long, Double> toQtyMap(List<CashewTypeQty> rows) {
    Map<Long, Double> map = new HashMap<>();
    for (CashewTypeQty row : rows) {
      map.merge(row.id(), row.qty(), Double::sum);
    }
    return map;
  }

  /**
   * Net = received − consumed per cashew type, in id order. Types that were only consumed (no
   * received batches) are emitted as negative rows rather than dropped.
   */
  static List<InventoryView> mergeNetInventory(
      List<CashewTypeQty> received, List<CashewTypeQty> consumed) {
    Map<Long, String> names = new HashMap<>();
    Map<Long, Double> net = new TreeMap<>();
    for (CashewTypeQty row : received) {
      names.put(row.id(), row.name());
      net.merge(row.id(), row.qty(), Double::sum);
    }
    for (CashewTypeQty row : consumed) {
      names.putIfAbsent(row.id(), row.name());
      net.merge(row.id(), -row.qty(), Double::sum);
    }
    List<InventoryView> out = new ArrayList<>();
    net.forEach(
        (id, quantity) ->
            out.add(new InventoryView(null, String.valueOf(id), names.get(id), quantity)));
    return out;
  }

  static List<OrderDeficitView> computeDeficits(
      List<CashewTypeQty> ordered, Map<Long, Double> received, Map<Long, Double> consumed) {
    List<OrderDeficitView> out = new ArrayList<>();
    for (CashewTypeQty row : ordered) {
      double available =
          received.getOrDefault(row.id(), 0.0) - consumed.getOrDefault(row.id(), 0.0);
      double required = Math.max(0.0, row.qty() - available);
      out.add(new OrderDeficitView(row.id(), row.name(), row.qty(), available, required));
    }
    return out;
  }
}
