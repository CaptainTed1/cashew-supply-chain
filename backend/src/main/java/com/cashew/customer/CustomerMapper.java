package com.cashew.customer;

import com.cashew.common.ContactDto;
import com.cashew.common.Mapper;
import com.cashew.common.Updates;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper implements Mapper<Customer, CustomerRequest, CustomerResponse> {

  @Override
  public Customer toEntity(CustomerRequest request) {
    Customer customer = new Customer();
    customer.setName(request.name());
    customer.setAddress(request.address());
    customer.setCity(request.city());
    customer.setState(request.state());
    customer.setPincode(request.pincode());
    customer.setEmail(request.email());
    customer.replaceContacts(toContacts(customer, request.contacts()));
    return customer;
  }

  @Override
  public void applyUpdate(CustomerRequest request, Customer customer) {
    Updates.applyIfPresent(request.name(), customer::setName);
    Updates.applyIfPresent(request.address(), customer::setAddress);
    Updates.applyIfPresent(request.city(), customer::setCity);
    Updates.applyIfPresent(request.state(), customer::setState);
    Updates.applyIfPresent(request.pincode(), customer::setPincode);
    Updates.applyIfPresent(request.email(), customer::setEmail);
    if (request.contacts() != null) {
      customer.replaceContacts(toContacts(customer, request.contacts()));
    }
  }

  @Override
  public CustomerResponse toResponse(Customer customer) {
    return CustomerResponse.from(customer);
  }

  private static List<CustomerContact> toContacts(Customer customer, List<ContactDto> dtos) {
    if (dtos == null) {
      return List.of();
    }
    return dtos.stream()
        .map(dto -> new CustomerContact(customer, dto.name(), dto.phone()))
        .toList();
  }
}
