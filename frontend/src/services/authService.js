import api from './api';

export const authService = {
  login: async (username, password) => {
    const response = await api.post('/auth/login', { username, password });
    if (response.data && response.data.data) {
      const { token, ...user } = response.data.data;
      localStorage.setItem('smart_supermarket_token', token);
      localStorage.setItem('smart_supermarket_user', JSON.stringify(user));
      return response.data.data;
    }
    return null;
  },

  register: async (userData) => {
    const response = await api.post('/auth/register', userData);
    return response.data;
  },

  getCurrentUser: async () => {
    const response = await api.get('/auth/me');
    return response.data.data;
  },

  logout: () => {
    localStorage.removeItem('smart_supermarket_token');
    localStorage.removeItem('smart_supermarket_user');
  },

  getStoredUser: () => {
    try {
      const userStr = localStorage.getItem('smart_supermarket_user');
      return userStr ? JSON.parse(userStr) : null;
    } catch {
      return null;
    }
  },

  isAuthenticated: () => {
    return !!localStorage.getItem('smart_supermarket_token');
  }
};
