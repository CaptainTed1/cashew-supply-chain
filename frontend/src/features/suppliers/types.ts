/** Types mirroring the backend supplier DTOs. */

/** A single contact person; mirrors `com.cashew.common.ContactDto`. */
export interface Contact {
  name: string;
  phone?: string | null;
}

/**
 * Mirrors `com.cashew.supplier.SupplierResponse`.
 * Note: the backend response intentionally OMITS `pincode` (it is write-only on requests).
 */
export interface SupplierResponse {
  id: number;
  name: string;
  address: string | null;
  city: string | null;
  state: string | null;
  email: string | null;
  active: boolean;
  contacts: Contact[];
}

/** Mirrors `com.cashew.supplier.SupplierRequest`. */
export interface SupplierRequest {
  name: string;
  address?: string;
  city?: string;
  state?: string;
  pincode?: string;
  email?: string;
  contacts?: Contact[];
}

/** Mirrors `com.cashew.supplier.SupplierCashewTypeResponse` (id is the cashew type's id). */
export interface SupplierCashewTypeResponse {
  id: number;
  name: string;
  description: string | null;
  pricePerKg: number | null;
}
