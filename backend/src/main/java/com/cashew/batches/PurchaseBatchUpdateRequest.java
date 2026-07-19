package com.cashew.batches;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PurchaseBatchUpdateRequest(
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
