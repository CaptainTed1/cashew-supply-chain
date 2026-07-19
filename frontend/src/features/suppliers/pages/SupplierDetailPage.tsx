import { useState } from 'react';
import type { ReactNode } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { ArrowLeftIcon, NoSymbolIcon, PencilSquareIcon } from '@heroicons/react/20/solid';
import { Card } from '@/components/Card';
import { Button } from '@/components/Button';
import { Badge } from '@/components/Badge';
import { Spinner } from '@/components/Spinner';
import { EmptyState } from '@/components/EmptyState';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { ConfirmDialog } from '@/components/ConfirmDialog';
import { toast } from '@/components/toast/toastStore';
import { getErrorMessage } from '@/types/api';
import { formatCurrency, formatDate, formatKg } from '@/lib/format';
import { useSupplierBatches } from '@/features/purchase-batches/api';
import { StatusBadge } from '@/features/purchase-batches/components/StatusBadge';
import type { PurchaseBatchResponse } from '@/features/purchase-batches/types';
import { useDeactivateSupplier, useSupplier } from '../api';
import { SupplierFormModal } from '../components/SupplierFormModal';
import { SupplierCashewTypesPanel } from '../components/SupplierCashewTypesPanel';

export function SupplierDetailPage() {
  const { id } = useParams();
  const supplierId = Number(id);
  const navigate = useNavigate();

  const { data: supplier, isLoading, isError } = useSupplier(supplierId);
  const { data: batches = [], isLoading: batchesLoading } = useSupplierBatches(supplierId);
  const deactivateMutation = useDeactivateSupplier();

  const [editOpen, setEditOpen] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);

  if (isLoading) {
    return (
      <div className="flex justify-center py-20">
        <Spinner className="text-amber-500" size={32} />
      </div>
    );
  }

  if (isError || !supplier) {
    return (
      <EmptyState
        title="Supplier not found"
        description="It may have been removed or you don't have access."
        action={<Button onClick={() => navigate('/suppliers')}>Back to suppliers</Button>}
      />
    );
  }

  async function handleDeactivate() {
    if (!supplier) return;
    try {
      await deactivateMutation.mutateAsync(supplier.id);
      toast.success('Supplier deactivated');
      setConfirmOpen(false);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const contacts = supplier.contacts ?? [];
  const info: { label: string; value: ReactNode }[] = [
    {
      label: 'Contacts',
      value:
        contacts.length > 0 ? (
          <ul className="space-y-0.5">
            {contacts.map((c, i) => (
              <li key={i}>
                {c.name}
                {c.phone ? <span className="text-slate-500"> · {c.phone}</span> : null}
              </li>
            ))}
          </ul>
        ) : (
          '—'
        ),
    },
    { label: 'Email', value: supplier.email || '—' },
    { label: 'Address', value: supplier.address || '—' },
    { label: 'City', value: supplier.city || '—' },
    { label: 'State', value: supplier.state || '—' },
  ];

  const batchColumns: Column<PurchaseBatchResponse>[] = [
    {
      id: 'batchCode',
      header: 'Batch',
      value: (r) => r.batchCode,
      render: (r) => <span className="font-medium text-slate-900">{r.batchCode}</span>,
    },
    { id: 'cashewName', header: 'Cashew', value: (r) => r.cashewName },
    {
      id: 'quantityKg',
      header: 'Quantity',
      align: 'right',
      value: (r) => r.quantityKg,
      render: (r) => formatKg(r.quantityKg),
    },
    {
      id: 'totalAmount',
      header: 'Total',
      align: 'right',
      value: (r) => r.totalAmount,
      render: (r) => formatCurrency(r.totalAmount),
    },
    {
      id: 'purchaseDate',
      header: 'Date',
      value: (r) => r.purchaseDate,
      render: (r) => formatDate(r.purchaseDate),
    },
    { id: 'status', header: 'Status', value: (r) => r.status, render: (r) => <StatusBadge status={r.status} /> },
  ];

  return (
    <div className="space-y-6">
      <div>
        <Link
          to="/suppliers"
          className="mb-3 inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-700"
        >
          <ArrowLeftIcon className="h-4 w-4" /> Back to suppliers
        </Link>
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900">{supplier.name}</h1>
            {supplier.active ? (
              <Badge variant="success">Active</Badge>
            ) : (
              <Badge variant="neutral">Inactive</Badge>
            )}
          </div>
          <div className="flex gap-2">
            <Button
              variant="outline"
              leftIcon={<PencilSquareIcon className="h-4 w-4" />}
              onClick={() => setEditOpen(true)}
            >
              Edit
            </Button>
            {supplier.active && (
              <Button
                variant="danger"
                leftIcon={<NoSymbolIcon className="h-4 w-4" />}
                onClick={() => setConfirmOpen(true)}
              >
                Deactivate
              </Button>
            )}
          </div>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6 lg:grid-cols-3">
        <Card className="p-5 lg:col-span-2">
          <h2 className="mb-4 text-base font-semibold text-slate-900">Details</h2>
          <dl className="grid grid-cols-1 gap-x-6 gap-y-4 sm:grid-cols-2">
            {info.map((item) => (
              <div key={item.label}>
                <dt className="text-xs font-medium uppercase tracking-wide text-slate-400">
                  {item.label}
                </dt>
                <dd className="mt-1 text-sm text-slate-800">{item.value}</dd>
              </div>
            ))}
          </dl>
        </Card>
        <SupplierCashewTypesPanel supplierId={supplier.id} />
      </div>

      <div>
        <h2 className="mb-3 text-base font-semibold text-slate-900">Purchase batches</h2>
        <DataTable
          columns={batchColumns}
          rows={batches}
          rowKey={(r) => r.id}
          isLoading={batchesLoading}
          searchable={false}
          emptyState={
            <EmptyState title="No batches for this supplier yet" className="border-0 shadow-none" />
          }
        />
      </div>

      <SupplierFormModal open={editOpen} onClose={() => setEditOpen(false)} existing={supplier} />
      <ConfirmDialog
        open={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        onConfirm={handleDeactivate}
        title="Deactivate supplier"
        message={`Deactivate “${supplier.name}”? They will be hidden from active lists.`}
        confirmLabel="Deactivate"
        variant="danger"
        loading={deactivateMutation.isPending}
      />
    </div>
  );
}
