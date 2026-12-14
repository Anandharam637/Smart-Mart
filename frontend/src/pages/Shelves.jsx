import React, { useState, useEffect } from 'react';
import { shelfService } from '../services/shelfService';
import { useNotification } from '../context/NotificationContext';
import { useAuth } from '../context/AuthContext';
import { ShelfVisualizer } from '../components/ShelfVisualizer';
import { Modal } from '../components/Modal';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { Grid3X3, Plus, Edit2, Trash2, Eye, LayoutGrid } from 'lucide-react';

export const Shelves = () => {
  const [shelves, setShelves] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingShelf, setEditingShelf] = useState(null);
  const [deletingShelfId, setDeletingShelfId] = useState(null);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [activeView, setActiveView] = useState('visual'); // 'visual' | 'table'

  const [formData, setFormData] = useState({
    shelfCode: '',
    shelfName: '',
    aisle: 'Aisle A',
    section: 'Section 1',
    numberOfRows: 3,
    numberOfColumns: 4,
    width: 120.0,
    height: 180.0
  });

  const { showSuccess, showError } = useNotification();
  const { isManager } = useAuth();

  const fetchShelves = async () => {
    try {
      setLoading(true);
      const data = await shelfService.getAllShelves();
      setShelves(data);
    } catch {
      showError('Failed to load shelf data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchShelves();
  }, []);

  const handleOpenAdd = () => {
    setEditingShelf(null);
    setFormData({
      shelfCode: 'SH-F' + (shelves.length + 1),
      shelfName: 'Gourmet Specialties Rack',
      aisle: 'Aisle F',
      section: 'Section 1',
      numberOfRows: 3,
      numberOfColumns: 4,
      width: 120.0,
      height: 180.0
    });
    setIsModalOpen(true);
  };

  const handleOpenEdit = (shelf) => {
    setEditingShelf(shelf);
    setFormData({
      shelfCode: shelf.shelfCode,
      shelfName: shelf.shelfName,
      aisle: shelf.aisle,
      section: shelf.section,
      numberOfRows: shelf.numberOfRows,
      numberOfColumns: shelf.numberOfColumns,
      width: shelf.width || 120.0,
      height: shelf.height || 180.0
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...formData,
        numberOfRows: Number(formData.numberOfRows),
        numberOfColumns: Number(formData.numberOfColumns),
        width: Number(formData.width),
        height: Number(formData.height)
      };

      if (editingShelf) {
        await shelfService.updateShelf(editingShelf.id, payload);
        showSuccess(`Shelf '${payload.shelfCode}' updated successfully`);
      } else {
        await shelfService.createShelf(payload);
        showSuccess(`Shelf '${payload.shelfCode}' created with auto-generated slots!`);
      }
      setIsModalOpen(false);
      fetchShelves();
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to save shelf');
    }
  };

  const handleDelete = async () => {
    if (!deletingShelfId) return;
    try {
      await shelfService.deleteShelf(deletingShelfId);
      showSuccess('Shelf deactivated successfully');
      fetchShelves();
    } catch {
      showError('Failed to deactivate shelf');
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Supermarket Shelving & Bay Layouts</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Manage physical aisle racks, bay dimensions, and slot configurations ({shelves.length} active racks)
          </p>
        </div>

        <div style={{ display: 'flex', gap: '0.75rem' }}>
          <div style={{ background: '#f1f5f9', padding: '3px', borderRadius: '10px', display: 'flex' }}>
            <button
              onClick={() => setActiveView('visual')}
              style={{
                background: activeView === 'visual' ? '#ffffff' : 'transparent',
                border: 'none',
                padding: '0.45rem 0.85rem',
                borderRadius: '8px',
                fontSize: '0.8rem',
                fontWeight: 600,
                color: activeView === 'visual' ? '#4f46e5' : '#64748b',
                cursor: 'pointer',
                boxShadow: activeView === 'visual' ? '0 2px 4px rgba(0,0,0,0.05)' : 'none'
              }}
            >
              2D Visual Map
            </button>
            <button
              onClick={() => setActiveView('table')}
              style={{
                background: activeView === 'table' ? '#ffffff' : 'transparent',
                border: 'none',
                padding: '0.45rem 0.85rem',
                borderRadius: '8px',
                fontSize: '0.8rem',
                fontWeight: 600,
                color: activeView === 'table' ? '#4f46e5' : '#64748b',
                cursor: 'pointer',
                boxShadow: activeView === 'table' ? '0 2px 4px rgba(0,0,0,0.05)' : 'none'
              }}
            >
              Table View
            </button>
          </div>

          {isManager() && (
            <button onClick={handleOpenAdd} className="btn btn-primary">
              <Plus size={18} /> Add New Shelf Bay
            </button>
          )}
        </div>
      </div>

      {loading ? (
        <div style={{ display: 'flex', height: '40vh', alignItems: 'center', justifyContent: 'center' }}>
          <div style={{ width: '36px', height: '36px', border: '3px solid #e2e8f0', borderTopColor: '#4f46e5', borderRadius: '50%', animation: 'spin 0.8s linear infinite' }}></div>
        </div>
      ) : activeView === 'visual' ? (
        <ShelfVisualizer shelves={shelves} isDraggable={false} />
      ) : (
        <div className="table-container">
          <table className="custom-table">
            <thead>
              <tr>
                <th>Shelf Code / Name</th>
                <th>Location</th>
                <th>Tiers & Slots</th>
                <th>Dimensions (W × H)</th>
                <th>Occupancy</th>
                <th>Utilization</th>
                {isManager() && <th style={{ textAlign: 'right' }}>Actions</th>}
              </tr>
            </thead>
            <tbody>
              {shelves.map((s) => (
                <tr key={s.id}>
                  <td>
                    <div style={{ fontWeight: 700, color: '#0f172a' }}>{s.shelfName}</div>
                    <div style={{ fontSize: '0.72rem', color: '#64748b' }}>Code: {s.shelfCode}</div>
                  </td>
                  <td>
                    <span className="badge badge-info">{s.aisle} • {s.section}</span>
                  </td>
                  <td>
                    {s.numberOfRows} Rows × {s.numberOfColumns} Cols ({s.totalSlots} Slots)
                  </td>
                  <td>
                    {s.width || 120}cm × {s.height || 180}cm
                  </td>
                  <td>
                    {s.occupiedSlotsCount || 0} / {s.totalSlots} slots
                  </td>
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <div style={{ flex: 1, height: '6px', background: '#f1f5f9', borderRadius: '3px', width: '80px' }}>
                        <div style={{ width: `${s.utilizationPercentage || 0}%`, height: '100%', background: '#4f46e5', borderRadius: '3px' }} />
                      </div>
                      <span style={{ fontSize: '0.75rem', fontWeight: 700 }}>{s.utilizationPercentage || 0}%</span>
                    </div>
                  </td>
                  {isManager() && (
                    <td style={{ textAlign: 'right' }}>
                      <button
                        onClick={() => handleOpenEdit(s)}
                        className="btn btn-secondary"
                        style={{ padding: '4px 8px', marginRight: '4px' }}
                      >
                        <Edit2 size={13} />
                      </button>
                      <button
                        onClick={() => {
                          setDeletingShelfId(s.id);
                          setIsDeleteDialogOpen(true);
                        }}
                        className="btn btn-secondary"
                        style={{ padding: '4px 8px', color: '#dc2626' }}
                      >
                        <Trash2 size={13} />
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Add / Edit Shelf Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingShelf ? 'Edit Shelf Bay' : 'Create New Shelf Bay & Auto-Generate Slots'}
        maxWidth="600px"
      >
        <form onSubmit={handleSubmit}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Shelf Code *</label>
              <input
                type="text"
                className="form-input"
                required
                disabled={!!editingShelf}
                value={formData.shelfCode}
                onChange={(e) => setFormData({ ...formData, shelfCode: e.target.value })}
                placeholder="e.g. SH-A1"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Shelf Bay Name *</label>
              <input
                type="text"
                className="form-input"
                required
                value={formData.shelfName}
                onChange={(e) => setFormData({ ...formData, shelfName: e.target.value })}
                placeholder="e.g. Dairy & Beverage Cooler Rack"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Aisle *</label>
              <input
                type="text"
                className="form-input"
                required
                value={formData.aisle}
                onChange={(e) => setFormData({ ...formData, aisle: e.target.value })}
                placeholder="e.g. Aisle A"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Section *</label>
              <input
                type="text"
                className="form-input"
                required
                value={formData.section}
                onChange={(e) => setFormData({ ...formData, section: e.target.value })}
                placeholder="e.g. Section 1 (Front)"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Number of Rows (Tiers) *</label>
              <input
                type="number"
                min="1"
                max="5"
                className="form-input"
                required
                disabled={!!editingShelf}
                value={formData.numberOfRows}
                onChange={(e) => setFormData({ ...formData, numberOfRows: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Number of Columns (Slots per Row) *</label>
              <input
                type="number"
                min="1"
                max="8"
                className="form-input"
                required
                disabled={!!editingShelf}
                value={formData.numberOfColumns}
                onChange={(e) => setFormData({ ...formData, numberOfColumns: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Width (cm)</label>
              <input
                type="number"
                step="0.1"
                className="form-input"
                value={formData.width}
                onChange={(e) => setFormData({ ...formData, width: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Height (cm)</label>
              <input
                type="number"
                step="0.1"
                className="form-input"
                value={formData.height}
                onChange={(e) => setFormData({ ...formData, height: e.target.value })}
              />
            </div>
          </div>

          <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginTop: '0.5rem', fontSize: '0.8rem', color: '#64748b' }}>
            💡 <strong>Smart Placement Auto-Generator:</strong> Creating this shelf will automatically create {formData.numberOfRows * formData.numberOfColumns} slot positions with pre-calculated customer eye-level visibility scores.
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.25rem' }}>
            <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {editingShelf ? 'Save Changes' : 'Generate Shelf & Slots'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        isOpen={isDeleteDialogOpen}
        onClose={() => setIsDeleteDialogOpen(false)}
        onConfirm={handleDelete}
        title="Deactivate Shelf Bay"
        message="Are you sure you want to deactivate this shelf bay? All assigned slots will be marked inactive."
      />
    </div>
  );
};
