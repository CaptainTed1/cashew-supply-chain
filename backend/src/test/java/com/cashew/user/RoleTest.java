package com.cashew.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoleTest {

  @Test
  void fromString_nullDefaultsToUser() {
    assertThat(Role.fromString(null)).isEqualTo(Role.USER);
  }

  @Test
  void fromString_isCaseInsensitive() {
    assertThat(Role.fromString("admin")).isEqualTo(Role.ADMIN);
    assertThat(Role.fromString("AdMiN")).isEqualTo(Role.ADMIN);
    assertThat(Role.fromString("USER")).isEqualTo(Role.USER);
  }

  @Test
  void fromString_unknownDefaultsToUser() {
    assertThat(Role.fromString("superuser")).isEqualTo(Role.USER);
    assertThat(Role.fromString("")).isEqualTo(Role.USER);
  }

  @Test
  void isAdmin_trueOnlyForAdmin() {
    assertThat(Role.isAdmin("ADMIN")).isTrue();
    assertThat(Role.isAdmin("admin")).isTrue();
  }

  @Test
  void isAdmin_falseForNonAdmin() {
    assertThat(Role.isAdmin("USER")).isFalse();
    assertThat(Role.isAdmin("whatever")).isFalse();
    assertThat(Role.isAdmin(null)).isFalse();
  }
}
