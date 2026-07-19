package com.cashew.cashew;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cashew.controller.DataResponse;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Contract tests for the generic {@code UserScopedCrudController}, exercised through the (otherwise
 * empty) {@link CashewTypeController}. Guards the single {@link DataResponse} envelope shape and
 * CRUD status codes after the refactor.
 */
@ExtendWith(MockitoExtension.class)
class CashewTypeControllerTest {

  private static final Long USER_ID = 7L;

  @Mock private CashewTypeService service;

  private final CashewTypeMapper mapper = new CashewTypeMapper();

  private CashewTypeController controller() {
    return new CashewTypeController(service, mapper);
  }

  private static CashewType sample() {
    CashewType type = new CashewType("W320");
    type.setDescription("White whole");
    return type;
  }

  @Test
  void create_returns201WithDataAndNoPagination() {
    when(service.create(eq(USER_ID), any(CashewType.class))).thenReturn(sample());

    ResponseEntity<DataResponse<CashewTypeResponse>> response =
        controller().create(new CashewTypeRequest("W320", "White whole"), USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().getData().name()).isEqualTo("W320");
    assertThat(response.getBody().getPagination()).isNull();
  }

  @Test
  void list_returns200WithSinglePagePagination() {
    when(service.list(USER_ID)).thenReturn(List.of(sample(), sample()));

    ResponseEntity<DataResponse<List<CashewTypeResponse>>> response = controller().list(USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().getData()).hasSize(2);
    assertThat(response.getBody().getPagination()).isNotNull();
    assertThat(response.getBody().getPagination().getTotalElements()).isEqualTo(2);
  }

  @Test
  void get_returns200WithData() {
    when(service.get(USER_ID, 1L)).thenReturn(sample());

    ResponseEntity<DataResponse<CashewTypeResponse>> response = controller().get(1L, USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().getData().name()).isEqualTo("W320");
  }

  @Test
  @SuppressWarnings("unchecked")
  void update_appliesMapperMutatorAndReturnsData() {
    when(service.update(eq(USER_ID), eq(1L), any(Consumer.class))).thenReturn(sample());

    ResponseEntity<DataResponse<CashewTypeResponse>> response =
        controller().update(1L, new CashewTypeRequest("Updated", "desc"), USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().getData()).isNotNull();

    // The mutator handed to the service must apply the request via the mapper.
    ArgumentCaptor<Consumer<CashewType>> mutator = ArgumentCaptor.forClass(Consumer.class);
    verify(service).update(eq(USER_ID), eq(1L), mutator.capture());
    CashewType target = sample();
    mutator.getValue().accept(target);
    assertThat(target.getName()).isEqualTo("Updated");
  }
}
