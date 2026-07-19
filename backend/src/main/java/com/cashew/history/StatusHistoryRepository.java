package com.cashew.history;

import com.cashew.common.BaseRepository;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class StatusHistoryRepository extends BaseRepository<StatusHistory> {

  public StatusHistoryRepository() {
    super(StatusHistory.class);
  }

  /** Timeline for one entity, scoped to the owning user, oldest first. */
  public List<StatusHistory> findTimeline(
      HistoryEntityType entityType, Long entityId, Long userId) {
    return em.createQuery(
            "SELECT h FROM StatusHistory h "
                + "WHERE h.entityType = :entityType AND h.entityId = :entityId "
                + "AND h.user.id = :userId ORDER BY h.changedAt ASC, h.id ASC",
            StatusHistory.class)
        .setParameter("entityType", entityType.name())
        .setParameter("entityId", entityId)
        .setParameter("userId", userId)
        .getResultList();
  }
}
