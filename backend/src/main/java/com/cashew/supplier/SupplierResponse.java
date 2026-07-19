package com.cashew.supplier;

import com.cashew.common.ContactDto;
import java.util.List;

public record SupplierResponse(
    Long id,
    String name,
    String address,
    String city,
    String state,
    String pincode,
    String email,
    boolean active,
    List<ContactDto> contacts) {

  public static SupplierResponse from(Supplier supplier) {
    List<ContactDto> contacts =
        supplier.getContacts().stream()
            .map(c -> new ContactDto(c.getName(), c.getPhone()))
            .toList();
    return new SupplierResponse(
        supplier.getId(),
        supplier.getName(),
        supplier.getAddress(),
        supplier.getCity(),
        supplier.getState(),
        supplier.getPincode(),
        supplier.getEmail(),
        supplier.isActive(),
        contacts);
  }
}
