import { useEffect } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { PageHeader } from '@/components/PageHeader';
import { Card } from '@/components/Card';
import { Button } from '@/components/Button';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Badge } from '@/components/Badge';
import { toast } from '@/components/toast/toastStore';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage } from '@/types/api';
import { useAuth } from '@/auth/useAuth';
import { useProfile, useUpdateProfile } from '../api';

const schema = z.object({
  fullName: z.string().min(1, 'Full name is required').max(100, 'Must be at most 100 characters'),
  email: z
    .string()
    .max(100, 'Must be at most 100 characters')
    .email('Enter a valid email')
    .optional()
    .or(z.literal('')),
});

type FormValues = z.infer<typeof schema>;

export function ProfilePage() {
  const { user, updateUser } = useAuth();
  const { data: profile } = useProfile();
  const updateMutation = useUpdateProfile();
  const current = profile ?? user;

  const {
    register,
    handleSubmit,
    reset,
    setError,
    formState: { errors, isSubmitting, isDirty },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: { fullName: '', email: '' } });

  useEffect(() => {
    if (current) reset({ fullName: current.fullName ?? '', email: current.email ?? '' });
  }, [current, reset]);

  async function onSubmit(values: FormValues) {
    try {
      const updated = await updateMutation.mutateAsync({
        fullName: values.fullName.trim(),
        email: values.email?.trim() ? values.email.trim() : undefined,
      });
      updateUser(updated);
      toast.success('Profile updated');
      reset({ fullName: updated.fullName ?? '', email: updated.email ?? '' });
    } catch (err) {
      if (!applyApiFieldErrors(err, setError)) toast.error(getErrorMessage(err));
    }
  }

  return (
    <div className="max-w-2xl">
      <PageHeader title="Profile" description="Manage your account details." />
      <Card className="p-6">
        <div className="mb-6 flex flex-wrap items-center gap-3">
          <div>
            <p className="text-sm text-slate-500">Username</p>
            <p className="font-medium text-slate-900">{current?.username}</p>
          </div>
          <Badge variant={current?.role === 'ADMIN' ? 'info' : 'neutral'}>{current?.role}</Badge>
          {current?.active === false && <Badge variant="danger">Inactive</Badge>}
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
          <FormField label="Full name" htmlFor="p-fullName" error={errors.fullName?.message} required>
            <Input id="p-fullName" invalid={!!errors.fullName} {...register('fullName')} />
          </FormField>
          <FormField label="Email" htmlFor="p-email" error={errors.email?.message}>
            <Input id="p-email" type="email" invalid={!!errors.email} {...register('email')} />
          </FormField>
          <div className="flex justify-end">
            <Button type="submit" loading={isSubmitting} disabled={!isDirty}>
              Save changes
            </Button>
          </div>
        </form>
      </Card>
    </div>
  );
}
