import api from './api';

export const userService = {
  getAllUsers: async () => {
    const response = await api.get('/users');
    return response.data.data;
  },

  createUser: async (userData) => {
    const response = await api.post('/users', userData);
    return response.data.data;
  },

  updateRole: async (id, role) => {
    const response = await api.put(`/users/${id}/role`, { role });
    return response.data.data;
  },

  toggleActive: async (id) => {
    const response = await api.put(`/users/${id}/toggle-active`);
    return response.data.data;
  }
};
