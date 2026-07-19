import axios from 'axios';
import type { AxiosError, AxiosResponse, InternalAxiosRequestConfig } from 'axios';
import { ApiError } from '@/types/api';
import type { ApiErrorResponse, DataResponse } from '@/types/api';
import type { AuthResponse } from '@/features/auth/types';
import { tokenStorage } from './tokenStorage';

const baseURL = import.meta.env.VITE_API_BASE_URL ?? '/api';

/** Raw axios instance with auth + refresh interceptors. Prefer the typed `api` helpers below. */
export const apiClient = axios.create({ baseURL });

/* ------------------------------------------------------------------ */
/* Force-logout hook                                                   */
/* ------------------------------------------------------------------ */

// Registered by AuthProvider so the interceptor can drop the session + redirect on a failed refresh
// without importing React or router internals here.
let onForceLogout: (() => void) | null = null;

export function setForceLogoutHandler(handler: (() => void) | null): void {
  onForceLogout = handler;
}

/* ------------------------------------------------------------------ */
/* Request interceptor: attach bearer token                            */
/* ------------------------------------------------------------------ */

apiClient.interceptors.request.use((config) => {
  const token = tokenStorage.getAccessToken();
  if (token) {
    config.headers.set('Authorization', `Bearer ${token}`);
  }
  return config;
});

/* ------------------------------------------------------------------ */
/* Single-flight token refresh                                         */
/* ------------------------------------------------------------------ */

let refreshPromise: Promise<string> | null = null;

async function requestRefresh(): Promise<string> {
  const refreshToken = tokenStorage.getRefreshToken();
  if (!refreshToken) {
    throw new ApiError('Session expired', 401, 'TOKEN_INVALID');
  }
  // Use a bare axios call (no interceptors) to avoid recursion through this client.
  const res = await axios.post<DataResponse<AuthResponse>>(`${baseURL}/auth/refresh`, {
    refreshToken,
  });
  const auth = res.data.data;
  tokenStorage.setSession(auth.accessToken, auth.refreshToken, auth.user);
  return auth.accessToken;
}

/** Shared in-flight refresh: concurrent 401s await the same promise; it self-clears when settled. */
function refreshAccessToken(): Promise<string> {
  if (!refreshPromise) {
    refreshPromise = requestRefresh().finally(() => {
      refreshPromise = null;
    });
  }
  return refreshPromise;
}

/* ------------------------------------------------------------------ */
/* Response interceptor: one refresh-and-retry on 401, error normalize */
/* ------------------------------------------------------------------ */

type RetriableConfig = InternalAxiosRequestConfig & { _retry?: boolean };

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiErrorResponse>) => {
    const original = error.config as RetriableConfig | undefined;
    const status = error.response?.status;
    const url = original?.url ?? '';
    const isAuthEndpoint = url.includes('/auth/login') || url.includes('/auth/refresh');

    if (
      status === 401 &&
      original &&
      !original._retry &&
      !isAuthEndpoint &&
      tokenStorage.getRefreshToken()
    ) {
      original._retry = true;
      try {
        const newToken = await refreshAccessToken();
        original.headers.set('Authorization', `Bearer ${newToken}`);
        return apiClient(original);
      } catch {
        tokenStorage.clear();
        onForceLogout?.();
        return Promise.reject(toApiError(error));
      }
    }

    return Promise.reject(toApiError(error));
  },
);

function toApiError(error: AxiosError<ApiErrorResponse>): ApiError {
  const response = error.response;
  if (response) {
    const body = response.data;
    const message = body?.message ?? error.message ?? 'Request failed';
    return new ApiError(message, response.status, body?.code, body?.errors);
  }
  // No response: network failure, CORS, or timeout.
  return new ApiError('Network error — could not reach the server.', 0);
}

/* ------------------------------------------------------------------ */
/* Envelope unwrap + typed helpers                                     */
/* ------------------------------------------------------------------ */

/**
 * Extract the payload from either success envelope. Both `ApiResponse` and `DataResponse` nest the
 * payload under `data`; 204 / empty bodies unwrap to `undefined`.
 */
export function unwrap<T>(response: AxiosResponse): T {
  const body = response.data;
  if (body === '' || body === null || body === undefined) {
    return undefined as T;
  }
  if (typeof body === 'object' && 'data' in body) {
    return (body as { data: T }).data;
  }
  return body as T;
}

/** Thin typed wrappers that unwrap the envelope. Feature hooks use these. */
export const api = {
  get: async <T>(url: string, config?: Parameters<typeof apiClient.get>[1]): Promise<T> =>
    unwrap<T>(await apiClient.get(url, config)),

  post: async <T>(
    url: string,
    data?: unknown,
    config?: Parameters<typeof apiClient.post>[2],
  ): Promise<T> => unwrap<T>(await apiClient.post(url, data, config)),

  put: async <T>(
    url: string,
    data?: unknown,
    config?: Parameters<typeof apiClient.put>[2],
  ): Promise<T> => unwrap<T>(await apiClient.put(url, data, config)),

  delete: async <T = void>(url: string, config?: Parameters<typeof apiClient.delete>[1]): Promise<T> =>
    unwrap<T>(await apiClient.delete(url, config)),
};
