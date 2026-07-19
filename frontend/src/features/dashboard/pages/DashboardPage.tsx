import { Link } from 'react-router-dom';
import {
  ArchiveBoxIcon,
  BuildingStorefrontIcon,
  ClipboardDocumentListIcon,
  TagIcon,
} from '@heroicons/react/24/outline';
import { PageHeader } from '@/components/PageHeader';
import { Card, StatCard } from '@/components/Card';
import { Spinner } from '@/components/Spinner';
import { EmptyState } from '@/components/EmptyState';
import { formatCurrency, formatDate, formatKg, formatNumber } from '@/lib/format';
import { useAuth } from '@/auth/useAuth';
import { useSuppliers } from '@/features/suppliers/api';
import { useCashewTypes } from '@/features/cashew-types/api';
import { usePurchaseBatches } from '@/features/purchase-batches/api';
import { useInventoryByCashewType, useOrderDeficit } from '@/features/inventory/api';
import { useCustomerOrders } from '@/features/customer-orders/api';
import { StatusBadge } from '@/features/purchase-batches/components/StatusBadge';
import { OrderStatusBadge } from '@/features/customer-orders/components/OrderStatusBadge';

export function DashboardPage() {
  const { user } = useAuth();
  const suppliers = useSuppliers();
  const cashewTypes = useCashewTypes();
  const batches = usePurchaseBatches();
  const inventory = useInventoryByCashewType();
  const orders = useCustomerOrders();
  const deficit = useOrderDeficit();

  const supplierList = suppliers.data ?? [];
  const activeSuppliers = supplierList.filter((s) => s.active).length;
  const batchList = batches.data ?? [];
  const totalPurchaseValue = batchList.reduce((sum, b) => sum + (b.totalAmount ?? 0), 0);
  const totalStock = (inventory.data ?? []).reduce((sum, r) => sum + (r.totalQuantityKg ?? 0), 0);

  const recentBatches = [...batchList]
    .sort((a, b) => b.purchaseDate.localeCompare(a.purchaseDate))
    .slice(0, 5);

  const recentOrders = [...(orders.data ?? [])]
    .sort((a, b) => b.orderDate.localeCompare(a.orderDate))
    .slice(0, 5);

  const deficitRows = (deficit.data ?? []).filter((d) => d.quantityRequired > 0);

  const loading =
    suppliers.isLoading || cashewTypes.isLoading || batches.isLoading || inventory.isLoading;
  const firstName = user?.fullName?.trim().split(' ')[0];

  return (
    <div>
      <PageHeader
        title={firstName ? `Welcome, ${firstName}` : 'Dashboard'}
        description="An overview of your cashew supply chain."
      />

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <StatCard
          label="Suppliers"
          value={loading ? '—' : formatNumber(supplierList.length)}
          hint={loading ? undefined : `${activeSuppliers} active`}
          icon={<BuildingStorefrontIcon className="h-5 w-5" />}
        />
        <StatCard
          label="Cashew types"
          value={loading ? '—' : formatNumber((cashewTypes.data ?? []).length)}
          icon={<TagIcon className="h-5 w-5" />}
        />
        <StatCard
          label="Purchase batches"
          value={loading ? '—' : formatNumber(batchList.length)}
          hint={loading ? undefined : `${formatCurrency(totalPurchaseValue)} total`}
          icon={<ClipboardDocumentListIcon className="h-5 w-5" />}
        />
        <StatCard
          label="Available stock"
          value={loading ? '—' : formatKg(totalStock)}
          icon={<ArchiveBoxIcon className="h-5 w-5" />}
        />
      </div>

      <div className="mt-6 grid grid-cols-1 gap-6 lg:grid-cols-2">
        <div>
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900">Recent batches</h2>
            <Link
              to="/purchase-batches"
              className="text-sm font-medium text-amber-700 hover:text-amber-800"
            >
              View all
            </Link>
          </div>
          <Card>
            {batches.isLoading ? (
              <div className="flex justify-center py-10">
                <Spinner className="text-amber-500" size={28} />
              </div>
            ) : recentBatches.length === 0 ? (
              <EmptyState
                title="No batches yet"
                description="Create a purchase batch to see it here."
                className="border-0 shadow-none"
              />
            ) : (
              <ul className="divide-y divide-slate-100">
                {recentBatches.map((b) => (
                  <li key={b.id} className="flex items-center justify-between gap-4 px-5 py-3">
                    <div className="min-w-0">
                      <p className="truncate font-medium text-slate-800">{b.batchCode}</p>
                      <p className="truncate text-sm text-slate-500">
                        {b.supplierName} · {b.cashewName}
                      </p>
                    </div>
                    <div className="flex shrink-0 items-center gap-4 text-sm">
                      <span className="hidden text-slate-500 sm:inline">
                        {formatDate(b.purchaseDate)}
                      </span>
                      <span className="text-slate-700">{formatKg(b.quantityKg)}</span>
                      <StatusBadge status={b.status} />
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </Card>
        </div>

        <div>
          <div className="mb-3 flex items-center justify-between">
            <h2 className="text-base font-semibold text-slate-900">Recent customer orders</h2>
            <Link
              to="/customer-orders"
              className="text-sm font-medium text-amber-700 hover:text-amber-800"
            >
              View all
            </Link>
          </div>
          <Card>
            {orders.isLoading ? (
              <div className="flex justify-center py-10">
                <Spinner className="text-amber-500" size={28} />
              </div>
            ) : recentOrders.length === 0 ? (
              <EmptyState
                title="No orders yet"
                description="Create a customer order to see it here."
                className="border-0 shadow-none"
              />
            ) : (
              <ul className="divide-y divide-slate-100">
                {recentOrders.map((o) => (
                  <li key={o.id} className="flex items-center justify-between gap-4 px-5 py-3">
                    <div className="min-w-0">
                      <p className="truncate font-medium text-slate-800">{o.customerName}</p>
                      <p className="truncate text-sm text-slate-500">{formatDate(o.orderDate)}</p>
                    </div>
                    <div className="flex shrink-0 items-center gap-4 text-sm">
                      <span className="text-slate-700">{formatCurrency(o.totalAmount ?? 0)}</span>
                      <OrderStatusBadge status={o.status} />
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </Card>
        </div>
      </div>

      <div className="mt-6">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-base font-semibold text-slate-900">Order deficit</h2>
          <Link
            to="/inventory"
            className="text-sm font-medium text-amber-700 hover:text-amber-800"
          >
            View inventory
          </Link>
        </div>
        <Card>
          {deficit.isLoading ? (
            <div className="flex justify-center py-10">
              <Spinner className="text-amber-500" size={28} />
            </div>
          ) : deficitRows.length === 0 ? (
            <EmptyState
              title="No deficit"
              description="All outstanding orders can be fulfilled from available stock."
              className="border-0 shadow-none"
            />
          ) : (
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-slate-100 text-left text-xs font-medium uppercase tracking-wide text-slate-500">
                  <th className="px-5 py-2">Cashew type</th>
                  <th className="px-5 py-2 text-right">Ordered</th>
                  <th className="px-5 py-2 text-right">Available</th>
                  <th className="px-5 py-2 text-right">Required</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {deficitRows.map((d) => (
                  <tr key={d.cashewTypeId}>
                    <td className="px-5 py-3 font-medium text-slate-800">{d.cashewName}</td>
                    <td className="px-5 py-3 text-right text-slate-700">
                      {formatKg(d.quantityOrdered)}
                    </td>
                    <td className="px-5 py-3 text-right text-slate-700">
                      {formatKg(d.quantityAvailable)}
                    </td>
                    <td className="px-5 py-3 text-right font-semibold text-red-700">
                      {formatKg(d.quantityRequired)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </Card>
      </div>
    </div>
  );
}
