import { Badge } from '@/components/Badge';
import type { BadgeVariant } from '@/components/Badge';
import { orderStatusMeta } from '../constants';

export function OrderStatusBadge({ status }: { status: string }) {
  const meta = orderStatusMeta[status] ?? { label: status, variant: 'neutral' as BadgeVariant };
  return <Badge variant={meta.variant}>{meta.label}</Badge>;
}
