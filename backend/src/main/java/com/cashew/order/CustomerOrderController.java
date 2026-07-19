package com.cashew.order;

import com.cashew.authentication.CurrentUserId;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import com.cashew.history.StatusHistoryResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.CUSTOMER_ORDERS)
public class CustomerOrderController {

  private final CustomerOrderService orderService;

  public CustomerOrderController(CustomerOrderService orderService) {
    this.orderService = orderService;
  }

  @PostMapping
  public ResponseEntity<DataResponse<CustomerOrderResponse>> create(
      @Valid @RequestBody CustomerOrderRequest request, @CurrentUserId Long userId) {
    CustomerOrder saved = orderService.createOrder(userId, request);
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(DataResponse.of(CustomerOrderResponse.from(saved)));
  }

  @GetMapping
  public ResponseEntity<DataResponse<List<CustomerOrderResponse>>> list(
      @CurrentUserId Long userId) {
    List<CustomerOrderResponse> body =
        orderService.list(userId).stream().map(CustomerOrderResponse::from).toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @GetMapping("/{id}")
  public ResponseEntity<DataResponse<CustomerOrderResponse>> get(
      @PathVariable Long id, @CurrentUserId Long userId) {
    return ResponseEntity.ok(
        DataResponse.of(CustomerOrderResponse.from(orderService.get(userId, id))));
  }

  @GetMapping("/customer/{customerId}")
  public ResponseEntity<DataResponse<List<CustomerOrderResponse>>> listByCustomer(
      @PathVariable Long customerId, @CurrentUserId Long userId) {
    List<CustomerOrderResponse> body =
        orderService.listByCustomer(userId, customerId).stream()
            .map(CustomerOrderResponse::from)
            .toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @PutMapping("/{id}")
  public ResponseEntity<DataResponse<CustomerOrderResponse>> update(
      @PathVariable Long id,
      @Valid @RequestBody CustomerOrderUpdateRequest request,
      @CurrentUserId Long userId) {
    CustomerOrder order = orderService.updateOrder(userId, id, request);
    return ResponseEntity.ok(DataResponse.of(CustomerOrderResponse.from(order)));
  }

  @GetMapping("/{id}/history")
  public ResponseEntity<DataResponse<List<StatusHistoryResponse>>> history(
      @PathVariable Long id, @CurrentUserId Long userId) {
    return ResponseEntity.ok(DataResponse.ofFullList(orderService.history(userId, id)));
  }
}
