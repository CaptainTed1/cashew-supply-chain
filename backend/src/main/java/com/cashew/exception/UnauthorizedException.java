package com.cashew.exception;

/**
 * Thrown for authentication failures (HTTP 401). Accepts a specific {@link ErrorCode} such as
 * {@link ErrorCode#INVALID_CREDENTIALS} or {@link ErrorCode#TOKEN_INVALID}.
 */
public class UnauthorizedException extends ApiException {

  public UnauthorizedException(ErrorCode errorCode) {
    super(errorCode);
  }

  public UnauthorizedException(ErrorCode errorCode, String message) {
    super(errorCode, message);
  }
}
