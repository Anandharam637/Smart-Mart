import React from 'react';
import { Link } from 'react-router-dom';
import { ShoppingBag, ArrowLeft } from 'lucide-react';

export const NotFound = () => {
  return (
    <div style={{
      minHeight: '80vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      textAlign: 'center',
      padding: '2rem'
    }}>
      <div style={{ maxWidth: '480px' }}>
        <div style={{
          width: '70px',
          height: '70px',
          borderRadius: '20px',
          background: '#e0e7ff',
          color: '#4f46e5',
          display: 'inline-flex',
          alignItems: 'center',
          justifyContent: 'center',
          marginBottom: '1.25rem'
        }}>
          <ShoppingBag size={36} />
        </div>
        <h1 style={{ fontSize: '3rem', fontWeight: 900, color: '#0f172a', lineHeight: 1 }}>404</h1>
        <h2 style={{ fontSize: '1.4rem', fontWeight: 700, margin: '0.75rem 0' }}>Page Not Found</h2>
        <p style={{ color: '#64748b', fontSize: '0.9rem', marginBottom: '1.5rem' }}>
          The requested shelf, product view, or operational page could not be located.
        </p>
        <Link to="/dashboard" className="btn btn-primary" style={{ display: 'inline-flex' }}>
          <ArrowLeft size={16} /> Return to Dashboard
        </Link>
      </div>
    </div>
  );
};
