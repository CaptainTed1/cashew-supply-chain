package com.cashew.user;

public record UserResponse(
    Long id, String username, String fullName, String email, boolean active, String role) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getUsername(),
        user.getFullName(),
        user.getEmail(),
        user.isActive(),
        user.getRole().name());
  }
}
