package com.cashew.common;

import java.util.function.Consumer;

/**
 * Helpers for partial (PATCH-style) updates, where only non-null fields of an incoming payload
 * should overwrite the persisted entity. Replaces the repeated {@code if (value != null)
 * entity.setX(value);} blocks in the service layer.
 */
public final class Updates {

  private Updates() {}

  /** Applies {@code setter} only when {@code value} is non-null. */
  public static <T> void applyIfPresent(T value, Consumer<T> setter) {
    if (value != null) {
      setter.accept(value);
    }
  }

  /**
   * Applies {@code setter} only when {@code value} is non-null and not blank. For status/text
   * fields whose validation pattern allows empty (an "unchanged" signal) but whose column is NOT
   * NULL — persisting {@code ""} would make the row match no status query.
   */
  public static void applyIfNotBlank(String value, Consumer<String> setter) {
    if (value != null && !value.isBlank()) {
      setter.accept(value);
    }
  }
}
