import { Navigate, Route, Routes } from 'react-router-dom';
import { ProtectedRoute } from '@/auth/ProtectedRoute';
import { PublicOnlyRoute } from '@/auth/PublicOnlyRoute';
import { RoleRoute } from '@/auth/RoleRoute';
import { AppLayout } from '@/layout/AppLayout';
import { LoginPage } from '@/features/auth/pages/LoginPage';
import { RegisterPage } from '@/features/auth/pages/RegisterPage';
import { DashboardPage } from '@/features/dashboard/pages/DashboardPage';
import { SuppliersPage } from '@/features/suppliers/pages/SuppliersPage';
import { SupplierDetailPage } from '@/features/suppliers/pages/SupplierDetailPage';
import { CashewTypesPage } from '@/features/cashew-types/pages/CashewTypesPage';
import { PurchaseBatchesPage } from '@/features/purchase-batches/pages/PurchaseBatchesPage';
import { CustomersPage } from '@/features/customers/pages/CustomersPage';
import { CustomerDetailPage } from '@/features/customers/pages/CustomerDetailPage';
import { CustomerOrdersPage } from '@/features/customer-orders/pages/CustomerOrdersPage';
import { InventoryPage } from '@/features/inventory/pages/InventoryPage';
import { ProfilePage } from '@/features/users/pages/ProfilePage';
import { UsersAdminPage } from '@/features/users/pages/UsersAdminPage';

export function App() {
  return (
    <Routes>
      {/* Public (redirects to dashboard when already signed in) */}
      <Route element={<PublicOnlyRoute />}>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      {/* Authenticated app */}
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route index element={<DashboardPage />} />
          <Route path="/suppliers" element={<SuppliersPage />} />
          <Route path="/suppliers/:id" element={<SupplierDetailPage />} />
          <Route path="/cashew-types" element={<CashewTypesPage />} />
          <Route path="/purchase-batches" element={<PurchaseBatchesPage />} />
          <Route path="/customers" element={<CustomersPage />} />
          <Route path="/customers/:id" element={<CustomerDetailPage />} />
          <Route path="/customer-orders" element={<CustomerOrdersPage />} />
          <Route path="/inventory" element={<InventoryPage />} />
          <Route path="/profile" element={<ProfilePage />} />

          {/* Admin-only */}
          <Route element={<RoleRoute requiredRole="ADMIN" />}>
            <Route path="/users" element={<UsersAdminPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
