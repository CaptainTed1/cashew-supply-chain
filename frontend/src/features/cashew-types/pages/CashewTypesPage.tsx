import { useState } from 'react';
import { PencilSquareIcon, PlusIcon, TagIcon } from '@heroicons/react/20/solid';
import { PageHeader } from '@/components/PageHeader';
import { Button } from '@/components/Button';
import { Badge } from '@/components/Badge';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { useCashewTypes } from '../api';
import type { CashewTypeResponse } from '../types';
import { CashewTypeFormModal } from '../components/CashewTypeFormModal';

export function CashewTypesPage() {
  const { data: cashewTypes = [], isLoading } = useCashewTypes();
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState<CashewTypeResponse | null>(null);

  function openCreate() {
    setEditing(null);
    setModalOpen(true);
  }

  function openEdit(row: CashewTypeResponse) {
    setEditing(row);
    setModalOpen(true);
  }

  const columns: Column<CashewTypeResponse>[] = [
    {
      id: 'name',
      header: 'Name',
      value: (row) => row.name,
      render: (row) => <span className="font-medium text-slate-900">{row.name}</span>,
    },
    {
      id: 'description',
      header: 'Description',
      value: (row) => row.description,
      render: (row) => row.description || <span className="text-slate-400">—</span>,
    },
    {
      id: 'defaultType',
      header: 'Default',
      value: (row) => row.defaultType,
      align: 'center',
      render: (row) =>
        row.defaultType ? <Badge variant="info">Default</Badge> : <span className="text-slate-400">—</span>,
    },
    {
      id: 'actions',
      header: '',
      align: 'right',
      render: (row) => (
        <Button variant="ghost" size="sm" leftIcon={<PencilSquareIcon className="h-4 w-4" />} onClick={() => openEdit(row)}>
          Edit
        </Button>
      ),
    },
  ];

  return (
    <div>
      <PageHeader
        title="Cashew Types"
        description="Grades and varieties of cashew you track."
        actions={
          <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
            New cashew type
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={cashewTypes}
        rowKey={(row) => row.id}
        isLoading={isLoading}
        searchPlaceholder="Search cashew types…"
        emptyState={
          <EmptyState
            title="No cashew types yet"
            description="Create your first cashew type to start mapping suppliers and batches."
            icon={<TagIcon className="h-10 w-10" />}
            action={
              <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={openCreate}>
                New cashew type
              </Button>
            }
            className="border-0 shadow-none"
          />
        }
      />

      <CashewTypeFormModal open={modalOpen} onClose={() => setModalOpen(false)} existing={editing} />
    </div>
  );
}
