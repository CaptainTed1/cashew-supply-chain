package com.cashew.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record CustomerOrderRequest(
    @NotNull(message = "Customer id is required")
        @Positive(message = "Customer id must be positive")
        Long customerId,
    @NotNull(message = "Order date is required") LocalDate orderDate,
    @Size(max = 500, message = "Notes must be at most 500 characters") String notes,
    @Pattern(regexp = OrderStatus.PATTERN, message = OrderStatus.MESSAGE) String status,
    @NotEmpty(message = "At least one line item is required") @Valid
        List<OrderItemRequest> items) {}
