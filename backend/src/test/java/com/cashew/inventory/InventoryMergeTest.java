package com.cashew.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.cashew.inventory.InventoryRepository.CashewTypeQty;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class InventoryMergeTest {

  @Test
  void mergeNetInventory_subtractsConsumedFromReceived() {
    List<InventoryView> net =
        InventoryRepository.mergeNetInventory(
            List.of(new CashewTypeQty(1L, "W240", 100.0)),
            List.of(new CashewTypeQty(1L, "W240", 30.0)));

    assertThat(net)
        .singleElement()
        .satisfies(
            view -> {
              assertThat(view.cashewCode()).isEqualTo("1");
              assertThat(view.cashewName()).isEqualTo("W240");
              assertThat(view.totalQuantityKg()).isEqualTo(70.0);
            });
  }

  @Test
  void mergeNetInventory_emitsNegativeRowForConsumedOnlyType() {
    List<InventoryView> net =
        InventoryRepository.mergeNetInventory(
            List.of(), List.of(new CashewTypeQty(5L, "W320", 40.0)));

    assertThat(net)
        .singleElement()
        .satisfies(
            view -> {
              assertThat(view.cashewCode()).isEqualTo("5");
              assertThat(view.cashewName()).isEqualTo("W320");
              assertThat(view.totalQuantityKg()).isEqualTo(-40.0);
            });
  }

  @Test
  void mergeNetInventory_receivedOnlyTypeIsUnchangedAndOrderedById() {
    List<InventoryView> net =
        InventoryRepository.mergeNetInventory(
            List.of(new CashewTypeQty(9L, "LWP", 50.0), new CashewTypeQty(2L, "W240", 80.0)),
            List.of());

    assertThat(net).extracting(InventoryView::cashewCode).containsExactly("2", "9");
    assertThat(net).extracting(InventoryView::totalQuantityKg).containsExactly(80.0, 50.0);
  }

  @Test
  void computeDeficits_requiredIsShortfallClampedAtZero() {
    List<OrderDeficitView> deficits =
        InventoryRepository.computeDeficits(
            List.of(new CashewTypeQty(1L, "W240", 100.0), new CashewTypeQty(2L, "W320", 20.0)),
            Map.of(1L, 30.0, 2L, 50.0),
            Map.of(1L, 10.0));

    // Type 1: available = 30 - 10 = 20, required = 100 - 20 = 80.
    assertThat(deficits.get(0).quantityAvailable()).isEqualTo(20.0);
    assertThat(deficits.get(0).quantityRequired()).isEqualTo(80.0);
    // Type 2: available = 50 (no consumption) covers ordered 20, so required clamps to 0.
    assertThat(deficits.get(1).quantityAvailable()).isEqualTo(50.0);
    assertThat(deficits.get(1).quantityRequired()).isEqualTo(0.0);
  }
}
