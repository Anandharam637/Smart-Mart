import React, { useState, useEffect } from 'react';
import { reportService } from '../services/reportService';
import { categoryService } from '../services/categoryService';
import { useNotification } from '../context/NotificationContext';
import {
  FileBarChart,
  Download,
  FileSpreadsheet,
  FileText,
  FileCode,
  Filter,
  RefreshCw,
  Package,
  Layers,
  Sparkles,
  TrendingUp,
  Clock,
  History
} from 'lucide-react';

export const Reports = () => {
  const [reportType, setReportType] = useState('INVENTORY');
  const [categories, setCategories] = useState([]);
  const [reportData, setReportData] = useState([]);
  const [reportTitle, setReportTitle] = useState('Product Inventory Report');
  const [loading, setLoading] = useState(true);
  const [downloadingFormat, setDownloadingFormat] = useState(null);

  const [filters, setFilters] = useState({
    categoryId: '',
    stockStatus: 'ALL',
    startDate: '',
    endDate: ''
  });

  const { showSuccess, showError, showInfo } = useNotification();

  const reportTabs = [
    { id: 'INVENTORY', label: 'Inventory & Stock', icon: Package },
    { id: 'SHELF_UTILIZATION', label: 'Shelf Utilization', icon: Layers },
    { id: 'ARRANGEMENT', label: 'Arrangement Plan', icon: Sparkles },
    { id: 'SALES', label: 'Sales & Profit', icon: TrendingUp },
    { id: 'EXPIRY', label: 'Expiry Urgency', icon: Clock },
    { id: 'AUDIT', label: 'Audit Trail', icon: History }
  ];

  const fetchReport = async () => {
    try {
      setLoading(true);
      const params = {
        reportType,
        categoryId: filters.categoryId || undefined,
        stockStatus: filters.stockStatus !== 'ALL' ? filters.stockStatus : undefined,
        startDate: filters.startDate || undefined,
        endDate: filters.endDate || undefined
      };
      const result = await reportService.getReportData(params);
      setReportTitle(result.title || 'Supermarket Report');
      setReportData(result.data || []);
    } catch {
      showError('Failed to fetch report data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    categoryService.getAllCategories().then(setCategories).catch(() => {});
  }, []);

  useEffect(() => {
    fetchReport();
  }, [reportType, filters]);

  const handleDownload = async (format) => {
    try {
      setDownloadingFormat(format);
      showInfo(`Preparing ${format.toUpperCase()} export from MySQL database...`);
      await reportService.downloadReport(reportType, format, {
        categoryId: filters.categoryId || undefined,
        stockStatus: filters.stockStatus !== 'ALL' ? filters.stockStatus : undefined,
        startDate: filters.startDate || undefined,
        endDate: filters.endDate || undefined
      });
      showSuccess(`${reportType} report exported to ${format.toUpperCase()} successfully!`);
    } catch {
      showError(`Export to ${format.toUpperCase()} failed`);
    } finally {
      setDownloadingFormat(null);
    }
  };

  const headers = reportData.length > 0 ? Object.keys(reportData[0]) : [];

  return (
    <div>
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Business Reports & Export Center</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Real-time MySQL data extraction and multi-format document generation (CSV, Apache POI Excel, OpenPDF)
          </p>
        </div>

        {/* Download Buttons */}
        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          <button
            onClick={() => handleDownload('csv')}
            disabled={downloadingFormat !== null}
            className="btn btn-secondary"
            style={{ fontSize: '0.82rem', padding: '0.5rem 0.9rem' }}
          >
            <FileCode size={16} />
            <span>{downloadingFormat === 'csv' ? 'Exporting...' : 'Download CSV'}</span>
          </button>

          <button
            onClick={() => handleDownload('excel')}
            disabled={downloadingFormat !== null}
            className="btn btn-secondary"
            style={{ fontSize: '0.82rem', padding: '0.5rem 0.9rem', color: '#16a34a', borderColor: '#bbf7d0', background: '#f0fdf4' }}
          >
            <FileSpreadsheet size={16} />
            <span>{downloadingFormat === 'excel' ? 'Exporting...' : 'Excel (.xlsx)'}</span>
          </button>

          <button
            onClick={() => handleDownload('pdf')}
            disabled={downloadingFormat !== null}
            className="btn btn-secondary"
            style={{ fontSize: '0.82rem', padding: '0.5rem 0.9rem', color: '#dc2626', borderColor: '#fecdd3', background: '#fff1f2' }}
          >
            <FileText size={16} />
            <span>{downloadingFormat === 'pdf' ? 'Exporting...' : 'PDF Document'}</span>
          </button>
        </div>
      </div>

      {/* Report Domain Tabs */}
      <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
        {reportTabs.map((tab) => {
          const Icon = tab.icon;
          const isActive = reportType === tab.id;
          return (
            <button
              key={tab.id}
              onClick={() => setReportType(tab.id)}
              style={{
                display: 'flex',
                alignItems: 'center',
                gap: '0.5rem',
                padding: '0.6rem 1rem',
                borderRadius: '10px',
                border: isActive ? '1px solid #4f46e5' : '1px solid #e2e8f0',
                background: isActive ? '#4f46e5' : '#ffffff',
                color: isActive ? '#ffffff' : '#475569',
                fontSize: '0.84rem',
                fontWeight: 600,
                cursor: 'pointer',
                boxShadow: isActive ? '0 2px 8px rgba(79, 70, 229, 0.25)' : 'none',
                transition: 'all 0.2s ease'
              }}
            >
              <Icon size={16} />
              <span>{tab.label}</span>
            </button>
          );
        })}
      </div>

      {/* Filter Parameters */}
      <div className="card" style={{ marginBottom: '1.5rem', padding: '1rem 1.25rem' }}>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'center' }}>
          {reportType === 'INVENTORY' && (
            <>
              <div style={{ minWidth: '180px' }}>
                <select
                  className="form-select"
                  value={filters.categoryId}
                  onChange={(e) => setFilters({ ...filters, categoryId: e.target.value })}
                >
                  <option value="">All Categories</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.categoryName}</option>
                  ))}
                </select>
              </div>

              <div style={{ minWidth: '160px' }}>
                <select
                  className="form-select"
                  value={filters.stockStatus}
                  onChange={(e) => setFilters({ ...filters, stockStatus: e.target.value })}
                >
                  <option value="ALL">All Stock Levels</option>
                  <option value="LOW_STOCK">Low Stock (&le;15)</option>
                  <option value="OUT_OF_STOCK">Out of Stock (0)</option>
                </select>
              </div>
            </>
          )}

          {reportType === 'SALES' && (
            <>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span style={{ fontSize: '0.8rem', color: '#64748b' }}>From:</span>
                <input
                  type="date"
                  className="form-input"
                  value={filters.startDate}
                  onChange={(e) => setFilters({ ...filters, startDate: e.target.value })}
                />
              </div>

              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span style={{ fontSize: '0.8rem', color: '#64748b' }}>To:</span>
                <input
                  type="date"
                  className="form-input"
                  value={filters.endDate}
                  onChange={(e) => setFilters({ ...filters, endDate: e.target.value })}
                />
              </div>
            </>
          )}

          <button
            onClick={fetchReport}
            className="btn btn-secondary"
            style={{ fontSize: '0.8rem', padding: '0.5rem 0.85rem' }}
          >
            <RefreshCw size={14} /> Refresh Data
          </button>
        </div>
      </div>

      {/* Report Data Table Preview */}
      <div className="card">
        <div className="card-header" style={{ marginBottom: '0.75rem' }}>
          <div>
            <h3 className="card-title">{reportTitle}</h3>
            <span style={{ fontSize: '0.75rem', color: '#64748b' }}>
              Previewing {reportData.length} records extracted directly from database
            </span>
          </div>
        </div>

        {loading ? (
          <div style={{ display: 'flex', height: '30vh', alignItems: 'center', justifyContent: 'center' }}>
            <div style={{ width: '32px', height: '32px', border: '3px solid #e2e8f0', borderTopColor: '#4f46e5', borderRadius: '50%', animation: 'spin 0.8s linear infinite' }}></div>
          </div>
        ) : reportData.length === 0 ? (
          <div style={{ textAlign: 'center', padding: '3rem', color: '#64748b' }}>
            No records found matching the specified report criteria.
          </div>
        ) : (
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  {headers.map((h, i) => (
                    <th key={i}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {reportData.map((row, rowIdx) => (
                  <tr key={rowIdx}>
                    {headers.map((h, colIdx) => (
                      <td key={colIdx}>
                        {row[h] !== null && row[h] !== undefined ? row[h].toString() : '-'}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};
