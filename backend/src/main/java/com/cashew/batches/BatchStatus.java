package com.cashew.batches;

/**
 * Lifecycle states of a purchase batch. The single source of truth for the status vocabulary —
 * replacing the free-text comment on the entity and the duplicated validation regex across the
 * request DTOs.
 */
public enum BatchStatus {
  ORDERED,
  IN_TRANSIT,
  RECEIVED,
  CANCELLED;

  /** Validation pattern (empty allowed) for status fields on request DTOs. */
  public static final String PATTERN = "^$|ORDERED|IN_TRANSIT|RECEIVED|CANCELLED";

  /** Validation message paired with {@link #PATTERN}. */
  public static final String MESSAGE =
      "Status must be one of ORDERED, IN_TRANSIT, RECEIVED, CANCELLED";
}
