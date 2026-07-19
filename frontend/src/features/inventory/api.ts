import { useQuery } from '@tanstack/react-query';
import { api } from '@/lib/apiClient';
import type { InventoryView, OrderDeficitView } from './types';

export const inventoryKeys = {
  current: ['inventory'] as const,
  byCashewType: ['inventory', 'by-cashew-type'] as const,
  incoming: ['inventory', 'incoming'] as const,
  outgoing: ['inventory', 'outgoing'] as const,
  deficit: ['inventory', 'order-deficit'] as const,
};

export function useCurrentInventory() {
  return useQuery({
    queryKey: inventoryKeys.current,
    queryFn: () => api.get<InventoryView[]>('/inventory'),
  });
}

export function useInventoryByCashewType() {
  return useQuery({
    queryKey: inventoryKeys.byCashewType,
    queryFn: () => api.get<InventoryView[]>('/inventory/by-cashew-type'),
  });
}

export function useIncomingInventory() {
  return useQuery({
    queryKey: inventoryKeys.incoming,
    queryFn: () => api.get<InventoryView[]>('/inventory/incoming'),
  });
}

export function useOutgoingInventory() {
  return useQuery({
    queryKey: inventoryKeys.outgoing,
    queryFn: () => api.get<InventoryView[]>('/inventory/outgoing'),
  });
}

export function useOrderDeficit() {
  return useQuery({
    queryKey: inventoryKeys.deficit,
    queryFn: () => api.get<OrderDeficitView[]>('/inventory/order-deficit'),
  });
}
