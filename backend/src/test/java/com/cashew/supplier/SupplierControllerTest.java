package com.cashew.supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cashew.cashew.CashewType;
import com.cashew.controller.DataResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Contract tests for supplier-specific endpoints layered on the generic CRUD controller:
 * resource-less mutations return 204, and relationship lists use the {@link DataResponse} envelope.
 */
@ExtendWith(MockitoExtension.class)
class SupplierControllerTest {

  private static final Long USER_ID = 7L;

  @Mock private SupplierService service;

  private SupplierController controller() {
    return new SupplierController(service, new SupplierMapper());
  }

  @Test
  void deactivate_returns204AndDelegates() {
    ResponseEntity<Void> response = controller().deactivate(3L, USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    assertThat(response.getBody()).isNull();
    verify(service).deactivate(USER_ID, 3L);
  }

  @Test
  void addCashewType_returns204() {
    ResponseEntity<Void> response = controller().addCashewType(3L, 9L, USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    verify(service).addCashewTypeToSupplier(USER_ID, 3L, 9L);
  }

  @Test
  void getSupplierCashewTypes_mapsToEnvelopeList() {
    CashewType cashewType = new CashewType("W320");
    cashewType.setDescription("White whole");
    Supplier supplier = new Supplier();
    supplier.setName("Acme");
    when(service.getSupplierCashewTypes(USER_ID, 3L))
        .thenReturn(List.of(new SupplierCashewType(supplier, cashewType)));

    ResponseEntity<DataResponse<List<SupplierCashewTypeResponse>>> response =
        controller().getSupplierCashewTypes(3L, USER_ID);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody().getData()).hasSize(1);
    assertThat(response.getBody().getData().get(0).name()).isEqualTo("W320");
    assertThat(response.getBody().getPagination()).isNotNull();
  }
}
