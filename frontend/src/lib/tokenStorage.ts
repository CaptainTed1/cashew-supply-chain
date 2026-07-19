import type { UserResponse } from '@/features/auth/types';

/**
 * localStorage-backed storage for the access + refresh tokens and the current user.
 *
 * Trade-off: localStorage is readable by injected scripts (XSS). It is the simplest match for the
 * backend's Bearer-header auth (the backend does not set httpOnly cookies). If that changes, swap
 * this module's implementation; the rest of the app only depends on this interface.
 */

const ACCESS_TOKEN_KEY = 'cashew.accessToken';
const REFRESH_TOKEN_KEY = 'cashew.refreshToken';
const USER_KEY = 'cashew.user';

export const tokenStorage = {
  getAccessToken(): string | null {
    return localStorage.getItem(ACCESS_TOKEN_KEY);
  },

  getRefreshToken(): string | null {
    return localStorage.getItem(REFRESH_TOKEN_KEY);
  },

  getUser(): UserResponse | null {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UserResponse;
    } catch {
      return null;
    }
  },

  setTokens(accessToken: string, refreshToken: string): void {
    localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
    localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
  },

  setUser(user: UserResponse): void {
    localStorage.setItem(USER_KEY, JSON.stringify(user));
  },

  setSession(accessToken: string, refreshToken: string, user: UserResponse): void {
    this.setTokens(accessToken, refreshToken);
    this.setUser(user);
  },

  clear(): void {
    localStorage.removeItem(ACCESS_TOKEN_KEY);
    localStorage.removeItem(REFRESH_TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
  },
};
