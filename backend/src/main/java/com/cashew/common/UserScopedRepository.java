package com.cashew.common;

import java.util.List;
import java.util.Optional;

/**
 * Shared per-user ownership queries for {@link UserOwned} entities. Replaces the hand-written
 * {@code WHERE ... AND user.id = :userId} JPQL that was duplicated across every repository, and
 * uses {@code setMaxResults(1)} instead of the {@code COUNT(...) > 0} / {@code
 * stream().findFirst()} anti-patterns.
 *
 * <p>Subclasses add only genuinely entity-specific queries. The lookup methods are overridable for
 * special cases (e.g. CashewType's shared default types), and {@link #orderByClause()} customizes
 * list ordering.
 */
public abstract class UserScopedRepository<T extends UserOwned> extends BaseRepository<T> {

  protected UserScopedRepository(Class<T> type) {
    super(type);
  }

  /** Ordering used by {@link #findAllForUser(Long)}; override per resource. */
  protected String orderByClause() {
    return "e.id";
  }

  public Optional<T> findByIdForUser(Long id, Long userId) {
    return em
        .createQuery(
            "SELECT e FROM " + type.getSimpleName() + " e WHERE e.id = :id AND e.user.id = :userId",
            type)
        .setParameter("id", id)
        .setParameter("userId", userId)
        .setMaxResults(1)
        .getResultList()
        .stream()
        .findFirst();
  }

  public List<T> findAllForUser(Long userId) {
    return em.createQuery(
            "SELECT e FROM "
                + type.getSimpleName()
                + " e WHERE e.user.id = :userId ORDER BY "
                + orderByClause(),
            type)
        .setParameter("userId", userId)
        .getResultList();
  }

  public boolean existsForUser(String field, Object value, Long userId) {
    return !em.createQuery(
            "SELECT e.id FROM "
                + type.getSimpleName()
                + " e WHERE e."
                + field
                + " = :value AND e.user.id = :userId",
            Long.class)
        .setParameter("value", value)
        .setParameter("userId", userId)
        .setMaxResults(1)
        .getResultList()
        .isEmpty();
  }
}
