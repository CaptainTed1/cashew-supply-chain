/** Types mirroring the backend cashew-type DTOs. */

/** Mirrors `com.cashew.cashew.CashewTypeResponse`. */
export interface CashewTypeResponse {
  id: number;
  name: string;
  description: string | null;
  defaultType: boolean;
}

/** Mirrors `com.cashew.cashew.CashewTypeRequest`. */
export interface CashewTypeRequest {
  name: string;
  description?: string;
}
