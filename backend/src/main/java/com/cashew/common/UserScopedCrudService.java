package com.cashew.common;

import com.cashew.exception.ErrorMessages;
import com.cashew.exception.ResourceNotFoundException;
import com.cashew.user.User;
import com.cashew.user.UserDao;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.transaction.annotation.Transactional;

/**
 * Shared create/read/update/delete flow for {@link UserOwned} resources, scoped to the owning user.
 * Concrete services extend this, pass their repository plus the "not found" message template, and
 * override only resource-specific bits (e.g. {@link #onCreate(UserOwned)} hooks). This removes the
 * near-identical CRUD bodies that were copied across the supplier/cashew/batch services.
 *
 * @param <E> the entity type
 */
public abstract class UserScopedCrudService<E extends UserOwned> {

  protected final UserScopedRepository<E> repository;
  protected final UserDao userDao;
  private final String notFoundTemplate;

  protected UserScopedCrudService(
      UserScopedRepository<E> repository, UserDao userDao, String notFoundTemplate) {
    this.repository = repository;
    this.userDao = userDao;
    this.notFoundTemplate = notFoundTemplate;
  }

  @Transactional(readOnly = true)
  public E get(Long userId, Long id) {
    return repository
        .findByIdForUser(id, userId)
        .orElseThrow(() -> new ResourceNotFoundException(String.format(notFoundTemplate, id)));
  }

  @Transactional(readOnly = true)
  public List<E> list(Long userId) {
    return repository.findAllForUser(userId);
  }

  @Transactional
  public E create(Long userId, E entity) {
    entity.setUser(requireUser(userId));
    onCreate(entity);
    return repository.save(entity);
  }

  @Transactional
  public E update(Long userId, Long id, Consumer<E> mutator) {
    E entity = get(userId, id);
    mutator.accept(entity);
    return repository.save(entity);
  }

  /** Loads the owning user or throws — for resources that build extra relations. */
  protected User requireUser(Long userId) {
    return userDao
        .findById(userId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    String.format(ErrorMessages.USER_NOT_FOUND_BY_ID, userId)));
  }

  /**
   * Loads a user-owned related entity by id or throws {@link ResourceNotFoundException} with {@code
   * notFoundTemplate} (a {@code %s} id format). Shared by services that resolve foreign resources
   * (supplier, cashew type, customer) before wiring them up.
   */
  protected static <R extends UserOwned> R requireForUser(
      UserScopedRepository<R> repo, Long id, Long userId, String notFoundTemplate) {
    return repo.findByIdForUser(id, userId)
        .orElseThrow(() -> new ResourceNotFoundException(String.format(notFoundTemplate, id)));
  }

  /** Hook invoked on create after the owner is set, before persisting. */
  protected void onCreate(E entity) {}
}
