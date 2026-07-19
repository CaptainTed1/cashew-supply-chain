package com.cashew.history;

import java.time.LocalDateTime;

public record StatusHistoryResponse(
    Long id, String fromStatus, String toStatus, String note, LocalDateTime changedAt) {

  public static StatusHistoryResponse from(StatusHistory history) {
    return new StatusHistoryResponse(
        history.getId(),
        history.getFromStatus(),
        history.getToStatus(),
        history.getNote(),
        history.getChangedAt());
  }
}
