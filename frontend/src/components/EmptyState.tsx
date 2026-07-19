import type { ReactNode } from 'react';
import { InboxIcon } from '@heroicons/react/24/outline';
import { cn } from '@/lib/cn';

interface EmptyStateProps {
  title: string;
  description?: ReactNode;
  icon?: ReactNode;
  action?: ReactNode;
  className?: string;
}

export function EmptyState({ title, description, icon, action, className }: EmptyStateProps) {
  return (
    <div
      className={cn(
        'flex flex-col items-center justify-center gap-3 rounded-lg border border-dashed border-slate-300 bg-white px-6 py-12 text-center',
        className,
      )}
    >
      <div className="text-slate-400">{icon ?? <InboxIcon className="h-10 w-10" />}</div>
      <div className="space-y-1">
        <h3 className="text-sm font-semibold text-slate-800">{title}</h3>
        {description && <p className="text-sm text-slate-500">{description}</p>}
      </div>
      {action}
    </div>
  );
}
