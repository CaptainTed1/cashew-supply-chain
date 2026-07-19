import { Navigate, Outlet } from 'react-router-dom';
import { useAuth } from './useAuth';

/** For /login and /register: send already-authenticated users to the dashboard. */
export function PublicOnlyRoute() {
  const { isAuthenticated } = useAuth();
  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }
  return <Outlet />;
}
