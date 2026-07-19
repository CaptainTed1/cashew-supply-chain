package com.cashew.batches;

import com.cashew.common.UserScopedRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PurchaseBatchRepository extends UserScopedRepository<PurchaseBatch> {

  public PurchaseBatchRepository() {
    super(PurchaseBatch.class);
  }

  @Override
  protected String orderByClause() {
    return "e.purchaseDate DESC";
  }

  public List<PurchaseBatch> findBySupplierIdAndUserId(Long supplierId, Long userId) {
    return em.createQuery(
            "SELECT pb FROM PurchaseBatch pb WHERE pb.supplier.id = :supplierId "
                + "AND pb.user.id = :userId ORDER BY pb.purchaseDate DESC",
            PurchaseBatch.class)
        .setParameter("supplierId", supplierId)
        .setParameter("userId", userId)
        .getResultList();
  }
}
