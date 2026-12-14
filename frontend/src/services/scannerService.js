import api from './api';

export const scannerService = {
  scanCode: async (code, scanType = 'BARCODE') => {
    const response = await api.post('/scanner/scan', { code, scanType });
    return response.data.data;
  },

  lookupBarcode: async (barcode) => {
    const response = await api.get(`/scanner/product/${encodeURIComponent(barcode)}`);
    return response.data.data;
  },

  generateBill: async (items) => {
    const response = await api.post('/scanner/bill', { items });
    return response.data.data;
  }
};
