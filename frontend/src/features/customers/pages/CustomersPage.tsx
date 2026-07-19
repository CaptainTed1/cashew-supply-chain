import { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { NoSymbolIcon, PencilSquareIcon, PlusIcon } from '@heroicons/react/20/solid';
import { UserGroupIcon } from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { Button } from '@/components/Button';
import { Badge } from '@/components/Badge';
import { Select } from '@/components/Select';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { ConfirmDialog } from '@/components/ConfirmDialog';
import { toast } from '@/components/toast/toastStore';
import { getErrorMessage } from '@/types/api';
import { useCustomers, useDeactivateCustomer } from '../api';
import type { CustomerResponse } from '../types';
import { CustomerFormModal } from '../components/CustomerFormModal';

type StatusFilter = 'all' | 'active' | 'inactive';

const statusOptions = [
  { value: 'all' as const, label: 'All customers' },
  { value: 'active' as const, label: 'Active only' },
  { value: 'inactive' as const, label: 'Inactive only' },
];

export function CustomersPage() {
  const navigate = useNavigate();
  const { data: customers = [], isLoading } = useCustomers();
  const deactivateMutation = useDeactivateCustomer();

  const [status, setStatus] = useState<StatusFilter>('all');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<CustomerResponse | null>(null);
  const [toDeactivate, setToDeactivate] = useState<CustomerResponse | null>(null);

  const rows = useMemo(() => {
    if (status === 'all') return customers;
    const wantActive = status === 'active';
    return customers.filter((c) => c.active === wantActive);
  }, [customers, status]);

  function openCreate() {
    setEditing(null);
    setModalOpen(true);
  }

  function openEdit(row: CustomerResponse) {
    setEditing(row);
    setModalOpen(true);
  }

  async function handleDeactivate() {
    if (!toDeactivate) return;
    try {
      await deactivateMutation.mutateAsync(toDeactivate.id);
      toast.success('Customer deactivated');
      setToDeactivate(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const columns: Column<CustomerResponse>[] = [
    {
      id: 'name',
      header: 'Name',
      value: (row) => row.name,
      render: (row) => <span className="font-medium text-slate-900">{row.name}</span>,
    },
    { id: 'city', header: 'City', value: (row) => row.city, render: (row) => row.city || '—' },
    {
      id: 'contact',
      header: 'Contact',
      value: (row) => row.contacts[0]?.name ?? null,
      render: (row) => {
        const first = row.contacts[0];
        if (!first) return '—';
        const extra = row.contacts.length - 1;
        return (
          <span>
            {first.name}
            {extra > 0 && <span className="text-slate-400"> +{extra} more</span>}
          </span>
        );
      },
    },
    {
      id: 'phone',
      header: 'Phone',
      value: (row) => row.contacts[0]?.phone ?? null,
      render: (row) => row.contacts[0]?.phone || '—',
    },
    {
      id: 'status',
      header: 'Status',
      value: (row) => (row.active ? 'Active' : 'Inactive'),
      render: (row) =>
        row.active ? <Badge variant="success">Active</Badge> : <Badge variant="neutral">Inactive</Badge>,
    },
    {
      id: 'actions',
      header: '',
      align: 'right',
      render: (row) => (
        <div className="flex justify-end gap-1" onClick={(e) => e.stopPropagation()}>
          <Button
            variant="ghost"
            size="sm"
            leftIcon={<PencilSquareIcon className="h-4 w-4" />}
            onClick={() => openEdit(row)}
          >
            Edit
          </Button>
          {row.active && (
            <Button
              variant="ghost"
              size="sm"
              leftIcon={<NoSymbolIcon className="h-4 w-4 text-red-500" />}
              onClick={() => setToDeactivate(row)}
            >
              Deactivate
            </Button>
          )}
        </div>
      ),
    },
  ];

  return (
    <div>
      <PageHeader
        title="Customers"
        description="Manage customers you assign cashews to from inventory."
        actions={
          <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
            New customer
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={rows}
        rowKey={(row) => row.id}
        isLoading={isLoading}
        searchPlaceholder="Search customers…"
        onRowClick={(row) => navigate(`/customers/${row.id}`)}
        toolbar={<Select value={status} onChange={setStatus} options={statusOptions} className="w-44" />}
        emptyState={
          <EmptyState
            title="No customers found"
            description="Add a customer to start assigning cashews."
            icon={<UserGroupIcon className="h-10 w-10" />}
            action={
              <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
                New customer
              </Button>
            }
            className="border-0 shadow-none"
          />
        }
      />

      <CustomerFormModal open={modalOpen} onClose={() => setModalOpen(false)} existing={editing} />

      <ConfirmDialog
        open={!!toDeactivate}
        onClose={() => setToDeactivate(null)}
        onConfirm={handleDeactivate}
        title="Deactivate customer"
        message={
          toDeactivate
            ? `Deactivate “${toDeactivate.name}”? They will be hidden from active lists but their orders are kept.`
            : ''
        }
        confirmLabel="Deactivate"
        variant="danger"
        loading={deactivateMutation.isPending}
      />
    </div>
  );
}
