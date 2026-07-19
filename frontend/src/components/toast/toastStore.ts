/**
 * Tiny external toast store so any layer (including the React Query cache and the API client) can
 * raise a toast without a React context. The `ToastProvider` subscribes via `useSyncExternalStore`.
 */

export type ToastVariant = 'success' | 'error' | 'info';

export interface Toast {
  id: string;
  message: string;
  title?: string;
  variant: ToastVariant;
  duration: number;
}

let toasts: Toast[] = [];
const listeners = new Set<() => void>();

function emit(): void {
  for (const listener of listeners) listener();
}

function push(variant: ToastVariant, message: string, title?: string, duration = 5000): string {
  const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
  toasts = [...toasts, { id, message, title, variant, duration }];
  emit();
  return id;
}

export const toastStore = {
  subscribe(listener: () => void): () => void {
    listeners.add(listener);
    return () => listeners.delete(listener);
  },
  getSnapshot(): Toast[] {
    return toasts;
  },
  dismiss(id: string): void {
    toasts = toasts.filter((t) => t.id !== id);
    emit();
  },
};

export const toast = {
  success: (message: string, title?: string) => push('success', message, title),
  error: (message: string, title?: string) => push('error', message, title),
  info: (message: string, title?: string) => push('info', message, title),
};
