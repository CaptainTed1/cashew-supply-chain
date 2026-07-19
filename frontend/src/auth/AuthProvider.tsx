import { useCallback, useEffect, useMemo, useState } from 'react';
import type { ReactNode } from 'react';
import { api, apiClient, setForceLogoutHandler } from '@/lib/apiClient';
import { tokenStorage } from '@/lib/tokenStorage';
import type {
  AuthResponse,
  LoginRequest,
  RegisterRequest,
  UserResponse,
} from '@/features/auth/types';
import { AuthContext } from './authContext';
import type { AuthContextValue } from './authContext';

/**
 * Holds the current user and the login/register/logout actions. Hydrates synchronously from
 * `tokenStorage`, so a page refresh keeps the session without a loading flash.
 */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(() => tokenStorage.getUser());

  // A failed token refresh inside the API client clears storage; mirror that into React state so the
  // protected routes redirect to /login.
  useEffect(() => {
    setForceLogoutHandler(() => setUser(null));
    return () => setForceLogoutHandler(null);
  }, []);

  const login = useCallback(async (credentials: LoginRequest) => {
    const auth = await api.post<AuthResponse>('/auth/login', credentials);
    tokenStorage.setSession(auth.accessToken, auth.refreshToken, auth.user);
    setUser(auth.user);
  }, []);

  const register = useCallback(async (data: RegisterRequest) => {
    return api.post<UserResponse>('/users/register', data);
  }, []);

  const updateUser = useCallback((next: UserResponse) => {
    tokenStorage.setUser(next);
    setUser(next);
  }, []);

  const logout = useCallback(async () => {
    const refreshToken = tokenStorage.getRefreshToken();
    try {
      await apiClient.post('/auth/logout', { refreshToken });
    } catch {
      // Best-effort: clear the local session even if the server call fails.
    } finally {
      tokenStorage.clear();
      setUser(null);
    }
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      isAuthenticated: user !== null,
      isAdmin: user?.role === 'ADMIN',
      login,
      register,
      logout,
      updateUser,
    }),
    [user, login, register, logout, updateUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
