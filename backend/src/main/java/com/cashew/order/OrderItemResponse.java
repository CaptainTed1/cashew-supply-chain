package com.cashew.order;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long cashewTypeId,
    String cashewName,
    Double quantityKg,
    BigDecimal pricePerKg,
    BigDecimal totalAmount) {

  public static OrderItemResponse from(CustomerOrderItem item) {
    return new OrderItemResponse(
        item.getId(),
        item.getCashewType().getId(),
        item.getCashewType().getName(),
        item.getQuantityKg(),
        item.getPricePerKg(),
        item.getTotalAmount());
  }
}
