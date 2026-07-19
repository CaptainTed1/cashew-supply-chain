package com.cashew.batches;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseBatchResponse(
    Long id,
    String batchCode,
    String supplierName,
    String cashewName,
    Double quantityKg,
    BigDecimal pricePerKg,
    BigDecimal totalAmount,
    LocalDate purchaseDate,
    String notes,
    String status,
    String transportMode,
    BigDecimal transportCost,
    String transporterName,
    String vehicleNumber,
    String transportContact) {}
