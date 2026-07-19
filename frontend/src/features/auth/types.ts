/** Types mirroring the backend auth + user DTOs. */

export type Role = 'USER' | 'ADMIN';

/** Mirrors `com.cashew.user.UserResponse`. */
export interface UserResponse {
  id: number;
  username: string;
  fullName: string;
  email: string | null;
  active: boolean;
  role: string;
}

/** Mirrors `com.cashew.authentication.LoginRequest`. */
export interface LoginRequest {
  username: string;
  password: string;
}

/** Mirrors `com.cashew.authentication.AuthResponse`. */
export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  user: UserResponse;
}

/** Mirrors `com.cashew.user.RegisterRequest`. */
export interface RegisterRequest {
  username: string;
  password: string;
  fullName: string;
  email?: string;
}
