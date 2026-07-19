package com.cashew.customer;

import com.cashew.common.ContactDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CustomerRequest(
    @NotBlank(message = "Customer name is required")
        @Size(max = 100, message = "Customer name must be at most 100 characters")
        String name,
    @Size(max = 200, message = "Address must be at most 200 characters") String address,
    @Size(max = 80, message = "City must be at most 80 characters") String city,
    @Size(max = 50, message = "State must be at most 50 characters") String state,
    @Pattern(regexp = "^$|^[0-9]{6}$", message = "Pincode must be 6 digits") String pincode,
    @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,
    @Valid List<ContactDto> contacts) {}
