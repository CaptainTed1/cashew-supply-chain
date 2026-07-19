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
import { useUpdateCustomerOrder } from '../api';
import { orderStatusOptions } from '../constants';
import type { CustomerOrderResponse, OrderStatus } from '../types';

const STATUSES = ['ORDERED', 'IN_TRANSIT', 'DELIVERED', 'CANCELLED'] as const;

const schema = z.object({
  status: z.enum(STATUSES),
  notes: z.string().max(500, 'Must be at most 500 characters').optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

function normalizeStatus(status: string): OrderStatus {
  return (STATUSES as readonly string[]).includes(status) ? (status as OrderStatus) : 'ORDERED';
}

interface Props {
  open: boolean;
  onClose: () => void;
  order: CustomerOrderResponse | null;
}

export function OrderStatusModal({ open, onClose, order }: Props) {
  const updateMutation = useUpdateCustomerOrder();

  const {
    handleSubmit,
    control,
    register,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: { status: 'ORDERED', notes: '' } });

  useEffect(() => {
    if (open && order) {
      reset({ status: normalizeStatus(order.status), notes: order.notes ?? '' });
    }
  }, [open, order, reset]);

  async function onSubmit(values: FormValues) {
    if (!order) return;
    try {
      await updateMutation.mutateAsync({
        id: order.id,
        body: { status: values.status, notes: values.notes ?? '' },
      });
      toast.success('Order updated');
      onClose();
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      title={order ? `Update order #${order.id}` : 'Update order'}
      description={order ? order.customerName : undefined}
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="order-update-form" loading={isSubmitting}>
            Save
          </Button>
        </>
      }
    >
      <form id="order-update-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <FormField label="Status" error={errors.status?.message} required>
          <Controller
            control={control}
            name="status"
            render={({ field }) => (
              <Select value={field.value} onChange={field.onChange} options={orderStatusOptions} />
            )}
          />
        </FormField>
        <FormField label="Notes" htmlFor="ou-notes" error={errors.notes?.message}>
          <Textarea id="ou-notes" invalid={!!errors.notes} {...register('notes')} />
        </FormField>
      </form>
    </Modal>
  );
}
