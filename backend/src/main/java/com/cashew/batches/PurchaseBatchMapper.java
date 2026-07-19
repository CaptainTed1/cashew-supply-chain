package com.cashew.batches;

import com.cashew.common.Updates;
import java.math.BigDecimal;

/**
 * Batch mapping. Kept as a static helper (not the generic {@code Mapper}) because create and update
 * use different request types and create derives totalAmount.
 */
public final class PurchaseBatchMapper {

  private PurchaseBatchMapper() {}

  public static PurchaseBatch toEntity(PurchaseBatchRequest request) {
    PurchaseBatch batch = new PurchaseBatch();
    batch.setBatchCode(request.batchCode());
    batch.setQuantityKg(request.quantityKg());
    batch.setPricePerKg(request.pricePerKg());
    batch.setPurchaseDate(request.purchaseDate());
    batch.setNotes(request.notes());
    Updates.applyIfNotBlank(request.status(), batch::setStatus);
    batch.setTransportMode(request.transportMode());
    batch.setTransportCost(request.transportCost());
    batch.setTransporterName(request.transporterName());
    batch.setVehicleNumber(request.vehicleNumber());
    batch.setTransportContact(request.transportContact());

    if (request.pricePerKg() != null && request.quantityKg() != null) {
      batch.setTotalAmount(request.pricePerKg().multiply(BigDecimal.valueOf(request.quantityKg())));
    }
    return batch;
  }

  public static void applyUpdate(PurchaseBatchUpdateRequest request, PurchaseBatch batch) {
    Updates.applyIfNotBlank(request.status(), batch::setStatus);
    Updates.applyIfPresent(request.notes(), batch::setNotes);
    Updates.applyIfPresent(request.transportMode(), batch::setTransportMode);
    Updates.applyIfPresent(request.transportCost(), batch::setTransportCost);
    Updates.applyIfPresent(request.transporterName(), batch::setTransporterName);
    Updates.applyIfPresent(request.vehicleNumber(), batch::setVehicleNumber);
    Updates.applyIfPresent(request.transportContact(), batch::setTransportContact);
  }

  public static PurchaseBatchResponse toResponse(PurchaseBatch batch) {
    return new PurchaseBatchResponse(
        batch.getId(),
        batch.getBatchCode(),
        batch.getSupplier().getName(),
        batch.getCashewType().getName(),
        batch.getQuantityKg(),
        batch.getPricePerKg(),
        batch.getTotalAmount(),
        batch.getPurchaseDate(),
        batch.getNotes(),
        batch.getStatus(),
        batch.getTransportMode(),
        batch.getTransportCost(),
        batch.getTransporterName(),
        batch.getVehicleNumber(),
        batch.getTransportContact());
  }
}
