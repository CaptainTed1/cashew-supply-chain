package com.cashew.controller;

import com.cashew.exception.ApiException;
import com.cashew.exception.ErrorCode;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  /**
   * Any application exception carrying an {@link ErrorCode} (not-found, conflict, unauthorized,
   * ...).
   */
  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ErrorResponse> handleApiException(ApiException ex) {
    ErrorCode code = ex.getErrorCode();
    return ResponseEntity.status(code.getStatus()).body(ErrorResponse.of(code, ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
    List<ErrorResponse.FieldErrorItem> fieldErrors =
        ex.getBindingResult().getFieldErrors().stream().map(this::toFieldErrorItem).toList();
    return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
        .body(
            ErrorResponse.validation(ErrorCode.VALIDATION_ERROR.getDefaultMessage(), fieldErrors));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
    return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
        .body(ErrorResponse.of(ErrorCode.VALIDATION_ERROR, ex.getMessage()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
    return ResponseEntity.status(ErrorCode.BAD_REQUEST.getStatus())
        .body(ErrorResponse.of(ErrorCode.BAD_REQUEST, ex.getMessage()));
  }

  /**
   * Backstop for unique-constraint races/updates that the service-layer pre-checks miss. Never
   * echoes the SQL/constraint detail to the client — a generic conflict message only.
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
      DataIntegrityViolationException ex) {
    log.warn("Data integrity violation", ex);
    return conflict();
  }

  /**
   * Mid-transaction auto-flush can surface Hibernate's {@link
   * org.hibernate.exception.ConstraintViolationException} wrapped in a {@link PersistenceException}
   * before Spring's translator sees it (no {@code PersistenceExceptionTranslationPostProcessor} is
   * registered). Map constraint violations to 409; anything else is a genuine 500.
   */
  @ExceptionHandler(PersistenceException.class)
  public ResponseEntity<ErrorResponse> handlePersistenceException(PersistenceException ex) {
    if (ex.getCause() instanceof org.hibernate.exception.ConstraintViolationException) {
      log.warn("Constraint violation", ex);
      return conflict();
    }
    return handleGenericException(ex);
  }

  private ResponseEntity<ErrorResponse> conflict() {
    return ResponseEntity.status(ErrorCode.CONFLICT.getStatus())
        .body(ErrorResponse.of(ErrorCode.CONFLICT));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
    log.error("Unhandled exception", ex);
    return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.getStatus())
        .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
  }

  private ErrorResponse.FieldErrorItem toFieldErrorItem(FieldError error) {
    return new ErrorResponse.FieldErrorItem(error.getField(), error.getDefaultMessage());
  }
}
