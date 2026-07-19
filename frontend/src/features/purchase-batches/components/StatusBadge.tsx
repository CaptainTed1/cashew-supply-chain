import { Badge } from '@/components/Badge';
import type { BadgeVariant } from '@/components/Badge';
import { statusMeta } from '../constants';

export function StatusBadge({ status }: { status: string }) {
  const meta = statusMeta[status] ?? { label: status, variant: 'neutral' as BadgeVariant };
  return <Badge variant={meta.variant}>{meta.label}</Badge>;
}
