package com.cashew.batches;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseBatchRequest(
    @NotBlank(message = "Batch code is required")
        @Size(max = 50, message = "Batch code must be at most 50 characters")
        String batchCode,
    @NotNull(message = "Supplier id is required")
        @jakarta.validation.constraints.Positive(message = "Supplier id must be positive")
        Long supplierId,
    @NotNull(message = "Cashew type id is required")
        @jakarta.validation.constraints.Positive(message = "Cashew type id must be positive")
        Long cashewTypeId,
    @NotNull(message = "Quantity is required")
        @DecimalMin(value = "0.01", message = "Quantity must be greater than zero")
        Double quantityKg,
    @DecimalMin(value = "0.00", message = "Price per kg must be zero or positive")
        BigDecimal pricePerKg,
    @NotNull(message = "Purchase date is required") LocalDate purchaseDate,
    @Size(max = 500, message = "Notes must be at most 500 characters") String notes,
    @Pattern(regexp = BatchStatus.PATTERN, message = BatchStatus.MESSAGE) String status,
    @Size(max = 20, message = "Transport mode must be at most 20 characters") String transportMode,
    @DecimalMin(value = "0.00", message = "Transport cost must be zero or positive")
        BigDecimal transportCost,
    @Size(max = 120, message = "Transporter name must be at most 120 characters")
        String transporterName,
    @Size(max = 40, message = "Vehicle number must be at most 40 characters") String vehicleNumber,
    @Size(max = 20, message = "Transport contact must be at most 20 characters")
        String transportContact) {}
