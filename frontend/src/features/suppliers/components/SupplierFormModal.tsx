import { useEffect } from 'react';
import { useFieldArray, useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { PlusIcon, TrashIcon } from '@heroicons/react/20/solid';
import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Textarea } from '@/components/Textarea';
import { toast } from '@/components/toast/toastStore';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage } from '@/types/api';
import { useCreateSupplier, useUpdateSupplier } from '../api';
import type { Contact, SupplierRequest, SupplierResponse } from '../types';

const contactSchema = z.object({
  name: z.string().min(1, 'Contact name is required').max(100, 'Must be at most 100 characters'),
  phone: z
    .string()
    .regex(/^$|^[0-9+\-() ]{7,20}$/, 'Enter a valid contact number')
    .optional()
    .or(z.literal('')),
});

const schema = z.object({
  name: z.string().min(1, 'Supplier name is required').max(120, 'Must be at most 120 characters'),
  address: z.string().max(255, 'Must be at most 255 characters').optional().or(z.literal('')),
  city: z.string().max(80, 'Must be at most 80 characters').optional().or(z.literal('')),
  state: z.string().max(80, 'Must be at most 80 characters').optional().or(z.literal('')),
  pincode: z
    .string()
    .regex(/^(\d{6})?$/, 'Pincode must be 6 digits')
    .optional()
    .or(z.literal('')),
  email: z
    .string()
    .max(100, 'Must be at most 100 characters')
    .email('Enter a valid email')
    .optional()
    .or(z.literal('')),
  contacts: z.array(contactSchema),
});

type FormValues = z.infer<typeof schema>;

const emptyValues: FormValues = {
  name: '',
  address: '',
  city: '',
  state: '',
  pincode: '',
  email: '',
  contacts: [],
};

interface Props {
  open: boolean;
  onClose: () => void;
  existing?: SupplierResponse | null;
}

function clean(value?: string): string | undefined {
  const trimmed = value?.trim();
  return trimmed ? trimmed : undefined;
}

export function SupplierFormModal({ open, onClose, existing }: Props) {
  const isEdit = !!existing;
  const createMutation = useCreateSupplier();
  const updateMutation = useUpdateSupplier();

  const {
    register,
    control,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: emptyValues });

  const { fields, append, remove } = useFieldArray({ control, name: 'contacts' });

  useEffect(() => {
    if (!open) return;
    // The response has no `pincode`, so it always resets blank on edit (write-only field).
    reset({
      name: existing?.name ?? '',
      address: existing?.address ?? '',
      city: existing?.city ?? '',
      state: existing?.state ?? '',
      pincode: '',
      email: existing?.email ?? '',
      contacts:
        existing?.contacts?.map((c) => ({ name: c.name, phone: c.phone ?? '' })) ?? [],
    });
  }, [open, existing, reset]);

  async function onSubmit(values: FormValues) {
    const contacts: Contact[] = values.contacts.map((c) => ({
      name: c.name.trim(),
      phone: clean(c.phone),
    }));
    // Omit empty scalar fields so a PATCH-style update never clobbers existing values with "".
    const body: SupplierRequest = {
      name: values.name.trim(),
      address: clean(values.address),
      city: clean(values.city),
      state: clean(values.state),
      pincode: clean(values.pincode),
      email: clean(values.email),
      contacts,
    };
    try {
      if (isEdit && existing) {
        await updateMutation.mutateAsync({ id: existing.id, body });
        toast.success('Supplier updated');
      } else {
        await createMutation.mutateAsync(body);
        toast.success('Supplier created');
      }
      onClose();
    } catch (err) {
      if (!applyApiFieldErrors(err, setError)) {
        toast.error(getErrorMessage(err));
      }
    }
  }

  return (
    <Modal
      open={open}
      onClose={onClose}
      size="lg"
      title={isEdit ? 'Edit supplier' : 'New supplier'}
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="supplier-form" loading={isSubmitting}>
            {isEdit ? 'Save changes' : 'Create'}
          </Button>
        </>
      }
    >
      <form id="supplier-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <FormField label="Name" htmlFor="s-name" error={errors.name?.message} required>
          <Input id="s-name" invalid={!!errors.name} {...register('name')} />
        </FormField>

        <FormField label="Email" htmlFor="s-email" error={errors.email?.message}>
          <Input id="s-email" type="email" invalid={!!errors.email} {...register('email')} />
        </FormField>

        <FormField label="Address" htmlFor="s-address" error={errors.address?.message}>
          <Textarea id="s-address" rows={2} invalid={!!errors.address} {...register('address')} />
        </FormField>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <FormField label="City" htmlFor="s-city" error={errors.city?.message}>
            <Input id="s-city" invalid={!!errors.city} {...register('city')} />
          </FormField>
          <FormField label="State" htmlFor="s-state" error={errors.state?.message}>
            <Input id="s-state" invalid={!!errors.state} {...register('state')} />
          </FormField>
          <FormField
            label="Pincode"
            htmlFor="s-pincode"
            error={errors.pincode?.message}
            hint={isEdit ? 'Not shown after save' : '6 digits'}
          >
            <Input id="s-pincode" inputMode="numeric" invalid={!!errors.pincode} {...register('pincode')} />
          </FormField>
        </div>

        <div className="border-t border-slate-100 pt-4">
          <div className="mb-2 flex items-center justify-between">
            <p className="text-sm font-semibold text-slate-700">Contact persons</p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              leftIcon={<PlusIcon className="h-4 w-4" />}
              onClick={() => append({ name: '', phone: '' })}
            >
              Add contact
            </Button>
          </div>
          {fields.length === 0 && (
            <p className="text-sm text-slate-500">No contacts added.</p>
          )}
          <div className="space-y-3">
            {fields.map((field, index) => (
              <div key={field.id} className="flex items-start gap-2">
                <FormField
                  label={index === 0 ? 'Name' : undefined}
                  error={errors.contacts?.[index]?.name?.message}
                  className="flex-1"
                >
                  <Input
                    invalid={!!errors.contacts?.[index]?.name}
                    placeholder="Contact name"
                    {...register(`contacts.${index}.name` as const)}
                  />
                </FormField>
                <FormField
                  label={index === 0 ? 'Phone' : undefined}
                  error={errors.contacts?.[index]?.phone?.message}
                  className="flex-1"
                >
                  <Input
                    invalid={!!errors.contacts?.[index]?.phone}
                    placeholder="Phone"
                    {...register(`contacts.${index}.phone` as const)}
                  />
                </FormField>
                <button
                  type="button"
                  onClick={() => remove(index)}
                  aria-label="Remove contact"
                  className={
                    'rounded p-2 text-slate-400 transition hover:bg-slate-100 hover:text-red-500 ' +
                    (index === 0 ? 'mt-6' : '')
                  }
                >
                  <TrashIcon className="h-4 w-4" />
                </button>
              </div>
            ))}
          </div>
        </div>
      </form>
    </Modal>
  );
}
