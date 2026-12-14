import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { dashboardService } from '../services/dashboardService';
import { useNotification } from '../context/NotificationContext';
import { formatRupees } from '../utils/currency';
import {
  Package,
  Layers,
  Grid3X3,
  Percent,
  AlertTriangle,
  Clock,
  Sparkles,
  TrendingUp,
  ScanLine,
  ArrowRight,
  ShieldAlert,
  IndianRupee
} from 'lucide-react';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Legend
} from 'recharts';

export const Dashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const { showError } = useNotification();
  const navigate = useNavigate();

  useEffect(() => {
    fetchDashboard();
  }, []);

  const fetchDashboard = async () => {
    try {
      setLoading(true);
      const summary = await dashboardService.getSummary();
      setData(summary);
    } catch (err) {
      showError('Failed to load dashboard metrics');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div style={{ display: 'flex', height: '60vh', alignItems: 'center', justifyContent: 'center' }}>
        <div style={{ width: '40px', height: '40px', border: '3px solid #e2e8f0', borderTopColor: '#4f46e5', borderRadius: '50%', animation: 'spin 0.8s linear infinite' }}></div>
      </div>
    );
  }

  if (!data) return null;

  return (
    <div>
      {/* 1. Top KPI Metrics */}
      <div className="metrics-grid">
        <div className="metric-card">
          <div className="metric-info">
            <h4>Total Inventory</h4>
            <div className="metric-value">{data.totalProducts}</div>
            <div className="metric-sub">Across {data.totalCategories} categories</div>
          </div>
          <div className="metric-icon-box" style={{ background: '#e0e7ff', color: '#4f46e5' }}>
            <Package size={22} />
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-info">
            <h4>Shelf Utilization</h4>
            <div className="metric-value">{data.shelfUtilizationPercentage}%</div>
            <div className="metric-sub">{data.occupiedSlots} of {data.totalSlots} slots filled</div>
          </div>
          <div className="metric-icon-box" style={{ background: '#dcfce7', color: '#16a34a' }}>
            <Percent size={22} />
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-info">
            <h4>Low Stock Items</h4>
            <div className="metric-value" style={{ color: data.lowStockCount > 0 ? '#dc2626' : 'inherit' }}>
              {data.lowStockCount}
            </div>
            <div className="metric-sub">Stock &lt; 15 units threshold</div>
          </div>
          <div className="metric-icon-box" style={{ background: '#fee2e2', color: '#dc2626' }}>
            <AlertTriangle size={22} />
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-info">
            <h4>Expiring Soon</h4>
            <div className="metric-value" style={{ color: data.expiringSoonCount > 0 ? '#d97706' : 'inherit' }}>
              {data.expiringSoonCount}
            </div>
            <div className="metric-sub">Expiring in next 7 days</div>
          </div>
          <div className="metric-icon-box" style={{ background: '#fef3c7', color: '#d97706' }}>
            <Clock size={22} />
          </div>
        </div>

        <div className="metric-card">
          <div className="metric-info">
            <h4>High Priority</h4>
            <div className="metric-value" style={{ color: '#059669' }}>
              {data.highPriorityCount}
            </div>
            <div className="metric-sub">Prime arrangement candidates</div>
          </div>
          <div className="metric-icon-box" style={{ background: '#ecfdf5', color: '#059669' }}>
            <Sparkles size={22} />
          </div>
        </div>
      </div>

      {/* 2. Charts Section */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(450px, 1fr))', gap: '1.5rem', marginBottom: '1.75rem' }}>
        {/* Category Breakdown (Donut Chart) */}
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Category Product Distribution</h3>
              <p style={{ fontSize: '0.78rem', color: '#64748b' }}>Inventory allocation across 8 departments</p>
            </div>
          </div>
          <div style={{ height: '280px', width: '100%' }}>
            <ResponsiveContainer>
              <PieChart>
                <Pie
                  data={data.categoryDistribution}
                  cx="50%"
                  cy="50%"
                  innerRadius={65}
                  outerRadius={95}
                  paddingAngle={4}
                  dataKey="value"
                  nameKey="name"
                >
                  {data.categoryDistribution.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color || '#4f46e5'} />
                  ))}
                </Pie>
                <Tooltip
                  formatter={(value, name) => [`${value} products`, name]}
                  contentStyle={{ background: '#ffffff', borderRadius: '8px', border: '1px solid #e2e8f0', fontSize: '0.85rem' }}
                />
                <Legend iconType="circle" wrapperStyle={{ fontSize: '0.75rem', paddingTop: '10px' }} />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Top 5 Popular Products (Bar Chart) */}
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Top 5 Popular Supermarket Items</h3>
              <p style={{ fontSize: '0.78rem', color: '#64748b' }}>Scored by historical customer velocity (0-100)</p>
            </div>
          </div>
          <div style={{ height: '280px', width: '100%' }}>
            <ResponsiveContainer>
              <BarChart data={data.topPopularProducts} margin={{ top: 10, right: 10, left: -20, bottom: 25 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                <XAxis
                  dataKey="productName"
                  angle={-15}
                  textAnchor="end"
                  tick={{ fontSize: 11, fill: '#64748b' }}
                />
                <YAxis domain={[0, 100]} tick={{ fontSize: 11, fill: '#64748b' }} />
                <Tooltip
                  formatter={(value) => [`${value} / 100`, 'Popularity Score']}
                  contentStyle={{ background: '#ffffff', borderRadius: '8px', border: '1px solid #e2e8f0', fontSize: '0.85rem' }}
                />
                <Bar dataKey="popularityScore" fill="#4f46e5" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>

      {/* 3. Shelf Utilization Progress & Top Profit Items */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(450px, 1fr))', gap: '1.5rem', marginBottom: '1.75rem' }}>
        {/* Shelf Bays Utilization */}
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Shelf Bay Capacity & Occupancy</h3>
              <p style={{ fontSize: '0.78rem', color: '#64748b' }}>Live slot occupancy per physical shelving rack</p>
            </div>
            <button
              onClick={() => navigate('/arrangement')}
              className="btn btn-secondary"
              style={{ fontSize: '0.75rem', padding: '0.35rem 0.75rem' }}
            >
              Arrangement Plan <ArrowRight size={14} />
            </button>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', marginTop: '0.5rem' }}>
            {data.shelfUtilization.map((shelf, idx) => (
              <div key={idx}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.82rem', fontWeight: 600, marginBottom: '0.3rem' }}>
                  <span>{shelf.shelfName}</span>
                  <span style={{ color: '#64748b' }}>
                    {shelf.occupiedSlots} / {shelf.totalSlots} Slots ({shelf.utilization}%)
                  </span>
                </div>
                <div style={{ height: '8px', background: '#f1f5f9', borderRadius: '4px', overflow: 'hidden' }}>
                  <div
                    style={{
                      height: '100%',
                      width: `${shelf.utilization}%`,
                      background: shelf.utilization > 80 ? 'linear-gradient(90deg, #10b981, #059669)' : 'linear-gradient(90deg, #6366f1, #4f46e5)',
                      borderRadius: '4px',
                      transition: 'width 0.5s ease'
                    }}
                  />
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Top Profitable Items */}
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Top Profit Margin Items</h3>
              <p style={{ fontSize: '0.78rem', color: '#64748b' }}>Highest net margin per unit sold</p>
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {data.topProfitableProducts.map((p) => (
              <div
                key={p.id}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  padding: '0.65rem 0.85rem',
                  background: '#f8fafc',
                  borderRadius: '10px',
                  border: '1px solid #f1f5f9'
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <img
                    src={p.imageUrl || 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=80'}
                    alt={p.productName}
                    style={{ width: '38px', height: '38px', borderRadius: '6px', objectFit: 'cover' }}
                  />
                  <div>
                    <div style={{ fontSize: '0.85rem', fontWeight: 700, color: '#0f172a' }}>{p.productName}</div>
                    <div style={{ fontSize: '0.72rem', color: '#64748b' }}>{p.categoryName} • Barcode: {p.barcode}</div>
                  </div>
                </div>
                <div style={{ textAlign: 'right' }}>
                  <div style={{ fontSize: '0.9rem', fontWeight: 800, color: '#059669' }}>
                    +{formatRupees(p.profit)}
                  </div>
                  <div style={{ fontSize: '0.7rem', color: '#64748b' }}>
                    Sell: {formatRupees(p.sellingPrice)}
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* 4. Urgent Action Widgets & Recent Activity */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '1.5rem' }}>
        {/* Low Stock Alerts */}
        <div className="card">
          <div className="card-header">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <ShieldAlert size={18} color="#dc2626" />
              <h3 className="card-title" style={{ color: '#dc2626' }}>Low Stock Warnings</h3>
            </div>
            <button onClick={() => navigate('/products?lowStock=true')} className="btn btn-secondary" style={{ fontSize: '0.72rem', padding: '0.25rem 0.6rem' }}>
              View All
            </button>
          </div>
          {data.lowStockProducts.length === 0 ? (
            <p style={{ color: '#16a34a', fontSize: '0.85rem' }}>All stock levels healthy.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {data.lowStockProducts.map((p) => (
                <div key={p.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.5rem 0.75rem', background: '#fff1f2', borderRadius: '8px', border: '1px solid #ffe4e6' }}>
                  <div>
                    <div style={{ fontSize: '0.82rem', fontWeight: 700, color: '#9f1239' }}>{p.productName}</div>
                    <div style={{ fontSize: '0.7rem', color: '#be123c' }}>Shelf: {p.currentSlotCode || 'Unassigned'}</div>
                  </div>
                  <span className="badge badge-danger">{p.stockQuantity} Left</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Expiring Soon Alerts */}
        <div className="card">
          <div className="card-header">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Clock size={18} color="#d97706" />
              <h3 className="card-title" style={{ color: '#d97706' }}>Expiring Soon Alerts</h3>
            </div>
            <button onClick={() => navigate('/products?expiringSoon=true')} className="btn btn-secondary" style={{ fontSize: '0.72rem', padding: '0.25rem 0.6rem' }}>
              View All
            </button>
          </div>
          {data.expiringSoonProducts.length === 0 ? (
            <p style={{ color: '#16a34a', fontSize: '0.85rem' }}>No products expiring in the next 7 days.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {data.expiringSoonProducts.map((p) => (
                <div key={p.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.5rem 0.75rem', background: '#fffbeb', borderRadius: '8px', border: '1px solid #fef3c7' }}>
                  <div>
                    <div style={{ fontSize: '0.82rem', fontWeight: 700, color: '#92400e' }}>{p.productName}</div>
                    <div style={{ fontSize: '0.7rem', color: '#b45309' }}>Expires: {p.expiryDate}</div>
                  </div>
                  <span className="badge badge-warning">Urgent Fronting</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Recent Barcode Scans */}
        <div className="card">
          <div className="card-header">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <ScanLine size={18} color="#0284c7" />
              <h3 className="card-title">Recent Barcode Scans</h3>
            </div>
            <button onClick={() => navigate('/scanner')} className="btn btn-secondary" style={{ fontSize: '0.72rem', padding: '0.25rem 0.6rem' }}>
              Scanner
            </button>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            {(data.recentScans || []).map((scan) => (
              <div key={scan.id} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '0.5rem 0.75rem', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
                <div>
                  <div style={{ fontSize: '0.82rem', fontWeight: 700, color: '#0f172a' }}>{scan.productName}</div>
                  <div style={{ fontSize: '0.7rem', color: '#64748b' }}>Code: {scan.barcode} • User: {scan.scannedBy}</div>
                </div>
                <span className="badge badge-info">{scan.scanType}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
