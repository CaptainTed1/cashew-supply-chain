package com.cashew.supplier;

import com.cashew.common.ContactDto;
import com.cashew.common.Mapper;
import com.cashew.common.Updates;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SupplierMapper implements Mapper<Supplier, SupplierRequest, SupplierResponse> {

  @Override
  public Supplier toEntity(SupplierRequest request) {
    Supplier supplier = new Supplier();
    supplier.setName(request.name());
    supplier.setAddress(request.address());
    supplier.setCity(request.city());
    supplier.setState(request.state());
    supplier.setPincode(request.pincode());
    supplier.setEmail(request.email());
    supplier.replaceContacts(toContacts(supplier, request.contacts()));
    return supplier;
  }

  @Override
  public void applyUpdate(SupplierRequest request, Supplier supplier) {
    Updates.applyIfPresent(request.name(), supplier::setName);
    Updates.applyIfPresent(request.address(), supplier::setAddress);
    Updates.applyIfPresent(request.city(), supplier::setCity);
    Updates.applyIfPresent(request.state(), supplier::setState);
    Updates.applyIfPresent(request.pincode(), supplier::setPincode);
    Updates.applyIfPresent(request.email(), supplier::setEmail);
    // A non-null contacts list replaces the existing set wholesale (add/remove).
    if (request.contacts() != null) {
      supplier.replaceContacts(toContacts(supplier, request.contacts()));
    }
  }

  @Override
  public SupplierResponse toResponse(Supplier supplier) {
    return SupplierResponse.from(supplier);
  }

  private static List<SupplierContact> toContacts(Supplier supplier, List<ContactDto> dtos) {
    if (dtos == null) {
      return List.of();
    }
    return dtos.stream()
        .map(dto -> new SupplierContact(supplier, dto.name(), dto.phone()))
        .toList();
  }
}
