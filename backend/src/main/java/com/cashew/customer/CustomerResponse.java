package com.cashew.customer;

import com.cashew.common.ContactDto;
import java.util.List;

public record CustomerResponse(
    Long id,
    String name,
    String address,
    String city,
    String state,
    String pincode,
    String email,
    boolean active,
    List<ContactDto> contacts) {

  public static CustomerResponse from(Customer customer) {
    List<ContactDto> contacts =
        customer.getContacts().stream()
            .map(c -> new ContactDto(c.getName(), c.getPhone()))
            .toList();
    return new CustomerResponse(
        customer.getId(),
        customer.getName(),
        customer.getAddress(),
        customer.getCity(),
        customer.getState(),
        customer.getPincode(),
        customer.getEmail(),
        customer.isActive(),
        contacts);
  }
}
