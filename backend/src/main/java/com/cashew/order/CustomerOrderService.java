package com.cashew.order;

import com.cashew.cashew.CashewType;
import com.cashew.cashew.CashewTypeRepository;
import com.cashew.common.Updates;
import com.cashew.common.UserScopedCrudService;
import com.cashew.customer.Customer;
import com.cashew.customer.CustomerRepository;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.history.HistoryEntityType;
import com.cashew.history.StatusHistoryResponse;
import com.cashew.history.StatusHistoryService;
import com.cashew.user.UserDao;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Create/read/update for customer orders. Orders never depend on inventory availability: an order
 * can be recorded for any quantity regardless of stock. Inventory is reduced purely as a function
 * of order status — an order item only consumes stock once its order reaches {@code
 * IN_TRANSIT}/{@code DELIVERED} (handled in {@link com.cashew.inventory.InventoryRepository}), so
 * there is no guard here.
 */
@Service
@Transactional
public class CustomerOrderService extends UserScopedCrudService<CustomerOrder> {

  private final CustomerOrderRepository orderRepository;
  private final CustomerRepository customerRepository;
  private final CashewTypeRepository cashewTypeRepository;
  private final StatusHistoryService statusHistoryService;

  public CustomerOrderService(
      CustomerOrderRepository orderRepository,
      CustomerRepository customerRepository,
      CashewTypeRepository cashewTypeRepository,
      StatusHistoryService statusHistoryService,
      UserDao userDao) {
    super(orderRepository, userDao, ErrorMessages.CUSTOMER_ORDER_NOT_FOUND_BY_ID);
    this.orderRepository = orderRepository;
    this.customerRepository = customerRepository;
    this.cashewTypeRepository = cashewTypeRepository;
    this.statusHistoryService = statusHistoryService;
  }

  public CustomerOrder createOrder(Long userId, CustomerOrderRequest request) {
    Customer customer = requireCustomer(userId, request.customerId());
    if (!customer.isActive()) {
      throw new ConflictException(
          String.format(ErrorMessages.CUSTOMER_INACTIVE, request.customerId()));
    }

    CustomerOrder order = new CustomerOrder();
    order.setUser(requireUser(userId));
    order.setCustomer(customer);
    order.setOrderDate(request.orderDate());
    order.setNotes(request.notes());
    Updates.applyIfNotBlank(request.status(), order::setStatus);

    BigDecimal total = BigDecimal.ZERO;
    for (OrderItemRequest itemReq : request.items()) {
      CashewType cashewType = requireCashewType(userId, itemReq.cashewTypeId());
      CustomerOrderItem item = new CustomerOrderItem();
      item.setCashewType(cashewType);
      item.setQuantityKg(itemReq.quantityKg());
      item.setPricePerKg(itemReq.pricePerKg());
      BigDecimal itemTotal = lineTotal(itemReq.pricePerKg(), itemReq.quantityKg());
      item.setTotalAmount(itemTotal);
      total = total.add(itemTotal);
      order.addItem(item);
    }
    order.setTotalAmount(total);

    CustomerOrder saved = orderRepository.save(order);
    statusHistoryService.record(
        userId,
        HistoryEntityType.CUSTOMER_ORDER,
        saved.getId(),
        null,
        saved.getStatus(),
        saved.getNotes());
    return saved;
  }

  public CustomerOrder updateOrder(Long userId, Long id, CustomerOrderUpdateRequest request) {
    CustomerOrder order = get(userId, id);
    String previousStatus = order.getStatus();
    String previousNotes = order.getNotes();

    Updates.applyIfPresent(request.notes(), order::setNotes);
    Updates.applyIfNotBlank(request.status(), order::setStatus);

    CustomerOrder saved = orderRepository.save(order);
    statusHistoryService.recordTransition(
        userId,
        HistoryEntityType.CUSTOMER_ORDER,
        id,
        previousStatus,
        previousNotes,
        saved.getStatus(),
        saved.getNotes());
    return saved;
  }

  @Override
  @Transactional(readOnly = true)
  public CustomerOrder get(Long userId, Long id) {
    return initItems(super.get(userId, id));
  }

  // list(userId) is inherited: the repository's findAllForUser fetch-joins items,
  // so no initItems pass is needed for the list path.

  @Transactional(readOnly = true)
  public List<CustomerOrder> listByCustomer(Long userId, Long customerId) {
    requireCustomer(userId, customerId);
    return orderRepository.findByCustomerIdAndUserId(customerId, userId);
  }

  @Transactional(readOnly = true)
  public List<StatusHistoryResponse> history(Long userId, Long id) {
    get(userId, id); // ensures the order exists and belongs to the user (404 otherwise)
    return statusHistoryService.timeline(userId, HistoryEntityType.CUSTOMER_ORDER, id);
  }

  private static BigDecimal lineTotal(BigDecimal price, Double quantity) {
    // price and quantity are both @NotNull on the request, so no null branch is needed.
    return price.multiply(BigDecimal.valueOf(quantity));
  }

  /** Forces the lazy items collection to load so it survives mapping outside the session. */
  private static CustomerOrder initItems(CustomerOrder order) {
    order.getItems().size();
    return order;
  }

  private Customer requireCustomer(Long userId, Long customerId) {
    return requireForUser(
        customerRepository, customerId, userId, ErrorMessages.CUSTOMER_NOT_FOUND_BY_ID);
  }

  private CashewType requireCashewType(Long userId, Long cashewTypeId) {
    return requireForUser(
        cashewTypeRepository, cashewTypeId, userId, ErrorMessages.CASHEW_TYPE_NOT_FOUND_BY_ID);
  }
}
