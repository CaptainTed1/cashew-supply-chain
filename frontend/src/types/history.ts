/** Mirrors `com.cashew.history.StatusHistoryResponse` — one status transition. */
export interface StatusHistoryEntry {
  id: number;
  fromStatus: string | null;
  toStatus: string;
  note: string | null;
  changedAt: string;
}
