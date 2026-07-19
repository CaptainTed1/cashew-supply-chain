import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { SupplierCashewTypeResponse, SupplierRequest, SupplierResponse } from './types';

export const supplierKeys = {
  all: ['suppliers'] as const,
  active: ['suppliers', 'active'] as const,
  detail: (id: number) => ['suppliers', 'detail', id] as const,
  cashewTypes: (id: number) => ['suppliers', 'detail', id, 'cashew-types'] as const,
};

export function useSuppliers() {
  return useQuery({
    queryKey: supplierKeys.all,
    queryFn: () => api.get<SupplierResponse[]>('/suppliers'),
  });
}

export function useActiveSuppliers() {
  return useQuery({
    queryKey: supplierKeys.active,
    queryFn: () => api.get<SupplierResponse[]>('/suppliers/active'),
  });
}

export function useSupplier(id: number) {
  return useQuery({
    queryKey: supplierKeys.detail(id),
    queryFn: () => api.get<SupplierResponse>(`/suppliers/${id}`),
    enabled: Number.isFinite(id),
  });
}

export function useSupplierCashewTypes(id: number) {
  return useQuery({
    queryKey: supplierKeys.cashewTypes(id),
    queryFn: () => api.get<SupplierCashewTypeResponse[]>(`/suppliers/${id}/cashew-types`),
    enabled: Number.isFinite(id),
  });
}

export function useCreateSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: SupplierRequest) => api.post<SupplierResponse>('/suppliers', body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: supplierKeys.all });
      qc.invalidateQueries({ queryKey: supplierKeys.active });
    },
  });
}

export function useUpdateSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: SupplierRequest }) =>
      api.put<SupplierResponse>(`/suppliers/${id}`, body),
    onSuccess: (_data, { id }) => {
      qc.invalidateQueries({ queryKey: supplierKeys.all });
      qc.invalidateQueries({ queryKey: supplierKeys.active });
      qc.invalidateQueries({ queryKey: supplierKeys.detail(id) });
    },
  });
}

export function useDeactivateSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => api.delete(`/suppliers/${id}`),
    onSuccess: (_data, id) => {
      qc.invalidateQueries({ queryKey: supplierKeys.all });
      qc.invalidateQueries({ queryKey: supplierKeys.active });
      qc.invalidateQueries({ queryKey: supplierKeys.detail(id) });
    },
  });
}

export function useAddCashewTypeToSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ supplierId, cashewTypeId }: { supplierId: number; cashewTypeId: number }) =>
      api.post(`/suppliers/${supplierId}/cashew-types/${cashewTypeId}`),
    onSuccess: (_data, { supplierId }) =>
      qc.invalidateQueries({ queryKey: supplierKeys.cashewTypes(supplierId) }),
  });
}

export function useRemoveCashewTypeFromSupplier() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ supplierId, cashewTypeId }: { supplierId: number; cashewTypeId: number }) =>
      api.delete(`/suppliers/${supplierId}/cashew-types/${cashewTypeId}`),
    onSuccess: (_data, { supplierId }) =>
      qc.invalidateQueries({ queryKey: supplierKeys.cashewTypes(supplierId) }),
  });
}
