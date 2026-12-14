import React from 'react';
import { BrowserRouter, Routes, Route, Navigate, useLocation } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { NotificationProvider } from './context/NotificationContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { Sidebar } from './components/Sidebar';
import { Navbar } from './components/Navbar';

// Pages
import { Login } from './pages/Login';
import { Dashboard } from './pages/Dashboard';
import { Products } from './pages/Products';
import { Categories } from './pages/Categories';
import { Shelves } from './pages/Shelves';
import { Arrangement } from './pages/Arrangement';
import { Scanner } from './pages/Scanner';
import { Reports } from './pages/Reports';
import { Users } from './pages/Users';
import { AuditLogs } from './pages/AuditLogs';
import { Settings } from './pages/Settings';
import { NotFound } from './pages/NotFound';

import './styles/index.css';
import './styles/shelf.css';

const Layout = ({ children, title, subtitle }) => {
  return (
    <div className="app-container">
      <Sidebar />
      <div className="main-wrapper">
        <Navbar title={title} subtitle={subtitle} />
        <main className="content-area">{children}</main>
      </div>
    </div>
  );
};

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />

      {/* Core Pages */}
      <Route
        path="/dashboard"
        element={
          <ProtectedRoute>
            <Layout title="Executive Overview" subtitle="Real-time supermarket KPIs, slot occupancy, and revenue trends">
              <Dashboard />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/products"
        element={
          <ProtectedRoute>
            <Layout title="Product Inventory" subtitle="Complete catalog of retail stock, cost margins, and assigned slots">
              <Products />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/categories"
        element={
          <ProtectedRoute>
            <Layout title="Category Hierarchy" subtitle="Department classification, color themes, and arrangement weights">
              <Categories />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/shelves"
        element={
          <ProtectedRoute>
            <Layout title="Shelves & Bays" subtitle="Physical aisle racks, tier configurations, and auto-generated slot maps">
              <Shelves />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/arrangement"
        element={
          <ProtectedRoute>
            <Layout title="Smart Shelf Arrangement" subtitle="Algorithmic product placement engine and interactive 2D drag-and-drop layout">
              <Arrangement />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/scanner"
        element={
          <ProtectedRoute>
            <Layout title="Barcode & QR Scanner" subtitle="Instant product recognition and intelligent shelf slot guidance">
              <Scanner />
            </Layout>
          </ProtectedRoute>
        }
      />

      {/* Manager & Admin Pages */}
      <Route
        path="/reports"
        element={
          <ProtectedRoute allowedRoles={['ADMIN', 'MANAGER']}>
            <Layout title="Reports & Data Exports" subtitle="MySQL data extraction with streaming CSV, Apache POI Excel, and OpenPDF downloads">
              <Reports />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/users"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <Layout title="User Accounts & RBAC" subtitle="Staff credential management and role-based permissions">
              <Users />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/audit-logs"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <Layout title="System Audit Trail" subtitle="Traceable log of product updates, shelf modifications, and security logins">
              <AuditLogs />
            </Layout>
          </ProtectedRoute>
        }
      />

      <Route
        path="/settings"
        element={
          <ProtectedRoute allowedRoles={['ADMIN']}>
            <Layout title="System Configuration" subtitle="Global supermarket profile, alert thresholds, and default algorithm parameters">
              <Settings />
            </Layout>
          </ProtectedRoute>
        }
      />

      {/* Root redirect */}
      <Route path="/" element={<Navigate to="/dashboard" replace />} />
      <Route path="*" element={<NotFound />} />
    </Routes>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <NotificationProvider>
          <AppRoutes />
        </NotificationProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
