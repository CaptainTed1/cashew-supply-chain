package com.cashew.user;

import com.cashew.common.BaseRepository;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao extends BaseRepository<User> {

  public UserDao() {
    super(User.class);
  }

  public Optional<User> findByUsername(String username) {
    try {
      TypedQuery<User> query =
          em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class);
      query.setParameter("username", username);
      return Optional.of(query.getSingleResult());
    } catch (NoResultException e) {
      return Optional.empty();
    }
  }

  public List<User> findAll() {
    TypedQuery<User> query = em.createQuery("SELECT u FROM User u", User.class);
    return query.getResultList();
  }

  public boolean existsByUsername(String username) {
    TypedQuery<Long> query =
        em.createQuery("SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class);
    query.setParameter("username", username);
    return query.getSingleResult() > 0;
  }
}
