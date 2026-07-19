package com.cashew.order;

import com.cashew.common.UserScopedRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerOrderRepository extends UserScopedRepository<CustomerOrder> {

  public CustomerOrderRepository() {
    super(CustomerOrder.class);
  }

  /**
   * Fetch-joins the customer and the items (with their cashew type) so mapping the list outside the
   * session needs no per-row lazy loads. Only the items bag is collection-fetched, so there is no
   * {@code MultipleBagFetchException}.
   */
  @Override
  public List<CustomerOrder> findAllForUser(Long userId) {
    return em.createQuery(
            "SELECT DISTINCT o FROM CustomerOrder o "
                + "JOIN FETCH o.customer "
                + "LEFT JOIN FETCH o.items it "
                + "LEFT JOIN FETCH it.cashewType "
                + "WHERE o.user.id = :userId ORDER BY o.orderDate DESC",
            CustomerOrder.class)
        .setParameter("userId", userId)
        .getResultList();
  }

  public List<CustomerOrder> findByCustomerIdAndUserId(Long customerId, Long userId) {
    return em.createQuery(
            "SELECT DISTINCT o FROM CustomerOrder o "
                + "JOIN FETCH o.customer "
                + "LEFT JOIN FETCH o.items it "
                + "LEFT JOIN FETCH it.cashewType "
                + "WHERE o.customer.id = :customerId AND o.user.id = :userId "
                + "ORDER BY o.orderDate DESC",
            CustomerOrder.class)
        .setParameter("customerId", customerId)
        .setParameter("userId", userId)
        .getResultList();
  }
}
