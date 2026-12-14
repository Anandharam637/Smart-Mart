import api from './api';

export const arrangementService = {
  generateArrangement: async (config) => {
    const response = await api.post('/arrangements/generate', config);
    return response.data.data;
  },

  getActiveArrangement: async () => {
    const response = await api.get('/arrangements/active');
    return response.data.data;
  },

  getAllArrangements: async () => {
    const response = await api.get('/arrangements');
    return response.data.data;
  },

  getArrangementById: async (id) => {
    const response = await api.get(`/arrangements/${id}`);
    return response.data.data;
  },

  updateManualArrangement: async (id, updateData) => {
    const response = await api.put(`/arrangements/${id}`, updateData);
    return response.data.data;
  }
};
