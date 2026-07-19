package com.cashew.history;

/**
 * The kinds of entity whose status transitions are recorded in the shared {@code status_history}
 * table. Stored as a string in the {@code entity_type} column.
 */
public enum HistoryEntityType {
  PURCHASE_BATCH,
  CUSTOMER_ORDER
}
