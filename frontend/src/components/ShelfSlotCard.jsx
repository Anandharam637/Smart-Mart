import React from 'react';
import { Package, GripVertical, AlertTriangle } from 'lucide-react';
import { formatRupees } from '../utils/currency';

export const ShelfSlotCard = ({
  slot,
  isDraggable = false,
  onDragStart,
  onDragOver,
  onDragLeave,
  onDrop,
  onClick,
  isDragOver = false
}) => {
  const isOccupied = !!slot.currentProductId;

  const getPriorityClass = (score) => {
    if (!score) return 'priority-low';
    if (score >= 80) return 'priority-high';
    if (score >= 60) return 'priority-med';
    return 'priority-low';
  };

  return (
    <div
      className={`shelf-slot-card ${isOccupied ? 'occupied' : 'empty'} ${isDragOver ? 'drag-over' : ''}`}
      draggable={isDraggable && isOccupied}
      onDragStart={(e) => onDragStart && onDragStart(e, slot)}
      onDragOver={(e) => onDragOver && onDragOver(e, slot)}
      onDragLeave={(e) => onDragLeave && onDragLeave(e, slot)}
      onDrop={(e) => onDrop && onDrop(e, slot)}
      onClick={() => onClick && onClick(slot)}
      title={isOccupied ? `Click to inspect: ${slot.currentProductName}` : 'Empty Shelf Slot'}
    >
      <div className="slot-card-header">
        <span className="slot-code-text">{slot.slotCode}</span>
        <span className="slot-vis-pill" title="Customer Eye-Level Visibility Score">
          👁️ {slot.visibilityScore}%
        </span>
      </div>

      {isOccupied ? (
        <>
          <div style={{ display: 'flex', gap: '0.5rem', alignItems: 'center', marginBottom: '0.25rem' }}>
            <img
              src={slot.currentProductImage || 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=100'}
              alt={slot.currentProductName}
              className="slot-product-img"
              onError={(e) => {
                e.target.src = 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=100';
              }}
            />
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="slot-product-cat">{slot.currentProductCategory}</div>
              <div className="slot-product-title">{slot.currentProductName}</div>
            </div>
          </div>

          <div className="slot-product-footer">
            <span className="slot-product-price">
              {formatRupees(slot.currentProductPrice)}
            </span>
            <span
              className={`slot-priority-score-badge ${getPriorityClass(slot.currentProductPriority)}`}
              title="Calculated Product Priority Score"
            >
              ★ {slot.currentProductPriority || 50}
            </span>
          </div>

          {slot.currentProductStock <= 15 && (
            <div style={{ display: 'flex', alignItems: 'center', gap: '2px', fontSize: '0.65rem', color: '#dc2626', marginTop: '3px', fontWeight: 700 }}>
              <AlertTriangle size={10} /> Low ({slot.currentProductStock})
            </div>
          )}
        </>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '0.35rem' }}>
          <Package size={20} strokeWidth={1.5} color="#cbd5e1" />
          <span style={{ fontSize: '0.72rem', color: '#94a3b8' }}>Available</span>
        </div>
      )}
    </div>
  );
};
