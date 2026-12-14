import api from './api';

export const settingService = {
  getSettings: async () => {
    const response = await api.get('/settings');
    return response.data.data;
  },

  updateSettings: async (settings) => {
    const response = await api.put('/settings', settings);
    return response.data.data;
  }
};
