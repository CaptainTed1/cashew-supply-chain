package com.cashew.common;

import com.cashew.user.User;

/**
 * Marker contract for entities that belong to a single owning {@link User}. Implementing this lets
 * a resource be served by the shared {@link UserScopedRepository} / {@code UserScopedCrudService}
 * infrastructure, so per-user ownership scoping lives in one place instead of being re-written per
 * entity.
 */
public interface UserOwned extends Identifiable {

  User getUser();

  void setUser(User user);
}
