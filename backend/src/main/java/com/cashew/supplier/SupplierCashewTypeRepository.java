package com.cashew.supplier;

import com.cashew.cashew.CashewType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class SupplierCashewTypeRepository {

  @PersistenceContext private EntityManager em;

  public SupplierCashewType save(SupplierCashewType supplierCashewType) {
    em.persist(supplierCashewType);
    return supplierCashewType;
  }

  public List<SupplierCashewType> findBySupplierId(Long supplierId) {
    return em.createQuery(
            "SELECT sct FROM SupplierCashewType sct "
                + "WHERE sct.supplier.id = :supplierId "
                + "ORDER BY sct.cashewType.id",
            SupplierCashewType.class)
        .setParameter("supplierId", supplierId)
        .getResultList();
  }

  public List<SupplierCashewType> findBySupplierIdAndUserId(Long supplierId, Long userId) {
    return em.createQuery(
            "SELECT sct FROM SupplierCashewType sct "
                + "WHERE sct.supplier.id = :supplierId AND sct.supplier.user.id = :userId "
                + "ORDER BY sct.cashewType.id",
            SupplierCashewType.class)
        .setParameter("supplierId", supplierId)
        .setParameter("userId", userId)
        .getResultList();
  }

  public boolean existsBySupplierAndCashewType(Supplier supplier, CashewType cashewType) {
    Long count =
        em.createQuery(
                "SELECT COUNT(sct) FROM SupplierCashewType sct "
                    + "WHERE sct.supplier = :supplier AND sct.cashewType = :cashewType",
                Long.class)
            .setParameter("supplier", supplier)
            .setParameter("cashewType", cashewType)
            .getSingleResult();
    return count > 0;
  }

  public void delete(Supplier supplier, CashewType cashewType) {
    em.createQuery(
            "DELETE FROM SupplierCashewType sct "
                + "WHERE sct.supplier = :supplier AND sct.cashewType = :cashewType")
        .setParameter("supplier", supplier)
        .setParameter("cashewType", cashewType)
        .executeUpdate();
  }
}
