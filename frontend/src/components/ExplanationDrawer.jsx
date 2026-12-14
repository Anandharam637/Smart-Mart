import React from 'react';
import { X, Sparkles, Check, TrendingUp, IndianRupee, Calendar, Eye, Award } from 'lucide-react';
import { formatRupees } from '../utils/currency';

export const ExplanationDrawer = ({ item, slot, onClose }) => {
  if (!item && !slot) return null;

  const productName = item?.productName || slot?.currentProductName;
  const productPrice = item?.productPrice || slot?.currentProductPrice;
  const productCat = item?.categoryName || slot?.currentProductCategory;
  const slotCode = item?.slotCode || slot?.slotCode;
  const shelfName = item?.shelfName || slot?.shelfCode;
  const priorityScore = item?.priorityScore || slot?.currentProductPriority || 75.0;
  const visibilityScore = item?.slotVisibilityScore || slot?.visibilityScore || 90.0;
  const assignmentScore = item?.assignmentScore || Math.round(((priorityScore * 0.70) + (visibilityScore * 0.30)) * 10.0) / 10.0;
  const placementReason = item?.placementReason || `Placed at Slot ${slotCode} to maximize shopper visibility with calculated priority ${priorityScore}.`;

  return (
    <div className="explanation-panel">
      <div className="explanation-header">
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
          <div style={{ background: '#e0e7ff', padding: '0.4rem', borderRadius: '8px', color: '#4f46e5' }}>
            <Sparkles size={20} />
          </div>
          <div>
            <h3 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#0f172a' }}>Placement Intelligence Breakdown</h3>
            <span style={{ fontSize: '0.75rem', color: '#64748b' }}>Algorithm decision factors & slot matching explanation</span>
          </div>
        </div>
        <button
          onClick={onClose}
          style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#64748b', padding: '4px' }}
        >
          <X size={20} />
        </button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1.25rem', marginBottom: '1.25rem' }}>
        {/* Product Card */}
        <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0' }}>
          <div style={{ fontSize: '0.7rem', textTransform: 'uppercase', color: '#64748b', fontWeight: 700, marginBottom: '0.35rem' }}>Assigned Product</div>
          <div style={{ fontSize: '1.05rem', fontWeight: 700, color: '#0f172a' }}>{productName}</div>
          <div style={{ fontSize: '0.8rem', color: '#4f46e5', fontWeight: 600, marginTop: '2px' }}>{productCat}</div>
          <div style={{ fontSize: '0.85rem', color: '#334155', marginTop: '0.5rem' }}>
            Selling Price: <strong>{formatRupees(productPrice)}</strong>
          </div>
        </div>

        {/* Slot Location Card */}
        <div style={{ background: '#f8fafc', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0' }}>
          <div style={{ fontSize: '0.7rem', textTransform: 'uppercase', color: '#64748b', fontWeight: 700, marginBottom: '0.35rem' }}>Assigned Shelf & Bay</div>
          <div style={{ fontSize: '1.05rem', fontWeight: 700, color: '#0f172a' }}>{slotCode}</div>
          <div style={{ fontSize: '0.8rem', color: '#059669', fontWeight: 600, marginTop: '2px' }}>{shelfName || 'Main Shelf'}</div>
          <div style={{ fontSize: '0.85rem', color: '#334155', marginTop: '0.5rem' }}>
            Shelf Visibility: <strong>{visibilityScore}%</strong>
          </div>
        </div>
      </div>

      {/* Mathematical Formula Card */}
      <div className="formula-card">
        <div className="formula-title">🧮 Placement Scoring Model</div>
        <div className="formula-math">
          Priority Score = (Popularity × W₁) + (Profit Margin × W₂) + (Category Priority × W₃) + (Stock Demand × W₄) + (Expiry Urgency × W₅)
        </div>
        <div className="formula-math" style={{ marginTop: '0.5rem', background: 'rgba(0, 0, 0, 0.4)' }}>
          Assignment Match Score = (Product Priority Score × 0.70) + (Slot Visibility Score × 0.30) = ({priorityScore} × 0.7) + ({visibilityScore} × 0.3) = <strong>{assignmentScore}</strong>
        </div>
        <div className="weights-badge-strip">
          <span className="weight-pill">Popularity: 35%</span>
          <span className="weight-pill">Profit Margin: 25%</span>
          <span className="weight-pill">Category: 20%</span>
          <span className="weight-pill">Stock Demand: 10%</span>
          <span className="weight-pill">Expiry Urgency: 10%</span>
        </div>
      </div>

      {/* Placement Justification Note */}
      <div style={{ background: '#ecfdf5', border: '1px solid #a7f3d0', padding: '1rem', borderRadius: '12px', color: '#065f46' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontWeight: 700, fontSize: '0.88rem', marginBottom: '0.3rem' }}>
          <Check size={16} /> Placement Explanation:
        </div>
        <p style={{ fontSize: '0.85rem', lineHeight: 1.4 }}>{placementReason}</p>
      </div>
    </div>
  );
};
