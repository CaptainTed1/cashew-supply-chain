import { Menu, MenuButton, MenuItem, MenuItems } from '@headlessui/react';
import {
  ArrowRightOnRectangleIcon,
  Bars3Icon,
  ChevronDownIcon,
  UserCircleIcon,
} from '@heroicons/react/24/outline';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '@/auth/useAuth';

export function Topbar({ onMenuClick }: { onMenuClick: () => void }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login', { replace: true });
  }

  return (
    <header className="sticky top-0 z-30 flex h-16 items-center gap-3 border-b border-slate-200 bg-white/80 px-4 backdrop-blur sm:px-6">
      <button
        type="button"
        onClick={onMenuClick}
        className="rounded-md p-2 text-slate-500 hover:bg-slate-100 lg:hidden"
        aria-label="Open menu"
      >
        <Bars3Icon className="h-6 w-6" />
      </button>

      <div className="ml-auto">
        <Menu as="div" className="relative">
          <MenuButton className="flex items-center gap-2 rounded-md px-2 py-1.5 text-sm transition hover:bg-slate-100">
            <UserCircleIcon className="h-7 w-7 text-slate-400" />
            <span className="hidden text-left sm:block">
              <span className="block font-medium text-slate-800">
                {user?.fullName || user?.username}
              </span>
              <span className="block text-xs text-slate-400">{user?.role}</span>
            </span>
            <ChevronDownIcon className="h-4 w-4 text-slate-400" />
          </MenuButton>
          <MenuItems
            anchor="bottom end"
            className="z-50 mt-2 w-48 rounded-md border border-slate-200 bg-white py-1 shadow-lg focus:outline-none"
          >
            <MenuItem>
              <Link
                to="/profile"
                className="flex items-center gap-2 px-3 py-2 text-sm text-slate-700 data-[focus]:bg-slate-100"
              >
                <UserCircleIcon className="h-4 w-4" /> Profile
              </Link>
            </MenuItem>
            <MenuItem>
              <button
                type="button"
                onClick={handleLogout}
                className="flex w-full items-center gap-2 px-3 py-2 text-sm text-red-600 data-[focus]:bg-red-50"
              >
                <ArrowRightOnRectangleIcon className="h-4 w-4" /> Sign out
              </button>
            </MenuItem>
          </MenuItems>
        </Menu>
      </div>
    </header>
  );
}
