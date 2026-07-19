import { NavLink } from 'react-router-dom';
import type { ComponentType, SVGProps } from 'react';
import {
  ArchiveBoxIcon,
  BuildingStorefrontIcon,
  ClipboardDocumentListIcon,
  HomeIcon,
  ShoppingCartIcon,
  TagIcon,
  UserGroupIcon,
  UsersIcon,
} from '@heroicons/react/24/outline';
import { cn } from '@/lib/cn';
import { useAuth } from '@/auth/useAuth';

interface NavItem {
  to: string;
  label: string;
  icon: ComponentType<SVGProps<SVGSVGElement>>;
  adminOnly?: boolean;
  end?: boolean;
}

const navItems: NavItem[] = [
  { to: '/', label: 'Dashboard', icon: HomeIcon, end: true },
  { to: '/suppliers', label: 'Suppliers', icon: BuildingStorefrontIcon },
  { to: '/cashew-types', label: 'Cashew Types', icon: TagIcon },
  { to: '/purchase-batches', label: 'Purchase Batches', icon: ClipboardDocumentListIcon },
  { to: '/customers', label: 'Customers', icon: UserGroupIcon },
  { to: '/customer-orders', label: 'Customer Orders', icon: ShoppingCartIcon },
  { to: '/inventory', label: 'Inventory', icon: ArchiveBoxIcon },
  { to: '/users', label: 'Users', icon: UsersIcon, adminOnly: true },
];

export function SidebarContent({ onNavigate }: { onNavigate?: () => void }) {
  const { isAdmin } = useAuth();
  const items = navItems.filter((item) => !item.adminOnly || isAdmin);

  return (
    <div className="flex h-full flex-col">
      <div className="flex h-16 items-center gap-2 px-5">
        <img src="/cashew.svg" alt="" className="h-7 w-7" />
        <span className="text-lg font-semibold tracking-tight text-slate-800">Cashew</span>
      </div>
      <nav className="flex-1 space-y-1 px-3 py-2">
        {items.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              onClick={onNavigate}
              className={({ isActive }) =>
                cn(
                  'flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium transition',
                  isActive
                    ? 'bg-amber-50 text-amber-700'
                    : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900',
                )
              }
            >
              <Icon className="h-5 w-5 shrink-0" />
              {item.label}
            </NavLink>
          );
        })}
      </nav>
      <div className="px-5 py-4 text-xs text-slate-400">Cashew Supply Chain</div>
    </div>
  );
}
