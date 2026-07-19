import { useEffect } from 'react';
import { Controller, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Textarea } from '@/components/Textarea';
import { Select } from '@/components/Select';
import { toast } from '@/components/toast/toastStore';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage, isApiError } from '@/types/api';
import { todayIso } from '@/lib/format';
import { useActiveSuppliers } from '@/features/suppliers/api';
import { useCashewTypes } from '@/features/cashew-types/api';
import { useCreatePurchaseBatch } from '../api';
import { batchStatusOptions } from '../constants';
import type { PurchaseBatchRequest } from '../types';

const schema = z.object({
  batchCode: z.string().min(1, 'Batch code is required').max(50, 'Must be at most 50 characters'),
  supplierId: z.number().int().positive('Supplier is required'),
  cashewTypeId: z.number().int().positive('Cashew type is required'),
  quantityKg: z
    .string()
    .min(1, 'Quantity is required')
    .refine((v) => Number(v) >= 0.01, 'Must be greater than zero'),
  pricePerKg: z
    .string()
    .optional()
    .refine((v) => !v || Number(v) >= 0, 'Must be zero or positive'),
  purchaseDate: z.string().min(1, 'Purchase date is required'),
  notes: z.string().max(500, 'Must be at most 500 characters').optional().or(z.literal('')),
  status: z.enum(['ORDERED', 'IN_TRANSIT', 'RECEIVED', 'CANCELLED']),
  transportMode: z.string().max(20, 'Must be at most 20 characters').optional().or(z.literal('')),
  transportCost: z
    .string()
    .optional()
    .refine((v) => !v || Number(v) >= 0, 'Must be zero or positive'),
  transporterName: z.string().max(120, 'Must be at most 120 characters').optional().or(z.literal('')),
  vehicleNumber: z.string().max(40, 'Must be at most 40 characters').optional().or(z.literal('')),
  transportContact: z.string().max(20, 'Must be at most 20 characters').optional().or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

function defaults(): FormValues {
  return {
    batchCode: '',
    supplierId: 0,
    cashewTypeId: 0,
    quantityKg: '',
    pricePerKg: '',
    purchaseDate: todayIso(),
    notes: '',
    status: 'ORDERED',
    transportMode: '',
    transportCost: '',
    transporterName: '',
    vehicleNumber: '',
    transportContact: '',
  };
}

function clean(value?: string): string | undefined {
  const trimmed = value?.trim();
  return trimmed ? trimmed : undefined;
}

interface Props {
  open: boolean;
  onClose: () => void;
}

export function PurchaseBatchFormModal({ open, onClose }: Props) {
  const { data: suppliers = [] } = useActiveSuppliers();
  const { data: cashewTypes = [] } = useCashewTypes();
  const createMutation = useCreatePurchaseBatch();

  const {
    register,
    handleSubmit,
    control,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: defaults() });

  useEffect(() => {
    if (open) reset(defaults());
  }, [open, reset]);

  const supplierOptions = suppliers.map((s) => ({ value: s.id, label: s.name }));
  const cashewOptions = cashewTypes.map((c) => ({ value: c.id, label: c.name }));

  async function onSubmit(values: FormValues) {
    const body: PurchaseBatchRequest = {
      batchCode: values.batchCode.trim(),
      supplierId: values.supplierId,
      cashewTypeId: values.cashewTypeId,
      quantityKg: Number(values.quantityKg),
      pricePerKg: values.pricePerKg?.trim() ? Number(values.pricePerKg) : undefined,
      purchaseDate: values.purchaseDate,
      notes: values.notes?.trim() ? values.notes.trim() : undefined,
      status: values.status,
      transportMode: clean(values.transportMode),
      transportCost: values.transportCost?.trim() ? Number(values.transportCost) : undefined,
      transporterName: clean(values.transporterName),
      vehicleNumber: clean(values.vehicleNumber),
      transportContact: clean(values.transportContact),
    };
    try {
      await createMutation.mutateAsync(body);
      toast.success('Purchase batch created');
      onClose();
    } catch (err) {
      if (isApiError(err) && err.code === 'CONFLICT') {
        setError('batchCode', { type: 'server', message: err.message });
      } else if (!applyApiFieldErrors(err, setError)) {
        toast.error(getErrorMessage(err));
      }
    }
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      size="lg"
      title="New purchase batch"
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="batch-form" loading={isSubmitting}>
            Create
          </Button>
        </>
      }
    >
      <form id="batch-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <FormField label="Batch code" htmlFor="b-code" error={errors.batchCode?.message} required>
            <Input id="b-code" invalid={!!errors.batchCode} {...register('batchCode')} />
          </FormField>
          <FormField label="Purchase date" htmlFor="b-date" error={errors.purchaseDate?.message} required>
            <Input id="b-date" type="date" invalid={!!errors.purchaseDate} {...register('purchaseDate')} />
          </FormField>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <FormField label="Supplier" error={errors.supplierId?.message} required>
            <Controller
              control={control}
              name="supplierId"
              render={({ field }) => (
                <Select
                  value={field.value || null}
                  onChange={field.onChange}
                  options={supplierOptions}
                  placeholder={supplierOptions.length ? 'Select supplier…' : 'No active suppliers'}
                  invalid={!!errors.supplierId}
                />
              )}
            />
          </FormField>
          <FormField label="Cashew type" error={errors.cashewTypeId?.message} required>
            <Controller
              control={control}
              name="cashewTypeId"
              render={({ field }) => (
                <Select
                  value={field.value || null}
                  onChange={field.onChange}
                  options={cashewOptions}
                  placeholder={cashewOptions.length ? 'Select cashew type…' : 'No cashew types'}
                  invalid={!!errors.cashewTypeId}
                />
              )}
            />
          </FormField>
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <FormField label="Quantity (kg)" htmlFor="b-qty" error={errors.quantityKg?.message} required>
            <Input
              id="b-qty"
              type="number"
              step="0.01"
              min="0"
              inputMode="decimal"
              invalid={!!errors.quantityKg}
              {...register('quantityKg')}
            />
          </FormField>
          <FormField label="Price per kg" htmlFor="b-price" error={errors.pricePerKg?.message} hint="Optional (₹)">
            <Input
              id="b-price"
              type="number"
              step="0.01"
              min="0"
              inputMode="decimal"
              invalid={!!errors.pricePerKg}
              {...register('pricePerKg')}
            />
          </FormField>
          <FormField label="Status" error={errors.status?.message} required>
            <Controller
              control={control}
              name="status"
              render={({ field }) => (
                <Select value={field.value} onChange={field.onChange} options={batchStatusOptions} />
              )}
            />
          </FormField>
        </div>

        <FormField label="Notes" htmlFor="b-notes" error={errors.notes?.message}>
          <Textarea id="b-notes" invalid={!!errors.notes} {...register('notes')} />
        </FormField>

        <div className="border-t border-slate-100 pt-4">
          <p className="mb-3 text-sm font-semibold text-slate-700">Transport (optional)</p>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <FormField label="Transport mode" htmlFor="b-tmode" error={errors.transportMode?.message} hint="e.g. Road, Rail, Self">
              <Input id="b-tmode" invalid={!!errors.transportMode} {...register('transportMode')} />
            </FormField>
            <FormField label="Transport cost" htmlFor="b-tcost" error={errors.transportCost?.message} hint="Optional (₹)">
              <Input
                id="b-tcost"
                type="number"
                step="0.01"
                min="0"
                inputMode="decimal"
                invalid={!!errors.transportCost}
                {...register('transportCost')}
              />
            </FormField>
            <FormField label="Transporter name" htmlFor="b-tname" error={errors.transporterName?.message}>
              <Input id="b-tname" invalid={!!errors.transporterName} {...register('transporterName')} />
            </FormField>
            <FormField label="Vehicle number" htmlFor="b-tveh" error={errors.vehicleNumber?.message}>
              <Input id="b-tveh" invalid={!!errors.vehicleNumber} {...register('vehicleNumber')} />
            </FormField>
            <FormField label="Transport contact" htmlFor="b-tcontact" error={errors.transportContact?.message}>
              <Input id="b-tcontact" invalid={!!errors.transportContact} {...register('transportContact')} />
            </FormField>
          </div>
        </div>
      </form>
    </Modal>
  );
}
