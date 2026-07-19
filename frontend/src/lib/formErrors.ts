import type { FieldValues, Path, UseFormSetError } from 'react-hook-form';
import { isApiError } from '@/types/api';

/**
 * Map backend per-field validation errors (`ErrorResponse.errors`) onto a react-hook-form instance.
 * Returns `true` when at least one field error was applied, so callers can decide whether to also
 * show a generic toast for non-field errors.
 */
export function applyApiFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
): boolean {
  if (!isApiError(error) || !error.fieldErrors || error.fieldErrors.length === 0) {
    return false;
  }
  for (const item of error.fieldErrors) {
    setError(item.field as Path<T>, { type: 'server', message: item.message });
  }
  return true;
}
