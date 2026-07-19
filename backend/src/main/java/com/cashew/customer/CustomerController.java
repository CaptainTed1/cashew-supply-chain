package com.cashew.customer;

import com.cashew.authentication.CurrentUserId;
import com.cashew.common.UserScopedCrudController;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Standard create/list/get/update come from {@link UserScopedCrudController}; this class adds only
 * customer-specific endpoints (active filter, deactivate).
 */
@RestController
@RequestMapping(ApiPaths.CUSTOMERS)
public class CustomerController
    extends UserScopedCrudController<Customer, CustomerRequest, CustomerResponse> {

  private final CustomerService customerService;

  public CustomerController(CustomerService customerService, CustomerMapper mapper) {
    super(customerService, mapper);
    this.customerService = customerService;
  }

  @GetMapping("/active")
  public ResponseEntity<DataResponse<List<CustomerResponse>>> listActive(
      @CurrentUserId Long userId) {
    List<CustomerResponse> body =
        customerService.listActive(userId).stream().map(mapper::toResponse).toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> deactivate(@PathVariable Long id, @CurrentUserId Long userId) {
    customerService.deactivate(userId, id);
    return ResponseEntity.noContent().build();
  }
}
