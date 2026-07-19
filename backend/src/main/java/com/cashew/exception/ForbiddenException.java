package com.cashew.exception;

/** Thrown when an authenticated user lacks permission for an action (HTTP 403). */
public class ForbiddenException extends ApiException {

  public ForbiddenException(String message) {
    super(ErrorCode.FORBIDDEN, message);
  }
}
