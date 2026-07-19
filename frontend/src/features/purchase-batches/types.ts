/** Types mirroring the backend purchase-batch DTOs. */

export type BatchStatus = 'ORDERED' | 'IN_TRANSIT' | 'RECEIVED' | 'CANCELLED';

/** Mirrors `com.cashew.batches.PurchaseBatchResponse` (returns names, not ids). */
export interface PurchaseBatchResponse {
  id: number;
  batchCode: string;
  supplierName: string;
  cashewName: string;
  quantityKg: number;
  pricePerKg: number | null;
  totalAmount: number | null;
  purchaseDate: string;
  notes: string | null;
  status: string;
  transportMode: string | null;
  transportCost: number | null;
  transporterName: string | null;
  vehicleNumber: string | null;
  transportContact: string | null;
}

/** Mirrors `com.cashew.batches.PurchaseBatchRequest`. */
export interface PurchaseBatchRequest {
  batchCode: string;
  supplierId: number;
  cashewTypeId: number;
  quantityKg: number;
  pricePerKg?: number;
  purchaseDate: string;
  notes?: string;
  status?: BatchStatus;
  transportMode?: string;
  transportCost?: number;
  transporterName?: string;
  vehicleNumber?: string;
  transportContact?: string;
}

/** Mirrors `com.cashew.batches.PurchaseBatchUpdateRequest`. */
export interface PurchaseBatchUpdateRequest {
  notes?: string;
  status?: BatchStatus;
  transportMode?: string;
  transportCost?: number;
  transporterName?: string;
  vehicleNumber?: string;
  transportContact?: string;
}
