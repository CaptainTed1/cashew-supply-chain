package com.cashew.authentication;

import com.cashew.exception.ErrorCode;
import com.cashew.exception.ErrorMessages;
import com.cashew.exception.ForbiddenException;
import com.cashew.exception.UnauthorizedException;
import com.cashew.user.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

  public Long getCurrentUserId(HttpServletRequest request) {
    if (request.getAttribute(AuthConstants.USER_ID_ATTRIBUTE) instanceof Long userId) {
      return userId;
    }
    throw new UnauthorizedException(ErrorCode.UNAUTHORIZED);
  }

  public String getCurrentUserRole(HttpServletRequest request) {
    if (request.getAttribute(AuthConstants.USER_ROLE_ATTRIBUTE) instanceof String role) {
      return role;
    }
    throw new UnauthorizedException(ErrorCode.UNAUTHORIZED);
  }

  /** Rejects the request with 403 unless the authenticated user has the ADMIN role. */
  public void requireAdmin(HttpServletRequest request) {
    if (!Role.isAdmin(getCurrentUserRole(request))) {
      throw new ForbiddenException(ErrorMessages.ADMIN_REQUIRED);
    }
  }
}
