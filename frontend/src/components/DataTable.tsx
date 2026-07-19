import { useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import {
  ChevronDownIcon,
  ChevronLeftIcon,
  ChevronRightIcon,
  ChevronUpDownIcon,
  ChevronUpIcon,
  MagnifyingGlassIcon,
} from '@heroicons/react/20/solid';
import { cn } from '@/lib/cn';
import { Spinner } from './Spinner';
import { EmptyState } from './EmptyState';

export type SortDirection = 'asc' | 'desc';
export type CellValue = string | number | boolean | null | undefined;
type Align = 'left' | 'right' | 'center';

export interface Column<T> {
  id: string;
  header: ReactNode;
  /** Raw value used for sorting + search. Omit for a display-only / actions column. */
  value?: (row: T) => CellValue;
  /** Custom cell renderer; defaults to the stringified `value`. */
  render?: (row: T) => ReactNode;
  align?: Align;
  sortable?: boolean;
  searchable?: boolean;
  width?: string;
}

interface DataTableProps<T> {
  columns: Column<T>[];
  rows: T[];
  rowKey: (row: T) => string | number;
  isLoading?: boolean;
  searchable?: boolean;
  searchPlaceholder?: string;
  pageSize?: number;
  initialSort?: { columnId: string; direction: SortDirection };
  emptyState?: ReactNode;
  onRowClick?: (row: T) => void;
  /** Extra controls rendered on the toolbar row (right of search). */
  toolbar?: ReactNode;
}

const alignClass: Record<Align, string> = {
  left: 'text-left',
  right: 'text-right',
  center: 'text-center',
};

function compare(a: CellValue, b: CellValue): number {
  if (a == null && b == null) return 0;
  if (a == null) return 1; // nulls sort last
  if (b == null) return -1;
  if (typeof a === 'number' && typeof b === 'number') return a - b;
  if (typeof a === 'boolean' && typeof b === 'boolean') return a === b ? 0 : a ? -1 : 1;
  return String(a).localeCompare(String(b), undefined, { numeric: true });
}

export function DataTable<T>({
  columns,
  rows,
  rowKey,
  isLoading = false,
  searchable = true,
  searchPlaceholder = 'Search…',
  pageSize = 10,
  initialSort,
  emptyState,
  onRowClick,
  toolbar,
}: DataTableProps<T>) {
  const [query, setQuery] = useState('');
  const [sort, setSort] = useState<{ columnId: string; direction: SortDirection } | null>(
    initialSort ?? null,
  );
  const [page, setPage] = useState(0);

  const searchableColumns = useMemo(
    () => columns.filter((c) => c.value && c.searchable !== false),
    [columns],
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return rows;
    return rows.filter((row) =>
      searchableColumns.some((col) => {
        const v = col.value?.(row);
        return v != null && String(v).toLowerCase().includes(q);
      }),
    );
  }, [rows, query, searchableColumns]);

  const sorted = useMemo(() => {
    if (!sort) return filtered;
    const col = columns.find((c) => c.id === sort.columnId);
    if (!col?.value) return filtered;
    const factor = sort.direction === 'asc' ? 1 : -1;
    return [...filtered].sort((a, b) => compare(col.value!(a), col.value!(b)) * factor);
  }, [filtered, sort, columns]);

  const totalPages = Math.max(1, Math.ceil(sorted.length / pageSize));
  const currentPage = Math.min(page, totalPages - 1);
  const pageRows = sorted.slice(currentPage * pageSize, currentPage * pageSize + pageSize);

  function toggleSort(col: Column<T>) {
    if (!col.value || col.sortable === false) return;
    setPage(0);
    setSort((prev) => {
      if (prev?.columnId !== col.id) return { columnId: col.id, direction: 'asc' };
      return prev.direction === 'asc'
        ? { columnId: col.id, direction: 'desc' }
        : null;
    });
  }

  const showToolbar = searchable || toolbar;

  return (
    <div className="flex flex-col gap-3">
      {showToolbar && (
        <div className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
          {searchable ? (
            <div className="relative w-full sm:max-w-xs">
              <MagnifyingGlassIcon className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
              <input
                type="search"
                value={query}
                onChange={(e) => {
                  setQuery(e.target.value);
                  setPage(0);
                }}
                placeholder={searchPlaceholder}
                className="w-full rounded-md border border-slate-300 bg-white py-2 pl-9 pr-3 text-sm shadow-sm outline-none focus:border-amber-500 focus:ring-2 focus:ring-amber-200"
              />
            </div>
          ) : (
            <span />
          )}
          {toolbar && <div className="flex items-center gap-2">{toolbar}</div>}
        </div>
      )}

      <div className="overflow-hidden rounded-lg border border-slate-200 bg-white">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-50">
              <tr>
                {columns.map((col) => {
                  const isSorted = sort?.columnId === col.id;
                  const sortable = !!col.value && col.sortable !== false;
                  return (
                    <th
                      key={col.id}
                      scope="col"
                      style={col.width ? { width: col.width } : undefined}
                      className={cn(
                        'px-4 py-3 text-xs font-semibold uppercase tracking-wide text-slate-500',
                        alignClass[col.align ?? 'left'],
                        sortable && 'cursor-pointer select-none hover:text-slate-700',
                      )}
                      onClick={sortable ? () => toggleSort(col) : undefined}
                    >
                      <span className="inline-flex items-center gap-1">
                        {col.header}
                        {sortable &&
                          (isSorted ? (
                            sort?.direction === 'asc' ? (
                              <ChevronUpIcon className="h-3.5 w-3.5" />
                            ) : (
                              <ChevronDownIcon className="h-3.5 w-3.5" />
                            )
                          ) : (
                            <ChevronUpDownIcon className="h-3.5 w-3.5 text-slate-300" />
                          ))}
                      </span>
                    </th>
                  );
                })}
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {isLoading ? (
                <tr>
                  <td colSpan={columns.length} className="px-4 py-12 text-center text-slate-400">
                    <Spinner className="mx-auto text-amber-500" size={28} />
                  </td>
                </tr>
              ) : pageRows.length === 0 ? (
                <tr>
                  <td colSpan={columns.length} className="p-0">
                    {emptyState ?? (
                      <EmptyState
                        title={query ? 'No matches' : 'Nothing here yet'}
                        description={query ? 'Try a different search.' : undefined}
                        className="border-0 shadow-none"
                      />
                    )}
                  </td>
                </tr>
              ) : (
                pageRows.map((row) => (
                  <tr
                    key={rowKey(row)}
                    onClick={onRowClick ? () => onRowClick(row) : undefined}
                    className={cn('bg-white', onRowClick && 'cursor-pointer hover:bg-slate-50')}
                  >
                    {columns.map((col) => (
                      <td
                        key={col.id}
                        className={cn(
                          'px-4 py-3 text-slate-700',
                          alignClass[col.align ?? 'left'],
                        )}
                      >
                        {col.render ? col.render(row) : String(col.value?.(row) ?? '')}
                      </td>
                    ))}
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {!isLoading && sorted.length > 0 && (
          <div className="flex items-center justify-between border-t border-slate-100 px-4 py-3 text-sm text-slate-500">
            <span>
              Showing {currentPage * pageSize + 1}–
              {Math.min(currentPage * pageSize + pageSize, sorted.length)} of {sorted.length}
            </span>
            {totalPages > 1 && (
              <div className="flex items-center gap-1">
                <button
                  type="button"
                  onClick={() => setPage((p) => Math.max(0, p - 1))}
                  disabled={currentPage === 0}
                  className="rounded p-1 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
                  aria-label="Previous page"
                >
                  <ChevronLeftIcon className="h-5 w-5" />
                </button>
                <span className="px-1">
                  Page {currentPage + 1} of {totalPages}
                </span>
                <button
                  type="button"
                  onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                  disabled={currentPage >= totalPages - 1}
                  className="rounded p-1 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-40"
                  aria-label="Next page"
                >
                  <ChevronRightIcon className="h-5 w-5" />
                </button>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}
