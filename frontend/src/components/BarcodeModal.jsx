import React from 'react';
import { Modal } from './Modal';
import { BarcodeSvg, QrCodeDisplay } from './BarcodeRenderer';
import { Printer, Copy, Check, Download, Tag, MapPin } from 'lucide-react';
import { useNotification } from '../context/NotificationContext';
import { formatRupees } from '../utils/currency';

export const BarcodeModal = ({ isOpen, onClose, product }) => {
  const [copied, setCopied] = React.useState(false);
  const { showSuccess } = useNotification();

  if (!product) return null;

  const handleCopyBarcode = () => {
    navigator.clipboard.writeText(product.barcode);
    setCopied(true);
    showSuccess(`Barcode '${product.barcode}' copied to clipboard`);
    setTimeout(() => setCopied(false), 2000);
  };

  const handlePrint = () => {
    window.print();
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Shelf Label & Barcode Tag" size="md">
      <div style={{ textAlign: 'center', padding: '0.5rem 0' }}>
        {/* Printable Shelf Label Card */}
        <div
          id="printable-shelf-label"
          style={{
            background: '#ffffff',
            border: '2px solid #0f172a',
            borderRadius: '12px',
            padding: '1.25rem',
            textAlign: 'center',
            maxWidth: '380px',
            margin: '0 auto 1.5rem',
            boxShadow: '0 4px 12px rgba(0,0,0,0.06)'
          }}
        >
          {/* Header */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', borderBottom: '1px solid #e2e8f0', paddingBottom: '0.5rem', marginBottom: '0.75rem' }}>
            <div style={{ textAlign: 'left' }}>
              <span style={{ fontSize: '0.65rem', fontWeight: 800, textTransform: 'uppercase', color: '#64748b', letterSpacing: '0.05em' }}>
                Smart Supermarket
              </span>
              <h3 style={{ fontSize: '1rem', fontWeight: 800, color: '#0f172a', margin: '2px 0 0' }}>
                {product.productName}
              </h3>
              <div style={{ fontSize: '0.72rem', color: '#4f46e5', fontWeight: 600 }}>
                {product.brand ? `${product.brand} • ` : ''}{product.categoryName}
              </div>
            </div>
            <div style={{ textAlign: 'right' }}>
              <span style={{ fontSize: '0.6rem', color: '#64748b', display: 'block' }}>RETAIL PRICE</span>
              <span style={{ fontSize: '1.25rem', fontWeight: 900, color: '#0f172a' }}>
                {formatRupees(product.sellingPrice)}
              </span>
            </div>
          </div>

          {/* Scannable Barcode SVG */}
          <div style={{ margin: '0.75rem 0' }}>
            <BarcodeSvg value={product.barcode} height={70} showText={true} />
          </div>

          {/* Location & QR Code Row */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', background: '#f8fafc', padding: '0.6rem 0.85rem', borderRadius: '8px', border: '1px solid #e2e8f0', marginTop: '0.75rem' }}>
            <div style={{ textAlign: 'left' }}>
              <div style={{ fontSize: '0.65rem', color: '#64748b', fontWeight: 700, textTransform: 'uppercase' }}>
                Assigned Shelf Station
              </div>
              <div style={{ fontSize: '0.95rem', fontWeight: 800, color: '#0f172a', display: 'flex', alignItems: 'center', gap: '4px' }}>
                <MapPin size={13} color="#4f46e5" />
                {product.currentSlotCode || 'Unassigned / Floor'}
              </div>
            </div>

            {product.qrCode && (
              <div style={{ textAlign: 'right' }}>
                <QrCodeDisplay value={product.qrCode || product.barcode} size={64} />
              </div>
            )}
          </div>
        </div>

        {/* Action Controls */}
        <div style={{ display: 'flex', justifyContent: 'center', gap: '0.75rem' }}>
          <button
            type="button"
            onClick={handleCopyBarcode}
            className="btn btn-secondary"
            style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}
          >
            {copied ? <Check size={16} color="#059669" /> : <Copy size={16} />}
            {copied ? 'Copied' : 'Copy Barcode'}
          </button>

          <button
            type="button"
            onClick={handlePrint}
            className="btn btn-primary"
            style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}
          >
            <Printer size={16} /> Print Tag Label
          </button>
        </div>
      </div>
    </Modal>
  );
};
