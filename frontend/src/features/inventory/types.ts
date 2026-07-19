/**
 * Mirrors `com.cashew.inventory.InventoryView`. `cashewCode` is the cashew type's id as a string;
 * `supplierName` is null in the by-cashew-type view (which aggregates across suppliers).
 */
export interface InventoryView {
  supplierName: string | null;
  cashewCode: string;
  cashewName: string;
  totalQuantityKg: number;
}

/** Mirrors `com.cashew.inventory.OrderDeficitView`. */
export interface OrderDeficitView {
  cashewTypeId: number;
  cashewName: string;
  quantityOrdered: number;
  quantityAvailable: number;
  quantityRequired: number;
}
