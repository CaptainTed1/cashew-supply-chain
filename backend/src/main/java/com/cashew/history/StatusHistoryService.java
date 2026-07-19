package com.cashew.history;

import com.cashew.user.UserDao;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Records and reads the status transition timeline shared by purchase batches and customer orders.
 * Called by the owning services whenever an entity is created or its status changes.
 */
@Service
@Transactional
public class StatusHistoryService {

  private final StatusHistoryRepository repository;
  private final UserDao userDao;

  public StatusHistoryService(StatusHistoryRepository repository, UserDao userDao) {
    this.repository = repository;
    this.userDao = userDao;
  }

  /**
   * Records the initial status at creation time as a {@code null -> status} transition. No-op when
   * {@code toStatus} is null.
   */
  public void record(
      Long userId,
      HistoryEntityType entityType,
      Long entityId,
      String fromStatus,
      String toStatus,
      String note) {
    if (toStatus == null) {
      return;
    }
    repository.save(
        new StatusHistory(
            userDao.getReference(userId), entityType, entityId, fromStatus, toStatus, note));
  }

  /**
   * Records an update transition when the status OR the notes changed. The audited note is the
   * entity's post-update notes ({@code newNotes} = the request notes or the retained value), so a
   * notes-only edit is still captured — the old code short-circuited on unchanged status and
   * dropped it.
   */
  public void recordTransition(
      Long userId,
      HistoryEntityType entityType,
      Long entityId,
      String previousStatus,
      String previousNotes,
      String newStatus,
      String newNotes) {
    boolean unchanged =
        Objects.equals(previousStatus, newStatus) && Objects.equals(previousNotes, newNotes);
    if (unchanged) {
      return;
    }
    repository.save(
        new StatusHistory(
            userDao.getReference(userId),
            entityType,
            entityId,
            previousStatus,
            newStatus,
            newNotes));
  }

  @Transactional(readOnly = true)
  public List<StatusHistoryResponse> timeline(
      Long userId, HistoryEntityType entityType, Long entityId) {
    return repository.findTimeline(entityType, entityId, userId).stream()
        .map(StatusHistoryResponse::from)
        .toList();
  }
}
