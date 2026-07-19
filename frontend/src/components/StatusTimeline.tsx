import { Spinner } from '@/components/Spinner';
import { formatDateTime } from '@/lib/format';
import type { StatusHistoryEntry } from '@/types/history';

interface StatusTimelineProps {
  entries: StatusHistoryEntry[];
  isLoading?: boolean;
  /** Maps a raw status code to a human label; defaults to the raw code. */
  labelFor?: (status: string) => string;
}

/**
 * Vertical timeline of status transitions, shared by the purchase-batch and
 * customer-order history views. Oldest entry first (as returned by the backend).
 */
export function StatusTimeline({ entries, isLoading, labelFor }: StatusTimelineProps) {
  const label = labelFor ?? ((s: string) => s);

  if (isLoading) {
    return (
      <div className="flex justify-center py-8">
        <Spinner className="text-amber-500" size={24} />
      </div>
    );
  }

  if (entries.length === 0) {
    return <p className="py-6 text-center text-sm text-slate-500">No history recorded yet.</p>;
  }

  return (
    <ol className="relative space-y-5 border-l border-slate-200 pl-5">
      {entries.map((entry) => (
        <li key={entry.id} className="relative">
          <span className="absolute -left-[1.43rem] top-1 h-2.5 w-2.5 rounded-full bg-amber-500 ring-4 ring-white" />
          <div className="flex flex-wrap items-baseline justify-between gap-x-3">
            <p className="text-sm font-medium text-slate-900">
              {entry.fromStatus ? (
                <>
                  {label(entry.fromStatus)} <span className="text-slate-400">→</span>{' '}
                  {label(entry.toStatus)}
                </>
              ) : (
                <>Created as {label(entry.toStatus)}</>
              )}
            </p>
            <time className="text-xs text-slate-500">{formatDateTime(entry.changedAt)}</time>
          </div>
          {entry.note && <p className="mt-0.5 text-sm text-slate-600">{entry.note}</p>}
        </li>
      ))}
    </ol>
  );
}
