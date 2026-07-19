package com.cashew.supplier;

import com.cashew.authentication.CurrentUserId;
import com.cashew.common.UserScopedCrudController;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Standard create/list/get/update come from {@link UserScopedCrudController}; this class adds only
 * supplier-specific endpoints (deactivate, active filter, cashew-type relationships, quick-map).
 */
@RestController
@RequestMapping(ApiPaths.SUPPLIERS)
public class SupplierController
    extends UserScopedCrudController<Supplier, SupplierRequest, SupplierResponse> {

  private final SupplierService supplierService;

  public SupplierController(SupplierService supplierService, SupplierMapper mapper) {
    super(supplierService, mapper);
    this.supplierService = supplierService;
  }

  @GetMapping("/active")
  public ResponseEntity<DataResponse<List<SupplierResponse>>> listActive(
      @CurrentUserId Long userId) {
    List<SupplierResponse> body =
        supplierService.listActive(userId).stream().map(mapper::toResponse).toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deactivate(@PathVariable Long id, @CurrentUserId Long userId) {
    supplierService.deactivate(userId, id);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{supplierId}/cashew-types/{cashewTypeId}")
  public ResponseEntity<Void> addCashewType(
      @PathVariable Long supplierId, @PathVariable Long cashewTypeId, @CurrentUserId Long userId) {
    supplierService.addCashewTypeToSupplier(userId, supplierId, cashewTypeId);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/{supplierId}/cashew-types/{cashewTypeId}")
  public ResponseEntity<Void> removeCashewType(
      @PathVariable Long supplierId, @PathVariable Long cashewTypeId, @CurrentUserId Long userId) {
    supplierService.removeCashewTypeFromSupplier(userId, supplierId, cashewTypeId);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/{supplierId}/cashew-types")
  public ResponseEntity<DataResponse<List<SupplierCashewTypeResponse>>> getSupplierCashewTypes(
      @PathVariable Long supplierId, @CurrentUserId Long userId) {
    List<SupplierCashewTypeResponse> body =
        supplierService.getSupplierCashewTypes(userId, supplierId).stream()
            .map(SupplierCashewTypeResponse::from)
            .toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @PostMapping("/quick-map")
  public ResponseEntity<Void> quickMap(
      @Valid @RequestBody QuickSupplierCashewMapRequest request, @CurrentUserId Long userId) {
    supplierService.mapByNames(userId, request.supplierName(), request.cashewTypeName());
    return ResponseEntity.noContent().build();
  }
}
