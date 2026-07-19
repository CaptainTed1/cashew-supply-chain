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
import { formatCurrency, formatDate } from '@/lib/format';
import { useCustomerOrdersByCustomer } from '@/features/customer-orders/api';
import { OrderStatusBadge } from '@/features/customer-orders/components/OrderStatusBadge';
import type { CustomerOrderResponse } from '@/features/customer-orders/types';
import { useCustomer, useDeactivateCustomer } from '../api';
import { CustomerFormModal } from '../components/CustomerFormModal';

export function CustomerDetailPage() {
  const { id } = useParams();
  const customerId = Number(id);
  const navigate = useNavigate();

  const { data: customer, isLoading, isError } = useCustomer(customerId);
  const { data: orders = [], isLoading: ordersLoading } = useCustomerOrdersByCustomer(customerId);
  const deactivateMutation = useDeactivateCustomer();

  const [editOpen, setEditOpen] = useState(false);
  const [confirmOpen, setConfirmOpen] = useState(false);

  if (isLoading) {
    return (
      <div className="flex justify-center py-20">
        <Spinner className="text-amber-500" size={32} />
      </div>
    );
  }

  if (isError || !customer) {
    return (
      <EmptyState
        title="Customer not found"
        description="It may have been removed or you don't have access."
        action={<Button onClick={() => navigate('/customers')}>Back to customers</Button>}
      />
    );
  }

  async function handleDeactivate() {
    if (!customer) return;
    try {
      await deactivateMutation.mutateAsync(customer.id);
      toast.success('Customer deactivated');
      setConfirmOpen(false);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  const contacts = customer.contacts ?? [];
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
    { label: 'Email', value: customer.email || '—' },
    { label: 'Address', value: customer.address || '—' },
    { label: 'City', value: customer.city || '—' },
    { label: 'State', value: customer.state || '—' },
  ];

  const orderColumns: Column<CustomerOrderResponse>[] = [
    {
      id: 'id',
      header: 'Order',
      value: (r) => r.id,
      render: (r) => <span className="font-medium text-slate-900">#{r.id}</span>,
    },
    {
      id: 'items',
      header: 'Items',
      value: (r) => r.items.length,
      render: (r) =>
        r.items.length === 0
          ? '—'
          : `${r.items[0].cashewName}${r.items.length > 1 ? ` +${r.items.length - 1} more` : ''}`,
    },
    {
      id: 'totalAmount',
      header: 'Total',
      align: 'right',
      value: (r) => r.totalAmount,
      render: (r) => formatCurrency(r.totalAmount),
    },
    { id: 'orderDate', header: 'Date', value: (r) => r.orderDate, render: (r) => formatDate(r.orderDate) },
    { id: 'status', header: 'Status', value: (r) => r.status, render: (r) => <OrderStatusBadge status={r.status} /> },
  ];

  return (
    <div className="space-y-6">
      <div>
        <Link
          to="/customers"
          className="mb-3 inline-flex items-center gap-1 text-sm text-slate-500 hover:text-slate-700"
        >
          <ArrowLeftIcon className="h-4 w-4" /> Back to customers
        </Link>
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-3">
            <h1 className="text-2xl font-semibold tracking-tight text-slate-900">{customer.name}</h1>
            {customer.active ? (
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
            {customer.active && (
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

      <Card className="p-5">
        <h2 className="mb-4 text-base font-semibold text-slate-900">Details</h2>
        <dl className="grid grid-cols-1 gap-x-6 gap-y-4 sm:grid-cols-2">
          {info.map((item) => (
            <div key={item.label}>
              <dt className="text-xs font-medium uppercase tracking-wide text-slate-400">{item.label}</dt>
              <dd className="mt-1 text-sm text-slate-800">{item.value}</dd>
            </div>
          ))}
        </dl>
      </Card>

      <div>
        <h2 className="mb-3 text-base font-semibold text-slate-900">Orders</h2>
        <DataTable
          columns={orderColumns}
          rows={orders}
          rowKey={(r) => r.id}
          isLoading={ordersLoading}
          searchable={false}
          emptyState={<EmptyState title="No orders for this customer yet" className="border-0 shadow-none" />}
        />
      </div>

      <CustomerFormModal open={editOpen} onClose={() => setEditOpen(false)} existing={customer} />
      <ConfirmDialog
        open={confirmOpen}
        onClose={() => setConfirmOpen(false)}
        onConfirm={handleDeactivate}
        title="Deactivate customer"
        message={`Deactivate “${customer.name}”? They will be hidden from active lists.`}
        confirmLabel="Deactivate"
        variant="danger"
        loading={deactivateMutation.isPending}
      />
    </div>
  );
}
