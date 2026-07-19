import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '@/auth/useAuth';
import { FormField } from '@/components/FormField';
import { Input } from '@/components/Input';
import { Button } from '@/components/Button';
import { applyApiFieldErrors } from '@/lib/formErrors';
import { getErrorMessage } from '@/types/api';
import { toast } from '@/components/toast/toastStore';
import { AuthShell } from '../components/AuthShell';

const schema = z.object({
  username: z
    .string()
    .min(3, 'Must be at least 3 characters')
    .max(50, 'Must be at most 50 characters'),
  password: z
    .string()
    .min(6, 'Must be at least 6 characters')
    .max(100, 'Must be at most 100 characters'),
  fullName: z.string().min(1, 'Full name is required').max(100, 'Must be at most 100 characters'),
  email: z
    .string()
    .max(100, 'Must be at most 100 characters')
    .email('Enter a valid email')
    .optional()
    .or(z.literal('')),
});

type RegisterForm = z.infer<typeof schema>;

export function RegisterPage() {
  const { register: registerAccount, login } = useAuth();
  const navigate = useNavigate();
  const [formError, setFormError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    setError,
    formState: { errors, isSubmitting },
  } = useForm<RegisterForm>({ resolver: zodResolver(schema) });

  async function onSubmit(values: RegisterForm) {
    setFormError(null);
    const email = values.email?.trim() ? values.email.trim() : undefined;
    try {
      await registerAccount({
        username: values.username,
        password: values.password,
        fullName: values.fullName,
        email,
      });
      toast.success('Account created — signing you in');
      await login({ username: values.username, password: values.password });
      navigate('/', { replace: true });
    } catch (err) {
      if (!applyApiFieldErrors(err, setError)) {
        setFormError(getErrorMessage(err, 'Unable to create account'));
      }
    }
  }

  return (
    <AuthShell
      title="Create account"
      subtitle="Get started with Cashew Management"
      footer={
        <>
          Already have an account?{' '}
          <Link to="/login" className="font-medium text-amber-700 hover:text-amber-800">
            Sign in
          </Link>
        </>
      }
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        {formError && (
          <div className="rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">{formError}</div>
        )}
        <FormField label="Full name" htmlFor="fullName" error={errors.fullName?.message} required>
          <Input id="fullName" autoComplete="name" invalid={!!errors.fullName} {...register('fullName')} />
        </FormField>
        <FormField label="Username" htmlFor="username" error={errors.username?.message} required>
          <Input id="username" autoComplete="username" invalid={!!errors.username} {...register('username')} />
        </FormField>
        <FormField
          label="Email"
          htmlFor="email"
          error={errors.email?.message}
          hint="Optional"
        >
          <Input id="email" type="email" autoComplete="email" invalid={!!errors.email} {...register('email')} />
        </FormField>
        <FormField label="Password" htmlFor="password" error={errors.password?.message} required>
          <Input
            id="password"
            type="password"
            autoComplete="new-password"
            invalid={!!errors.password}
            {...register('password')}
          />
        </FormField>
        <Button type="submit" className="w-full" loading={isSubmitting}>
          Create account
        </Button>
      </form>
    </AuthShell>
  );
}
