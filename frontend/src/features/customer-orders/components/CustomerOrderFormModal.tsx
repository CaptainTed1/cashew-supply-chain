import { useEffect, useMemo } from 'react';
import { Controller, useFieldArray, useForm, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { PlusIcon, TrashIcon } from '@heroicons/react/20/solid';
import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Textarea } from '@/components/Textarea';
import { Select } from '@/components/Select';
import { toast } from '@/components/toast/toastStore';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage, isApiError } from '@/types/api';
import { formatKg, todayIso } from '@/lib/format';
import { useActiveCustomers } from '@/features/customers/api';
import { useCashewTypes } from '@/features/cashew-types/api';
import { useInventoryByCashewType } from '@/features/inventory/api';
import { useCreateCustomerOrder } from '../api';
import { orderStatusOptions } from '../constants';
import type { CustomerOrderRequest } from '../types';

const itemSchema = z.object({
  cashewTypeId: z.number().int().positive('Cashew type is required'),
  quantityKg: z
    .string()
    .min(1, 'Quantity is required')
    .refine((v) => Number(v) >= 0.01, 'Must be greater than zero'),
  pricePerKg: z
    .string()
    .optional()
    .refine((v) => !v || Number(v) >= 0, 'Must be zero or positive'),
});

const schema = z.object({
  customerId: z.number().int().positive('Customer is required'),
  orderDate: z.string().min(1, 'Order date is required'),
  status: z.enum(['ORDERED', 'IN_TRANSIT', 'DELIVERED', 'CANCELLED']),
  notes: z.string().max(500, 'Must be at most 500 characters').optional().or(z.literal('')),
  items: z.array(itemSchema).min(1, 'Add at least one line item'),
});

type FormValues = z.infer<typeof schema>;

function defaults(): FormValues {
  return {
    customerId: 0,
    orderDate: todayIso(),
    status: 'ORDERED',
    notes: '',
    items: [{ cashewTypeId: 0, quantityKg: '', pricePerKg: '' }],
  };
}

interface Props {
  open: boolean;
  onClose: () => void;
}

export function CustomerOrderFormModal({ open, onClose }: Props) {
  const { data: customers = [] } = useActiveCustomers();
  const { data: cashewTypes = [] } = useCashewTypes();
  const { data: inventory = [] } = useInventoryByCashewType();
  const createMutation = useCreateCustomerOrder();

  const {
    register,
    control,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: defaults() });

  const { fields, append, remove } = useFieldArray({ control, name: 'items' });

  useEffect(() => {
    if (open) reset(defaults());
  }, [open, reset]);

  const customerOptions = customers.map((c) => ({ value: c.id, label: c.name }));
  const cashewOptions = cashewTypes.map((c) => ({ value: c.id, label: c.name }));

  // Net available kg per cashew type id (cashewCode is the id as a string).
  const availableByType = useMemo(() => {
    const map = new Map<number, number>();
    for (const row of inventory) map.set(Number(row.cashewCode), row.totalQuantityKg ?? 0);
    return map;
  }, [inventory]);

  const watchedItems = useWatch({ control, name: 'items' });

  async function onSubmit(values: FormValues) {
    const body: CustomerOrderRequest = {
      customerId: values.customerId,
      orderDate: values.orderDate,
      status: values.status,
      notes: values.notes?.trim() ? values.notes.trim() : undefined,
      items: values.items.map((it) => ({
        cashewTypeId: it.cashewTypeId,
        quantityKg: Number(it.quantityKg),
        pricePerKg: it.pricePerKg?.trim() ? Number(it.pricePerKg) : undefined,
      })),
    };
    try {
      await createMutation.mutateAsync(body);
      toast.success('Order created');
      onClose();
    } catch (err) {
      if (isApiError(err) && err.code === 'CONFLICT') {
        toast.error(err.message);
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
      title="New customer order"
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="order-form" loading={isSubmitting}>
            Create
          </Button>
        </>
      }
    >
      <form id="order-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <FormField label="Customer" error={errors.customerId?.message} required className="sm:col-span-1">
            <Controller
              control={control}
              name="customerId"
              render={({ field }) => (
                <Select
                  value={field.value || null}
                  onChange={field.onChange}
                  options={customerOptions}
                  placeholder={customerOptions.length ? 'Select customer…' : 'No active customers'}
                  invalid={!!errors.customerId}
                />
              )}
            />
          </FormField>
          <FormField label="Order date" htmlFor="o-date" error={errors.orderDate?.message} required>
            <Input id="o-date" type="date" invalid={!!errors.orderDate} {...register('orderDate')} />
          </FormField>
          <FormField label="Status" error={errors.status?.message} required>
            <Controller
              control={control}
              name="status"
              render={({ field }) => (
                <Select value={field.value} onChange={field.onChange} options={orderStatusOptions} />
              )}
            />
          </FormField>
        </div>

        <div className="border-t border-slate-100 pt-4">
          <div className="mb-2 flex items-center justify-between">
            <p className="text-sm font-semibold text-slate-700">Line items</p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              leftIcon={<PlusIcon className="h-4 w-4" />}
              onClick={() => append({ cashewTypeId: 0, quantityKg: '', pricePerKg: '' })}
            >
              Add item
            </Button>
          </div>
          {typeof errors.items?.message === 'string' && (
            <p className="mb-2 text-xs text-red-600">{errors.items.message}</p>
          )}
          <div className="space-y-3">
            {fields.map((field, index) => {
              const selectedType = watchedItems?.[index]?.cashewTypeId ?? 0;
              const available = selectedType ? availableByType.get(selectedType) ?? 0 : null;
              return (
                <div key={field.id} className="flex items-start gap-2">
                  <FormField
                    label={index === 0 ? 'Cashew type' : undefined}
                    error={errors.items?.[index]?.cashewTypeId?.message}
                    hint={available != null ? `Available: ${formatKg(available)}` : undefined}
                    className="flex-1"
                  >
                    <Controller
                      control={control}
                      name={`items.${index}.cashewTypeId` as const}
                      render={({ field: f }) => (
                        <Select
                          value={f.value || null}
                          onChange={f.onChange}
                          options={cashewOptions}
                          placeholder="Select…"
                          invalid={!!errors.items?.[index]?.cashewTypeId}
                        />
                      )}
                    />
                  </FormField>
                  <FormField
                    label={index === 0 ? 'Quantity (kg)' : undefined}
                    error={errors.items?.[index]?.quantityKg?.message}
                    className="w-32"
                  >
                    <Input
                      type="number"
                      step="0.01"
                      min="0"
                      inputMode="decimal"
                      invalid={!!errors.items?.[index]?.quantityKg}
                      {...register(`items.${index}.quantityKg` as const)}
                    />
                  </FormField>
                  <FormField
                    label={index === 0 ? 'Price/kg' : undefined}
                    error={errors.items?.[index]?.pricePerKg?.message}
                    className="w-32"
                  >
                    <Input
                      type="number"
                      step="0.01"
                      min="0"
                      inputMode="decimal"
                      invalid={!!errors.items?.[index]?.pricePerKg}
                      {...register(`items.${index}.pricePerKg` as const)}
                    />
                  </FormField>
                  <button
                    type="button"
                    onClick={() => remove(index)}
                    aria-label="Remove item"
                    disabled={fields.length === 1}
                    className={
                      'rounded p-2 text-slate-400 transition hover:bg-slate-100 hover:text-red-500 disabled:opacity-30 ' +
                      (index === 0 ? 'mt-6' : '')
                    }
                  >
                    <TrashIcon className="h-4 w-4" />
                  </button>
                </div>
              );
            })}
          </div>
        </div>

        <FormField label="Notes" htmlFor="o-notes" error={errors.notes?.message}>
          <Textarea id="o-notes" invalid={!!errors.notes} {...register('notes')} />
        </FormField>
      </form>
    </Modal>
  );
}
