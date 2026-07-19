package com.cashew.cashew;

import com.cashew.common.UserScopedCrudController;
import com.cashew.controller.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.CASHEW_TYPES)
public class CashewTypeController
    extends UserScopedCrudController<CashewType, CashewTypeRequest, CashewTypeResponse> {

  public CashewTypeController(CashewTypeService service, CashewTypeMapper mapper) {
    super(service, mapper);
  }
}
