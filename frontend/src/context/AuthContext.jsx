import React, { createContext, useContext, useState, useEffect } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(authService.getStoredUser());
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = async () => {
      if (authService.isAuthenticated()) {
        try {
          const profile = await authService.getCurrentUser();
          setUser(profile);
          localStorage.setItem('smart_supermarket_user', JSON.stringify(profile));
        } catch {
          authService.logout();
          setUser(null);
        }
      }
      setLoading(false);
    };
    initAuth();
  }, []);

  const login = async (username, password) => {
    const data = await authService.login(username, password);
    if (data) {
      const profile = {
        id: data.id,
        username: data.username,
        email: data.email,
        fullName: data.fullName,
        role: data.role
      };
      setUser(profile);
      return profile;
    }
    return null;
  };

  const logout = () => {
    authService.logout();
    setUser(null);
  };

  const hasRole = (allowedRoles) => {
    if (!user || !user.role) return false;
    const cleanRole = user.role.replace('ROLE_', '').toUpperCase();
    return allowedRoles.some(r => r.replace('ROLE_', '').toUpperCase() === cleanRole);
  };

  const isAdmin = () => hasRole(['ADMIN']);
  const isManager = () => hasRole(['ADMIN', 'MANAGER']);
  const isStaff = () => hasRole(['ADMIN', 'MANAGER', 'STAFF']);

  return (
    <AuthContext.Provider value={{
      user,
      loading,
      login,
      logout,
      hasRole,
      isAdmin,
      isManager,
      isStaff,
      isAuthenticated: !!user
    }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};
