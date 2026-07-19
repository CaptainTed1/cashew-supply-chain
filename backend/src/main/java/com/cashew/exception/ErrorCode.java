package com.cashew.exception;

import org.springframework.http.HttpStatus;

/**
 * Central catalog of API error codes. Each constant binds a stable machine-readable code (the enum
 * name, exposed to clients) to an HTTP status and a default human-readable message. This is the
 * single place to add, change, or re-map error codes/statuses across the API.
 */
public enum ErrorCode {
  VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation failed"),
  BAD_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
  CONFLICT(HttpStatus.CONFLICT, "Resource already exists"),
  UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Authentication required"),
  INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid username or password"),
  TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "Token invalid or expired"),
  TOKEN_REVOKED(HttpStatus.UNAUTHORIZED, "Token has been revoked"),
  FORBIDDEN(HttpStatus.FORBIDDEN, "Access denied"),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");

  private final HttpStatus status;
  private final String defaultMessage;

  ErrorCode(HttpStatus status, String defaultMessage) {
    this.status = status;
    this.defaultMessage = defaultMessage;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getDefaultMessage() {
    return defaultMessage;
  }

  /** The machine-readable code exposed to clients (the enum name). */
  public String getCode() {
    return name();
  }
}
