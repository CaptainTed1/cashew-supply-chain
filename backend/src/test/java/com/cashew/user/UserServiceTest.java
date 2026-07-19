package com.cashew.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.cashew.exception.ConflictException;
import com.cashew.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

  @Mock private UserDao userRepository;

  @Mock private PasswordEncoder passwordEncoder;

  @InjectMocks private UserService userService;

  private static User activeUser() {
    User user = new User("alice", "ENCODED", "Alice A", "alice@example.com");
    user.setId(1L);
    return user;
  }

  // ----- createUser -----

  @Test
  void createUser_encodesPasswordAndDefaultsToUserRole() {
    when(userRepository.existsByUsername("alice")).thenReturn(false);
    when(passwordEncoder.encode("secret")).thenReturn("ENCODED");
    when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    User created = userService.createUser("alice", "secret", "Alice A", "alice@example.com");

    ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(captor.capture());
    User saved = captor.getValue();
    assertThat(saved.getUsername()).isEqualTo("alice");
    assertThat(saved.getPassword()).isEqualTo("ENCODED");
    assertThat(saved.getFullName()).isEqualTo("Alice A");
    assertThat(saved.getEmail()).isEqualTo("alice@example.com");
    assertThat(saved.getRole()).isEqualTo(Role.USER);
    assertThat(created).isSameAs(saved);
  }

  @Test
  void createUser_throwsConflictWhenUsernameExists() {
    when(userRepository.existsByUsername("bob")).thenReturn(true);

    assertThatThrownBy(() -> userService.createUser("bob", "pw", "Bob", "bob@example.com"))
        .isInstanceOf(ConflictException.class)
        .hasMessageContaining("Username already exists");

    verify(userRepository, never()).save(any());
    verifyNoInteractions(passwordEncoder);
  }

  // ----- authenticate -----

  @Test
  void authenticate_returnsEmptyWhenUserNotFound() {
    when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());

    assertThat(userService.authenticate("ghost", "pw")).isEmpty();
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void authenticate_returnsEmptyWhenUserInactive() {
    User user = activeUser();
    user.setActive(false);
    when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

    assertThat(userService.authenticate("alice", "secret")).isEmpty();
    // Short-circuits on isActive(), so the password is never checked.
    verifyNoInteractions(passwordEncoder);
  }

  @Test
  void authenticate_returnsEmptyWhenPasswordDoesNotMatch() {
    User user = activeUser();
    when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("wrong", "ENCODED")).thenReturn(false);

    assertThat(userService.authenticate("alice", "wrong")).isEmpty();
  }

  @Test
  void authenticate_returnsUserWhenActiveAndPasswordMatches() {
    User user = activeUser();
    when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
    when(passwordEncoder.matches("secret", "ENCODED")).thenReturn(true);

    assertThat(userService.authenticate("alice", "secret")).containsSame(user);
  }

  // ----- read-through delegations -----

  @Test
  void findByUsername_delegatesToRepository() {
    User user = activeUser();
    when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

    assertThat(userService.findByUsername("alice")).containsSame(user);
  }

  @Test
  void findById_delegatesToRepository() {
    User user = activeUser();
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThat(userService.findById(1L)).containsSame(user);
  }

  @Test
  void getAllUsers_delegatesToRepository() {
    List<User> users = List.of(activeUser());
    when(userRepository.findAll()).thenReturn(users);

    assertThat(userService.getAllUsers()).isEqualTo(users);
  }

  // ----- updateUser -----

  @Test
  void updateUser_updatesProvidedFields() {
    User user = activeUser();
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    User result = userService.updateUser(1L, "New Name", "new@example.com");

    assertThat(result.getFullName()).isEqualTo("New Name");
    assertThat(result.getEmail()).isEqualTo("new@example.com");
  }

  @Test
  void updateUser_ignoresNullFields() {
    User user = activeUser();
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));
    when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

    User result = userService.updateUser(1L, null, null);

    assertThat(result.getFullName()).isEqualTo("Alice A");
    assertThat(result.getEmail()).isEqualTo("alice@example.com");
  }

  @Test
  void updateUser_throwsWhenUserNotFound() {
    when(userRepository.findById(99L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.updateUser(99L, "x", "y"))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(userRepository, never()).save(any());
  }

  // ----- deleteUser -----

  @Test
  void deleteUser_deletesExistingUser() {
    User user = activeUser();
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    userService.deleteUser(1L);

    verify(userRepository).delete(user);
  }

  @Test
  void deleteUser_throwsWhenUserNotFound() {
    when(userRepository.findById(7L)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userService.deleteUser(7L))
        .isInstanceOf(ResourceNotFoundException.class);
    verify(userRepository, never()).delete(any());
  }
}
