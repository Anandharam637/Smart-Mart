import React, { useState, useEffect } from 'react';
import { categoryService } from '../services/categoryService';
import { useNotification } from '../context/NotificationContext';
import { useAuth } from '../context/AuthContext';
import { Modal } from '../components/Modal';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { Layers, Plus, Edit2, Trash2, Tag, Sliders } from 'lucide-react';

export const Categories = () => {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingCategory, setEditingCategory] = useState(null);
  const [deletingCatId, setDeletingCatId] = useState(null);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);

  const [formData, setFormData] = useState({
    categoryName: '',
    priority: 75,
    description: '',
    colorCode: '#4f46e5',
    icon: 'Package'
  });

  const { showSuccess, showError } = useNotification();
  const { isManager } = useAuth();

  const fetchCategories = async () => {
    try {
      setLoading(true);
      const data = await categoryService.getAllCategories();
      setCategories(data);
    } catch {
      showError('Failed to load categories');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchCategories();
  }, []);

  const handleOpenAdd = () => {
    setEditingCategory(null);
    setFormData({
      categoryName: '',
      priority: 80,
      description: '',
      colorCode: '#06b6d4',
      icon: 'Tag'
    });
    setIsModalOpen(true);
  };

  const handleOpenEdit = (c) => {
    setEditingCategory(c);
    setFormData({
      categoryName: c.categoryName,
      priority: c.priority,
      description: c.description || '',
      colorCode: c.colorCode || '#4f46e5',
      icon: c.icon || 'Tag'
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (editingCategory) {
        await categoryService.updateCategory(editingCategory.id, formData);
        showSuccess(`Category '${formData.categoryName}' updated successfully`);
      } else {
        await categoryService.createCategory(formData);
        showSuccess(`Category '${formData.categoryName}' created successfully`);
      }
      setIsModalOpen(false);
      fetchCategories();
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to save category');
    }
  };

  const handleDelete = async () => {
    if (!deletingCatId) return;
    try {
      await categoryService.deleteCategory(deletingCatId);
      showSuccess('Category deactivated successfully');
      fetchCategories();
    } catch {
      showError('Failed to deactivate category');
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Product Categories & Priority Weights</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Manage retail department hierarchy and base category placement priorities
          </p>
        </div>

        {isManager() && (
          <button onClick={handleOpenAdd} className="btn btn-primary">
            <Plus size={18} /> Add New Category
          </button>
        )}
      </div>

      {loading ? (
        <div style={{ display: 'flex', height: '40vh', alignItems: 'center', justifyContent: 'center' }}>
          <div style={{ width: '36px', height: '36px', border: '3px solid #e2e8f0', borderTopColor: '#4f46e5', borderRadius: '50%', animation: 'spin 0.8s linear infinite' }}></div>
        </div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(320px, 1fr))', gap: '1.25rem' }}>
          {categories.map((cat) => (
            <div
              key={cat.id}
              className="card"
              style={{
                borderLeft: `5px solid ${cat.colorCode || '#4f46e5'}`,
                position: 'relative'
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
                <div>
                  <h3 style={{ fontSize: '1.15rem', fontWeight: 700, color: '#0f172a' }}>{cat.categoryName}</h3>
                  <div style={{ fontSize: '0.75rem', color: '#64748b', marginTop: '2px' }}>
                    {cat.productCount || 0} active products
                  </div>
                </div>

                <div
                  style={{
                    background: `${cat.colorCode || '#4f46e5'}15`,
                    color: cat.colorCode || '#4f46e5',
                    padding: '0.25rem 0.6rem',
                    borderRadius: '8px',
                    fontWeight: 800,
                    fontSize: '0.85rem'
                  }}
                >
                  Priority: {cat.priority}
                </div>
              </div>

              <p style={{ fontSize: '0.82rem', color: '#475569', minHeight: '36px', marginBottom: '1rem', lineHeight: '1.35' }}>
                {cat.description || 'No specific description provided for this department.'}
              </p>

              {/* Priority Bar */}
              <div style={{ marginBottom: '1rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.72rem', color: '#64748b', fontWeight: 600, marginBottom: '0.25rem' }}>
                  <span>Shelf Priority Weight</span>
                  <span>{cat.priority}%</span>
                </div>
                <div style={{ height: '6px', background: '#f1f5f9', borderRadius: '3px', overflow: 'hidden' }}>
                  <div
                    style={{
                      height: '100%',
                      width: `${cat.priority}%`,
                      background: cat.colorCode || '#4f46e5',
                      borderRadius: '3px'
                    }}
                  />
                </div>
              </div>

              {isManager() && (
                <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', borderTop: '1px solid #f1f5f9', paddingTop: '0.75rem' }}>
                  <button
                    onClick={() => handleOpenEdit(cat)}
                    className="btn btn-secondary"
                    style={{ fontSize: '0.75rem', padding: '0.3rem 0.65rem' }}
                  >
                    <Edit2 size={13} /> Edit
                  </button>
                  <button
                    onClick={() => {
                      setDeletingCatId(cat.id);
                      setIsDeleteDialogOpen(true);
                    }}
                    className="btn btn-secondary"
                    style={{ fontSize: '0.75rem', padding: '0.3rem 0.65rem', color: '#dc2626' }}
                  >
                    <Trash2 size={13} /> Deactivate
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Add / Edit Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingCategory ? 'Edit Category' : 'Create Category'}
        maxWidth="500px"
      >
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label">Category Name *</label>
            <input
              type="text"
              className="form-input"
              required
              value={formData.categoryName}
              onChange={(e) => setFormData({ ...formData, categoryName: e.target.value })}
              placeholder="e.g. Organic Dairy"
            />
          </div>

          <div className="form-group">
            <label className="form-label">Priority Weight (1 - 100): {formData.priority}</label>
            <input
              type="range"
              min="1"
              max="100"
              style={{ width: '100%', accentColor: '#4f46e5' }}
              value={formData.priority}
              onChange={(e) => setFormData({ ...formData, priority: Number(e.target.value) })}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Department Color Code</label>
            <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center' }}>
              <input
                type="color"
                style={{ width: '45px', height: '38px', borderRadius: '6px', border: '1px solid #e2e8f0', cursor: 'pointer' }}
                value={formData.colorCode}
                onChange={(e) => setFormData({ ...formData, colorCode: e.target.value })}
              />
              <input
                type="text"
                className="form-input"
                value={formData.colorCode}
                onChange={(e) => setFormData({ ...formData, colorCode: e.target.value })}
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea
              className="form-textarea"
              rows="3"
              value={formData.description}
              onChange={(e) => setFormData({ ...formData, description: e.target.value })}
              placeholder="Department notes and arrangement guidelines..."
            />
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.25rem' }}>
            <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {editingCategory ? 'Save Changes' : 'Create Category'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog
        isOpen={isDeleteDialogOpen}
        onClose={() => setIsDeleteDialogOpen(false)}
        onConfirm={handleDelete}
        title="Deactivate Category"
        message="Are you sure you want to deactivate this product category?"
      />
    </div>
  );
};
