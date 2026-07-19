import { useMemo, useState } from 'react';
import { ClockIcon, PencilSquareIcon, PlusIcon } from '@heroicons/react/20/solid';
import { ClipboardDocumentListIcon } from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { Button } from '@/components/Button';
import { Select } from '@/components/Select';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { formatCurrency, formatDate, formatKg } from '@/lib/format';
import { useSuppliers } from '@/features/suppliers/api';
import { usePurchaseBatches } from '../api';
import type { PurchaseBatchResponse } from '../types';
import { StatusBadge } from '../components/StatusBadge';
import { batchStatusOptions } from '../constants';
import { PurchaseBatchFormModal } from '../components/PurchaseBatchFormModal';
import { BatchStatusModal } from '../components/BatchStatusModal';
import { BatchHistoryModal } from '../components/BatchHistoryModal';

export function PurchaseBatchesPage() {
  const { data: batches = [], isLoading } = usePurchaseBatches();
  const { data: suppliers = [] } = useSuppliers();

  const [supplierName, setSupplierName] = useState('');
  const [status, setStatus] = useState('');
  const [createOpen, setCreateOpen] = useState(false);
  const [editing, setEditing] = useState<PurchaseBatchResponse | null>(null);
  const [historyFor, setHistoryFor] = useState<PurchaseBatchResponse | null>(null);

  const supplierFilterOptions = useMemo(
    () => [{ value: '', label: 'All suppliers' }, ...suppliers.map((s) => ({ value: s.name, label: s.name }))],
    [suppliers],
  );
  const statusFilterOptions = useMemo(
    () => [{ value: '', label: 'All statuses' }, ...batchStatusOptions],
    [],
  );

  const rows = useMemo(
    () =>
      batches.filter(
        (b) => (!supplierName || b.supplierName === supplierName) && (!status || b.status === status),
      ),
    [batches, supplierName, status],
  );

  const columns: Column<PurchaseBatchResponse>[] = [
    {
      id: 'batchCode',
      header: 'Batch',
      value: (r) => r.batchCode,
      render: (r) => <span className="font-medium text-slate-900">{r.batchCode}</span>,
    },
    { id: 'supplierName', header: 'Supplier', value: (r) => r.supplierName },
    { id: 'cashewName', header: 'Cashew', value: (r) => r.cashewName },
    {
      id: 'quantityKg',
      header: 'Quantity',
      align: 'right',
      value: (r) => r.quantityKg,
      render: (r) => formatKg(r.quantityKg),
    },
    {
      id: 'pricePerKg',
      header: 'Price/kg',
      align: 'right',
      value: (r) => r.pricePerKg,
      render: (r) => formatCurrency(r.pricePerKg),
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
    {
      id: 'actions',
      header: '',
      align: 'right',
      render: (r) => (
        <div className="flex justify-end gap-1">
          <Button
            variant="ghost"
            size="sm"
            leftIcon={<ClockIcon className="h-4 w-4" />}
            onClick={() => setHistoryFor(r)}
          >
            History
          </Button>
          <Button
            variant="ghost"
            size="sm"
            leftIcon={<PencilSquareIcon className="h-4 w-4" />}
            onClick={() => setEditing(r)}
          >
            Update
          </Button>
        </div>
      ),
    },
  ];

  return (
    <div>
      <PageHeader
        title="Purchase Batches"
        description="Record purchases and move them through the delivery workflow."
        actions={
          <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={() => setCreateOpen(true)}>
            New batch
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={rows}
        rowKey={(r) => r.id}
        isLoading={isLoading}
        searchPlaceholder="Search batches…"
        toolbar={
          <>
            <Select value={supplierName} onChange={setSupplierName} options={supplierFilterOptions} className="w-44" />
            <Select value={status} onChange={setStatus} options={statusFilterOptions} className="w-40" />
          </>
        }
        emptyState={
          <EmptyState
            title="No purchase batches"
            description="Create a batch to start tracking inventory."
            icon={<ClipboardDocumentListIcon className="h-10 w-10" />}
            action={
              <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={() => setCreateOpen(true)}>
                New batch
              </Button>
            }
            className="border-0 shadow-none"
          />
        }
      />

      <PurchaseBatchFormModal open={createOpen} onClose={() => setCreateOpen(false)} />
      <BatchStatusModal open={!!editing} onClose={() => setEditing(null)} batch={editing} />
      <BatchHistoryModal open={!!historyFor} onClose={() => setHistoryFor(null)} batch={historyFor} />
    </div>
  );
}
