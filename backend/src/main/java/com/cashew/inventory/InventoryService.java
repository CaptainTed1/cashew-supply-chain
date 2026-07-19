package com.cashew.inventory;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class InventoryService {

  private final InventoryRepository inventoryRepository;

  public InventoryService(InventoryRepository inventoryRepository) {
    this.inventoryRepository = inventoryRepository;
  }

  public List<InventoryView> getCurrentInventory(Long userId) {
    return inventoryRepository.getCurrentInventory(userId);
  }

  public List<InventoryView> getInventoryByCashewType(Long userId) {
    return inventoryRepository.getInventoryByCashewType(userId);
  }

  public List<InventoryView> getIncomingInventory(Long userId) {
    return inventoryRepository.getIncomingInventory(userId);
  }

  public List<InventoryView> getOutgoingInventory(Long userId) {
    return inventoryRepository.getOutgoingInventory(userId);
  }

  public List<OrderDeficitView> getOrderDeficit(Long userId) {
    return inventoryRepository.getOrderDeficit(userId);
  }
}
