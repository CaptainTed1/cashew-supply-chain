package com.cashew.common;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;

/**
 * Shared JPA persistence boilerplate (save / findById / delete) for entity repositories. Subclasses
 * pass their entity type to the constructor and add their own entity-specific query methods, using
 * the inherited {@link #em}.
 */
public abstract class BaseRepository<T extends Identifiable> {

  @PersistenceContext protected EntityManager em;

  protected final Class<T> type;

  protected BaseRepository(Class<T> type) {
    this.type = type;
  }

  public T save(T entity) {
    if (entity.getId() == null) {
      em.persist(entity);
      return entity;
    }
    return em.merge(entity);
  }

  public Optional<T> findById(Long id) {
    return Optional.ofNullable(em.find(type, id));
  }

  /**
   * Lazy reference to an entity by id without hitting the database — for setting a foreign key when
   * the id is already trusted (e.g. from the auth filter) and the full entity state is not needed.
   */
  public T getReference(Long id) {
    return em.getReference(type, id);
  }

  public void delete(T entity) {
    em.remove(em.contains(entity) ? entity : em.merge(entity));
  }
}
