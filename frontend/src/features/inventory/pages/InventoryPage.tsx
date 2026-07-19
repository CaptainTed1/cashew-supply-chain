import { useState } from 'react';
import type { ReactNode } from 'react';
import { ArchiveBoxIcon } from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { cn } from '@/lib/cn';
import { formatKg } from '@/lib/format';
import {
  useCurrentInventory,
  useInventoryByCashewType,
  useIncomingInventory,
  useOutgoingInventory,
} from '../api';
import type { InventoryView } from '../types';

type Tab = 'supplier' | 'cashew' | 'incoming' | 'outgoing';

function TabButton({
  active,
  onClick,
  children,
}: {
  active: boolean;
  onClick: () => void;
  children: ReactNode;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={cn(
        'rounded-md px-3 py-1.5 font-medium transition',
        active ? 'bg-amber-600 text-white' : 'text-slate-600 hover:bg-slate-100',
      )}
    >
      {children}
    </button>
  );
}

const tabDescriptions: Record<Tab, string> = {
  supplier:
    'On-hand stock by supplier (received batches only). Not reduced by customer orders — see “Available” for net available.',
  cashew:
    'Net available per cashew type (received stock − quantities on in-transit/delivered customer orders).',
  incoming: 'Incoming stock not yet in inventory: batches that are ordered or in transit.',
  outgoing: 'Outgoing stock leaving via in-transit and delivered customer orders, by cashew type.',
};

export function InventoryPage() {
  const [tab, setTab] = useState<Tab>('supplier');
  const bySupplier = useCurrentInventory();
  const byCashew = useInventoryByCashewType();
  const incoming = useIncomingInventory();
  const outgoing = useOutgoingInventory();

  const active =
    tab === 'supplier'
      ? bySupplier
      : tab === 'cashew'
        ? byCashew
        : tab === 'incoming'
          ? incoming
          : outgoing;
  const rows = active.data ?? [];
  const total = rows.reduce((sum, r) => sum + (r.totalQuantityKg ?? 0), 0);

  // Supplier + cashew breakdown for views that track where stock comes from.
  const supplierColumns: Column<InventoryView>[] = [
    {
      id: 'supplierName',
      header: 'Supplier',
      value: (r) => r.supplierName,
      render: (r) => r.supplierName || '—',
    },
    { id: 'cashewName', header: 'Cashew type', value: (r) => r.cashewName },
    {
      id: 'totalQuantityKg',
      header: 'Total quantity',
      align: 'right',
      value: (r) => r.totalQuantityKg,
      render: (r) => formatKg(r.totalQuantityKg),
    },
  ];

  const cashewColumns: Column<InventoryView>[] = [
    { id: 'cashewName', header: 'Cashew type', value: (r) => r.cashewName },
    {
      id: 'totalQuantityKg',
      header: 'Total quantity',
      align: 'right',
      value: (r) => r.totalQuantityKg,
      render: (r) => formatKg(r.totalQuantityKg),
    },
  ];

  const showsSupplier = tab === 'supplier' || tab === 'incoming';
  const totalLabel = tab === 'outgoing' ? 'Total outgoing' : 'Total stock';

  return (
    <div>
      <PageHeader
        title="Inventory"
        description="On-hand stock is received batches minus quantities on fulfilled customer orders."
      />

      <p className="mb-4 text-sm text-slate-500">{tabDescriptions[tab]}</p>

      <div className="mb-4 inline-flex rounded-lg border border-slate-200 bg-white p-1 text-sm">
        <TabButton active={tab === 'supplier'} onClick={() => setTab('supplier')}>
          By supplier
        </TabButton>
        <TabButton active={tab === 'cashew'} onClick={() => setTab('cashew')}>
          Available
        </TabButton>
        <TabButton active={tab === 'incoming'} onClick={() => setTab('incoming')}>
          Incoming
        </TabButton>
        <TabButton active={tab === 'outgoing'} onClick={() => setTab('outgoing')}>
          Outgoing
        </TabButton>
      </div>

      <DataTable
        columns={showsSupplier ? supplierColumns : cashewColumns}
        rows={rows}
        rowKey={(r) => `${r.supplierName ?? 'all'}-${r.cashewCode}`}
        isLoading={active.isLoading}
        searchPlaceholder="Search inventory…"
        emptyState={
          <EmptyState
            title="Nothing here yet"
            description={
              tab === 'outgoing'
                ? 'Outgoing stock appears once orders move to in transit or delivered.'
                : tab === 'incoming'
                  ? 'Incoming stock appears once you record ordered or in-transit batches.'
                  : 'Inventory appears once you receive purchase batches.'
            }
            icon={<ArchiveBoxIcon className="h-10 w-10" />}
            className="border-0 shadow-none"
          />
        }
      />

      {rows.length > 0 && (
        <p className="mt-3 text-right text-sm text-slate-500">
          {totalLabel}: <span className="font-semibold text-slate-800">{formatKg(total)}</span>
        </p>
      )}
    </div>
  );
}
