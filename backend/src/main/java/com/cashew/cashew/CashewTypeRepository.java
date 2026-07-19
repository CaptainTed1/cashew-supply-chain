package com.cashew.cashew;

import com.cashew.common.UserScopedRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class CashewTypeRepository extends UserScopedRepository<CashewType> {

  public CashewTypeRepository() {
    super(CashewType.class);
  }

  // Cashew types are visible if they are shared defaults OR owned by the user,
  // so the lookups override the plain owner-only scoping from the base class.
  @Override
  public Optional<CashewType> findByIdForUser(Long id, Long userId) {
    return em
        .createQuery(
            "SELECT c FROM CashewType c WHERE c.id = :id AND (c.defaultType = true OR c.user.id = :userId)",
            CashewType.class)
        .setParameter("id", id)
        .setParameter("userId", userId)
        .setMaxResults(1)
        .getResultList()
        .stream()
        .findFirst();
  }

  @Override
  public List<CashewType> findAllForUser(Long userId) {
    return em.createQuery(
            "SELECT c FROM CashewType c WHERE c.defaultType = true OR c.user.id = :userId ORDER BY c.name",
            CashewType.class)
        .setParameter("userId", userId)
        .getResultList();
  }

  public Optional<CashewType> findByNameForUser(String name, Long userId) {
    return em
        .createQuery(
            "SELECT c FROM CashewType c WHERE c.name = :name AND (c.defaultType = true OR c.user.id = :userId)",
            CashewType.class)
        .setParameter("name", name)
        .setParameter("userId", userId)
        .setMaxResults(1)
        .getResultList()
        .stream()
        .findFirst();
  }
}
