import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { CustomerRequest, CustomerResponse } from './types';

export const customerKeys = {
  all: ['customers'] as const,
  active: ['customers', 'active'] as const,
  detail: (id: number) => ['customers', 'detail', id] as const,
};

export function useCustomers() {
  return useQuery({
    queryKey: customerKeys.all,
    queryFn: () => api.get<CustomerResponse[]>('/customers'),
  });
}

export function useActiveCustomers() {
  return useQuery({
    queryKey: customerKeys.active,
    queryFn: () => api.get<CustomerResponse[]>('/customers/active'),
  });
}

export function useCustomer(id: number) {
  return useQuery({
    queryKey: customerKeys.detail(id),
    queryFn: () => api.get<CustomerResponse>(`/customers/${id}`),
    enabled: Number.isFinite(id),
  });
}

export function useCreateCustomer() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: CustomerRequest) => api.post<CustomerResponse>('/customers', body),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: customerKeys.all });
      qc.invalidateQueries({ queryKey: customerKeys.active });
    },
  });
}

export function useUpdateCustomer() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: CustomerRequest }) =>
      api.put<CustomerResponse>(`/customers/${id}`, body),
    onSuccess: (_data, { id }) => {
      qc.invalidateQueries({ queryKey: customerKeys.all });
      qc.invalidateQueries({ queryKey: customerKeys.active });
      qc.invalidateQueries({ queryKey: customerKeys.detail(id) });
    },
  });
}

export function useDeactivateCustomer() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => api.delete(`/customers/${id}`),
    onSuccess: (_data, id) => {
      qc.invalidateQueries({ queryKey: customerKeys.all });
      qc.invalidateQueries({ queryKey: customerKeys.active });
      qc.invalidateQueries({ queryKey: customerKeys.detail(id) });
    },
  });
}
