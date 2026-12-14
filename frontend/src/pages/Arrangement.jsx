import React, { useState, useEffect } from 'react';
import { arrangementService } from '../services/arrangementService';
import { shelfService } from '../services/shelfService';
import { reportService } from '../services/reportService';
import { useNotification } from '../context/NotificationContext';
import { useAuth } from '../context/AuthContext';
import { ShelfVisualizer } from '../components/ShelfVisualizer';
import { ExplanationDrawer } from '../components/ExplanationDrawer';
import confetti from 'canvas-confetti';
import {
  Sparkles,
  Sliders,
  Play,
  Save,
  Download,
  FileSpreadsheet,
  FileText,
  FileCode,
  RotateCcw,
  CheckCircle2,
  AlertCircle,
  HelpCircle,
  TrendingUp,
  Award
} from 'lucide-react';

export const Arrangement = () => {
  const [arrangement, setArrangement] = useState(null);
  const [shelves, setShelves] = useState([]);
  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [saving, setSaving] = useState(false);
  const [hasManualChanges, setHasManualChanges] = useState(false);
  const [pendingSwaps, setPendingSwaps] = useState([]);
  const [selectedSlotForExplanation, setSelectedSlotForExplanation] = useState(null);

  // Algorithm Config State
  const [algorithmType, setAlgorithmType] = useState('WEIGHTED_PRIORITY');
  const [weights, setWeights] = useState({
    popularity: 35,
    profit: 25,
    category: 20,
    demand: 10,
    expiry: 10
  });

  const { showSuccess, showError, showWarning } = useNotification();
  const { isManager } = useAuth();

  const totalWeight = Object.values(weights).reduce((a, b) => a + b, 0);

  const fetchActiveArrangementAndShelves = async () => {
    try {
      setLoading(true);
      const [arrData, shelfData] = await Promise.all([
        arrangementService.getActiveArrangement().catch(() => null),
        shelfService.getAllShelves()
      ]);
      setArrangement(arrData);
      setShelves(shelfData);
      setHasManualChanges(false);
      setPendingSwaps([]);
    } catch {
      showError('Failed to fetch arrangement data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchActiveArrangementAndShelves();
  }, []);

  const handleWeightChange = (key, value) => {
    setWeights((prev) => ({
      ...prev,
      [key]: Math.max(0, Math.min(100, Number(value)))
    }));
  };

  const handleStrategyPreset = (strategy) => {
    setAlgorithmType(strategy);
    if (strategy === 'PROFIT_DRIVEN') {
      setWeights({ popularity: 15, profit: 55, category: 15, demand: 10, expiry: 5 });
    } else if (strategy === 'POPULARITY_FIRST') {
      setWeights({ popularity: 60, profit: 15, category: 15, demand: 5, expiry: 5 });
    } else if (strategy === 'EXPIRY_URGENT') {
      setWeights({ popularity: 10, profit: 10, category: 10, demand: 10, expiry: 60 });
    } else if (strategy === 'CATEGORY_CLUSTERED') {
      setWeights({ popularity: 15, profit: 15, category: 55, demand: 10, expiry: 5 });
    } else {
      setWeights({ popularity: 35, profit: 25, category: 20, demand: 10, expiry: 10 });
    }
  };

  const handleGenerateArrangement = async () => {
    if (totalWeight !== 100) {
      showError(`Total factor weights must sum up to exactly 100% (currently ${totalWeight}%)`);
      return;
    }

    try {
      setGenerating(true);
      const payload = {
        arrangementName: `Optimized Plan (${algorithmType.replace('_', ' ')}) - ${new Date().toLocaleDateString()}`,
        algorithmType,
        popularityWeight: weights.popularity,
        profitWeight: weights.profit,
        categoryWeight: weights.category,
        demandWeight: weights.demand,
        expiryWeight: weights.expiry,
        notes: `Automatically generated via ${algorithmType} algorithm engine.`
      };

      const result = await arrangementService.generateArrangement(payload);
      setArrangement(result);

      // Refresh shelves with new slot assignments
      const updatedShelves = await shelfService.getAllShelves();
      setShelves(updatedShelves);
      setHasManualChanges(false);
      setPendingSwaps([]);

      // Celebrate algorithm success with confetti
      confetti({ particleCount: 80, spread: 70, origin: { y: 0.6 } });
      showSuccess('Smart Shelf Arrangement generated and applied successfully!');
    } catch (err) {
      showError(err.response?.data?.message || 'Arrangement generation failed');
    } finally {
      setGenerating(false);
    }
  };

  // Drag-and-Drop Slot Swap Handler
  const handleSlotSwap = (sourceSlot, targetSlot) => {
    if (!isManager()) return;

    // Create deep copy of shelves
    const updatedShelves = JSON.parse(JSON.stringify(shelves));

    let srcRef = null;
    let tgtRef = null;

    for (const shelf of updatedShelves) {
      for (const slot of shelf.slots) {
        if (slot.id === sourceSlot.id) srcRef = slot;
        if (slot.id === targetSlot.id) tgtRef = slot;
      }
    }

    if (srcRef && tgtRef) {
      // Swap product properties
      const tempProdId = srcRef.currentProductId;
      const tempProdName = srcRef.currentProductName;
      const tempProdCat = srcRef.currentProductCategory;
      const tempProdImg = srcRef.currentProductImage;
      const tempProdPrice = srcRef.currentProductPrice;
      const tempProdPri = srcRef.currentProductPriority;
      const tempProdStock = srcRef.currentProductStock;

      srcRef.currentProductId = tgtRef.currentProductId;
      srcRef.currentProductName = tgtRef.currentProductName;
      srcRef.currentProductCategory = tgtRef.currentProductCategory;
      srcRef.currentProductImage = tgtRef.currentProductImage;
      srcRef.currentProductPrice = tgtRef.currentProductPrice;
      srcRef.currentProductPriority = tgtRef.currentProductPriority;
      srcRef.currentProductStock = tgtRef.currentProductStock;

      tgtRef.currentProductId = tempProdId;
      tgtRef.currentProductName = tempProdName;
      tgtRef.currentProductCategory = tempProdCat;
      tgtRef.currentProductImage = tempProdImg;
      tgtRef.currentProductPrice = tempProdPrice;
      tgtRef.currentProductPriority = tempProdPri;
      tgtRef.currentProductStock = tempProdStock;

      setShelves(updatedShelves);
      setHasManualChanges(true);

      const swaps = [...pendingSwaps];
      if (tempProdId) swaps.push({ slotId: tgtRef.id, productId: tempProdId });
      if (srcRef.currentProductId) swaps.push({ slotId: srcRef.id, productId: srcRef.currentProductId });
      setPendingSwaps(swaps);

      showWarning(`Swapped position: ${sourceSlot.slotCode} ⇄ ${targetSlot.slotCode}`);
    }
  };

  const handleSaveManualChanges = async () => {
    if (!arrangement) return;
    try {
      setSaving(true);
      await arrangementService.updateManualArrangement(arrangement.id, {
        assignments: pendingSwaps
      });
      showSuccess('Manual shelf arrangement overrides saved successfully!');
      setHasManualChanges(false);
      setPendingSwaps([]);
    } catch {
      showError('Failed to save manual arrangements');
    } finally {
      setSaving(false);
    }
  };

  const handleExport = async (format) => {
    try {
      showSuccess(`Generating ${format.toUpperCase()} export file...`);
      await reportService.downloadReport('ARRANGEMENT', format);
    } catch {
      showError(`Failed to download ${format.toUpperCase()} report`);
    }
  };

  return (
    <div>
      {/* Header & Export Actions */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Smart Product Arrangement Engine</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Multi-factor priority optimization & interactive 2D graphical shelf planner
          </p>
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          <button
            onClick={() => handleExport('csv')}
            className="btn btn-secondary"
            style={{ fontSize: '0.8rem', padding: '0.45rem 0.75rem' }}
            title="Download CSV"
          >
            <FileCode size={15} /> CSV
          </button>
          <button
            onClick={() => handleExport('excel')}
            className="btn btn-secondary"
            style={{ fontSize: '0.8rem', padding: '0.45rem 0.75rem', color: '#16a34a' }}
            title="Download Excel (.xlsx)"
          >
            <FileSpreadsheet size={15} /> Excel (.xlsx)
          </button>
          <button
            onClick={() => handleExport('pdf')}
            className="btn btn-secondary"
            style={{ fontSize: '0.8rem', padding: '0.45rem 0.75rem', color: '#dc2626' }}
            title="Download PDF"
          >
            <FileText size={15} /> PDF
          </button>
        </div>
      </div>

      {/* Manual Changes Pending Banner */}
      {hasManualChanges && (
        <div style={{ background: '#fef3c7', border: '1px solid #fde68a', borderRadius: '12px', padding: '0.85rem 1.25rem', marginBottom: '1.25rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem', animation: 'fadeIn 0.2s ease' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', color: '#92400e', fontSize: '0.88rem', fontWeight: 600 }}>
            <AlertCircle size={20} color="#d97706" />
            <span>Manual Drag-and-Drop modifications detected. Changes will not persist until saved.</span>
          </div>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              onClick={fetchActiveArrangementAndShelves}
              className="btn btn-secondary"
              style={{ fontSize: '0.78rem', padding: '0.35rem 0.75rem' }}
            >
              <RotateCcw size={14} /> Discard
            </button>
            <button
              onClick={handleSaveManualChanges}
              className="btn btn-success"
              style={{ fontSize: '0.78rem', padding: '0.35rem 0.85rem' }}
              disabled={saving}
            >
              <Save size={14} /> {saving ? 'Saving...' : 'Save Changes to Database'}
            </button>
          </div>
        </div>
      )}

      {/* Algorithm Strategy & Configuration Panel */}
      {isManager() && (
        <div className="card" style={{ marginBottom: '1.5rem', background: 'linear-gradient(180deg, #ffffff 0%, #f8fafc 100%)' }}>
          <div className="card-header" style={{ marginBottom: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <div style={{ background: '#e0e7ff', padding: '0.4rem', borderRadius: '8px', color: '#4f46e5' }}>
                <Sliders size={18} />
              </div>
              <div>
                <h3 className="card-title">Placement Strategy & Scoring Weights</h3>
                <span style={{ fontSize: '0.75rem', color: '#64748b' }}>Configure multi-factor weights (Total must equal 100%)</span>
              </div>
            </div>

            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
              <span
                style={{
                  fontSize: '0.82rem',
                  fontWeight: 800,
                  padding: '0.3rem 0.75rem',
                  borderRadius: '20px',
                  background: totalWeight === 100 ? '#dcfce7' : '#fee2e2',
                  color: totalWeight === 100 ? '#15803d' : '#dc2626'
                }}
              >
                Weight Total: {totalWeight}% {totalWeight === 100 ? '✓' : '⚠️'}
              </span>

              <button
                onClick={handleGenerateArrangement}
                className="btn btn-primary"
                disabled={generating || totalWeight !== 100}
                style={{ padding: '0.55rem 1.25rem' }}
              >
                <Play size={16} fill="white" />
                {generating ? 'Calculating Arrangement...' : 'Generate Smart Arrangement'}
              </button>
            </div>
          </div>

          {/* Strategy Presets */}
          <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap', marginBottom: '1.25rem' }}>
            {[
              { id: 'WEIGHTED_PRIORITY', label: 'Balanced Weighted Priority' },
              { id: 'PROFIT_DRIVEN', label: 'Profit-Driven Focus' },
              { id: 'POPULARITY_FIRST', label: 'Popularity Velocity' },
              { id: 'EXPIRY_URGENT', label: 'Expiry-Urgency Clearance' },
              { id: 'CATEGORY_CLUSTERED', label: 'Category Department Clustered' }
            ].map((strat) => (
              <button
                key={strat.id}
                type="button"
                onClick={() => handleStrategyPreset(strat.id)}
                style={{
                  padding: '0.4rem 0.8rem',
                  borderRadius: '20px',
                  fontSize: '0.78rem',
                  fontWeight: 600,
                  border: algorithmType === strat.id ? '1px solid #4f46e5' : '1px solid #e2e8f0',
                  background: algorithmType === strat.id ? '#eef2ff' : '#ffffff',
                  color: algorithmType === strat.id ? '#4338ca' : '#475569',
                  cursor: 'pointer',
                  transition: 'all 0.2s ease'
                }}
              >
                {strat.label}
              </button>
            ))}
          </div>

          {/* Weight Sliders */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '1.25rem' }}>
            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', fontWeight: 700, marginBottom: '0.35rem' }}>
                <span>Popularity (35%)</span>
                <span style={{ color: '#4f46e5' }}>{weights.popularity}%</span>
              </div>
              <input
                type="range"
                min="0"
                max="100"
                style={{ width: '100%', accentColor: '#4f46e5' }}
                value={weights.popularity}
                onChange={(e) => handleWeightChange('popularity', e.target.value)}
              />
            </div>

            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', fontWeight: 700, marginBottom: '0.35rem' }}>
                <span>Profit Margin (25%)</span>
                <span style={{ color: '#10b981' }}>{weights.profit}%</span>
              </div>
              <input
                type="range"
                min="0"
                max="100"
                style={{ width: '100%', accentColor: '#10b981' }}
                value={weights.profit}
                onChange={(e) => handleWeightChange('profit', e.target.value)}
              />
            </div>

            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', fontWeight: 700, marginBottom: '0.35rem' }}>
                <span>Category Weight (20%)</span>
                <span style={{ color: '#06b6d4' }}>{weights.category}%</span>
              </div>
              <input
                type="range"
                min="0"
                max="100"
                style={{ width: '100%', accentColor: '#06b6d4' }}
                value={weights.category}
                onChange={(e) => handleWeightChange('category', e.target.value)}
              />
            </div>

            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', fontWeight: 700, marginBottom: '0.35rem' }}>
                <span>Stock Demand (10%)</span>
                <span style={{ color: '#8b5cf6' }}>{weights.demand}%</span>
              </div>
              <input
                type="range"
                min="0"
                max="100"
                style={{ width: '100%', accentColor: '#8b5cf6' }}
                value={weights.demand}
                onChange={(e) => handleWeightChange('demand', e.target.value)}
              />
            </div>

            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', fontWeight: 700, marginBottom: '0.35rem' }}>
                <span>Expiry Urgency (10%)</span>
                <span style={{ color: '#f59e0b' }}>{weights.expiry}%</span>
              </div>
              <input
                type="range"
                min="0"
                max="100"
                style={{ width: '100%', accentColor: '#f59e0b' }}
                value={weights.expiry}
                onChange={(e) => handleWeightChange('expiry', e.target.value)}
              />
            </div>
          </div>
        </div>
      )}

      {/* Arrangement Plan Summary Stats */}
      {arrangement && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem', marginBottom: '1.5rem' }}>
          <div style={{ background: '#ffffff', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div style={{ background: '#e0e7ff', padding: '0.5rem', borderRadius: '8px', color: '#4f46e5' }}>
              <Award size={20} />
            </div>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>Plan Status</div>
              <div style={{ fontSize: '1rem', fontWeight: 800, color: '#15803d' }}>{arrangement.status}</div>
            </div>
          </div>

          <div style={{ background: '#ffffff', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div style={{ background: '#ecfdf5', padding: '0.5rem', borderRadius: '8px', color: '#059669' }}>
              <Sparkles size={20} />
            </div>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>Avg. Priority Score</div>
              <div style={{ fontSize: '1rem', fontWeight: 800, color: '#0f172a' }}>{arrangement.averagePriorityScore} / 100</div>
            </div>
          </div>

          <div style={{ background: '#ffffff', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div style={{ background: '#fef3c7', padding: '0.5rem', borderRadius: '8px', color: '#d97706' }}>
              <TrendingUp size={20} />
            </div>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>High Priority Items</div>
              <div style={{ fontSize: '1rem', fontWeight: 800, color: '#0f172a' }}>{arrangement.highPriorityCount} Products</div>
            </div>
          </div>

          <div style={{ background: '#ffffff', padding: '1rem', borderRadius: '12px', border: '1px solid #e2e8f0', display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <div style={{ background: '#f1f5f9', padding: '0.5rem', borderRadius: '8px', color: '#475569' }}>
              <CheckCircle2 size={20} />
            </div>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>Total Slots Filled</div>
              <div style={{ fontSize: '1rem', fontWeight: 800, color: '#0f172a' }}>{arrangement.totalSlotsUsed} Slots</div>
            </div>
          </div>
        </div>
      )}

      {/* 2D Interactive Shelf Visualizer Map */}
      <div style={{ marginBottom: '1.5rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
          <h3 style={{ fontSize: '1.15rem', fontWeight: 700 }}>Active 2D Shelf Layout Matrix</h3>
          <span style={{ fontSize: '0.78rem', color: '#64748b' }}>
            💡 Tip: Drag and drop occupied product cards between slots to manually fine-tune positioning. Click any slot to view explanation.
          </span>
        </div>

        <ShelfVisualizer
          shelves={shelves}
          isDraggable={isManager()}
          onSlotSwap={handleSlotSwap}
          onSlotClick={(slot) => setSelectedSlotForExplanation(slot)}
        />
      </div>

      {/* Placement Reasoning Breakdown Drawer */}
      {selectedSlotForExplanation && (
        <ExplanationDrawer
          slot={selectedSlotForExplanation}
          onClose={() => setSelectedSlotForExplanation(null)}
        />
      )}
    </div>
  );
};
