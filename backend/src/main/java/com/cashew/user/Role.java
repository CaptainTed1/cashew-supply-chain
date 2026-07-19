package com.cashew.user;

public enum Role {
  USER,
  ADMIN;

  public static Role fromString(String value) {
    if (value == null) return USER;

    try {
      return Role.valueOf(value.toUpperCase());
    } catch (IllegalArgumentException ex) {
      return USER;
    }
  }

  public static boolean isAdmin(String value) {
    return ADMIN == fromString(value);
  }
}
