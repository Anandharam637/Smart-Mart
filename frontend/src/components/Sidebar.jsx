import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  LayoutDashboard,
  Package,
  Layers,
  Grid3X3,
  Sparkles,
  ScanLine,
  FileBarChart,
  Users,
  History,
  Settings,
  LogOut,
  ShoppingBag
} from 'lucide-react';

export const Sidebar = () => {
  const { user, logout, isAdmin, isManager } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <aside className="sidebar">
      {/* Brand Header */}
      <div className="sidebar-header">
        <div className="sidebar-brand-icon">
          <ShoppingBag size={22} />
        </div>
        <div className="sidebar-brand-text">
          <h2>SMART MART</h2>
          <span>Retail System</span>
        </div>
      </div>

      {/* Navigation */}
      <nav className="sidebar-nav">
        <div className="nav-section-title">Core Operations</div>

        <NavLink to="/dashboard" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <LayoutDashboard size={18} />
          <span>Dashboard</span>
        </NavLink>

        <NavLink to="/products" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <Package size={18} />
          <span>Products</span>
        </NavLink>

        <NavLink to="/categories" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <Layers size={18} />
          <span>Categories</span>
        </NavLink>

        <NavLink to="/scanner" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <ScanLine size={18} />
          <span>Barcode Scanner</span>
        </NavLink>

        <div className="nav-section-title">Shelf Management</div>

        <NavLink to="/shelves" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <Grid3X3 size={18} />
          <span>Shelves & Bays</span>
        </NavLink>

        <NavLink to="/arrangement" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
          <Sparkles size={18} />
          <span>Smart Arrangement</span>
        </NavLink>

        {isManager() && (
          <>
            <div className="nav-section-title">Analytics & Reports</div>
            <NavLink to="/reports" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <FileBarChart size={18} />
              <span>Reports & Export</span>
            </NavLink>
          </>
        )}

        {isAdmin() && (
          <>
            <div className="nav-section-title">Administration</div>
            <NavLink to="/users" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Users size={18} />
              <span>User Accounts</span>
            </NavLink>

            <NavLink to="/audit-logs" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <History size={18} />
              <span>Audit Trail</span>
            </NavLink>

            <NavLink to="/settings" className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
              <Settings size={18} />
              <span>System Settings</span>
            </NavLink>
          </>
        )}
      </nav>

      {/* User Profile & Logout */}
      <div className="sidebar-footer">
        <div className="user-profile-pill">
          <div className="user-avatar">
            {user?.fullName ? user.fullName.charAt(0).toUpperCase() : 'U'}
          </div>
          <div className="user-details">
            <div className="user-name">{user?.fullName || user?.username}</div>
            <span className="user-role-badge">{user?.role || 'STAFF'}</span>
          </div>
          <button
            onClick={handleLogout}
            title="Logout"
            style={{
              background: 'none',
              border: 'none',
              color: '#94a3b8',
              cursor: 'pointer',
              padding: '6px',
              borderRadius: '6px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              transition: 'color 0.2s ease'
            }}
            onMouseEnter={(e) => (e.currentTarget.style.color = '#f87171')}
            onMouseLeave={(e) => (e.currentTarget.style.color = '#94a3b8')}
          >
            <LogOut size={18} />
          </button>
        </div>
      </div>
    </aside>
  );
};
