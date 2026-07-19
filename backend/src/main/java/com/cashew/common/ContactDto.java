package com.cashew.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A single contact person (name + phone) on a supplier or customer. Shared by both resources'
 * request and response DTOs since the shape is identical.
 */
public record ContactDto(
    @NotBlank(message = "Contact name is required")
        @Size(max = 100, message = "Contact name must be at most 100 characters")
        String name,
    @Pattern(regexp = "^$|^[0-9+\\-() ]{7,20}$", message = "Contact number format is invalid")
        String phone) {}
