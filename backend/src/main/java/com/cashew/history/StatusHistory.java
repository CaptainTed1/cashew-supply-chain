package com.cashew.history;

import com.cashew.common.Identifiable;
import com.cashew.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * One recorded status transition for a purchase batch or customer order. Rows are append-only; the
 * initial status is recorded on create as a {@code null -> status} transition.
 */
@Entity
@Table(name = "status_history")
public class StatusHistory implements Identifiable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "entity_type", nullable = false, length = 30)
  private String entityType;

  @Column(name = "entity_id", nullable = false)
  private Long entityId;

  @Column(name = "from_status", length = 30)
  private String fromStatus;

  @Column(name = "to_status", nullable = false, length = 30)
  private String toStatus;

  @Column(length = 500)
  private String note;

  @Column(name = "changed_at", nullable = false, updatable = false)
  private LocalDateTime changedAt;

  @PrePersist
  protected void onCreate() {
    changedAt = LocalDateTime.now();
  }

  public StatusHistory() {}

  public StatusHistory(
      User user,
      HistoryEntityType entityType,
      Long entityId,
      String fromStatus,
      String toStatus,
      String note) {
    this.user = user;
    this.entityType = entityType.name();
    this.entityId = entityId;
    this.fromStatus = fromStatus;
    this.toStatus = toStatus;
    this.note = note;
  }

  @Override
  public Long getId() {
    return id;
  }

  public User getUser() {
    return user;
  }

  public String getEntityType() {
    return entityType;
  }

  public Long getEntityId() {
    return entityId;
  }

  public String getFromStatus() {
    return fromStatus;
  }

  public String getToStatus() {
    return toStatus;
  }

  public String getNote() {
    return note;
  }

  public LocalDateTime getChangedAt() {
    return changedAt;
  }
}
