import type { BadgeVariant } from '@/components/Badge';
import type { OrderStatus } from './types';

export const orderStatusMeta: Record<string, { label: string; variant: BadgeVariant }> = {
  ORDERED: { label: 'Ordered', variant: 'neutral' },
  IN_TRANSIT: { label: 'In transit', variant: 'warning' },
  DELIVERED: { label: 'Delivered', variant: 'success' },
  CANCELLED: { label: 'Cancelled', variant: 'danger' },
};

export const orderStatusOptions: { value: OrderStatus; label: string }[] = [
  { value: 'ORDERED', label: 'Ordered' },
  { value: 'IN_TRANSIT', label: 'In transit' },
  { value: 'DELIVERED', label: 'Delivered' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** Human label for an order status code (falls back to the raw code). */
export function orderStatusLabel(status: string): string {
  return orderStatusMeta[status]?.label ?? status;
}
