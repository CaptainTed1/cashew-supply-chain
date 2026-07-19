import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { StatusHistoryEntry } from '@/types/history';
import type {
  CustomerOrderRequest,
  CustomerOrderResponse,
  CustomerOrderUpdateRequest,
} from './types';

export const orderKeys = {
  all: ['customer-orders'] as const,
  byCustomer: (customerId: number) => ['customer-orders', 'customer', customerId] as const,
  history: (id: number) => ['customer-orders', 'history', id] as const,
};

export function useCustomerOrders() {
  return useQuery({
    queryKey: orderKeys.all,
    queryFn: () => api.get<CustomerOrderResponse[]>('/customer-orders'),
  });
}

export function useCustomerOrdersByCustomer(customerId: number) {
  return useQuery({
    queryKey: orderKeys.byCustomer(customerId),
    queryFn: () => api.get<CustomerOrderResponse[]>(`/customer-orders/customer/${customerId}`),
    enabled: Number.isFinite(customerId),
  });
}

export function useOrderHistory(id: number, enabled = true) {
  return useQuery({
    queryKey: orderKeys.history(id),
    queryFn: () => api.get<StatusHistoryEntry[]>(`/customer-orders/${id}/history`),
    enabled: enabled && Number.isFinite(id),
  });
}

function invalidateOrdersAndInventory(qc: ReturnType<typeof useQueryClient>) {
  // Prefix-match invalidates the list + by-customer + history queries.
  qc.invalidateQueries({ queryKey: orderKeys.all });
  qc.invalidateQueries({ queryKey: ['inventory'] });
}

export function useCreateCustomerOrder() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: CustomerOrderRequest) =>
      api.post<CustomerOrderResponse>('/customer-orders', body),
    onSuccess: () => invalidateOrdersAndInventory(qc),
  });
}

export function useUpdateCustomerOrder() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: CustomerOrderUpdateRequest }) =>
      api.put<CustomerOrderResponse>(`/customer-orders/${id}`, body),
    onSuccess: () => invalidateOrdersAndInventory(qc),
  });
}
