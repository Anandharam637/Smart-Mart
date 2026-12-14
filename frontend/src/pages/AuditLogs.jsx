import React, { useState, useEffect } from 'react';
import { auditService } from '../services/auditService';
import { useNotification } from '../context/NotificationContext';
import { History, Filter, User, Tag, Calendar } from 'lucide-react';

export const AuditLogs = () => {
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionFilter, setActionFilter] = useState('');
  const [entityFilter, setEntityFilter] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  const { showError } = useNotification();

  const fetchLogs = async () => {
    try {
      setLoading(true);
      const params = {
        action: actionFilter || undefined,
        entityType: entityFilter || undefined,
        page,
        size: 15
      };
      const result = await auditService.getAuditLogs(params);
      setLogs(result.content || []);
      setTotalPages(result.totalPages || 0);
    } catch {
      showError('Failed to fetch audit logs');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLogs();
  }, [actionFilter, entityFilter, page]);

  return (
    <div>
      <div style={{ marginBottom: '1.5rem' }}>
        <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>System Activity & Audit Trail</h2>
        <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
          Immutable operational log recording all product modifications, arrangements, scans, and user logins
        </p>
      </div>

      {/* Filter Bar */}
      <div className="card" style={{ marginBottom: '1.25rem', padding: '0.85rem 1.25rem' }}>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
          <div style={{ minWidth: '180px' }}>
            <select
              className="form-select"
              value={actionFilter}
              onChange={(e) => {
                setActionFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Actions</option>
              <option value="LOGIN">LOGIN</option>
              <option value="PRODUCT_CREATED">PRODUCT_CREATED</option>
              <option value="PRODUCT_UPDATED">PRODUCT_UPDATED</option>
              <option value="ARRANGEMENT_GENERATED">ARRANGEMENT_GENERATED</option>
              <option value="BARCODE_SCANNED">BARCODE_SCANNED</option>
              <option value="REPORT_EXPORTED">REPORT_EXPORTED</option>
            </select>
          </div>

          <div style={{ minWidth: '180px' }}>
            <select
              className="form-select"
              value={entityFilter}
              onChange={(e) => {
                setEntityFilter(e.target.value);
                setPage(0);
              }}
            >
              <option value="">All Entities</option>
              <option value="PRODUCT">PRODUCT</option>
              <option value="ARRANGEMENT">ARRANGEMENT</option>
              <option value="SHELF">SHELF</option>
              <option value="AUTH">AUTH</option>
              <option value="REPORT">REPORT</option>
            </select>
          </div>
        </div>
      </div>

      {/* Logs Table */}
      <div className="card">
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>Timestamp</th>
                <th>Operator</th>
                <th>Action</th>
                <th>Target Entity</th>
                <th>Description</th>
                <th>Client IP</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>Loading audit logs...</td>
                </tr>
              ) : logs.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '2rem', color: '#64748b' }}>
                    No audit records match the current filter.
                  </td>
                </tr>
              ) : (
                logs.map((log) => (
                  <tr key={log.id}>
                    <td>
                      <span style={{ fontSize: '0.78rem', color: '#64748b' }}>
                        {new Date(log.timestamp).toLocaleString()}
                      </span>
                    </td>
                    <td>
                      <span style={{ fontWeight: 700, color: '#0f172a' }}>{log.username || 'System'}</span>
                    </td>
                    <td>
                      <span className="badge badge-primary">{log.action}</span>
                    </td>
                    <td>
                      <span style={{ fontSize: '0.75rem', fontWeight: 600 }}>{log.entityType} ({log.entityId || '-'})</span>
                    </td>
                    <td>
                      <span style={{ fontSize: '0.82rem', color: '#334155' }}>{log.description}</span>
                    </td>
                    <td>
                      <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>{log.ipAddress || '127.0.0.1'}</span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '1rem', fontSize: '0.85rem' }}>
            <span>Page {page + 1} of {totalPages}</span>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <button className="btn btn-secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>
                Previous
              </button>
              <button className="btn btn-secondary" disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>
                Next
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
};
