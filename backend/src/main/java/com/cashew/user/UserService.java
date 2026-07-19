package com.cashew.user;

import com.cashew.common.Updates;
import com.cashew.exception.ConflictException;
import com.cashew.exception.ErrorMessages;
import com.cashew.exception.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

  private final UserDao userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserDao userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public User createUser(String username, String password, String fullName, String email) {
    if (userRepository.existsByUsername(username)) {
      throw new ConflictException(ErrorMessages.USERNAME_EXISTS);
    }

    User user = new User(username, passwordEncoder.encode(password), fullName, email);
    user.setRole(Role.USER);
    return userRepository.save(user);
  }

  @Transactional(readOnly = true)
  public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
  }

  @Transactional(readOnly = true)
  public Optional<User> findById(Long id) {
    return userRepository.findById(id);
  }

  @Transactional(readOnly = true)
  public List<User> getAllUsers() {
    return userRepository.findAll();
  }

  /**
   * Verifies credentials and returns the matching active user, or empty when the user is absent,
   * deactivated, or the password does not match. Returning the entity lets the caller skip a second
   * {@code findByUsername} lookup.
   */
  @Transactional(readOnly = true)
  public Optional<User> authenticate(String username, String password) {
    return userRepository
        .findByUsername(username)
        .filter(user -> user.isActive() && passwordEncoder.matches(password, user.getPassword()));
  }

  public User updateUser(Long id, String fullName, String email) {
    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.USER_NOT_FOUND));

    Updates.applyIfPresent(fullName, user::setFullName);
    Updates.applyIfPresent(email, user::setEmail);

    return userRepository.save(user);
  }

  public void deleteUser(Long id) {
    User user =
        userRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.USER_NOT_FOUND));
    userRepository.delete(user);
  }
}
