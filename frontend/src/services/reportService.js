import api from './api';

export const reportService = {
  getReportData: async (params) => {
    const response = await api.get('/reports/data', { params });
    return response.data.data;
  },

  downloadReport: async (reportType, format, params = {}) => {
    const queryParams = { ...params, reportType, format };
    let endpoint = `/reports/export/${format.toLowerCase()}`;

    const response = await api.get(endpoint, {
      params: queryParams,
      responseType: 'blob'
    });

    // Determine filename from response header or default
    let filename = `supermarket-${reportType.toLowerCase()}-report.${format === 'excel' ? 'xlsx' : format.toLowerCase()}`;
    const disposition = response.headers['content-disposition'];
    if (disposition && disposition.indexOf('filename=') !== -1) {
      const match = disposition.match(/filename="?([^"]+)"?/);
      if (match && match[1]) {
        filename = match[1];
      }
    }

    // Trigger browser file download
    const blob = new Blob([response.data], {
      type: format === 'pdf' ? 'application/pdf'
            : format === 'excel' ? 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
            : 'text/csv'
    });

    const downloadUrl = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = downloadUrl;
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(downloadUrl);

    return true;
  }
};
