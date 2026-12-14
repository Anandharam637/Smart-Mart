import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Search, ScanLine, Bell } from 'lucide-react';

export const Navbar = ({ title = 'Dashboard', subtitle = 'Welcome to Smart Supermarket Operations' }) => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [searchQuery, setSearchQuery] = useState('');

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    if (searchQuery.trim()) {
      navigate(`/products?keyword=${encodeURIComponent(searchQuery.trim())}`);
    }
  };

  return (
    <header className="navbar">
      <div className="navbar-left">
        <div className="page-title">
          <h1>{title}</h1>
          <div className="page-subtitle">{subtitle}</div>
        </div>
      </div>

      <div className="navbar-right">
        {/* Global Barcode / Product Search Bar */}
        <form onSubmit={handleSearchSubmit} className="nav-search-box">
          <Search size={16} color="#64748b" />
          <input
            type="text"
            placeholder="Search barcode or product..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
          />
        </form>

        {/* Instant Scanner Shortcut */}
        <button
          onClick={() => navigate('/scanner')}
          className="btn-scan-shortcut"
          title="Open Barcode / QR Scanner"
        >
          <ScanLine size={16} />
          <span>Quick Scan</span>
        </button>
      </div>
    </header>
  );
};
