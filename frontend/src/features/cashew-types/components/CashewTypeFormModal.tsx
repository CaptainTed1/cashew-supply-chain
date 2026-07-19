import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Modal } from '@/components/Modal';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Textarea } from '@/components/Textarea';
import { toast } from '@/components/toast/toastStore';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage } from '@/types/api';
import { useCreateCashewType, useUpdateCashewType } from '../api';
import type { CashewTypeResponse } from '../types';

const schema = z.object({
  name: z.string().min(1, 'Name is required').max(100, 'Must be at most 100 characters'),
  description: z
    .string()
    .max(500, 'Must be at most 500 characters')
    .optional()
    .or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

interface Props {
  open: boolean;
  onClose: () => void;
  existing?: CashewTypeResponse | null;
}

export function CashewTypeFormModal({ open, onClose, existing }: Props) {
  const isEdit = !!existing;
  const createMutation = useCreateCashewType();
  const updateMutation = useUpdateCashewType();

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  useEffect(() => {
    if (open) {
      reset({ name: existing?.name ?? '', description: existing?.description ?? '' });
    }
  }, [open, existing, reset]);

  async function onSubmit(values: FormValues) {
    const body = {
      name: values.name.trim(),
      description: values.description?.trim() ? values.description.trim() : undefined,
    };
    try {
      if (isEdit && existing) {
        await updateMutation.mutateAsync({ id: existing.id, body });
        toast.success('Cashew type updated');
      } else {
        await createMutation.mutateAsync(body);
        toast.success('Cashew type created');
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
      title={isEdit ? 'Edit cashew type' : 'New cashew type'}
      footer={
        <>
          <Button variant="outline" onClick={onClose} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button type="submit" form="cashew-type-form" loading={isSubmitting}>
            {isEdit ? 'Save changes' : 'Create'}
          </Button>
        </>
      }
    >
      <form id="cashew-type-form" onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <FormField label="Name" htmlFor="ct-name" error={errors.name?.message} required>
          <Input id="ct-name" invalid={!!errors.name} {...register('name')} />
        </FormField>
        <FormField label="Description" htmlFor="ct-description" error={errors.description?.message}>
          <Textarea id="ct-description" invalid={!!errors.description} {...register('description')} />
        </FormField>
      </form>
    </Modal>
  );
}
