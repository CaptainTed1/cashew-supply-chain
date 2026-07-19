package com.cashew.batches;

import com.cashew.authentication.CurrentUserId;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import com.cashew.history.StatusHistoryResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.PURCHASE_BATCHES)
public class PurchaseBatchController {

  private final PurchaseBatchService purchaseBatchService;

  public PurchaseBatchController(PurchaseBatchService purchaseBatchService) {
    this.purchaseBatchService = purchaseBatchService;
  }

  @PostMapping
  public ResponseEntity<DataResponse<PurchaseBatchResponse>> create(
      @Valid @RequestBody PurchaseBatchRequest request, @CurrentUserId Long userId) {
    PurchaseBatch saved =
        purchaseBatchService.createPurchaseBatch(
            userId,
            request.supplierId(),
            request.cashewTypeId(),
            PurchaseBatchMapper.toEntity(request));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(DataResponse.of(PurchaseBatchMapper.toResponse(saved)));
  }

  @GetMapping
  public ResponseEntity<DataResponse<List<PurchaseBatchResponse>>> list(
      @CurrentUserId Long userId) {
    List<PurchaseBatchResponse> body =
        purchaseBatchService.list(userId).stream().map(PurchaseBatchMapper::toResponse).toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @GetMapping("/{id}")
  public ResponseEntity<DataResponse<PurchaseBatchResponse>> get(
      @PathVariable Long id, @CurrentUserId Long userId) {
    return ResponseEntity.ok(
        DataResponse.of(PurchaseBatchMapper.toResponse(purchaseBatchService.get(userId, id))));
  }

  @GetMapping("/supplier/{supplierId}")
  public ResponseEntity<DataResponse<List<PurchaseBatchResponse>>> listBySupplier(
      @PathVariable Long supplierId, @CurrentUserId Long userId) {
    List<PurchaseBatchResponse> body =
        purchaseBatchService.listBySupplier(userId, supplierId).stream()
            .map(PurchaseBatchMapper::toResponse)
            .toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @PutMapping("/{id}")
  public ResponseEntity<DataResponse<PurchaseBatchResponse>> update(
      @PathVariable Long id,
      @Valid @RequestBody PurchaseBatchUpdateRequest request,
      @CurrentUserId Long userId) {
    PurchaseBatch batch = purchaseBatchService.updatePurchaseBatch(userId, id, request);
    return ResponseEntity.ok(DataResponse.of(PurchaseBatchMapper.toResponse(batch)));
  }

  @GetMapping("/{id}/history")
  public ResponseEntity<DataResponse<List<StatusHistoryResponse>>> history(
      @PathVariable Long id, @CurrentUserId Long userId) {
    return ResponseEntity.ok(DataResponse.ofFullList(purchaseBatchService.history(userId, id)));
  }
}
