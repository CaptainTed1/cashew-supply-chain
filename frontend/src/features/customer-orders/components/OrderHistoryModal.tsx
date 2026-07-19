import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { StatusTimeline } from '@/components/StatusTimeline';
import { formatDate } from '@/lib/format';
import { useOrderHistory } from '../api';
import { orderStatusLabel } from '../constants';
import type { CustomerOrderResponse } from '../types';

interface Props {
  open: boolean;
  onClose: () => void;
  order: CustomerOrderResponse | null;
}

export function OrderHistoryModal({ open, onClose, order }: Props) {
  const { data: entries = [], isLoading } = useOrderHistory(order?.id ?? 0, open && !!order);

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={order ? `History · Order #${order.id}` : 'History'}
      description={order ? `${order.customerName} · ${formatDate(order.orderDate)}` : undefined}
      footer={
        <Button variant="outline" onClick={onClose}>
          Close
        </Button>
      }
    >
      <StatusTimeline entries={entries} isLoading={isLoading} labelFor={orderStatusLabel} />
    </Modal>
  );
}
