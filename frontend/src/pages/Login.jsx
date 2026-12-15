import React, { useState } from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { authService } from '../services/authService';
import { useNotification } from '../context/NotificationContext';
import { ShoppingBag, Lock, User, Mail, Key, ArrowRight, ShieldCheck, UserPlus, LogIn } from 'lucide-react';

export const Login = () => {
  const [isRegisterMode, setIsRegisterMode] = useState(false);
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [regForm, setRegForm] = useState({
    fullName: '',
    username: '',
    email: '',
    password: '',
    roleName: 'STAFF'
  });
  const [loading, setLoading] = useState(false);

  const { login } = useAuth();
  const { showSuccess, showError } = useNotification();
  const navigate = useNavigate();
  const location = useLocation();

  const from = location.state?.from?.pathname || '/dashboard';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const user = await login(username, password);
      if (user) {
        showSuccess(`Welcome back, ${user.fullName || user.username}!`);
        navigate(from, { replace: true });
      }
    } catch (err) {
      showError(err.response?.data?.message || 'Invalid username or password');
    } finally {
      setLoading(false);
    }
  };

  const handleRegisterSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      await authService.register(regForm);
      showSuccess(`Account '@${regForm.username.trim()}' created! You can now sign in.`);
      setUsername(regForm.username.trim());
      setPassword(regForm.password);
      setRegForm({ fullName: '', username: '', email: '', password: '', roleName: 'STAFF' });
      setIsRegisterMode(false);
    } catch (err) {
      const msg = err.response?.data?.details?.[0] || err.response?.data?.message || 'Registration failed';
      showError(msg);
    } finally {
      setLoading(false);
    }
  };

  const handleQuickFill = (userType) => {
    setIsRegisterMode(false);
    if (userType === 'admin') {
      setUsername('admin');
      setPassword('admin123');
    } else if (userType === 'manager') {
      setUsername('manager');
      setPassword('manager123');
    } else if (userType === 'staff') {
      setUsername('staff');
      setPassword('staff123');
    }
  };

  return (
    <div style={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'radial-gradient(circle at top left, #1e1b4b 0%, #0f172a 50%, #020617 100%)',
      padding: '1.5rem'
    }}>
      <div style={{
        background: 'rgba(255, 255, 255, 0.05)',
        backdropFilter: 'blur(16px)',
        border: '1px solid rgba(255, 255, 255, 0.1)',
        borderRadius: '24px',
        padding: '2.5rem',
        maxWidth: '460px',
        width: '100%',
        boxShadow: '0 25px 50px -12px rgba(0, 0, 0, 0.5)'
      }}>
        {/* Brand Header */}
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div style={{
            width: '56px',
            height: '56px',
            background: 'linear-gradient(135deg, #6366f1 0%, #4f46e5 100%)',
            borderRadius: '16px',
            display: 'inline-flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: 'white',
            boxShadow: '0 8px 20px rgba(99, 102, 241, 0.4)',
            marginBottom: '1rem'
          }}>
            <ShoppingBag size={28} />
          </div>
          <h2 style={{ fontSize: '1.6rem', color: '#ffffff', fontWeight: 800, letterSpacing: '-0.02em' }}>
            Smart Supermarket
          </h2>
          <p style={{ color: '#94a3b8', fontSize: '0.85rem', marginTop: '0.25rem' }}>
            Product Arrangement & Shelf Optimization System
          </p>
        </div>

        {/* Login / Register Form */}
        {!isRegisterMode ? (
          <form onSubmit={handleSubmit}>
            <div className="form-group" style={{ marginBottom: '1.25rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Username or Email</label>
              <div style={{ position: 'relative' }}>
                <User size={18} color="#64748b" style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)' }} />
                <input
                  type="text"
                  className="form-input"
                  style={{ paddingLeft: '2.4rem', background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  required
                  placeholder="Enter username"
                />
              </div>
            </div>

            <div className="form-group" style={{ marginBottom: '1.5rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Password</label>
              <div style={{ position: 'relative' }}>
                <Lock size={18} color="#64748b" style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)' }} />
                <input
                  type="password"
                  className="form-input"
                  style={{ paddingLeft: '2.4rem', background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                  placeholder="Enter password"
                />
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', padding: '0.75rem', fontSize: '0.95rem', borderRadius: '12px' }}
              disabled={loading}
            >
              {loading ? 'Authenticating...' : (
                <>
                  <span>Sign In to Dashboard</span>
                  <ArrowRight size={18} />
                </>
              )}
            </button>

            <button
              type="button"
              onClick={() => setIsRegisterMode(true)}
              style={{
                width: '100%',
                marginTop: '0.75rem',
                padding: '0.6rem',
                borderRadius: '10px',
                background: 'rgba(255, 255, 255, 0.06)',
                border: '1px solid rgba(255, 255, 255, 0.14)',
                color: '#e2e8f0',
                fontSize: '0.84rem',
                fontWeight: 600,
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                gap: '0.45rem'
              }}
            >
              <UserPlus size={16} /> Add New User / Create Account
            </button>
          </form>
        ) : (
          <form onSubmit={handleRegisterSubmit}>
            <div className="form-group" style={{ marginBottom: '0.9rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Full Name</label>
              <input
                type="text"
                className="form-input"
                style={{ background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                value={regForm.fullName}
                onChange={(e) => setRegForm({ ...regForm, fullName: e.target.value })}
                required
                placeholder="e.g. Priya Sharma"
              />
            </div>

            <div className="form-group" style={{ marginBottom: '0.9rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Username (min 3 chars)</label>
              <div style={{ position: 'relative' }}>
                <User size={18} color="#64748b" style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)' }} />
                <input
                  type="text"
                  className="form-input"
                  style={{ paddingLeft: '2.4rem', background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                  value={regForm.username}
                  onChange={(e) => setRegForm({ ...regForm, username: e.target.value })}
                  required
                  minLength={3}
                  placeholder="Enter username"
                />
              </div>
            </div>

            <div className="form-group" style={{ marginBottom: '0.9rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Email Address</label>
              <div style={{ position: 'relative' }}>
                <Mail size={18} color="#64748b" style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)' }} />
                <input
                  type="email"
                  className="form-input"
                  style={{ paddingLeft: '2.4rem', background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                  value={regForm.email}
                  onChange={(e) => setRegForm({ ...regForm, email: e.target.value })}
                  required
                  placeholder="user@supermarket.com"
                />
              </div>
            </div>

            <div className="form-group" style={{ marginBottom: '0.9rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Password (min 6 chars)</label>
              <div style={{ position: 'relative' }}>
                <Lock size={18} color="#64748b" style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)' }} />
                <input
                  type="password"
                  className="form-input"
                  style={{ paddingLeft: '2.4rem', background: 'rgba(15, 23, 42, 0.6)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                  value={regForm.password}
                  onChange={(e) => setRegForm({ ...regForm, password: e.target.value })}
                  required
                  minLength={6}
                  placeholder="Enter password"
                />
              </div>
            </div>

            <div className="form-group" style={{ marginBottom: '1.25rem' }}>
              <label className="form-label" style={{ color: '#cbd5e1' }}>Role</label>
              <select
                className="form-select"
                style={{ background: 'rgba(15, 23, 42, 0.85)', border: '1px solid rgba(255, 255, 255, 0.15)', color: '#ffffff' }}
                value={regForm.roleName}
                onChange={(e) => setRegForm({ ...regForm, roleName: e.target.value })}
              >
                <option value="STAFF">Floor Staff</option>
                <option value="MANAGER">Store Manager</option>
              </select>
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', padding: '0.75rem', fontSize: '0.95rem', borderRadius: '12px' }}
              disabled={loading}
            >
              <UserPlus size={18} />
              <span>{loading ? 'Creating Account...' : 'Create User Account'}</span>
            </button>

            <button
              type="button"
              onClick={() => setIsRegisterMode(false)}
              style={{
                width: '100%',
                marginTop: '0.75rem',
                padding: '0.6rem',
                borderRadius: '10px',
                background: 'rgba(255, 255, 255, 0.06)',
                border: '1px solid rgba(255, 255, 255, 0.14)',
                color: '#e2e8f0',
                fontSize: '0.84rem',
                fontWeight: 600,
                cursor: 'pointer',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                gap: '0.45rem'
              }}
            >
              <LogIn size={16} /> Back to Sign In
            </button>
          </form>
        )}

        {/* Quick Demo Credentials Fill */}
        <div style={{ marginTop: '2rem', borderTop: '1px solid rgba(255, 255, 255, 0.1)', paddingTop: '1.25rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', color: '#94a3b8', fontSize: '0.75rem', fontWeight: 600, textTransform: 'uppercase', marginBottom: '0.75rem' }}>
            <ShieldCheck size={14} /> Quick Demo Login Profiles:
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '0.5rem' }}>
            <button
              type="button"
              onClick={() => handleQuickFill('admin')}
              style={{
                background: 'rgba(99, 102, 241, 0.15)',
                border: '1px solid rgba(99, 102, 241, 0.3)',
                color: '#c7d2fe',
                padding: '0.45rem',
                borderRadius: '8px',
                fontSize: '0.75rem',
                fontWeight: 700,
                cursor: 'pointer'
              }}
            >
              ADMIN
            </button>
            <button
              type="button"
              onClick={() => handleQuickFill('manager')}
              style={{
                background: 'rgba(16, 185, 129, 0.15)',
                border: '1px solid rgba(16, 185, 129, 0.3)',
                color: '#a7f3d0',
                padding: '0.45rem',
                borderRadius: '8px',
                fontSize: '0.75rem',
                fontWeight: 700,
                cursor: 'pointer'
              }}
            >
              MANAGER
            </button>
            <button
              type="button"
              onClick={() => handleQuickFill('staff')}
              style={{
                background: 'rgba(245, 158, 11, 0.15)',
                border: '1px solid rgba(245, 158, 11, 0.3)',
                color: '#fde68a',
                padding: '0.45rem',
                borderRadius: '8px',
                fontSize: '0.75rem',
                fontWeight: 700,
                cursor: 'pointer'
              }}
            >
              STAFF
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
