package com.cashew.exception;

/**
 * Base for all application exceptions that map to a standardized error response. Carries an {@link
 * ErrorCode} that drives the HTTP status and machine-readable code; the message defaults to the
 * code's default but can be overridden with a specific one.
 */
public class ApiException extends RuntimeException {

  private final ErrorCode errorCode;

  public ApiException(ErrorCode errorCode) {
    super(errorCode.getDefaultMessage());
    this.errorCode = errorCode;
  }

  public ApiException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }

  public ErrorCode getErrorCode() {
    return errorCode;
  }
}
