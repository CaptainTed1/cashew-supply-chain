package com.cashew.batches;

import com.cashew.cashew.CashewType;
import com.cashew.cashew.CashewTypeRepository;
import com.cashew.common.UserScopedCrudService;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.history.HistoryEntityType;
import com.cashew.history.StatusHistoryResponse;
import com.cashew.history.StatusHistoryService;
import com.cashew.supplier.Supplier;
import com.cashew.supplier.SupplierRepository;
import com.cashew.user.UserDao;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PurchaseBatchService extends UserScopedCrudService<PurchaseBatch> {

  private final PurchaseBatchRepository purchaseBatchRepository;
  private final SupplierRepository supplierRepository;
  private final CashewTypeRepository cashewTypeRepository;
  private final StatusHistoryService statusHistoryService;

  public PurchaseBatchService(
      PurchaseBatchRepository purchaseBatchRepository,
      SupplierRepository supplierRepository,
      CashewTypeRepository cashewTypeRepository,
      StatusHistoryService statusHistoryService,
      UserDao userDao) {
    super(purchaseBatchRepository, userDao, ErrorMessages.PURCHASE_BATCH_NOT_FOUND_BY_ID);
    this.purchaseBatchRepository = purchaseBatchRepository;
    this.supplierRepository = supplierRepository;
    this.cashewTypeRepository = cashewTypeRepository;
    this.statusHistoryService = statusHistoryService;
  }

  public PurchaseBatch createPurchaseBatch(
      Long userId, Long supplierId, Long cashewTypeId, PurchaseBatch batch) {
    Supplier supplier = requireSupplier(userId, supplierId);
    CashewType cashewType =
        requireForUser(
            cashewTypeRepository, cashewTypeId, userId, ErrorMessages.CASHEW_TYPE_NOT_FOUND_BY_ID);

    if (purchaseBatchRepository.existsForUser("batchCode", batch.getBatchCode(), userId)) {
      throw new ConflictException("Batch code already exists: " + batch.getBatchCode());
    }

    batch.setSupplier(supplier);
    batch.setCashewType(cashewType);
    batch.setUser(requireUser(userId));
    PurchaseBatch saved = purchaseBatchRepository.save(batch);
    statusHistoryService.record(
        userId,
        HistoryEntityType.PURCHASE_BATCH,
        saved.getId(),
        null,
        saved.getStatus(),
        saved.getNotes());
    return saved;
  }

  @Transactional(readOnly = true)
  public List<PurchaseBatch> listBySupplier(Long userId, Long supplierId) {
    requireSupplier(userId, supplierId);
    return purchaseBatchRepository.findBySupplierIdAndUserId(supplierId, userId);
  }

  public PurchaseBatch updatePurchaseBatch(
      Long userId, Long id, PurchaseBatchUpdateRequest request) {
    PurchaseBatch batch = get(userId, id);
    String previousStatus = batch.getStatus();
    String previousNotes = batch.getNotes();
    PurchaseBatchMapper.applyUpdate(request, batch);
    PurchaseBatch saved = purchaseBatchRepository.save(batch);
    statusHistoryService.recordTransition(
        userId,
        HistoryEntityType.PURCHASE_BATCH,
        id,
        previousStatus,
        previousNotes,
        saved.getStatus(),
        saved.getNotes());
    return saved;
  }

  @Transactional(readOnly = true)
  public List<StatusHistoryResponse> history(Long userId, Long id) {
    get(userId, id); // ensures the batch exists and belongs to the user (404 otherwise)
    return statusHistoryService.timeline(userId, HistoryEntityType.PURCHASE_BATCH, id);
  }

  private Supplier requireSupplier(Long userId, Long supplierId) {
    return requireForUser(
        supplierRepository, supplierId, userId, ErrorMessages.SUPPLIER_NOT_FOUND_BY_ID);
  }
}
