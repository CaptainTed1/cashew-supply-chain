import { useState } from 'react';
import { TrashIcon } from '@heroicons/react/20/solid';
import { UsersIcon } from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { Badge } from '@/components/Badge';
import { Button } from '@/components/Button';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { ConfirmDialog } from '@/components/ConfirmDialog';
import { toast } from '@/components/toast/toastStore';
import { getErrorMessage } from '@/types/api';
import { useAuth } from '@/auth/useAuth';
import type { UserResponse } from '@/features/auth/types';
import { useAllUsers, useDeleteUser } from '../api';

export function UsersAdminPage() {
  const { user } = useAuth();
  const { data: users = [], isLoading } = useAllUsers();
  const deleteMutation = useDeleteUser();
  const [toDelete, setToDelete] = useState<UserResponse | null>(null);

  async function handleDelete() {
    if (!toDelete) return;
    try {
      await deleteMutation.mutateAsync(toDelete.id);
      toast.success('User deleted');
      setToDelete(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const columns: Column<UserResponse>[] = [
    {
      id: 'username',
      header: 'Username',
      value: (r) => r.username,
      render: (r) => <span className="font-medium text-slate-900">{r.username}</span>,
    },
    { id: 'fullName', header: 'Full name', value: (r) => r.fullName, render: (r) => r.fullName || '—' },
    { id: 'email', header: 'Email', value: (r) => r.email, render: (r) => r.email || '—' },
    {
      id: 'role',
      header: 'Role',
      value: (r) => r.role,
      render: (r) => <Badge variant={r.role === 'ADMIN' ? 'info' : 'neutral'}>{r.role}</Badge>,
    },
    {
      id: 'active',
      header: 'Status',
      value: (r) => (r.active ? 'Active' : 'Inactive'),
      render: (r) =>
        r.active ? <Badge variant="success">Active</Badge> : <Badge variant="neutral">Inactive</Badge>,
    },
    {
      id: 'actions',
      header: '',
      align: 'right',
      render: (r) => (
        <Button
          variant="ghost"
          size="sm"
          disabled={r.id === user?.id}
          leftIcon={<TrashIcon className="h-4 w-4 text-red-500" />}
          onClick={() => setToDelete(r)}
        >
          {r.id === user?.id ? 'You' : 'Delete'}
        </Button>
      ),
    },
  ];

  return (
    <div>
      <PageHeader title="Users" description="Manage application users (admin only)." />
      <DataTable
        columns={columns}
        rows={users}
        rowKey={(r) => r.id}
        isLoading={isLoading}
        searchPlaceholder="Search users…"
        emptyState={
          <EmptyState title="No users" icon={<UsersIcon className="h-10 w-10" />} className="border-0 shadow-none" />
        }
      />
      <ConfirmDialog
        open={!!toDelete}
        onClose={() => setToDelete(null)}
        onConfirm={handleDelete}
        title="Delete user"
        message={
          toDelete ? `Permanently delete “${toDelete.username}”? This cannot be undone.` : ''
        }
        confirmLabel="Delete"
        variant="danger"
        loading={deleteMutation.isPending}
      />
    </div>
  );
}
