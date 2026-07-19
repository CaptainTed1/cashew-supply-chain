package com.cashew.cashew;

import com.cashew.common.UserScopedCrudService;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.user.UserDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CashewTypeService extends UserScopedCrudService<CashewType> {

  public CashewTypeService(CashewTypeRepository cashewTypeRepository, UserDao userDao) {
    super(cashewTypeRepository, userDao, ErrorMessages.CASHEW_TYPE_NOT_FOUND_BY_ID);
  }

  @Override
  protected void onCreate(CashewType cashewType) {
    if (repository.existsForUser("name", cashewType.getName(), cashewType.getUser().getId())) {
      throw new ConflictException(
          String.format(ErrorMessages.CASHEW_TYPE_NAME_EXISTS, cashewType.getName()));
    }
    cashewType.setDefaultType(false);
  }
}
