package com.cashew.customer;

import com.cashew.common.ActiveUserScopedRepository;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerRepository extends ActiveUserScopedRepository<Customer> {

  public CustomerRepository() {
    super(Customer.class);
  }
}
