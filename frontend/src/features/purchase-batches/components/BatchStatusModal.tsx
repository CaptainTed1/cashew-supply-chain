import { useEffect } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Textarea } from '@/components/Textarea';
import { Select } from '@/components/Select';
import { toast } from '@/components/toast/toastStore';
import { getErrorMessage } from '@/types/api';
import { useUpdatePurchaseBatch } from '../api';
import { batchStatusOptions } from '../constants';
import type { BatchStatus, PurchaseBatchResponse } from '../types';

const STATUSES = ['ORDERED', 'IN_TRANSIT', 'RECEIVED', 'CANCELLED'] as const;

const schema = z.object({
  status: z.enum(STATUSES),
  notes: z.string().max(500, 'Must be at most 500 characters').optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

function normalizeStatus(status: string): BatchStatus {
  return (STATUSES as readonly string[]).includes(status) ? (status as BatchStatus) : 'RECEIVED';
}

interface Props {
  open: boolean;
  onClose: () => void;
  batch: PurchaseBatchResponse | null;
}

export function BatchStatusModal({ open, onClose, batch }: Props) {
  const updateMutation = useUpdatePurchaseBatch();

  const {
    handleSubmit,
    control,
    register,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: { status: 'RECEIVED', notes: '' } });

  useEffect(() => {
    if (open && batch) {
      reset({ status: normalizeStatus(batch.status), notes: batch.notes ?? '' });
    }
  }, [open, batch, reset]);

  async function onSubmit(values: FormValues) {
    if (!batch) return;
    try {
      await updateMutation.mutateAsync({
        id: batch.id,
        body: { status: values.status, notes: values.notes ?? '' },
      });
      toast.success('Batch updated');
      onClose();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={batch ? `Update ${batch.batchCode}` : 'Update batch'}
      description={batch ? `${batch.supplierName} · ${batch.cashewName}` : undefined}
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="batch-update-form" loading={isSubmitting}>
            Save
          </Button>
        </>
      }
    >
      <form id="batch-update-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <FormField label="Status" error={errors.status?.message} required>
          <Controller
            control={control}
            name="status"
            render={({ field }) => (
              <Select value={field.value} onChange={field.onChange} options={batchStatusOptions} />
            )}
          />
        </FormField>
        <FormField label="Notes" htmlFor="bu-notes" error={errors.notes?.message}>
          <Textarea id="bu-notes" invalid={!!errors.notes} {...register('notes')} />
        </FormField>
      </form>
    </Modal>
  );
}
