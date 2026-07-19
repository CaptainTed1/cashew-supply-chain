import { useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { NoSymbolIcon, PencilSquareIcon, PlusIcon } from '@heroicons/react/20/solid';
import { BuildingStorefrontIcon } from '@heroicons/react/24/outline';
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
import { useDeactivateSupplier, useSuppliers } from '../api';
import type { SupplierResponse } from '../types';
import { SupplierFormModal } from '../components/SupplierFormModal';

type StatusFilter = 'all' | 'active' | 'inactive';

const statusOptions = [
  { value: 'all' as const, label: 'All suppliers' },
  { value: 'active' as const, label: 'Active only' },
  { value: 'inactive' as const, label: 'Inactive only' },
];

export function SuppliersPage() {
  const navigate = useNavigate();
  const { data: suppliers = [], isLoading } = useSuppliers();
  const deactivateMutation = useDeactivateSupplier();

  const [status, setStatus] = useState<StatusFilter>('all');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<SupplierResponse | null>(null);
  const [toDeactivate, setToDeactivate] = useState<SupplierResponse | null>(null);

  const rows = useMemo(() => {
    if (status === 'all') return suppliers;
    const wantActive = status === 'active';
    return suppliers.filter((s) => s.active === wantActive);
  }, [suppliers, status]);

  function openCreate() {
    setEditing(null);
    setModalOpen(true);
  }

  function openEdit(row: SupplierResponse) {
    setEditing(row);
    setModalOpen(true);
  }

  async function handleDeactivate() {
    if (!toDeactivate) return;
    try {
      await deactivateMutation.mutateAsync(toDeactivate.id);
      toast.success('Supplier deactivated');
      setToDeactivate(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const columns: Column<SupplierResponse>[] = [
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
        title="Suppliers"
        description="Manage your cashew suppliers and the types they provide."
        actions={
          <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
            New supplier
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={rows}
        rowKey={(row) => row.id}
        isLoading={isLoading}
        searchPlaceholder="Search suppliers…"
        onRowClick={(row) => navigate(`/suppliers/${row.id}`)}
        toolbar={
          <Select
            value={status}
            onChange={setStatus}
            options={statusOptions}
            className="w-44"
          />
        }
        emptyState={
          <EmptyState
            title="No suppliers found"
            description="Add a supplier to start recording purchases."
            icon={<BuildingStorefrontIcon className="h-10 w-10" />}
            action={
              <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
                New supplier
              </Button>
            }
            className="border-0 shadow-none"
          />
        }
      />

      <SupplierFormModal open={modalOpen} onClose={() => setModalOpen(false)} existing={editing} />

      <ConfirmDialog
        open={!!toDeactivate}
        onClose={() => setToDeactivate(null)}
        onConfirm={handleDeactivate}
        title="Deactivate supplier"
        message={
          toDeactivate
            ? `Deactivate “${toDeactivate.name}”? They will be hidden from active lists but their batches are kept.`
            : ''
        }
        confirmLabel="Deactivate"
        variant="danger"
        loading={deactivateMutation.isPending}
      />
    </div>
  );
}
