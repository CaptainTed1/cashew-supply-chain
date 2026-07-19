package com.cashew.controller;

import com.cashew.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Standard error body for every failure response. The HTTP status line carries the status; the body
 * is intentionally minimal and leaks no internals (no status/timestamp/path).
 *
 * <ul>
 *   <li>{@code code} – stable machine-readable code from {@link ErrorCode} the frontend can switch
 *       on
 *   <li>{@code message} – human-readable message
 *   <li>{@code errors} – present only for validation failures; otherwise omitted
 * </ul>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

  private String code;
  private String message;
  private List<FieldErrorItem> errors;

  public ErrorResponse() {}

  public ErrorResponse(String code, String message, List<FieldErrorItem> errors) {
    this.code = code;
    this.message = message;
    this.errors = errors;
  }

  /** Error using the code's default message. */
  public static ErrorResponse of(ErrorCode errorCode) {
    return new ErrorResponse(errorCode.getCode(), errorCode.getDefaultMessage(), null);
  }

  /** Error with a specific message overriding the code's default. */
  public static ErrorResponse of(ErrorCode errorCode, String message) {
    return new ErrorResponse(errorCode.getCode(), message, null);
  }

  /** Validation error carrying per-field details. */
  public static ErrorResponse validation(String message, List<FieldErrorItem> errors) {
    return new ErrorResponse(ErrorCode.VALIDATION_ERROR.getCode(), message, errors);
  }

  public String getCode() {
    return code;
  }

  public void setCode(String code) {
    this.code = code;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public List<FieldErrorItem> getErrors() {
    return errors;
  }

  public void setErrors(List<FieldErrorItem> errors) {
    this.errors = errors;
  }

  /** A single field-level validation failure. */
  public static class FieldErrorItem {
    private String field;
    private String message;

    public FieldErrorItem() {}

    public FieldErrorItem(String field, String message) {
      this.field = field;
      this.message = message;
    }

    public String getField() {
      return field;
    }

    public void setField(String field) {
      this.field = field;
    }

    public String getMessage() {
      return message;
    }

    public void setMessage(String message) {
      this.message = message;
    }
  }
}
