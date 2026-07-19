/**
 * Shared API envelope + error types, mirroring the backend's response contract.
 *
 * The backend uses TWO success envelopes; both nest the payload under `data`, so a single `unwrap`
 * works for either:
 *  - `ApiResponse<T> = { success, message, data }` — cashew-types, suppliers, purchase-batches,
 *    inventory, health.
 *  - `DataResponse<T> = { data, pagination }` — auth (login/refresh), users (register, /me, admin list).
 *
 * Errors are `ErrorResponse = { code, message, errors? }`. `errors` (per-field) is present only for
 * request-body validation failures. `logout` and admin delete-user return 204 No Content.
 */

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PaginationMeta {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface DataResponse<T> {
  data: T;
  pagination: PaginationMeta | null;
}

/** Stable machine-readable error codes from `com.cashew.exception.ErrorCode`. */
export type ApiErrorCode =
  | 'VALIDATION_ERROR'
  | 'BAD_REQUEST'
  | 'RESOURCE_NOT_FOUND'
  | 'CONFLICT'
  | 'UNAUTHORIZED'
  | 'INVALID_CREDENTIALS'
  | 'TOKEN_INVALID'
  | 'TOKEN_REVOKED'
  | 'FORBIDDEN'
  | 'INTERNAL_ERROR';

export interface FieldErrorItem {
  field: string;
  message: string;
}

/** Raw error body returned by the backend (`com.cashew.controller.ErrorResponse`). */
export interface ApiErrorResponse {
  code: string;
  message: string;
  errors?: FieldErrorItem[];
}

/** Normalized error thrown by the API client so the UI can rely on a single shape. */
export class ApiError extends Error {
  /** HTTP status (0 for network/timeout errors). */
  readonly status: number;
  /** Backend `ErrorCode`, when present. */
  readonly code?: string;
  /** Per-field validation messages, when present. */
  readonly fieldErrors?: FieldErrorItem[];

  constructor(message: string, status: number, code?: string, fieldErrors?: FieldErrorItem[]) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }
}

export function isApiError(error: unknown): error is ApiError {
  return error instanceof ApiError;
}

/** Best-effort human-readable message for any thrown value. */
export function getErrorMessage(error: unknown, fallback = 'Something went wrong'): string {
  if (isApiError(error)) return error.message;
  if (error instanceof Error && error.message) return error.message;
  return fallback;
}
