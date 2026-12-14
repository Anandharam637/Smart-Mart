import React, { useState, useEffect } from 'react';
import { settingService } from '../services/settingService';
import { useNotification } from '../context/NotificationContext';
import { Settings as SettingsIcon, Save, Store, Sliders, AlertTriangle } from 'lucide-react';

export const Settings = () => {
  const [settings, setSettings] = useState({
    'supermarket.name': 'Smart Supermarket',
    'supermarket.address': 'Metro Hypermarket Plaza, 500 Market St',
    'supermarket.phone': '+1 (800) 555-0199',
    'supermarket.currency': '₹',
    'supermarket.low_stock_threshold': '15',
    'supermarket.expiry_alert_days': '7',
    'algorithm.default_popularity_weight': '35',
    'algorithm.default_profit_weight': '25',
    'algorithm.default_category_weight': '20',
    'algorithm.default_demand_weight': '10',
    'algorithm.default_expiry_weight': '10'
  });
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  const { showSuccess, showError } = useNotification();

  useEffect(() => {
    fetchSettings();
  }, []);

  const fetchSettings = async () => {
    try {
      setLoading(true);
      const data = await settingService.getSettings();
      if (data && data.settings) {
        setSettings((prev) => ({ ...prev, ...data.settings }));
      }
    } catch {
      showError('Failed to fetch system settings');
    } finally {
      setLoading(false);
    }
  };

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      setSaving(true);
      await settingService.updateSettings(settings);
      showSuccess('System settings updated successfully!');
    } catch {
      showError('Failed to save system settings');
    } finally {
      setSaving(false);
    }
  };

  const handleChange = (key, val) => {
    setSettings((prev) => ({ ...prev, [key]: val }));
  };

  return (
    <div>
      <div style={{ marginBottom: '1.5rem' }}>
        <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>System Configuration & Parameters</h2>
        <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
          Tune supermarket metadata, inventory thresholds, and default arrangement engine weights
        </p>
      </div>

      <form onSubmit={handleSave}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(360px, 1fr))', gap: '1.5rem' }}>
          {/* Store Metadata */}
          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
              <Store size={20} color="#4f46e5" />
              <h3 className="card-title">Supermarket Identity</h3>
            </div>

            <div className="form-group">
              <label className="form-label">Store Brand Name</label>
              <input
                type="text"
                className="form-input"
                value={settings['supermarket.name'] || ''}
                onChange={(e) => handleChange('supermarket.name', e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Store Address</label>
              <input
                type="text"
                className="form-input"
                value={settings['supermarket.address'] || ''}
                onChange={(e) => handleChange('supermarket.address', e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Contact Phone</label>
              <input
                type="text"
                className="form-input"
                value={settings['supermarket.phone'] || ''}
                onChange={(e) => handleChange('supermarket.phone', e.target.value)}
              />
            </div>
          </div>

          {/* Alert Thresholds */}
          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1.25rem' }}>
              <AlertTriangle size={20} color="#f59e0b" />
              <h3 className="card-title">Inventory Alert Thresholds</h3>
            </div>

            <div className="form-group">
              <label className="form-label">Low Stock Warning Threshold (Units)</label>
              <input
                type="number"
                min="1"
                className="form-input"
                value={settings['supermarket.low_stock_threshold'] || '15'}
                onChange={(e) => handleChange('supermarket.low_stock_threshold', e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Expiry Urgency Alert (Days)</label>
              <input
                type="number"
                min="1"
                className="form-input"
                value={settings['supermarket.expiry_alert_days'] || '7'}
                onChange={(e) => handleChange('supermarket.expiry_alert_days', e.target.value)}
              />
            </div>
          </div>
        </div>

        <div style={{ marginTop: '1.5rem', display: 'flex', justifyContent: 'flex-end' }}>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Save size={16} /> {saving ? 'Saving...' : 'Save All Settings'}
          </button>
        </div>
      </form>
    </div>
  );
};
