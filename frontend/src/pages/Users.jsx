import React, { useState, useEffect } from 'react';
import { userService } from '../services/userService';
import { useNotification } from '../context/NotificationContext';
import { Modal } from '../components/Modal';
import { Users as UsersIcon, Shield, CheckCircle, XCircle, UserCheck, UserPlus } from 'lucide-react';

export const Users = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isAddModalOpen, setIsAddModalOpen] = useState(false);
  const [creating, setCreating] = useState(false);
  const [newUser, setNewUser] = useState({
    fullName: '',
    username: '',
    email: '',
    password: '',
    roleName: 'STAFF'
  });
  const { showSuccess, showError } = useNotification();

  const fetchUsers = async () => {
    try {
      setLoading(true);
      const data = await userService.getAllUsers();
      setUsers(data);
    } catch {
      showError('Failed to load user accounts');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUsers();
  }, []);

  const handleRoleChange = async (userId, newRole) => {
    try {
      await userService.updateRole(userId, newRole);
      showSuccess(`User role updated to ${newRole}`);
      fetchUsers();
    } catch {
      showError('Failed to update user role');
    }
  };

  const handleToggleActive = async (userId) => {
    try {
      await userService.toggleActive(userId);
      showSuccess('User active status toggled');
      fetchUsers();
    } catch {
      showError('Failed to toggle status');
    }
  };

  const handleCreateUser = async (e) => {
    e.preventDefault();
    try {
      setCreating(true);
      const created = await userService.createUser(newUser);
      showSuccess(`User '@${created.username}' created successfully!`);
      setIsAddModalOpen(false);
      setNewUser({
        fullName: '',
        username: '',
        email: '',
        password: '',
        roleName: 'STAFF'
      });
      fetchUsers();
    } catch (err) {
      const msg = err.response?.data?.details?.[0] || err.response?.data?.message || 'Failed to create user';
      showError(msg);
    } finally {
      setCreating(false);
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>User Accounts & Access Control</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Manage supermarket staff, operations managers, and system administrators (RBAC)
          </p>
        </div>

        <button
          type="button"
          className="btn btn-primary"
          onClick={() => setIsAddModalOpen(true)}
        >
          <UserPlus size={16} /> Add New User
        </button>
      </div>

      <div className="card">
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>User Account</th>
                <th>Email Address</th>
                <th>Access Role</th>
                <th>Status</th>
                <th>Created Date</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>Loading accounts...</td>
                </tr>
              ) : (
                users.map((u) => (
                  <tr key={u.id}>
                    <td>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                        <div style={{ width: '36px', height: '36px', borderRadius: '50%', background: '#e0e7ff', color: '#4f46e5', display: 'flex', alignItems: 'center', justifyContent: 'center', fontWeight: 700 }}>
                          {u.fullName ? u.fullName.charAt(0) : u.username.charAt(0)}
                        </div>
                        <div>
                          <div style={{ fontWeight: 700, color: '#0f172a' }}>{u.fullName || u.username}</div>
                          <div style={{ fontSize: '0.72rem', color: '#64748b' }}>@{u.username}</div>
                        </div>
                      </div>
                    </td>
                    <td>{u.email}</td>
                    <td>
                      <select
                        className="form-select"
                        style={{ padding: '0.3rem 0.5rem', fontSize: '0.8rem', width: '130px' }}
                        value={u.role}
                        onChange={(e) => handleRoleChange(u.id, e.target.value)}
                      >
                        <option value="ADMIN">ADMIN</option>
                        <option value="MANAGER">MANAGER</option>
                        <option value="STAFF">STAFF</option>
                      </select>
                    </td>
                    <td>
                      <span className={`badge ${u.active ? 'badge-success' : 'badge-danger'}`}>
                        {u.active ? 'Active' : 'Disabled'}
                      </span>
                    </td>
                    <td>
                      <span style={{ fontSize: '0.78rem', color: '#64748b' }}>
                        {u.createdAt ? new Date(u.createdAt).toLocaleDateString() : 'N/A'}
                      </span>
                    </td>
                    <td style={{ textAlign: 'right' }}>
                      <button
                        onClick={() => handleToggleActive(u.id)}
                        className={`btn ${u.active ? 'btn-secondary' : 'btn-success'}`}
                        style={{ fontSize: '0.75rem', padding: '0.3rem 0.65rem' }}
                      >
                        {u.active ? 'Disable' : 'Activate'}
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {/* Add New User Modal */}
      <Modal
        isOpen={isAddModalOpen}
        onClose={() => !creating && setIsAddModalOpen(false)}
        title="Add New User Account"
        maxWidth="500px"
      >
        <form onSubmit={handleCreateUser}>
          <div className="form-group">
            <label className="form-label">Full Name *</label>
            <input
              type="text"
              className="form-input"
              required
              placeholder="e.g. Priya Sharma"
              value={newUser.fullName}
              onChange={(e) => setNewUser({ ...newUser, fullName: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Username *</label>
            <input
              type="text"
              className="form-input"
              required
              minLength={3}
              maxLength={50}
              placeholder="e.g. priya.staff"
              value={newUser.username}
              onChange={(e) => setNewUser({ ...newUser, username: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Email Address *</label>
            <input
              type="email"
              className="form-input"
              required
              placeholder="e.g. priya@supermarket.com"
              value={newUser.email}
              onChange={(e) => setNewUser({ ...newUser, email: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password * (min 6 characters)</label>
            <input
              type="password"
              className="form-input"
              required
              minLength={6}
              placeholder="Enter temporary password"
              value={newUser.password}
              onChange={(e) => setNewUser({ ...newUser, password: e.target.value })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Access Role *</label>
            <select
              className="form-select"
              value={newUser.roleName}
              onChange={(e) => setNewUser({ ...newUser, roleName: e.target.value })}
            >
              <option value="STAFF">STAFF — Catalog, Shelf View & Billing Scanner</option>
              <option value="MANAGER">MANAGER — Operations, Inventory & Reports</option>
              <option value="ADMIN">ADMIN — Full System & User Control</option>
            </select>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.25rem' }}>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => setIsAddModalOpen(false)}
              disabled={creating}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-primary" disabled={creating}>
              <UserPlus size={16} /> {creating ? 'Creating...' : 'Create User'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
};
