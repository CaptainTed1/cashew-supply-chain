package com.cashew.supplier;

public record SupplierCashewTypeResponse(
    Long id, String name, String description, Double pricePerKg) {

  public static SupplierCashewTypeResponse from(SupplierCashewType supplierCashewType) {
    return new SupplierCashewTypeResponse(
        supplierCashewType.getCashewType().getId(),
        supplierCashewType.getCashewType().getName(),
        supplierCashewType.getCashewType().getDescription(),
        supplierCashewType.getPricePerKg());
  }
}
