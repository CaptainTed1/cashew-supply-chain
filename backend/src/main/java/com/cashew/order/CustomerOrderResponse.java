package com.cashew.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CustomerOrderResponse(
    Long id,
    Long customerId,
    String customerName,
    LocalDate orderDate,
    String status,
    String notes,
    BigDecimal totalAmount,
    List<OrderItemResponse> items) {

  public static CustomerOrderResponse from(CustomerOrder order) {
    List<OrderItemResponse> items = order.getItems().stream().map(OrderItemResponse::from).toList();
    return new CustomerOrderResponse(
        order.getId(),
        order.getCustomer().getId(),
        order.getCustomer().getName(),
        order.getOrderDate(),
        order.getStatus(),
        order.getNotes(),
        order.getTotalAmount(),
        items);
  }
}
