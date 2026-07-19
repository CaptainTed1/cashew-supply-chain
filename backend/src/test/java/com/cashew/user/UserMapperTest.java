package com.cashew.user;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class UserMapperTest {

  @Test
  void from_mapsAllExposedFields() {
    User user = new User("alice", "SECRET", "Alice A", "alice@example.com");
    user.setId(42L);
    user.setRole(Role.ADMIN);
    user.setActive(true);

    UserResponse response = UserResponse.from(user);

    assertThat(response.id()).isEqualTo(42L);
    assertThat(response.username()).isEqualTo("alice");
    assertThat(response.fullName()).isEqualTo("Alice A");
    assertThat(response.email()).isEqualTo("alice@example.com");
    assertThat(response.role()).isEqualTo("ADMIN");
    assertThat(response.active()).isTrue();
  }

  @Test
  void from_carriesActiveFlagFromEntity() {
    User user = new User("bob", "SECRET", "Bob B", "bob@example.com");
    user.setActive(false);

    UserResponse response = UserResponse.from(user);

    assertThat(response.active()).isFalse();
  }
}
