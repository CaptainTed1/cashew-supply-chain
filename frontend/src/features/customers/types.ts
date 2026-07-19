/** Types mirroring the backend customer DTOs (shaped like suppliers). */

/** A single contact person; mirrors `com.cashew.common.ContactDto`. */
export interface Contact {
  name: string;
  phone?: string | null;
}

/**
 * Mirrors `com.cashew.customer.CustomerResponse`.
 * Note: the backend response intentionally OMITS `pincode` (it is write-only on requests).
 */
export interface CustomerResponse {
  id: number;
  name: string;
  address: string | null;
  city: string | null;
  state: string | null;
  email: string | null;
  active: boolean;
  contacts: Contact[];
}

/** Mirrors `com.cashew.customer.CustomerRequest`. */
export interface CustomerRequest {
  name: string;
  address?: string;
  city?: string;
  state?: string;
  pincode?: string;
  email?: string;
  contacts?: Contact[];
}
