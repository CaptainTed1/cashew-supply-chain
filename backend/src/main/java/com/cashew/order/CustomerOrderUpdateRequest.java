package com.cashew.order;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerOrderUpdateRequest(
    @Size(max = 500, message = "Notes must be at most 500 characters") String notes,
    @Pattern(regexp = OrderStatus.PATTERN, message = OrderStatus.MESSAGE) String status) {}
