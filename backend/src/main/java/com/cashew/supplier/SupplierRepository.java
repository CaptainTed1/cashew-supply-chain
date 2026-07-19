package com.cashew.supplier;

import com.cashew.common.ActiveUserScopedRepository;
import org.springframework.stereotype.Repository;

@Repository
public class SupplierRepository extends ActiveUserScopedRepository<Supplier> {

  public SupplierRepository() {
    super(Supplier.class);
  }
}
