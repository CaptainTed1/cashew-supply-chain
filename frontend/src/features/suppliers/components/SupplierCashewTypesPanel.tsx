import { useMemo, useState } from 'react';
import { PlusIcon, TrashIcon } from '@heroicons/react/20/solid';
import { Card } from '@/components/Card';
import { Button } from '@/components/Button';
import { Select } from '@/components/Select';
import { Spinner } from '@/components/Spinner';
import { ConfirmDialog } from '@/components/ConfirmDialog';
import { EmptyState } from '@/components/EmptyState';
import { toast } from '@/components/toast/toastStore';
import { getErrorMessage } from '@/types/api';
import { formatCurrency } from '@/lib/format';
import { useCashewTypes } from '@/features/cashew-types/api';
import {
  useAddCashewTypeToSupplier,
  useRemoveCashewTypeFromSupplier,
  useSupplierCashewTypes,
} from '../api';
import type { SupplierCashewTypeResponse } from '../types';

export function SupplierCashewTypesPanel({ supplierId }: { supplierId: number }) {
  const { data: mapped = [], isLoading } = useSupplierCashewTypes(supplierId);
  const { data: allTypes = [] } = useCashewTypes();
  const addMutation = useAddCashewTypeToSupplier();
  const removeMutation = useRemoveCashewTypeFromSupplier();

  const [selected, setSelected] = useState<number | null>(null);
  const [toRemove, setToRemove] = useState<SupplierCashewTypeResponse | null>(null);

  const mappedIds = useMemo(() => new Set(mapped.map((m) => m.id)), [mapped]);
  const options = useMemo(
    () =>
      allTypes
        .filter((t) => !mappedIds.has(t.id))
        .map((t) => ({ value: t.id, label: t.name })),
    [allTypes, mappedIds],
  );

  async function handleAdd() {
    if (selected == null) return;
    try {
      await addMutation.mutateAsync({ supplierId, cashewTypeId: selected });
      setSelected(null);
      toast.success('Cashew type added');
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  async function handleRemove() {
    if (!toRemove) return;
    try {
      await removeMutation.mutateAsync({ supplierId, cashewTypeId: toRemove.id });
      toast.success('Cashew type removed');
      setToRemove(null);
    } catch (err) {
      toast.error(getErrorMessage(err));
    }
  }

  return (
    <Card className="p-5">
      <div className="mb-4">
        <h2 className="text-base font-semibold text-slate-900">Cashew types</h2>
        <p className="text-sm text-slate-500">Types this supplier provides.</p>
      </div>

      <div className="mb-2 flex items-end gap-2">
        <div className="flex-1">
          <Select
            value={selected}
            onChange={setSelected}
            options={options}
            placeholder={options.length ? 'Select a cashew type…' : 'All types already added'}
            disabled={options.length === 0}
          />
        </div>
        <Button
          leftIcon={<PlusIcon className="h-4 w-4" />}
          onClick={handleAdd}
          disabled={selected == null}
          loading={addMutation.isPending}
        >
          Add
        </Button>
      </div>
      <p className="mb-3 text-xs text-slate-400">
        Per-kg pricing is read-only — the current API does not support setting it on a mapping.
      </p>

      {isLoading ? (
        <div className="flex justify-center py-8">
          <Spinner className="text-amber-500" size={28} />
        </div>
      ) : mapped.length === 0 ? (
        <EmptyState title="No cashew types mapped yet" className="border-0 shadow-none" />
      ) : (
        <ul className="divide-y divide-slate-100">
          {mapped.map((m) => (
            <li key={m.id} className="flex items-center justify-between gap-4 py-3">
              <div className="min-w-0">
                <p className="truncate font-medium text-slate-800">{m.name}</p>
                {m.description && <p className="truncate text-sm text-slate-500">{m.description}</p>}
              </div>
              <div className="flex shrink-0 items-center gap-4">
                <span className="text-sm text-slate-600">{formatCurrency(m.pricePerKg)}</span>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => setToRemove(m)}
                  aria-label={`Remove ${m.name}`}
                >
                  <TrashIcon className="h-4 w-4 text-red-500" />
                </Button>
              </div>
            </li>
          ))}
        </ul>
      )}

      <ConfirmDialog
        open={!!toRemove}
        onClose={() => setToRemove(null)}
        onConfirm={handleRemove}
        title="Remove cashew type"
        message={toRemove ? `Remove “${toRemove.name}” from this supplier?` : ''}
        confirmLabel="Remove"
        variant="danger"
        loading={removeMutation.isPending}
      />
    </Card>
  );
}
