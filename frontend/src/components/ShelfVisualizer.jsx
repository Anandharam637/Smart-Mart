import React, { useState } from 'react';
import { ShelfSlotCard } from './ShelfSlotCard';
import { Layers, Info, CheckCircle2 } from 'lucide-react';

export const ShelfVisualizer = ({
  shelves = [],
  isDraggable = false,
  onSlotSwap,
  onSlotClick
}) => {
  const [draggedSlot, setDraggedSlot] = useState(null);
  const [dragOverSlotId, setDragOverSlotId] = useState(null);

  const handleDragStart = (e, slot) => {
    setDraggedSlot(slot);
    e.dataTransfer.setData('text/plain', JSON.stringify(slot));
    e.dataTransfer.effectAllowed = 'move';
  };

  const handleDragOver = (e, slot) => {
    e.preventDefault();
    e.dataTransfer.dropEffect = 'move';
    if (dragOverSlotId !== slot.id) {
      setDragOverSlotId(slot.id);
    }
  };

  const handleDragLeave = (e, slot) => {
    if (dragOverSlotId === slot.id) {
      setDragOverSlotId(null);
    }
  };

  const handleDrop = (e, targetSlot) => {
    e.preventDefault();
    setDragOverSlotId(null);
    if (!draggedSlot || draggedSlot.id === targetSlot.id) return;

    if (onSlotSwap) {
      onSlotSwap(draggedSlot, targetSlot);
    }
    setDraggedSlot(null);
  };

  if (!shelves || shelves.length === 0) {
    return (
      <div style={{ textAlign: 'center', padding: '3rem', background: 'white', borderRadius: '16px', border: '1px solid #e2e8f0' }}>
        <Layers size={36} color="#94a3b8" style={{ marginBottom: '0.75rem' }} />
        <h3 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#1e293b' }}>No Shelves Configured</h3>
        <p style={{ color: '#64748b', fontSize: '0.85rem' }}>Create shelves in the Shelves section to visualize product arrangement.</p>
      </div>
    );
  }

  return (
    <div className="shelf-visualizer-container">
      {shelves.map((shelf) => {
        // Group slots by row number
        const rowsMap = {};
        for (let r = 1; r <= shelf.numberOfRows; r++) {
          rowsMap[r] = [];
        }

        (shelf.slots || []).forEach((slot) => {
          if (!rowsMap[slot.rowNumber]) {
            rowsMap[slot.rowNumber] = [];
          }
          rowsMap[slot.rowNumber].push(slot);
        });

        // Sort each row by column
        Object.keys(rowsMap).forEach((r) => {
          rowsMap[r].sort((a, b) => a.columnNumber - b.columnNumber);
        });

        return (
          <div key={shelf.id} className="shelf-card">
            {/* Shelf Header */}
            <div className="shelf-header-bar">
              <div className="shelf-title-group">
                <span className="shelf-badge-code">{shelf.shelfCode}</span>
                <h3 style={{ fontSize: '1.05rem', fontWeight: 700, color: '#ffffff' }}>{shelf.shelfName}</h3>
              </div>
              <div className="shelf-meta-tags">
                <span>📍 {shelf.aisle} • {shelf.section}</span>
                <span>📦 {shelf.occupiedSlotsCount || 0} / {shelf.totalSlots || shelf.slots?.length} Slots ({shelf.utilizationPercentage || 0}%)</span>
                <span>📐 {shelf.width || 120}cm × {shelf.height || 180}cm</span>
              </div>
            </div>

            {/* Shelf Rack Structure */}
            <div className="shelf-rack-grid">
              {Object.keys(rowsMap).map((rowNum) => {
                const rInt = parseInt(rowNum);
                const tierName = rInt === 2 ? 'Eye Level (Prime)' : rInt === 1 ? 'Top Tier' : 'Bottom Tier';
                const tierClass = rInt === 2 ? 'eye-level' : rInt === 1 ? 'top' : 'bottom';

                return (
                  <div key={rowNum} className="shelf-row-tier">
                    <div className="tier-label-box">
                      <span className="tier-label-row">Row {rowNum}</span>
                      <span className={`tier-label-tier ${tierClass}`}>{tierName}</span>
                    </div>

                    <div className="tier-slots-container">
                      {rowsMap[rowNum].map((slot) => (
                        <ShelfSlotCard
                          key={slot.id}
                          slot={slot}
                          isDraggable={isDraggable}
                          onDragStart={handleDragStart}
                          onDragOver={handleDragOver}
                          onDragLeave={handleDragLeave}
                          onDrop={handleDrop}
                          onClick={onSlotClick}
                          isDragOver={dragOverSlotId === slot.id}
                        />
                      ))}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        );
      })}
    </div>
  );
};
