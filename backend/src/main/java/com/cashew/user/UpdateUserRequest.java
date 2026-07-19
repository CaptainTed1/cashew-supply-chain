package com.cashew.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Size(max = 100, message = "Full name must be at most 100 characters") String fullName,
    @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email) {}
