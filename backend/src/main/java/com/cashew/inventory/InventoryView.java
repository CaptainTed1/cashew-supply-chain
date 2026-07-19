package com.cashew.inventory;

public record InventoryView(
    String supplierName, String cashewCode, String cashewName, Double totalQuantityKg) {}
