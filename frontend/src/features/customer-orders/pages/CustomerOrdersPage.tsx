import { useMemo, useState } from 'react';
import { ClockIcon, PencilSquareIcon, PlusIcon } from '@heroicons/react/20/solid';
import { ClipboardDocumentListIcon } from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { Button } from '@/components/Button';
import { Select } from '@/components/Select';
import { DataTable } from '@/components/DataTable';
import type { Column } from '@/components/DataTable';
import { EmptyState } from '@/components/EmptyState';
import { formatCurrency, formatDate } from '@/lib/format';
import { useCustomers } from '@/features/customers/api';
import { useCustomerOrders } from '../api';
import type { CustomerOrderResponse } from '../types';
import { orderStatusOptions } from '../constants';
import { OrderStatusBadge } from '../components/OrderStatusBadge';
import { CustomerOrderFormModal } from '../components/CustomerOrderFormModal';
import { OrderStatusModal } from '../components/OrderStatusModal';
import { OrderHistoryModal } from '../components/OrderHistoryModal';

function itemsSummary(order: CustomerOrderResponse): string {
  if (order.items.length === 0) return '—';
  const first = order.items[0];
  const extra = order.items.length - 1;
  return `${first.cashewName}${extra > 0 ? ` +${extra} more` : ''}`;
}

export function CustomerOrdersPage() {
  const { data: orders = [], isLoading } = useCustomerOrders();
  const { data: customers = [] } = useCustomers();

  const [customerName, setCustomerName] = useState('');
  const [status, setStatus] = useState('');
  const [createOpen, setCreateOpen] = useState(false);
  const [editing, setEditing] = useState<CustomerOrderResponse | null>(null);
  const [historyFor, setHistoryFor] = useState<CustomerOrderResponse | null>(null);

  const customerFilterOptions = useMemo(
    () => [{ value: '', label: 'All customers' }, ...customers.map((c) => ({ value: c.name, label: c.name }))],
    [customers],
  );
  const statusFilterOptions = useMemo(() => [{ value: '', label: 'All statuses' }, ...orderStatusOptions], []);

  const rows = useMemo(
    () =>
      orders.filter(
        (o) => (!customerName || o.customerName === customerName) && (!status || o.status === status),
      ),
    [orders, customerName, status],
  );

  const columns: Column<CustomerOrderResponse>[] = [
    {
      id: 'id',
      header: 'Order',
      value: (r) => r.id,
      render: (r) => <span className="font-medium text-slate-900">#{r.id}</span>,
    },
    { id: 'customerName', header: 'Customer', value: (r) => r.customerName },
    { id: 'items', header: 'Items', value: (r) => itemsSummary(r), render: (r) => itemsSummary(r) },
    {
      id: 'totalAmount',
      header: 'Total',
      align: 'right',
      value: (r) => r.totalAmount,
      render: (r) => formatCurrency(r.totalAmount),
    },
    {
      id: 'orderDate',
      header: 'Date',
      value: (r) => r.orderDate,
      render: (r) => formatDate(r.orderDate),
    },
    { id: 'status', header: 'Status', value: (r) => r.status, render: (r) => <OrderStatusBadge status={r.status} /> },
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
        title="Customer Orders"
        description="Assign cashews from inventory to customers and track delivery."
        actions={
          <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={() => setCreateOpen(true)}>
            New order
          </Button>
        }
      />

      <DataTable
        columns={columns}
        rows={rows}
        rowKey={(r) => r.id}
        isLoading={isLoading}
        searchPlaceholder="Search orders…"
        toolbar={
          <>
            <Select value={customerName} onChange={setCustomerName} options={customerFilterOptions} className="w-44" />
            <Select value={status} onChange={setStatus} options={statusFilterOptions} className="w-40" />
          </>
        }
        emptyState={
          <EmptyState
            title="No customer orders"
            description="Create an order to assign cashews from inventory."
            icon={<ClipboardDocumentListIcon className="h-10 w-10" />}
            action={
              <Button leftIcon={<PlusIcon className="h-4 w-4" />} onClick={() => setCreateOpen(true)}>
                New order
              </Button>
            }
            className="border-0 shadow-none"
          />
        }
      />

      <CustomerOrderFormModal open={createOpen} onClose={() => setCreateOpen(false)} />
      <OrderStatusModal open={!!editing} onClose={() => setEditing(null)} order={editing} />
      <OrderHistoryModal open={!!historyFor} onClose={() => setHistoryFor(null)} order={historyFor} />
    </div>
  );
}
