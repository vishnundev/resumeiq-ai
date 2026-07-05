import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  LayoutDashboard,
  FileText,
  User,
  Shield,
  LogOut,
  Zap,
  Menu,
  ChevronLeft,
} from 'lucide-react';

const NAV_ITEMS = [
  { to: '/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/resumes', label: 'My Resumes', icon: FileText },
  { to: '/profile', label: 'Profile', icon: User },
];

export default function DashboardLayout() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();
  const [collapsed, setCollapsed] = useState(false);
  const [mobileOpen, setMobileOpen] = useState(false);

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const sidebarWidth = collapsed ? '64px' : '240px';

  return (
    <div className="dashboard-layout">
      {mobileOpen && (
        <div className="sidebar-overlay" onClick={() => setMobileOpen(false)} />
      )}

      <aside
        className={`sidebar ${collapsed ? 'collapsed' : ''} ${mobileOpen ? 'mobile-open' : ''}`}
        style={{ '--sidebar-width': sidebarWidth }}
      >
        <div className="sidebar-header">
          <div className="sidebar-brand" onClick={() => navigate('/dashboard')}>
            <div className="sidebar-logo">
              <Zap size={16} color="#fff" />
            </div>
            {!collapsed && (
              <span className="sidebar-title">
                Resume<span className="text-accent">IQ</span>
              </span>
            )}
          </div>
          <button
            className="btn btn-ghost btn-sm sidebar-collapse-btn"
            onClick={() => setCollapsed(!collapsed)}
            aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}
          >
            <ChevronLeft
              size={15}
              style={{
                transform: collapsed ? 'rotate(180deg)' : 'rotate(0)',
                transition: 'transform 0.2s ease',
              }}
            />
          </button>
        </div>

        <nav className="sidebar-nav">
          {NAV_ITEMS.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              onClick={() => setMobileOpen(false)}
              title={collapsed ? label : undefined}
            >
              <Icon size={18} />
              {!collapsed && <span>{label}</span>}
            </NavLink>
          ))}
          {isAdmin && (
            <NavLink
              to="/admin"
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              onClick={() => setMobileOpen(false)}
              title={collapsed ? 'Admin Panel' : undefined}
            >
              <Shield size={18} />
              {!collapsed && <span>Admin Panel</span>}
            </NavLink>
          )}
        </nav>

        <div className="sidebar-footer">
          <button className="sidebar-link" onClick={handleLogout} title={collapsed ? 'Logout' : undefined}>
            <LogOut size={18} />
            {!collapsed && <span>Logout</span>}
          </button>
        </div>
      </aside>

      <div className="dashboard-main" style={{ '--sidebar-width': sidebarWidth }}>
        <header className="topbar">
          <button className="btn btn-ghost btn-sm mobile-menu-btn" onClick={() => setMobileOpen(true)} aria-label="Open menu">
            <Menu size={18} />
          </button>
          <div style={{ flex: 1 }} />
          <div className="topbar-user">
            <div className="topbar-avatar">
              {user?.fullName?.charAt(0)?.toUpperCase() || 'U'}
            </div>
            <span className="topbar-name">{user?.fullName || 'User'}</span>
          </div>
        </header>

        <main className="dashboard-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
