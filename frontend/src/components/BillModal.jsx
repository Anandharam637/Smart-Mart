import React, { useEffect } from 'react';
import { Modal } from './Modal';
import { formatRupees } from '../utils/currency';
import { Printer, Receipt, CheckCircle2, Store, Calendar, User } from 'lucide-react';

export const BillModal = ({ isOpen, onClose, bill }) => {
  useEffect(() => {
    if (isOpen && bill) {
      document.body.classList.add('print-bill-only');
    } else {
      document.body.classList.remove('print-bill-only');
    }
    return () => {
      document.body.classList.remove('print-bill-only');
    };
  }, [isOpen, bill]);

  if (!bill) return null;

  const formattedDate = bill.generatedAt
    ? new Date(bill.generatedAt).toLocaleString('en-IN', {
        dateStyle: 'medium',
        timeStyle: 'short'
      })
    : new Date().toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' });

  const handlePrint = () => {
    document.body.classList.add('print-bill-only');
    window.print();
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Generated Customer Bill" maxWidth="720px">
      <div id="printable-bill-receipt" style={{ padding: '0.25rem' }}>
        {/* Status Banner */}
        <div
          className="no-print"
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            background: '#ecfdf5',
            border: '1px solid #a7f3d0',
            color: '#065f46',
            padding: '0.65rem 0.9rem',
            borderRadius: '10px',
            fontSize: '0.82rem',
            fontWeight: 600,
            marginBottom: '1rem'
          }}
        >
          <CheckCircle2 size={16} />
          <span>Bill #{bill.billNumber} generated and inventory stock updated.</span>
        </div>

        {/* Receipt Paper Card */}
        <div
          style={{
            background: '#ffffff',
            border: '1px solid #cbd5e1',
            borderRadius: '12px',
            padding: '1.5rem',
            boxShadow: '0 4px 12px rgba(15, 23, 42, 0.05)'
          }}
        >
          {/* Store Header */}
          <div style={{ textAlign: 'center', borderBottom: '2px dashed #cbd5e1', paddingBottom: '1rem', marginBottom: '1rem' }}>
            <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.45rem', color: '#4f46e5', fontWeight: 800, fontSize: '1.15rem' }}>
              <Store size={20} />
              <span>{bill.storeName || 'Smart Supermarket & Retail Mart'}</span>
            </div>
            <div style={{ fontSize: '0.78rem', color: '#64748b', marginTop: '0.2rem' }}>
              {bill.storeAddress || '100 Metro Hypermarket Plaza, Retail Boulevard'}
            </div>
            <div style={{ fontSize: '0.75rem', fontWeight: 700, color: '#0f172a', marginTop: '0.5rem', letterSpacing: '0.06em', textTransform: 'uppercase' }}>
              Retail Tax Invoice / Cash Bill
            </div>
          </div>

          {/* Bill Meta Row */}
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '0.75rem', marginBottom: '1rem', fontSize: '0.8rem', color: '#334155', background: '#f8fafc', padding: '0.75rem', borderRadius: '8px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Receipt size={14} color="#4f46e5" />
              <span>
                Bill No: <strong>{bill.billNumber}</strong>
              </span>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Calendar size={14} color="#4f46e5" />
              <span>{formattedDate}</span>
            </div>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <User size={14} color="#4f46e5" />
              <span>
                Billed By: <strong>{bill.cashierName || 'Staff'}</strong>
              </span>
            </div>
          </div>

          {/* Line Items Table */}
          <div className="table-container" style={{ marginBottom: '1rem' }}>
            <table className="custom-table" style={{ fontSize: '0.84rem' }}>
              <thead>
                <tr>
                  <th>#</th>
                  <th>Product</th>
                  <th style={{ textAlign: 'center' }}>Qty</th>
                  <th style={{ textAlign: 'right' }}>Rate</th>
                  <th style={{ textAlign: 'right' }}>Amount</th>
                </tr>
              </thead>
              <tbody>
                {(bill.items || []).map((item, idx) => (
                  <tr key={item.productId || idx}>
                    <td>{idx + 1}</td>
                    <td>
                      <div style={{ fontWeight: 700, color: '#0f172a' }}>{item.productName}</div>
                      <div style={{ fontSize: '0.72rem', color: '#64748b' }}>
                        {item.barcode} {item.categoryName ? `• ${item.categoryName}` : ''}
                      </div>
                    </td>
                    <td style={{ textAlign: 'center', fontWeight: 700 }}>{item.quantity}</td>
                    <td style={{ textAlign: 'right' }}>{formatRupees(item.unitPrice)}</td>
                    <td style={{ textAlign: 'right', fontWeight: 700 }}>{formatRupees(item.lineTotal)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Totals Summary */}
          <div style={{ borderTop: '2px dashed #cbd5e1', paddingTop: '0.85rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
            <div style={{ fontSize: '0.8rem', color: '#64748b' }}>
              Items: <strong>{bill.totalItems}</strong> • Total Units: <strong>{bill.totalQuantity}</strong>
            </div>
            <div style={{ textAlign: 'right' }}>
              <div style={{ fontSize: '0.72rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>
                Grand Total Payable
              </div>
              <div style={{ fontSize: '1.45rem', fontWeight: 900, color: '#059669' }}>
                {formatRupees(bill.totalAmount)}
              </div>
            </div>
          </div>

          <div style={{ textAlign: 'center', marginTop: '1rem', fontSize: '0.75rem', color: '#94a3b8' }}>
            Thank you for shopping at Smart Supermarket!
          </div>
        </div>

        {/* Action Buttons */}
        <div className="no-print" style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.25rem' }}>
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Close
          </button>
          <button type="button" className="btn btn-primary" onClick={handlePrint}>
            <Printer size={16} /> Print Bill
          </button>
        </div>
      </div>
    </Modal>
  );
};
