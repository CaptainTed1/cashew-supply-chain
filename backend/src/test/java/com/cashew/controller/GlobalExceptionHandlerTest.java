package com.cashew.controller;

import static org.assertj.core.api.Assertions.assertThat;

import com.cashew.exception.ErrorCode;
import jakarta.persistence.PersistenceException;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void handleDataIntegrityViolation_returns409ConflictEnvelope() {
    ResponseEntity<ErrorResponse> response =
        handler.handleDataIntegrityViolation(
            new DataIntegrityViolationException("uq_suppliers_user_name"));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.CONFLICT.getCode());
    // Never leak the SQL/constraint detail.
    assertThat(response.getBody().getMessage()).isEqualTo(ErrorCode.CONFLICT.getDefaultMessage());
  }

  @Test
  void handlePersistenceException_mapsConstraintViolationTo409() {
    PersistenceException ex =
        new PersistenceException(
            new ConstraintViolationException("dup", new SQLException(), "uq_customers_user_name"));

    ResponseEntity<ErrorResponse> response = handler.handlePersistenceException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.CONFLICT.getCode());
  }

  @Test
  void handlePersistenceException_delegatesNonConstraintTo500() {
    PersistenceException ex = new PersistenceException(new IllegalStateException("boom"));

    ResponseEntity<ErrorResponse> response = handler.handlePersistenceException(ex);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().getCode()).isEqualTo(ErrorCode.INTERNAL_ERROR.getCode());
  }
}
