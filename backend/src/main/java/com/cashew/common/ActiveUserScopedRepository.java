package com.cashew.common;

import java.util.List;
import java.util.Optional;

/**
 * Shared queries for user-scoped resources that are also {@link Deactivatable} and carry a {@code
 * contacts} bag (currently Supplier and Customer). Fetch-joins the contacts so list mapping outside
 * the session does not N+1, and hosts the active-only and by-name lookups that were verbatim copies
 * across both repositories.
 *
 * <p>Built from {@code type.getSimpleName()} like the parent, so it assumes the entity exposes
 * {@code contacts}, {@code name}, and {@code active} properties.
 */
public abstract class ActiveUserScopedRepository<T extends UserOwned & Deactivatable>
    extends UserScopedRepository<T> {

  protected ActiveUserScopedRepository(Class<T> type) {
    super(type);
  }

  /** All of the user's resources, contacts fetch-joined, ordered by name. */
  @Override
  public List<T> findAllForUser(Long userId) {
    return em.createQuery(
            "SELECT DISTINCT e FROM "
                + type.getSimpleName()
                + " e LEFT JOIN FETCH e.contacts WHERE e.user.id = :userId ORDER BY e.name",
            type)
        .setParameter("userId", userId)
        .getResultList();
  }

  /** Only the user's active resources, contacts fetch-joined, ordered by name. */
  public List<T> findAllActiveForUser(Long userId) {
    return em.createQuery(
            "SELECT DISTINCT e FROM "
                + type.getSimpleName()
                + " e LEFT JOIN FETCH e.contacts WHERE e.user.id = :userId AND e.active = true "
                + "ORDER BY e.name",
            type)
        .setParameter("userId", userId)
        .getResultList();
  }

  public Optional<T> findByNameAndUserId(String name, Long userId) {
    return em
        .createQuery(
            "SELECT e FROM "
                + type.getSimpleName()
                + " e WHERE e.name = :name AND e.user.id = :userId",
            type)
        .setParameter("name", name)
        .setParameter("userId", userId)
        .setMaxResults(1)
        .getResultList()
        .stream()
        .findFirst();
  }
}
