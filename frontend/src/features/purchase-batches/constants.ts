import type { BadgeVariant } from '@/components/Badge';
import type { BatchStatus } from './types';

export const statusMeta: Record<string, { label: string; variant: BadgeVariant }> = {
  ORDERED: { label: 'Ordered', variant: 'neutral' },
  IN_TRANSIT: { label: 'In transit', variant: 'warning' },
  RECEIVED: { label: 'Received', variant: 'success' },
  CANCELLED: { label: 'Cancelled', variant: 'danger' },
};

export const batchStatusOptions: { value: BatchStatus; label: string }[] = [
  { value: 'ORDERED', label: 'Ordered' },
  { value: 'IN_TRANSIT', label: 'In transit' },
  { value: 'RECEIVED', label: 'Received' },
  { value: 'CANCELLED', label: 'Cancelled' },
];

/** Human label for a batch status code (falls back to the raw code). */
export function batchStatusLabel(status: string): string {
  return statusMeta[status]?.label ?? status;
}
