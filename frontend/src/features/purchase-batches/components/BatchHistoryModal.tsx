import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { StatusTimeline } from '@/components/StatusTimeline';
import { useBatchHistory } from '../api';
import { batchStatusLabel } from '../constants';
import type { PurchaseBatchResponse } from '../types';

interface Props {
  open: boolean;
  onClose: () => void;
  batch: PurchaseBatchResponse | null;
}

export function BatchHistoryModal({ open, onClose, batch }: Props) {
  const { data: entries = [], isLoading } = useBatchHistory(batch?.id ?? 0, open && !!batch);

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={batch ? `History · ${batch.batchCode}` : 'History'}
      description={batch ? `${batch.supplierName} · ${batch.cashewName}` : undefined}
      footer={
        <Button variant="outline" onClick={onClose}>
          Close
        </Button>
      }
    >
      <StatusTimeline entries={entries} isLoading={isLoading} labelFor={batchStatusLabel} />
    </Modal>
  );
}
