import { useEffect, useSyncExternalStore } from 'react';
import {
  CheckCircleIcon,
  ExclamationCircleIcon,
  InformationCircleIcon,
  XMarkIcon,
} from '@heroicons/react/24/outline';
import { cn } from '@/lib/cn';
import { toastStore } from './toastStore';
import type { Toast as ToastModel, ToastVariant } from './toastStore';

const variantConfig: Record<
  ToastVariant,
  { icon: typeof CheckCircleIcon; iconClass: string; ring: string }
> = {
  success: { icon: CheckCircleIcon, iconClass: 'text-emerald-500', ring: 'ring-emerald-100' },
  error: { icon: ExclamationCircleIcon, iconClass: 'text-red-500', ring: 'ring-red-100' },
  info: { icon: InformationCircleIcon, iconClass: 'text-sky-500', ring: 'ring-sky-100' },
};

function ToastItem({ toast }: { toast: ToastModel }) {
  useEffect(() => {
    const timer = setTimeout(() => toastStore.dismiss(toast.id), toast.duration);
    return () => clearTimeout(timer);
  }, [toast.id, toast.duration]);

  const { icon: Icon, iconClass, ring } = variantConfig[toast.variant];

  return (
    <div
      className={cn(
        'pointer-events-auto flex w-full max-w-sm items-start gap-3 rounded-lg bg-white p-4 shadow-lg ring-1',
        ring,
      )}
      role="status"
    >
      <Icon className={cn('mt-0.5 h-5 w-5 shrink-0', iconClass)} aria-hidden="true" />
      <div className="min-w-0 flex-1">
        {toast.title && <p className="text-sm font-semibold text-slate-800">{toast.title}</p>}
        <p className="text-sm text-slate-600 break-words">{toast.message}</p>
      </div>
      <button
        type="button"
        onClick={() => toastStore.dismiss(toast.id)}
        className="-mr-1 -mt-1 rounded p-1 text-slate-400 transition hover:bg-slate-100 hover:text-slate-600"
        aria-label="Dismiss"
      >
        <XMarkIcon className="h-4 w-4" />
      </button>
    </div>
  );
}

/** Fixed top-right toast viewport. Mount once near the app root. */
export function ToastProvider() {
  const toasts = useSyncExternalStore(toastStore.subscribe, toastStore.getSnapshot);

  return (
    <div className="pointer-events-none fixed inset-0 z-[60] flex flex-col items-end gap-2 p-4">
      {toasts.map((toast) => (
        <ToastItem key={toast.id} toast={toast} />
      ))}
    </div>
  );
}
