package com.cashew.inventory;

import com.cashew.authentication.CurrentUserId;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.INVENTORY)
public class InventoryController {

  private final InventoryService inventoryService;

  public InventoryController(InventoryService inventoryService) {
    this.inventoryService = inventoryService;
  }

  @GetMapping
  public ResponseEntity<DataResponse<List<InventoryView>>> getCurrentInventory(
      @CurrentUserId Long userId) {
    return ResponseEntity.ok(DataResponse.ofFullList(inventoryService.getCurrentInventory(userId)));
  }

  @GetMapping("/by-cashew-type")
  public ResponseEntity<DataResponse<List<InventoryView>>> getInventoryByCashewType(
      @CurrentUserId Long userId) {
    return ResponseEntity.ok(
        DataResponse.ofFullList(inventoryService.getInventoryByCashewType(userId)));
  }

  @GetMapping("/incoming")
  public ResponseEntity<DataResponse<List<InventoryView>>> getIncomingInventory(
      @CurrentUserId Long userId) {
    return ResponseEntity.ok(
        DataResponse.ofFullList(inventoryService.getIncomingInventory(userId)));
  }

  @GetMapping("/outgoing")
  public ResponseEntity<DataResponse<List<InventoryView>>> getOutgoingInventory(
      @CurrentUserId Long userId) {
    return ResponseEntity.ok(
        DataResponse.ofFullList(inventoryService.getOutgoingInventory(userId)));
  }

  @GetMapping("/order-deficit")
  public ResponseEntity<DataResponse<List<OrderDeficitView>>> getOrderDeficit(
      @CurrentUserId Long userId) {
    return ResponseEntity.ok(DataResponse.ofFullList(inventoryService.getOrderDeficit(userId)));
  }
}
