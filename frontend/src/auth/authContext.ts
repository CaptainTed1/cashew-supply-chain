import { createContext } from 'react';
import type { LoginRequest, RegisterRequest, UserResponse } from '@/features/auth/types';

export interface AuthContextValue {
  user: UserResponse | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  /** Authenticate and persist the session. */
  login: (credentials: LoginRequest) => Promise<void>;
  /** Create an account. Does not log in (backend returns no tokens on register). */
  register: (data: RegisterRequest) => Promise<UserResponse>;
  /** Best-effort server logout, then clear the local session. */
  logout: () => Promise<void>;
  /** Replace the current user (e.g. after a profile update) and persist it. */
  updateUser: (user: UserResponse) => void;
}

export const AuthContext = createContext<AuthContextValue | null>(null);
