import React, { useState, useEffect, useCallback } from 'react';
import { useSearchParams } from 'react-router-dom';
import { productService } from '../services/productService';
import { categoryService } from '../services/categoryService';
import { useNotification } from '../context/NotificationContext';
import { useAuth } from '../context/AuthContext';
import { Modal } from '../components/Modal';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { BarcodeModal } from '../components/BarcodeModal';
import { formatRupees } from '../utils/currency';
import {
  Package,
  Plus,
  Search,
  Filter,
  Edit2,
  Trash2,
  AlertTriangle,
  Clock,
  Sparkles,
  Barcode,
  Eye
} from 'lucide-react';

export const Products = () => {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [loading, setLoading] = useState(true);
  const [barcodeModalProduct, setBarcodeModalProduct] = useState(null);

  const [searchParams, setSearchParams] = useSearchParams();
  const keywordParam = searchParams.get('keyword') || '';
  const lowStockParam = searchParams.get('lowStock') === 'true';
  const expiringSoonParam = searchParams.get('expiringSoon') === 'true';
  const categoryIdParam = searchParams.get('categoryId') || '';

  const [filters, setFilters] = useState({
    keyword: keywordParam,
    categoryId: categoryIdParam,
    lowStock: lowStockParam,
    expiringSoon: expiringSoonParam,
    page: 0,
    size: 10,
    sortBy: 'id',
    sortDir: 'desc'
  });

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingProduct, setEditingProduct] = useState(null);
  const [deletingProductId, setDeletingProductId] = useState(null);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [inspectProduct, setInspectProduct] = useState(null);

  // Form State
  const [formData, setFormData] = useState({
    barcode: '',
    qrCode: '',
    productName: '',
    description: '',
    categoryId: '',
    brand: '',
    costPrice: '',
    sellingPrice: '',
    stockQuantity: '',
    popularityScore: 75.0,
    categoryPriority: 70,
    expiryDate: '',
    imageUrl: ''
  });

  const { showSuccess, showError } = useNotification();
  const { isManager } = useAuth();

  const fetchCategories = async () => {
    try {
      const cats = await categoryService.getAllCategories();
      setCategories(cats);
    } catch {
      showError('Failed to fetch categories');
    }
  };

  const fetchProducts = useCallback(async () => {
    try {
      setLoading(true);
      const params = {
        keyword: filters.keyword || undefined,
        categoryId: filters.categoryId || undefined,
        lowStock: filters.lowStock || undefined,
        expiringSoon: filters.expiringSoon || undefined,
        page: filters.page,
        size: filters.size,
        sortBy: filters.sortBy,
        sortDir: filters.sortDir
      };
      const result = await productService.getProducts(params);
      setProducts(result.content || []);
      setTotalPages(result.totalPages || 0);
      setTotalElements(result.totalElements || 0);
    } catch {
      showError('Failed to fetch product inventory');
    } finally {
      setLoading(false);
    }
  }, [filters, showError]);

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    fetchProducts();
  }, [fetchProducts]);

  const handleFilterChange = (key, value) => {
    setFilters((prev) => ({ ...prev, [key]: value, page: 0 }));
  };

  const handleOpenAddModal = () => {
    setEditingProduct(null);
    setFormData({
      barcode: '890' + Math.floor(100000 + Math.random() * 900000),
      qrCode: '',
      productName: '',
      description: '',
      categoryId: categories.length > 0 ? categories[0].id : '',
      brand: '',
      costPrice: '2.50',
      sellingPrice: '3.99',
      stockQuantity: '45',
      popularityScore: 75.0,
      categoryPriority: 80,
      expiryDate: new Date(Date.now() + 60 * 24 * 60 * 60 * 1000).toISOString().split('T')[0],
      imageUrl: 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=120'
    });
    setIsModalOpen(true);
  };

  const handleOpenEditModal = (p) => {
    setEditingProduct(p);
    setFormData({
      barcode: p.barcode,
      qrCode: p.qrCode || '',
      productName: p.productName,
      description: p.description || '',
      categoryId: p.categoryId || (categories.length > 0 ? categories[0].id : ''),
      brand: p.brand || '',
      costPrice: p.costPrice,
      sellingPrice: p.sellingPrice,
      stockQuantity: p.stockQuantity,
      popularityScore: p.popularityScore || 50,
      categoryPriority: p.categoryPriority || 50,
      expiryDate: p.expiryDate || '',
      imageUrl: p.imageUrl || ''
    });
    setIsModalOpen(true);
  };

  const handleSubmitForm = async (e) => {
    e.preventDefault();
    try {
      const payload = {
        ...formData,
        categoryId: Number(formData.categoryId),
        costPrice: Number(formData.costPrice),
        sellingPrice: Number(formData.sellingPrice),
        stockQuantity: Number(formData.stockQuantity),
        popularityScore: Number(formData.popularityScore),
        categoryPriority: Number(formData.categoryPriority)
      };

      if (editingProduct) {
        await productService.updateProduct(editingProduct.id, payload);
        showSuccess(`Product '${payload.productName}' updated successfully`);
      } else {
        await productService.createProduct(payload);
        showSuccess(`Product '${payload.productName}' created successfully`);
      }
      setIsModalOpen(false);
      fetchProducts();
    } catch (err) {
      showError(err.response?.data?.message || 'Error saving product');
    }
  };

  const handleDeleteConfirm = async () => {
    if (!deletingProductId) return;
    try {
      await productService.deleteProduct(deletingProductId);
      showSuccess('Product removed from inventory');
      fetchProducts();
    } catch (err) {
      showError('Failed to delete product');
    }
  };

  return (
    <div>
      {/* Header Actions */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Product Inventory Management</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Browse, filter, and modify retail stock items ({totalElements} total products)
          </p>
        </div>

        {isManager() && (
          <button onClick={handleOpenAddModal} className="btn btn-primary">
            <Plus size={18} /> Add New Product
          </button>
        )}
      </div>

      {/* Filter Toolbar */}
      <div className="card" style={{ marginBottom: '1.5rem', padding: '1rem 1.25rem' }}>
        <div style={{ display: 'flex', gap: '1rem', flexWrap: 'wrap', alignItems: 'center' }}>
          {/* Keyword Search */}
          <div style={{ position: 'relative', flex: '1 1 240px' }}>
            <Search size={16} color="#64748b" style={{ position: 'absolute', left: '10px', top: '50%', transform: 'translateY(-50%)' }} />
            <input
              type="text"
              placeholder="Filter by name, barcode, brand..."
              className="form-input"
              style={{ paddingLeft: '2.2rem' }}
              value={filters.keyword}
              onChange={(e) => handleFilterChange('keyword', e.target.value)}
            />
          </div>

          {/* Category Filter */}
          <div style={{ minWidth: '180px' }}>
            <select
              className="form-select"
              value={filters.categoryId}
              onChange={(e) => handleFilterChange('categoryId', e.target.value)}
            >
              <option value="">All Categories</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>{c.categoryName}</option>
              ))}
            </select>
          </div>

          {/* Low Stock Toggle Button */}
          <button
            type="button"
            className={`btn ${filters.lowStock ? 'btn-danger' : 'btn-secondary'}`}
            style={{ fontSize: '0.8rem', padding: '0.5rem 0.85rem' }}
            onClick={() => handleFilterChange('lowStock', !filters.lowStock)}
          >
            <AlertTriangle size={14} />
            <span>Low Stock (&lt;15)</span>
          </button>

          {/* Expiring Soon Toggle */}
          <button
            type="button"
            className={`btn ${filters.expiringSoon ? 'btn-primary' : 'btn-secondary'}`}
            style={{ fontSize: '0.8rem', padding: '0.5rem 0.85rem', background: filters.expiringSoon ? '#d97706' : '' }}
            onClick={() => handleFilterChange('expiringSoon', !filters.expiringSoon)}
          >
            <Clock size={14} />
            <span>Expiring (7 Days)</span>
          </button>

          {/* Reset Filters */}
          {(filters.keyword || filters.categoryId || filters.lowStock || filters.expiringSoon) && (
            <button
              type="button"
              className="btn btn-secondary"
              style={{ fontSize: '0.8rem', color: '#64748b' }}
              onClick={() => setFilters({ keyword: '', categoryId: '', lowStock: false, expiringSoon: false, page: 0, size: 10, sortBy: 'id', sortDir: 'desc' })}
            >
              Clear Filters
            </button>
          )}
        </div>
      </div>

      {/* Product Table */}
      <div className="table-container">
        <table className="custom-table">
          <thead>
            <tr>
              <th>Item / Barcode</th>
              <th>Category</th>
              <th>Cost / Sell</th>
              <th>Profit Margin</th>
              <th>Stock</th>
              <th>Popularity</th>
              <th>Expiry</th>
              <th>Assigned Slot</th>
              <th style={{ textAlign: 'right' }}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan="9" style={{ textAlign: 'center', padding: '2.5rem' }}>
                  <div style={{ width: '28px', height: '28px', border: '3px solid #e2e8f0', borderTopColor: '#4f46e5', borderRadius: '50%', animation: 'spin 0.8s linear infinite', margin: '0 auto' }}></div>
                </td>
              </tr>
            ) : products.length === 0 ? (
              <tr>
                <td colSpan="9" style={{ textAlign: 'center', padding: '3rem', color: '#64748b' }}>
                  No products matched your search filter.
                </td>
              </tr>
            ) : (
              products.map((p) => (
                <tr key={p.id}>
                  {/* Item / Barcode */}
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                      <img
                        src={p.imageUrl || 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=80'}
                        alt={p.productName}
                        style={{ width: '40px', height: '40px', borderRadius: '8px', objectFit: 'cover' }}
                      />
                      <div>
                        <div style={{ fontWeight: 700, color: '#0f172a' }}>{p.productName}</div>
                        <div style={{ fontSize: '0.72rem', color: '#64748b', display: 'flex', alignItems: 'center', gap: '4px' }}>
                          <Barcode size={12} /> {p.barcode} {p.brand && `• ${p.brand}`}
                        </div>
                      </div>
                    </div>
                  </td>

                  {/* Category */}
                  <td>
                    <span
                      className="badge"
                      style={{
                        backgroundColor: `${p.categoryColor || '#4f46e5'}20`,
                        color: p.categoryColor || '#4f46e5',
                        border: `1px solid ${p.categoryColor || '#4f46e5'}40`
                      }}
                    >
                      {p.categoryName}
                    </span>
                  </td>

                  {/* Cost / Sell */}
                  <td>
                    <div style={{ fontSize: '0.85rem' }}>
                      <strong>{formatRupees(p.sellingPrice)}</strong>
                    </div>
                    <div style={{ fontSize: '0.72rem', color: '#64748b' }}>
                      Cost: {formatRupees(p.costPrice)}
                    </div>
                  </td>

                  {/* Profit */}
                  <td>
                    <span style={{ fontWeight: 700, color: '#059669', fontSize: '0.88rem' }}>
                      +{formatRupees(p.profit)}
                    </span>
                  </td>

                  {/* Stock */}
                  <td>
                    <span className={`badge ${p.stockQuantity <= 15 ? 'badge-danger' : 'badge-success'}`}>
                      {p.stockQuantity} units
                    </span>
                  </td>

                  {/* Popularity */}
                  <td>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '4px', fontWeight: 700, fontSize: '0.82rem' }}>
                      <Sparkles size={13} color="#f59e0b" />
                      <span>{p.popularityScore} / 100</span>
                    </div>
                  </td>

                  {/* Expiry */}
                  <td>
                    <span style={{ fontSize: '0.8rem', color: '#334155' }}>
                      {p.expiryDate || 'N/A'}
                    </span>
                  </td>

                  {/* Assigned Slot */}
                  <td>
                    {p.currentSlotCode ? (
                      <span className="badge badge-info" style={{ fontWeight: 700 }}>
                        {p.currentSlotCode}
                      </span>
                    ) : (
                      <span style={{ fontSize: '0.75rem', color: '#94a3b8' }}>Unassigned</span>
                    )}
                  </td>

                  {/* Actions */}
                  <td style={{ textAlign: 'right' }}>
                    <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.4rem' }}>
                      <button
                        type="button"
                        onClick={() => setBarcodeModalProduct(p)}
                        className="btn btn-secondary"
                        style={{ padding: '4px 8px', color: '#0f172a' }}
                        title="View & Print Barcode Label"
                      >
                        <Barcode size={14} />
                      </button>

                      <button
                        type="button"
                        onClick={() => setInspectProduct(p)}
                        className="btn btn-secondary"
                        style={{ padding: '4px 8px' }}
                        title="View Details"
                      >
                        <Eye size={14} />
                      </button>

                      {isManager() && (
                        <>
                          <button
                            type="button"
                            onClick={() => handleOpenEditModal(p)}
                            className="btn btn-secondary"
                            style={{ padding: '4px 8px', color: '#4f46e5' }}
                            title="Edit Product"
                          >
                            <Edit2 size={14} />
                          </button>

                          <button
                            type="button"
                            onClick={() => {
                              setDeletingProductId(p.id);
                              setIsDeleteDialogOpen(true);
                            }}
                            className="btn btn-secondary"
                            style={{ padding: '4px 8px', color: '#dc2626' }}
                            title="Deactivate Product"
                          >
                            <Trash2 size={14} />
                          </button>
                        </>
                      )}
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {/* Pagination Footer */}
      {totalPages > 1 && (
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '1rem', fontSize: '0.85rem', color: '#64748b' }}>
          <div>
            Showing Page {filters.page + 1} of {totalPages} ({totalElements} items)
          </div>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              className="btn btn-secondary"
              disabled={filters.page === 0}
              onClick={() => handleFilterChange('page', filters.page - 1)}
            >
              Previous
            </button>
            <button
              className="btn btn-secondary"
              disabled={filters.page >= totalPages - 1}
              onClick={() => handleFilterChange('page', filters.page + 1)}
            >
              Next
            </button>
          </div>
        </div>
      )}

      {/* Add / Edit Product Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingProduct ? 'Edit Product Details' : 'Add New Supermarket Item'}
        maxWidth="680px"
      >
        <form onSubmit={handleSubmitForm}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Product Name *</label>
              <input
                type="text"
                className="form-input"
                required
                value={formData.productName}
                onChange={(e) => setFormData({ ...formData, productName: e.target.value })}
                placeholder="e.g. Organic Almond Milk 1L"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Barcode / UPC *</label>
              <input
                type="text"
                className="form-input"
                required
                value={formData.barcode}
                onChange={(e) => setFormData({ ...formData, barcode: e.target.value })}
                placeholder="e.g. 890101"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Category *</label>
              <select
                className="form-select"
                required
                value={formData.categoryId}
                onChange={(e) => setFormData({ ...formData, categoryId: e.target.value })}
              >
                {categories.map((c) => (
                  <option key={c.id} value={c.id}>{c.categoryName}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Brand / Manufacturer</label>
              <input
                type="text"
                className="form-input"
                value={formData.brand}
                onChange={(e) => setFormData({ ...formData, brand: e.target.value })}
                placeholder="e.g. Silk Organics"
              />
            </div>

            <div className="form-group">
              <label className="form-label">Cost Price (₹) *</label>
              <input
                type="number"
                step="0.01"
                min="0"
                className="form-input"
                required
                value={formData.costPrice}
                onChange={(e) => setFormData({ ...formData, costPrice: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Selling Price (₹) *</label>
              <input
                type="number"
                step="0.01"
                min="0"
                className="form-input"
                required
                value={formData.sellingPrice}
                onChange={(e) => setFormData({ ...formData, sellingPrice: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Initial Stock Quantity *</label>
              <input
                type="number"
                min="0"
                className="form-input"
                required
                value={formData.stockQuantity}
                onChange={(e) => setFormData({ ...formData, stockQuantity: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Popularity Score (0-100)</label>
              <input
                type="number"
                min="0"
                max="100"
                className="form-input"
                value={formData.popularityScore}
                onChange={(e) => setFormData({ ...formData, popularityScore: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Expiry Date *</label>
              <input
                type="date"
                className="form-input"
                required
                value={formData.expiryDate}
                onChange={(e) => setFormData({ ...formData, expiryDate: e.target.value })}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Product Image URL</label>
              <input
                type="url"
                className="form-input"
                value={formData.imageUrl}
                onChange={(e) => setFormData({ ...formData, imageUrl: e.target.value })}
                placeholder="https://images.unsplash.com/..."
              />
            </div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem' }}>
            <button type="button" className="btn btn-secondary" onClick={() => setIsModalOpen(false)}>
              Cancel
            </button>
            <button type="submit" className="btn btn-primary">
              {editingProduct ? 'Save Changes' : 'Create Product'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Barcode & Shelf Label Modal */}
      <BarcodeModal
        isOpen={!!barcodeModalProduct}
        onClose={() => setBarcodeModalProduct(null)}
        product={barcodeModalProduct}
      />

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={isDeleteDialogOpen}
        onClose={() => setIsDeleteDialogOpen(false)}
        onConfirm={handleDeleteConfirm}
        title="Deactivate Product"
        message="Are you sure you want to deactivate this product? It will be unassigned from its shelf slot and archived."
      />

      {/* Inspect Product Modal */}
      {inspectProduct && (
        <Modal isOpen={true} onClose={() => setInspectProduct(null)} title="Product Information Profile">
          <div style={{ display: 'flex', gap: '1.5rem', alignItems: 'flex-start' }}>
            <img
              src={inspectProduct.imageUrl || 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=160'}
              alt={inspectProduct.productName}
              style={{ width: '120px', height: '120px', borderRadius: '12px', objectFit: 'cover' }}
            />
            <div style={{ flex: 1 }}>
              <h3 style={{ fontSize: '1.25rem', fontWeight: 800 }}>{inspectProduct.productName}</h3>
              <div style={{ fontSize: '0.85rem', color: '#4f46e5', fontWeight: 700, margin: '4px 0 8px' }}>
                {inspectProduct.categoryName} • Brand: {inspectProduct.brand || 'Store Brand'}
              </div>
              <div style={{ fontSize: '0.85rem', color: '#64748b' }}>
                Barcode: <strong>{inspectProduct.barcode}</strong>
              </div>
              <div style={{ fontSize: '0.85rem', color: '#64748b' }}>
                Shelf Location: <strong>{inspectProduct.currentSlotCode || 'Unassigned'}</strong>
              </div>
            </div>
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '0.75rem', margin: '1.5rem 0' }}>
            <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '8px', textAlign: 'center' }}>
              <div style={{ fontSize: '0.7rem', color: '#64748b' }}>Selling Price</div>
              <div style={{ fontSize: '1.1rem', fontWeight: 800 }}>{formatRupees(inspectProduct.sellingPrice)}</div>
            </div>
            <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '8px', textAlign: 'center' }}>
              <div style={{ fontSize: '0.7rem', color: '#64748b' }}>Net Profit</div>
              <div style={{ fontSize: '1.1rem', fontWeight: 800, color: '#059669' }}>+{formatRupees(inspectProduct.profit)}</div>
            </div>
            <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '8px', textAlign: 'center' }}>
              <div style={{ fontSize: '0.7rem', color: '#64748b' }}>Stock On Hand</div>
              <div style={{ fontSize: '1.1rem', fontWeight: 800 }}>{inspectProduct.stockQuantity} units</div>
            </div>
          </div>
          <button className="btn btn-secondary" style={{ width: '100%' }} onClick={() => setInspectProduct(null)}>
            Close
          </button>
        </Modal>
      )}
    </div>
  );
};
