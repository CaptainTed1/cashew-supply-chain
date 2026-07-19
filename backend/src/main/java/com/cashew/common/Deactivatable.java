package com.cashew.common;

/**
 * A user-scoped resource that supports soft-delete via an {@code active} flag, rather than a hard
 * row delete. Only Supplier and Customer are deactivatable — this stays out of {@link
 * UserScopedRepository} so unrelated resources don't inherit an {@code active} assumption.
 */
public interface Deactivatable {

  boolean isActive();

  void setActive(boolean active);
}
