package com.cashew.order;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record OrderItemRequest(
    @NotNull(message = "Cashew type id is required")
        @Positive(message = "Cashew type id must be positive")
        Long cashewTypeId,
    @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
        Double quantityKg,
    @NotNull(message = "Price per kg is required")
        @DecimalMin(value = "0.00", message = "Price per kg must be zero or positive")
        BigDecimal pricePerKg) {}
