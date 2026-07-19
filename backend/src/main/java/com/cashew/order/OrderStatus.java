package com.cashew.order;

/**
 * Lifecycle states of a customer order (assigning cashews out of inventory). Only IN_TRANSIT and
 * DELIVERED orders consume stock; ORDERED and CANCELLED orders never count against available
 * inventory.
 */
public enum OrderStatus {
  ORDERED,
  IN_TRANSIT,
  DELIVERED,
  CANCELLED;

  /** Validation pattern (empty allowed) for status fields on request DTOs. */
  public static final String PATTERN = "^$|ORDERED|IN_TRANSIT|DELIVERED|CANCELLED";

  /** Validation message paired with {@link #PATTERN}. */
  public static final String MESSAGE =
      "Status must be one of ORDERED, IN_TRANSIT, DELIVERED, CANCELLED";
}
