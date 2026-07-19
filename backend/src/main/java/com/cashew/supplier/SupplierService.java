package com.cashew.supplier;

import com.cashew.cashew.CashewType;
import com.cashew.cashew.CashewTypeRepository;
import com.cashew.common.UserScopedCrudService;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.user.UserDao;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SupplierService extends UserScopedCrudService<Supplier> {

  private final SupplierRepository supplierRepository;
  private final CashewTypeRepository cashewTypeRepository;
  private final SupplierCashewTypeRepository supplierCashewTypeRepository;

  public SupplierService(
      SupplierRepository supplierRepository,
      CashewTypeRepository cashewTypeRepository,
      SupplierCashewTypeRepository supplierCashewTypeRepository,
      UserDao userDao) {
    super(supplierRepository, userDao, ErrorMessages.SUPPLIER_NOT_FOUND_BY_ID);
    this.supplierRepository = supplierRepository;
    this.cashewTypeRepository = cashewTypeRepository;
    this.supplierCashewTypeRepository = supplierCashewTypeRepository;
  }

  @Override
  protected void onCreate(Supplier supplier) {
    if (repository.existsForUser("name", supplier.getName(), supplier.getUser().getId())) {
      throw new ConflictException(
          String.format(ErrorMessages.SUPPLIER_NAME_EXISTS, supplier.getName()));
    }
  }

  @Transactional(readOnly = true)
  public List<Supplier> listActive(Long userId) {
    return supplierRepository.findAllActiveForUser(userId);
  }

  public void deactivate(Long userId, Long id) {
    update(userId, id, supplier -> supplier.setActive(false));
  }

  // --- Supplier <-> CashewType relationship management ---

  public void addCashewTypeToSupplier(Long userId, Long supplierId, Long cashewTypeId) {
    Supplier supplier = get(userId, supplierId);
    CashewType cashewType = requireCashewType(userId, cashewTypeId);

    if (supplierCashewTypeRepository.existsBySupplierAndCashewType(supplier, cashewType)) {
      throw new ConflictException("This cashew type is already associated with the supplier");
    }

    supplierCashewTypeRepository.save(new SupplierCashewType(supplier, cashewType));
  }

  public void removeCashewTypeFromSupplier(Long userId, Long supplierId, Long cashewTypeId) {
    Supplier supplier = get(userId, supplierId);
    CashewType cashewType = requireCashewType(userId, cashewTypeId);
    supplierCashewTypeRepository.delete(supplier, cashewType);
  }

  @Transactional(readOnly = true)
  public List<SupplierCashewType> getSupplierCashewTypes(Long userId, Long supplierId) {
    return supplierCashewTypeRepository.findBySupplierIdAndUserId(supplierId, userId);
  }

  public void mapByNames(Long userId, String supplierName, String cashewTypeName) {
    Supplier supplier =
        supplierRepository
            .findByNameAndUserId(supplierName, userId)
            .orElseGet(
                () -> {
                  Supplier s = new Supplier();
                  s.setName(supplierName);
                  return create(userId, s);
                });

    CashewType cashewType =
        cashewTypeRepository
            .findByNameForUser(cashewTypeName, userId)
            .orElseGet(
                () -> {
                  CashewType c = new CashewType(cashewTypeName);
                  c.setUser(requireUser(userId));
                  c.setDefaultType(false);
                  return cashewTypeRepository.save(c);
                });

    if (!supplierCashewTypeRepository.existsBySupplierAndCashewType(supplier, cashewType)) {
      supplierCashewTypeRepository.save(new SupplierCashewType(supplier, cashewType));
    }
  }

  private CashewType requireCashewType(Long userId, Long cashewTypeId) {
    return requireForUser(
        cashewTypeRepository, cashewTypeId, userId, ErrorMessages.CASHEW_TYPE_NOT_FOUND_BY_ID);
  }
}
