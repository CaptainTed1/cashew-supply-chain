package com.cashew.supplier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record QuickSupplierCashewMapRequest(
    @NotBlank(message = "Supplier name is required")
        @Size(max = 100, message = "Supplier name must be at most 100 characters")
        String supplierName,
    @NotBlank(message = "Cashew type name is required")
        @Size(max = 100, message = "Cashew type name must be at most 100 characters")
        String cashewTypeName) {}
