package com.cashew.cashew;

import com.cashew.common.Mapper;
import com.cashew.common.Updates;
import org.springframework.stereotype.Component;

@Component
public class CashewTypeMapper implements Mapper<CashewType, CashewTypeRequest, CashewTypeResponse> {

  @Override
  public CashewType toEntity(CashewTypeRequest request) {
    CashewType cashewType = new CashewType();
    cashewType.setName(request.name());
    cashewType.setDescription(request.description());
    return cashewType;
  }

  @Override
  public void applyUpdate(CashewTypeRequest request, CashewType cashewType) {
    Updates.applyIfPresent(request.name(), cashewType::setName);
    Updates.applyIfPresent(request.description(), cashewType::setDescription);
  }

  @Override
  public CashewTypeResponse toResponse(CashewType cashewType) {
    return new CashewTypeResponse(
        cashewType.getId(),
        cashewType.getName(),
        cashewType.getDescription(),
        cashewType.isDefaultType());
  }
}
