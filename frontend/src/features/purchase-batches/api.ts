import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { StatusHistoryEntry } from '@/types/history';
import type {
  PurchaseBatchRequest,
  PurchaseBatchResponse,
  PurchaseBatchUpdateRequest,
} from './types';

export const batchKeys = {
  all: ['purchase-batches'] as const,
  bySupplier: (supplierId: number) => ['purchase-batches', 'supplier', supplierId] as const,
  history: (id: number) => ['purchase-batches', 'history', id] as const,
};

export function usePurchaseBatches() {
  return useQuery({
    queryKey: batchKeys.all,
    queryFn: () => api.get<PurchaseBatchResponse[]>('/purchase-batches'),
  });
}

export function useSupplierBatches(supplierId: number) {
  return useQuery({
    queryKey: batchKeys.bySupplier(supplierId),
    queryFn: () => api.get<PurchaseBatchResponse[]>(`/purchase-batches/supplier/${supplierId}`),
    enabled: Number.isFinite(supplierId),
  });
}

export function useBatchHistory(id: number, enabled = true) {
  return useQuery({
    queryKey: batchKeys.history(id),
    queryFn: () => api.get<StatusHistoryEntry[]>(`/purchase-batches/${id}/history`),
    enabled: enabled && Number.isFinite(id),
  });
}

function invalidateBatchesAndInventory(qc: ReturnType<typeof useQueryClient>) {
  // Prefix-match invalidates the list + any by-supplier queries.
  qc.invalidateQueries({ queryKey: batchKeys.all });
  qc.invalidateQueries({ queryKey: ['inventory'] });
}

export function useCreatePurchaseBatch() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: PurchaseBatchRequest) =>
      api.post<PurchaseBatchResponse>('/purchase-batches', body),
    onSuccess: () => invalidateBatchesAndInventory(qc),
  });
}

export function useUpdatePurchaseBatch() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: PurchaseBatchUpdateRequest }) =>
      api.put<PurchaseBatchResponse>(`/purchase-batches/${id}`, body),
    onSuccess: () => invalidateBatchesAndInventory(qc),
  });
}
