package com.cashew.customer;

import com.cashew.common.UserScopedCrudService;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.user.UserDao;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CustomerService extends UserScopedCrudService<Customer> {

  private final CustomerRepository customerRepository;

  public CustomerService(CustomerRepository customerRepository, UserDao userDao) {
    super(customerRepository, userDao, ErrorMessages.CUSTOMER_NOT_FOUND_BY_ID);
    this.customerRepository = customerRepository;
  }

  @Override
  protected void onCreate(Customer customer) {
    if (repository.existsForUser("name", customer.getName(), customer.getUser().getId())) {
      throw new ConflictException(
          String.format(ErrorMessages.CUSTOMER_NAME_EXISTS, customer.getName()));
    }
  }

  @Transactional(readOnly = true)
  public List<Customer> listActive(Long userId) {
    return customerRepository.findAllActiveForUser(userId);
  }

  public void deactivate(Long userId, Long id) {
    update(userId, id, customer -> customer.setActive(false));
  }
}
