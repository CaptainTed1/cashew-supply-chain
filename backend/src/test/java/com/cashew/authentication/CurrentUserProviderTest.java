package com.cashew.authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.cashew.exception.ForbiddenException;
import com.cashew.exception.UnauthorizedException;
import com.cashew.user.Role;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrentUserProviderTest {

  @Mock private HttpServletRequest request;

  private final CurrentUserProvider provider = new CurrentUserProvider();

  @Test
  void getCurrentUserId_returnsAttributeWhenPresent() {
    when(request.getAttribute(AuthConstants.USER_ID_ATTRIBUTE)).thenReturn(42L);

    assertThat(provider.getCurrentUserId(request)).isEqualTo(42L);
  }

  @Test
  void getCurrentUserId_throwsUnauthorizedWhenMissing() {
    when(request.getAttribute(AuthConstants.USER_ID_ATTRIBUTE)).thenReturn(null);

    assertThatThrownBy(() -> provider.getCurrentUserId(request))
        .isInstanceOf(UnauthorizedException.class);
  }

  @Test
  void getCurrentUserRole_throwsUnauthorizedWhenMissing() {
    when(request.getAttribute(AuthConstants.USER_ROLE_ATTRIBUTE)).thenReturn(null);

    assertThatThrownBy(() -> provider.getCurrentUserRole(request))
        .isInstanceOf(UnauthorizedException.class);
  }

  @Test
  void requireAdmin_throwsForbiddenForNonAdmin() {
    when(request.getAttribute(AuthConstants.USER_ROLE_ATTRIBUTE)).thenReturn(Role.USER.name());

    assertThatThrownBy(() -> provider.requireAdmin(request)).isInstanceOf(ForbiddenException.class);
  }

  @Test
  void requireAdmin_passesForAdmin() {
    when(request.getAttribute(AuthConstants.USER_ROLE_ATTRIBUTE)).thenReturn(Role.ADMIN.name());

    assertThatCode(() -> provider.requireAdmin(request)).doesNotThrowAnyException();
  }
}
