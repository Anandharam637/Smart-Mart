import api from './api';

export const shelfService = {
  getAllShelves: async () => {
    const response = await api.get('/shelves');
    return response.data.data;
  },

  getShelfById: async (id) => {
    const response = await api.get(`/shelves/${id}`);
    return response.data.data;
  },

  createShelf: async (shelfData) => {
    const response = await api.post('/shelves', shelfData);
    return response.data.data;
  },

  updateShelf: async (id, shelfData) => {
    const response = await api.put(`/shelves/${id}`, shelfData);
    return response.data.data;
  },

  deleteShelf: async (id) => {
    const response = await api.delete(`/shelves/${id}`);
    return response.data;
  }
};
