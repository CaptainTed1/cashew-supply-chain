package com.cashew.exception;

/**
 * Central catalog of human-readable, parameterized error-message templates. Keep all user-facing
 * error wording here so it can be changed in one place. Templates with placeholders use {@code
 * String.format} syntax (e.g. {@code %s}). Generic default messages live on {@link ErrorCode}; this
 * holds the specific/parameterized text used at throw sites.
 *
 * <p>Messages are added per module as each controller is migrated to the standardized contract.
 */
public final class ErrorMessages {

  private ErrorMessages() {}

  // --- User ---
  public static final String USER_NOT_FOUND = "User not found";
  public static final String USER_NOT_FOUND_BY_ID = "User not found with id: %s";
  public static final String USERNAME_EXISTS = "Username already exists";
  public static final String ADMIN_REQUIRED = "Admin role required";

  // --- Supplier ---
  public static final String SUPPLIER_NOT_FOUND_BY_ID = "Supplier not found with id: %s";
  public static final String SUPPLIER_NAME_EXISTS = "Supplier already exists with name: %s";

  // --- Cashew type ---
  public static final String CASHEW_TYPE_NOT_FOUND_BY_ID = "Cashew type not found with id: %s";
  public static final String CASHEW_TYPE_NAME_EXISTS = "Cashew type already exists with name: %s";

  // --- Purchase batch ---
  public static final String PURCHASE_BATCH_NOT_FOUND_BY_ID =
      "Purchase batch not found with id: %s";

  // --- Customer ---
  public static final String CUSTOMER_NOT_FOUND_BY_ID = "Customer not found with id: %s";
  public static final String CUSTOMER_NAME_EXISTS = "Customer already exists with name: %s";
  public static final String CUSTOMER_INACTIVE =
      "Customer is inactive and cannot accept new orders: %s";

  // --- Customer order ---
  public static final String CUSTOMER_ORDER_NOT_FOUND_BY_ID =
      "Customer order not found with id: %s";

  // --- Auth ---
  public static final String REFRESH_TOKEN_INVALID = "Refresh token invalid or expired";
  public static final String REFRESH_TOKEN_NOT_RECOGNIZED =
      "Refresh token not recognized or already used";
}
