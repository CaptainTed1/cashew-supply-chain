import { Navigate, Outlet } from 'react-router-dom';
import type { Role } from '@/features/auth/types';
import { useAuth } from './useAuth';

interface RoleRouteProps {
  requiredRole: Role;
}

/** Gate for role-restricted routes (e.g. ADMIN). Sends unauthorized users back to the dashboard. */
export function RoleRoute({ requiredRole }: RoleRouteProps) {
  const { user } = useAuth();

  if (user?.role !== requiredRole) {
    return <Navigate to="/" replace />;
  }
  return <Outlet />;
}
