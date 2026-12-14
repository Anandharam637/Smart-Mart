import React, { useState, useEffect, useRef } from 'react';
import { scannerService } from '../services/scannerService';
import { useNotification } from '../context/NotificationContext';
import { Html5Qrcode, Html5QrcodeSupportedFormats } from 'html5-qrcode';
import { BarcodeSvg, QrCodeDisplay } from '../components/BarcodeRenderer';
import { BillModal } from '../components/BillModal';
import { formatRupees } from '../utils/currency';
import {
  ScanLine,
  Camera,
  CameraOff,
  Keyboard,
  Barcode,
  Search,
  Sparkles,
  MapPin,
  CheckCircle2,
  AlertCircle,
  Clock,
  IndianRupee,
  Upload,
  RefreshCw,
  Video,
  Volume2,
  VolumeX,
  HelpCircle,
  Copy,
  Check,
  QrCode,
  Receipt,
  Plus,
  Minus,
  Trash2,
  CornerDownLeft
} from 'lucide-react';

export const Scanner = () => {
  const [scanResult, setScanResult] = useState(null);
  const [manualCode, setManualCode] = useState('');
  const [isCameraActive, setIsCameraActive] = useState(false);
  const [isStartingCamera, setIsStartingCamera] = useState(false);
  const [isProcessing, setIsProcessing] = useState(false);
  const [scannerMode, setScannerMode] = useState('camera'); // 'camera' | 'file' | 'manual' | 'usb' | 'bill'
  const [cameras, setCameras] = useState([]);
  const [selectedCameraId, setSelectedCameraId] = useState('');
  const [cameraError, setCameraError] = useState(null);
  const [soundEnabled, setSoundEnabled] = useState(true);
  const [detectedFrameCode, setDetectedFrameCode] = useState(null);

  // Billing state
  const [billItems, setBillItems] = useState([]);
  const [billQty, setBillQty] = useState(1);
  const [generatedBill, setGeneratedBill] = useState(null);
  const [isBilling, setIsBilling] = useState(false);

  const html5QrCodeRef = useRef(null);
  const keyboardBufferRef = useRef('');
  const lastKeyTimeRef = useRef(Date.now());
  const isScanningRef = useRef(false);
  const isProcessingRef = useRef(false);
  const detectedFrameCodeRef = useRef(null);
  const lastFrameSeenAtRef = useRef(0);
  const lastCapturedCodeRef = useRef(null);
  const scannerModeRef = useRef(scannerMode);
  const fileInputRef = useRef(null);

  const { showSuccess, showError, showInfo } = useNotification();

  useEffect(() => {
    scannerModeRef.current = scannerMode;
  }, [scannerMode]);

  // Web Audio scan beep synthesizer
  const playScanBeep = () => {
    if (!soundEnabled) return;
    try {
      const AudioContextClass = window.AudioContext || window.webkitAudioContext;
      if (!AudioContextClass) return;
      const ctx = new AudioContextClass();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = 'sine';
      osc.frequency.setValueAtTime(1400, ctx.currentTime);
      gain.gain.setValueAtTime(0.2, ctx.currentTime);
      gain.gain.exponentialRampToValueAtTime(0.01, ctx.currentTime + 0.15);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      osc.stop(ctx.currentTime + 0.15);
    } catch {
      // Audio not permitted or supported
    }
  };

  // 1. Keyboard Listener: Enter confirms in-frame camera barcode OR submits USB barcode wedge gun
  useEffect(() => {
    const handleKeyDown = (e) => {
      const activeTag = document.activeElement?.tagName;
      if (activeTag === 'INPUT' || activeTag === 'TEXTAREA' || activeTag === 'SELECT') {
        return;
      }

      // If camera detected a barcode in the frame, pressing Enter captures it once
      if (e.key === 'Enter' && scannerModeRef.current === 'camera' && detectedFrameCodeRef.current) {
        e.preventDefault();
        if (activeTag === 'BUTTON') {
          document.activeElement.blur();
        }
        confirmFrameScan();
        return;
      }

      const now = Date.now();
      const diff = now - lastKeyTimeRef.current;
      lastKeyTimeRef.current = now;

      // Barcode scanners typically type characters very quickly (< 200ms per key)
      if (e.key === 'Enter') {
        if (keyboardBufferRef.current.length >= 4) {
          const barcode = keyboardBufferRef.current;
          keyboardBufferRef.current = '';
          processBarcode(barcode, 'USB_GUN');
        }
      } else if (e.key.length === 1) {
        if (diff > 200) {
          // Reset buffer if delay indicates human typing
          keyboardBufferRef.current = e.key;
        } else {
          keyboardBufferRef.current += e.key;
        }
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, []);

  // Clear staged in-frame barcode once it leaves the camera view
  useEffect(() => {
    if (!isCameraActive) return;
    const interval = setInterval(() => {
      if (lastFrameSeenAtRef.current > 0 && Date.now() - lastFrameSeenAtRef.current > 1200) {
        detectedFrameCodeRef.current = null;
        lastCapturedCodeRef.current = null;
        lastFrameSeenAtRef.current = 0;
        setDetectedFrameCode(null);
      }
    }, 300);
    return () => clearInterval(interval);
  }, [isCameraActive]);

  // 2. Discover available cameras on mount
  useEffect(() => {
    const fetchCameras = async () => {
      try {
        if (navigator?.mediaDevices?.enumerateDevices) {
          const devices = await Html5Qrcode.getCameras();
          if (devices && devices.length > 0) {
            setCameras(devices);
            setSelectedCameraId(devices[0].id);
          }
        }
      } catch (err) {
        console.warn('Could not pre-fetch cameras:', err);
      }
    };
    fetchCameras();
  }, []);

  // 3. Robust Camera Lifecycle
  const stopCamera = async () => {
    if (html5QrCodeRef.current) {
      try {
        if (html5QrCodeRef.current.isScanning) {
          await html5QrCodeRef.current.stop();
        }
        await html5QrCodeRef.current.clear();
      } catch (err) {
        console.warn('Error stopping camera:', err);
      }
      html5QrCodeRef.current = null;
    }
    isScanningRef.current = false;
    detectedFrameCodeRef.current = null;
    lastCapturedCodeRef.current = null;
    lastFrameSeenAtRef.current = 0;
    setDetectedFrameCode(null);
    setIsCameraActive(false);
    setIsStartingCamera(false);
  };

  const startCamera = async (targetDeviceId = null) => {
    if (isStartingCamera) return;
    setIsStartingCamera(true);
    setCameraError(null);

    // Stop and clear previous instance if exists
    await stopCamera();

    try {
      // Re-verify cameras
      let availableCameras = cameras;
      if (!availableCameras || availableCameras.length === 0) {
        try {
          availableCameras = await Html5Qrcode.getCameras();
          if (availableCameras && availableCameras.length > 0) {
            setCameras(availableCameras);
          }
        } catch (e) {
          console.warn('Camera enumeration error:', e);
        }
      }

      const html5QrCode = new Html5Qrcode('camera-reader', {
        formatsToSupport: [
          Html5QrcodeSupportedFormats.QR_CODE,
          Html5QrcodeSupportedFormats.EAN_13,
          Html5QrcodeSupportedFormats.EAN_8,
          Html5QrcodeSupportedFormats.CODE_128,
          Html5QrcodeSupportedFormats.CODE_39,
          Html5QrcodeSupportedFormats.UPC_A,
          Html5QrcodeSupportedFormats.UPC_E,
          Html5QrcodeSupportedFormats.CODABAR,
          Html5QrcodeSupportedFormats.ITF
        ],
        verbose: false
      });
      html5QrCodeRef.current = html5QrCode;

      const scanConfig = {
        fps: 15,
        qrbox: (viewfinderWidth, viewfinderHeight) => {
          const w = Math.min(viewfinderWidth - 30, 320);
          const h = Math.min(viewfinderHeight - 30, 200);
          return { width: Math.max(w, 200), height: Math.max(h, 140) };
        },
        aspectRatio: 1.333334
      };

      const selectedId = targetDeviceId || selectedCameraId || (availableCameras && availableCameras.length > 0 ? availableCameras[0].id : null);

      // Attempt strategy 1: Selected Device ID
      // Attempt strategy 2: Environment Camera
      // Attempt strategy 3: User Front Camera
      let started = false;

      if (selectedId) {
        try {
          await html5QrCode.start(
            selectedId,
            scanConfig,
            (decodedText) => handleScanSuccess(decodedText),
            () => {}
          );
          started = true;
        } catch (deviceErr) {
          console.warn('Starting with specific device ID failed, trying fallback...', deviceErr);
        }
      }

      if (!started) {
        try {
          await html5QrCode.start(
            { facingMode: 'environment' },
            scanConfig,
            (decodedText) => handleScanSuccess(decodedText),
            () => {}
          );
          started = true;
        } catch (envErr) {
          console.warn('Environment camera failed, trying user camera...', envErr);
          await html5QrCode.start(
            { facingMode: 'user' },
            scanConfig,
            (decodedText) => handleScanSuccess(decodedText),
            () => {}
          );
          started = true;
        }
      }

      isScanningRef.current = true;
      setIsCameraActive(true);
      setCameraError(null);
    } catch (err) {
      console.error('Camera startup failure:', err);
      let message = 'Unable to start camera.';
      if (err?.name === 'NotAllowedError' || err?.message?.toLowerCase().includes('permission')) {
        message = 'Camera permission was denied. Please allow camera permissions in your browser address bar.';
      } else if (err?.name === 'NotFoundError' || err?.message?.toLowerCase().includes('not found')) {
        message = 'No camera device detected on this system. You can use manual code input or upload barcode images.';
      } else if (err?.name === 'NotReadableError' || err?.message?.toLowerCase().includes('in use')) {
        message = 'Camera is currently locked or in use by another program. Please close other camera apps and retry.';
      } else if (err?.message) {
        message = `Camera error: ${err.message}`;
      }
      setCameraError(message);
      showError(message);
      setIsCameraActive(false);
    } finally {
      setIsStartingCamera(false);
    }
  };

  const handleScanSuccess = (decodedText) => {
    const code = (decodedText || '').trim();
    if (!code) return;
    lastFrameSeenAtRef.current = Date.now();

    // Prevent repeated scans while the same barcode stays in the camera frame
    if (code === lastCapturedCodeRef.current || code === detectedFrameCodeRef.current) {
      return;
    }

    detectedFrameCodeRef.current = code;
    setDetectedFrameCode(code);
    playScanBeep();
  };

  const confirmFrameScan = () => {
    const codeToScan = detectedFrameCodeRef.current;
    if (!codeToScan || isProcessingRef.current) return;
    lastCapturedCodeRef.current = codeToScan;
    detectedFrameCodeRef.current = null;
    setDetectedFrameCode(null);
    processBarcode(codeToScan, 'CAMERA');
  };

  // 4. File / Image Barcode Scanner
  const handleFileUpload = async (e) => {
    const file = e.target.files?.[0];
    if (!file) return;

    try {
      setIsProcessing(true);
      const scanner = new Html5Qrcode('file-scanner-temp', {
        formatsToSupport: [
          Html5QrcodeSupportedFormats.QR_CODE,
          Html5QrcodeSupportedFormats.EAN_13,
          Html5QrcodeSupportedFormats.EAN_8,
          Html5QrcodeSupportedFormats.CODE_128,
          Html5QrcodeSupportedFormats.CODE_39,
          Html5QrcodeSupportedFormats.UPC_A,
          Html5QrcodeSupportedFormats.UPC_E,
          Html5QrcodeSupportedFormats.CODABAR,
          Html5QrcodeSupportedFormats.ITF
        ],
        verbose: false
      });

      const decodedText = await scanner.scanFile(file, true);
      playScanBeep();
      processBarcode(decodedText, 'FILE_IMAGE');
      await scanner.clear();
    } catch (err) {
      showError('Could not detect a valid barcode or QR code in the uploaded image. Try another photo or higher contrast.');
    } finally {
      setIsProcessing(false);
      if (fileInputRef.current) fileInputRef.current.value = '';
    }
  };

  useEffect(() => {
    return () => {
      stopCamera();
    };
  }, []);

  const processBarcode = async (code, scanType = 'MANUAL') => {
    const trimmed = (code || '').trim();
    if (!trimmed || isProcessingRef.current) return;
    try {
      isProcessingRef.current = true;
      setIsProcessing(true);
      const result = await scannerService.scanCode(trimmed, scanType);
      setScanResult(result);
      setBillQty(1);
      if (result.found) {
        showSuccess(`Identified: ${result.productName}`);
      } else {
        showError(result.message || `Barcode '${trimmed}' not recognized`);
      }
    } catch {
      showError('Error connecting to scanner service');
    } finally {
      isProcessingRef.current = false;
      setIsProcessing(false);
    }
  };

  const handleAddToBill = (product, qty = 1) => {
    if (!product || !product.found) return;
    const available = product.stockQuantity ?? 0;
    if (available <= 0) {
      showError(`${product.productName} is currently out of stock`);
      return;
    }
    setBillItems((prev) => {
      const existing = prev.find((i) => i.productId === product.productId);
      if (existing) {
        const nextQty = Math.min(available, existing.quantity + qty);
        return prev.map((i) => (i.productId === product.productId ? { ...i, quantity: nextQty } : i));
      }
      return [
        ...prev,
        {
          productId: product.productId,
          barcode: product.barcode,
          productName: product.productName,
          categoryName: product.categoryName,
          sellingPrice: Number(product.sellingPrice || 0),
          stockQuantity: available,
          imageUrl: product.imageUrl,
          quantity: Math.min(available, Math.max(1, qty))
        }
      ];
    });
    showSuccess(`Added ${product.productName} to bill`);
  };

  const handleUpdateBillItemQty = (productId, delta) => {
    setBillItems((prev) =>
      prev
        .map((item) => {
          if (item.productId !== productId) return item;
          const next = item.quantity + delta;
          if (next <= 0) return null;
          if (next > item.stockQuantity) {
            showError(`Only ${item.stockQuantity} units available for ${item.productName}`);
            return item;
          }
          return { ...item, quantity: next };
        })
        .filter(Boolean)
    );
  };

  const handleRemoveBillItem = (productId) => {
    setBillItems((prev) => prev.filter((item) => item.productId !== productId));
  };

  const handleGenerateSingleBill = async (product, qty = 1) => {
    if (!product || !product.found || isBilling) return;
    const requestedQty = Math.max(1, qty);
    if ((product.stockQuantity ?? 0) < requestedQty) {
      showError(`Insufficient stock for ${product.productName}`);
      return;
    }
    try {
      setIsBilling(true);
      const bill = await scannerService.generateBill([
        { productId: product.productId, barcode: product.barcode, quantity: requestedQty }
      ]);
      setGeneratedBill(bill);
      if (bill?.items?.[0]) {
        const updatedStock = bill.items[0].remainingStock;
        setScanResult((prev) =>
          prev && prev.productId === product.productId ? { ...prev, stockQuantity: updatedStock } : prev
        );
      }
      setBillQty(1);
      showSuccess(`Bill ${bill.billNumber} generated!`);
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to generate bill');
    } finally {
      setIsBilling(false);
    }
  };

  const handleGenerateCartBill = async () => {
    if (billItems.length === 0 || isBilling) return;
    try {
      setIsBilling(true);
      const payload = billItems.map((i) => ({
        productId: i.productId,
        barcode: i.barcode,
        quantity: i.quantity
      }));
      const bill = await scannerService.generateBill(payload);
      setGeneratedBill(bill);
      setBillItems([]);
      if (scanResult?.productId && bill?.items) {
        const match = bill.items.find((b) => b.productId === scanResult.productId);
        if (match) {
          setScanResult((prev) => (prev ? { ...prev, stockQuantity: match.remainingStock } : prev));
        }
      }
      showSuccess(`Bill ${bill.billNumber} generated!`);
    } catch (err) {
      showError(err.response?.data?.message || 'Failed to generate bill');
    } finally {
      setIsBilling(false);
    }
  };

  const billCartTotal = billItems.reduce((sum, item) => sum + item.sellingPrice * item.quantity, 0);

  const handleManualSubmit = (e) => {
    e.preventDefault();
    if (manualCode.trim()) {
      processBarcode(manualCode.trim(), 'MANUAL');
    }
  };

  const handleQuickTest = (barcode) => {
    setManualCode(barcode);
    processBarcode(barcode, 'MANUAL');
  };

  return (
    <div>
      {/* Hidden container for file scanning */}
      <div id="file-scanner-temp" style={{ display: 'none' }}></div>

      <div style={{ marginBottom: '1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 style={{ fontSize: '1.4rem', fontWeight: 800 }}>Barcode & QR Shelf Guidance Scanner</h2>
          <p style={{ fontSize: '0.82rem', color: '#64748b' }}>
            Scan incoming retail items to instantly reveal stock status and algorithm-recommended shelf placements
          </p>
        </div>

        <button
          onClick={() => setSoundEnabled(!soundEnabled)}
          className="btn btn-secondary"
          style={{ fontSize: '0.75rem', padding: '0.4rem 0.75rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}
          title={soundEnabled ? 'Disable Scan Audio Beep' : 'Enable Scan Audio Beep'}
        >
          {soundEnabled ? <Volume2 size={15} color="#10b981" /> : <VolumeX size={15} color="#94a3b8" />}
          {soundEnabled ? 'Sound On' : 'Muted'}
        </button>
      </div>

      {/* Mode Selector Tabs */}
      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1.5rem' }}>
        <button
          onClick={() => {
            setScannerMode('camera');
            if (!isCameraActive && !isStartingCamera) {
              startCamera();
            }
          }}
          className={`btn ${scannerMode === 'camera' ? 'btn-primary' : 'btn-secondary'}`}
        >
          <Camera size={16} /> Live Camera Scanner
        </button>

        <button
          onClick={() => {
            stopCamera();
            setScannerMode('file');
          }}
          className={`btn ${scannerMode === 'file' ? 'btn-primary' : 'btn-secondary'}`}
        >
          <Upload size={16} /> Scan From Image
        </button>

        <button
          onClick={() => {
            stopCamera();
            setScannerMode('manual');
          }}
          className={`btn ${scannerMode === 'manual' ? 'btn-primary' : 'btn-secondary'}`}
        >
          <Barcode size={16} /> Manual Code Input
        </button>

        <button
          onClick={() => {
            stopCamera();
            setScannerMode('usb');
          }}
          className={`btn ${scannerMode === 'usb' ? 'btn-primary' : 'btn-secondary'}`}
        >
          <Keyboard size={16} /> USB Barcode Gun
        </button>

        <button
          onClick={() => {
            stopCamera();
            if (billItems.length === 0 && scanResult?.found) {
              handleGenerateSingleBill(scanResult, billQty);
            } else {
              setScannerMode('bill');
            }
          }}
          disabled={isBilling}
          className={`btn ${scannerMode === 'bill' ? 'btn-primary' : 'btn-success'}`}
        >
          <Receipt size={16} /> {isBilling ? 'Generating Bill...' : billItems.length > 0 ? `Bill (${billItems.length})` : 'Bill'}
        </button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(360px, 1fr))', gap: '1.5rem' }}>
        {/* Scanner Input Panel */}
        <div className="card">
          {scannerMode === 'camera' && (
            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem', flexWrap: 'wrap', gap: '0.5rem' }}>
                <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <Video size={18} color="#4f46e5" /> Live Camera Viewport
                </h3>
                <div style={{ display: 'flex', gap: '0.5rem' }}>
                  {isCameraActive ? (
                    <button
                      onClick={stopCamera}
                      className="btn btn-secondary"
                      style={{ fontSize: '0.75rem', padding: '0.35rem 0.65rem' }}
                    >
                      <CameraOff size={14} /> Stop Camera
                    </button>
                  ) : (
                    <button
                      onClick={() => startCamera()}
                      disabled={isStartingCamera}
                      className="btn btn-primary"
                      style={{ fontSize: '0.75rem', padding: '0.35rem 0.65rem' }}
                    >
                      <Camera size={14} /> {isStartingCamera ? 'Starting...' : 'Start Camera'}
                    </button>
                  )}
                </div>
              </div>

              {/* Camera Selector Dropdown */}
              {cameras.length > 1 && (
                <div style={{ marginBottom: '0.75rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <label style={{ fontSize: '0.75rem', fontWeight: 600, color: '#64748b' }}>Device:</label>
                  <select
                    className="form-input"
                    style={{ fontSize: '0.75rem', padding: '0.3rem 0.5rem', flex: 1 }}
                    value={selectedCameraId}
                    onChange={(e) => {
                      setSelectedCameraId(e.target.value);
                      if (isCameraActive) {
                        startCamera(e.target.value);
                      }
                    }}
                  >
                    {cameras.map((c, idx) => (
                      <option key={c.id || idx} value={c.id}>
                        {c.label || `Camera ${idx + 1}`}
                      </option>
                    ))}
                  </select>
                </div>
              )}

              {/* Camera Error / Warning Banner */}
              {cameraError && (
                <div style={{ background: '#fef2f2', border: '1px solid #fecaca', color: '#b91c1c', padding: '0.75rem', borderRadius: '8px', fontSize: '0.8rem', marginBottom: '0.75rem', display: 'flex', gap: '0.5rem', alignItems: 'flex-start' }}>
                  <AlertCircle size={18} style={{ flexShrink: 0, marginTop: '2px' }} />
                  <div>
                    <strong>Camera Access Issue:</strong>
                    <div style={{ marginTop: '2px' }}>{cameraError}</div>
                    <div style={{ marginTop: '6px', fontSize: '0.75rem', color: '#7f1d1d' }}>
                      💡 <strong>Quick Fixes:</strong>
                      <ul style={{ margin: '4px 0 0 16px', padding: 0 }}>
                        <li>Ensure camera permissions are allowed in your browser settings (look for lock/camera icon in address bar).</li>
                        <li>If your webcam is already in use by Zoom/Teams/Meet, close those apps and click Start Camera.</li>
                        <li>You can also use <strong>Scan From Image</strong> or <strong>Manual Code Input</strong> tabs above.</li>
                      </ul>
                    </div>
                  </div>
                </div>
              )}

              {/* Camera Viewport Container */}
              <div
                style={{
                  position: 'relative',
                  width: '100%',
                  minHeight: '280px',
                  background: '#0f172a',
                  borderRadius: '12px',
                  overflow: 'hidden',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center'
                }}
              >
                {/* Dedicated element for Html5Qrcode */}
                <div
                  id="camera-reader"
                  style={{
                    width: '100%',
                    height: '100%',
                    display: isCameraActive ? 'block' : 'none'
                  }}
                />

                {/* Paused / Inactive Overlay */}
                {!isCameraActive && (
                  <div style={{ textAlign: 'center', padding: '2.5rem 1.5rem', color: '#94a3b8' }}>
                    <Camera size={44} style={{ margin: '0 auto 0.75rem', color: '#64748b' }} />
                    <p style={{ fontSize: '0.85rem', fontWeight: 600, color: '#cbd5e1' }}>
                      {isStartingCamera ? 'Initializing camera hardware...' : 'Camera is currently inactive'}
                    </p>
                    <p style={{ fontSize: '0.75rem', color: '#64748b', marginTop: '0.25rem' }}>
                      Supports 1D Retail Barcodes (EAN-13, CODE-128, UPC) & 2D QR Codes
                    </p>
                    <button
                      onClick={() => startCamera()}
                      disabled={isStartingCamera}
                      className="btn btn-primary"
                      style={{ marginTop: '1rem' }}
                    >
                      <Camera size={15} /> {isStartingCamera ? 'Connecting...' : 'Activate Camera'}
                    </button>
                  </div>
                )}
              </div>

              {/* In-Frame Barcode Detection Banner (Confirm with Enter key) */}
              {isCameraActive && (
                <div
                  style={{
                    marginTop: '0.75rem',
                    padding: '0.75rem 0.9rem',
                    borderRadius: '10px',
                    border: detectedFrameCode ? '1px solid #34d399' : '1px solid #e2e8f0',
                    background: detectedFrameCode ? '#ecfdf5' : '#f8fafc',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: '0.75rem',
                    flexWrap: 'wrap'
                  }}
                >
                  {detectedFrameCode ? (
                    <>
                      <div style={{ fontSize: '0.82rem', color: '#065f46' }}>
                        <div style={{ fontWeight: 800 }}>
                          Barcode in frame: <span style={{ fontFamily: 'monospace', fontSize: '0.9rem' }}>{detectedFrameCode}</span>
                        </div>
                        <div style={{ fontSize: '0.74rem', color: '#047857' }}>
                          Press <strong>Enter</strong> on your keyboard to scan this product
                        </div>
                      </div>
                      <button
                        type="button"
                        onClick={confirmFrameScan}
                        disabled={isProcessing}
                        className="btn btn-success"
                        style={{ fontSize: '0.78rem', padding: '0.45rem 0.85rem' }}
                      >
                        <CornerDownLeft size={14} /> {isProcessing ? 'Scanning...' : 'Confirm Scan (Enter)'}
                      </button>
                    </>
                  ) : (
                    <div style={{ fontSize: '0.78rem', color: '#64748b' }}>
                      Hold barcode inside the camera frame, then press <strong>Enter</strong> on keyboard to scan once.
                    </div>
                  )}
                </div>
              )}

              <div style={{ marginTop: '0.75rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between', fontSize: '0.75rem', color: '#64748b' }}>
                <span>✨ Supports 1D EAN/UPC & 2D QR formats</span>
                {isCameraActive && (
                  <span style={{ color: '#10b981', display: 'flex', alignItems: 'center', gap: '0.3rem', fontWeight: 600 }}>
                    <span style={{ width: '8px', height: '8px', borderRadius: '50%', background: '#10b981', display: 'inline-block' }} /> Live Scanning
                  </span>
                )}
              </div>
            </div>
          )}

          {scannerMode === 'file' && (
            <div>
              <h3 className="card-title" style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Upload size={18} color="#4f46e5" /> Scan Barcode from Image File
              </h3>
              <p style={{ fontSize: '0.82rem', color: '#64748b', marginBottom: '1.25rem' }}>
                Upload a photo, screenshot, or product image containing a barcode or QR code to extract and look up details.
              </p>

              <div
                onClick={() => fileInputRef.current?.click()}
                style={{
                  border: '2px dashed #cbd5e1',
                  borderRadius: '12px',
                  padding: '2.5rem 1.5rem',
                  textAlign: 'center',
                  cursor: 'pointer',
                  background: '#f8fafc',
                  transition: 'all 0.2s ease'
                }}
              >
                <Upload size={40} color="#6366f1" style={{ margin: '0 auto 0.75rem' }} />
                <p style={{ fontSize: '0.9rem', fontWeight: 700, color: '#334155' }}>
                  Click to choose or drop an image here
                </p>
                <p style={{ fontSize: '0.75rem', color: '#94a3b8', marginTop: '0.25rem' }}>
                  Supports PNG, JPG, JPEG, WEBP files
                </p>
                <input
                  type="file"
                  ref={fileInputRef}
                  onChange={handleFileUpload}
                  accept="image/*"
                  style={{ display: 'none' }}
                />
              </div>
            </div>
          )}

          {scannerMode === 'manual' && (
            <div>
              <h3 className="card-title" style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Barcode size={18} color="#4f46e5" /> Enter Barcode or QR Code
              </h3>
              <form onSubmit={handleManualSubmit} style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.25rem' }}>
                <input
                  type="text"
                  className="form-input"
                  placeholder="e.g. 890101, 890103, 890107..."
                  value={manualCode}
                  onChange={(e) => setManualCode(e.target.value)}
                  autoFocus
                />
                <button type="submit" className="btn btn-primary" disabled={isProcessing}>
                  <Search size={16} /> Look Up
                </button>
              </form>

              {/* Sample test barcodes */}
              <div>
                <div style={{ fontSize: '0.75rem', color: '#64748b', fontWeight: 700, textTransform: 'uppercase', marginBottom: '0.5rem' }}>
                  Quick Test Demo Barcodes:
                </div>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem' }}>
                  {[
                    { code: '890101', name: 'Fresh Milk' },
                    { code: '890103', name: 'Organic Coffee' },
                    { code: '890107', name: 'Potato Chips' },
                    { code: '890111', name: 'Almond Butter' },
                    { code: '890115', name: 'Greek Yogurt' },
                    { code: '890120', name: 'Sparkling Water' }
                  ].map((item) => (
                    <button
                      key={item.code}
                      type="button"
                      onClick={() => handleQuickTest(item.code)}
                      style={{
                        background: '#f8fafc',
                        border: '1px solid #e2e8f0',
                        borderRadius: '6px',
                        padding: '0.35rem 0.65rem',
                        fontSize: '0.75rem',
                        cursor: 'pointer'
                      }}
                    >
                      {item.code} ({item.name})
                    </button>
                  ))}
                </div>
              </div>
            </div>
          )}

          {scannerMode === 'usb' && (
            <div style={{ textAlign: 'center', padding: '2rem 1rem' }}>
              <div style={{ width: '60px', height: '60px', borderRadius: '50%', background: '#e0e7ff', color: '#4f46e5', display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 1rem' }}>
                <Keyboard size={30} />
              </div>
              <h3 style={{ fontSize: '1.2rem', fontWeight: 700, marginBottom: '0.5rem' }}>USB Barcode Scanner Ready</h3>
              <p style={{ fontSize: '0.85rem', color: '#64748b', maxWidth: '380px', margin: '0 auto 1.5rem' }}>
                Point any hardware USB barcode wedge gun at a physical product barcode and trigger scan. The system will automatically capture the keystroke buffer.
              </p>
              <div style={{ display: 'inline-flex', alignItems: 'center', gap: '0.5rem', background: '#ecfdf5', border: '1px solid #a7f3d0', padding: '0.4rem 0.85rem', borderRadius: '20px', color: '#065f46', fontSize: '0.78rem', fontWeight: 700 }}>
                <CheckCircle2 size={16} /> Listening for hardware scanner input...
              </div>
            </div>
          )}

          {scannerMode === 'bill' && (
            <div>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
                <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                  <Receipt size={18} color="#10b981" /> Customer Bill Counter
                </h3>
                {billItems.length > 0 && (
                  <button
                    type="button"
                    onClick={() => setBillItems([])}
                    className="btn btn-secondary"
                    style={{ fontSize: '0.72rem', padding: '0.3rem 0.65rem' }}
                  >
                    Clear All
                  </button>
                )}
              </div>

              {billItems.length === 0 ? (
                <div style={{ textAlign: 'center', padding: '2rem 1rem', background: '#f8fafc', borderRadius: '12px', border: '1px dashed #cbd5e1', color: '#64748b' }}>
                  <Receipt size={36} style={{ margin: '0 auto 0.6rem', color: '#94a3b8' }} />
                  <p style={{ fontSize: '0.88rem', fontWeight: 700, color: '#334155' }}>No items in bill yet</p>
                  <p style={{ fontSize: '0.78rem', marginTop: '0.25rem' }}>
                    Scan any product via Camera, Image, Manual, or USB and click <strong>Generate Bill</strong> or <strong>+ Add to Bill</strong>.
                  </p>
                </div>
              ) : (
                <div>
                  <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem', marginBottom: '1rem', maxHeight: '280px', overflowY: 'auto' }}>
                    {billItems.map((item) => (
                      <div
                        key={item.productId}
                        style={{
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'space-between',
                          gap: '0.6rem',
                          padding: '0.65rem 0.8rem',
                          background: '#f8fafc',
                          borderRadius: '10px',
                          border: '1px solid #e2e8f0'
                        }}
                      >
                        <div style={{ minWidth: 0, flex: 1 }}>
                          <div style={{ fontSize: '0.84rem', fontWeight: 700, color: '#0f172a', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                            {item.productName}
                          </div>
                          <div style={{ fontSize: '0.72rem', color: '#64748b' }}>
                            {formatRupees(item.sellingPrice)} × {item.quantity} = <strong style={{ color: '#0f172a' }}>{formatRupees(item.sellingPrice * item.quantity)}</strong>
                          </div>
                        </div>

                        <div style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                          <button
                            type="button"
                            onClick={() => handleUpdateBillItemQty(item.productId, -1)}
                            className="btn btn-secondary"
                            style={{ padding: '0.25rem 0.45rem' }}
                          >
                            <Minus size={12} />
                          </button>
                          <span style={{ minWidth: '22px', textAlign: 'center', fontWeight: 700, fontSize: '0.84rem' }}>{item.quantity}</span>
                          <button
                            type="button"
                            onClick={() => handleUpdateBillItemQty(item.productId, 1)}
                            className="btn btn-secondary"
                            style={{ padding: '0.25rem 0.45rem' }}
                          >
                            <Plus size={12} />
                          </button>
                          <button
                            type="button"
                            onClick={() => handleRemoveBillItem(item.productId)}
                            className="btn btn-danger"
                            style={{ padding: '0.25rem 0.45rem', marginLeft: '0.2rem' }}
                            title="Remove"
                          >
                            <Trash2 size={12} />
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>

                  <div style={{ borderTop: '1px solid #e2e8f0', paddingTop: '0.85rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div>
                      <div style={{ fontSize: '0.72rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>Total Amount</div>
                      <div style={{ fontSize: '1.3rem', fontWeight: 900, color: '#059669' }}>{formatRupees(billCartTotal)}</div>
                    </div>
                    <button
                      type="button"
                      onClick={handleGenerateCartBill}
                      disabled={isBilling}
                      className="btn btn-success"
                    >
                      <Receipt size={16} /> {isBilling ? 'Generating...' : 'Generate Bill'}
                    </button>
                  </div>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Scan Result & Shelf Recommendation Card */}
        <div className="card" style={{ minHeight: '340px' }}>
          <h3 className="card-title" style={{ marginBottom: '1rem' }}>Scan Result & Shelf Placement Guidance</h3>

          {scanResult ? (
            scanResult.found ? (
              <div>
                {/* Product Header */}
                <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', marginBottom: '1.25rem' }}>
                  <img
                    src={scanResult.imageUrl || 'https://images.unsplash.com/photo-1542838132-92c53300491e?w=100'}
                    alt={scanResult.productName}
                    style={{ width: '64px', height: '64px', borderRadius: '10px', objectFit: 'cover' }}
                  />
                  <div>
                    <h4 style={{ fontSize: '1.15rem', fontWeight: 800 }}>{scanResult.productName}</h4>
                    <div style={{ fontSize: '0.8rem', color: '#4f46e5', fontWeight: 600 }}>
                      {scanResult.categoryName} • Brand: {scanResult.brand || 'Store Brand'}
                    </div>
                    <div style={{ fontSize: '0.75rem', color: '#64748b' }}>Barcode: {scanResult.barcode}</div>
                  </div>
                </div>

                {/* Price & Stock Stats */}
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '0.5rem', marginBottom: '1.25rem' }}>
                  <div style={{ background: '#f8fafc', padding: '0.5rem', borderRadius: '8px', textAlign: 'center' }}>
                    <div style={{ fontSize: '0.68rem', color: '#64748b' }}>Price</div>
                    <div style={{ fontSize: '0.95rem', fontWeight: 800 }}>{formatRupees(scanResult.sellingPrice)}</div>
                  </div>
                  <div style={{ background: '#f8fafc', padding: '0.5rem', borderRadius: '8px', textAlign: 'center' }}>
                    <div style={{ fontSize: '0.68rem', color: '#64748b' }}>Margin</div>
                    <div style={{ fontSize: '0.95rem', fontWeight: 800, color: '#059669' }}>+{formatRupees(scanResult.profit)}</div>
                  </div>
                  <div style={{ background: '#f8fafc', padding: '0.5rem', borderRadius: '8px', textAlign: 'center' }}>
                    <div style={{ fontSize: '0.68rem', color: '#64748b' }}>Stock</div>
                    <div style={{ fontSize: '0.95rem', fontWeight: 800 }}>{scanResult.stockQuantity} units</div>
                  </div>
                </div>

                {/* Current vs Recommended Slot */}
                <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.75rem', marginBottom: '1rem' }}>
                  <div style={{ background: '#f1f5f9', padding: '0.85rem', borderRadius: '10px' }}>
                    <div style={{ fontSize: '0.7rem', color: '#64748b', textTransform: 'uppercase', fontWeight: 700 }}>Current Station</div>
                    <div style={{ fontSize: '1.1rem', fontWeight: 800, color: '#0f172a', margin: '3px 0' }}>
                      {scanResult.currentSlotCode || 'Unassigned'}
                    </div>
                    <div style={{ fontSize: '0.72rem', color: '#64748b' }}>{scanResult.currentShelfName || 'N/A'}</div>
                  </div>

                  <div style={{ background: '#e0e7ff', padding: '0.85rem', borderRadius: '10px', border: '1px solid #c7d2fe' }}>
                    <div style={{ fontSize: '0.7rem', color: '#4338ca', textTransform: 'uppercase', fontWeight: 700 }}>Recommended Slot</div>
                    <div style={{ fontSize: '1.1rem', fontWeight: 800, color: '#4338ca', margin: '3px 0' }}>
                      {scanResult.recommendedSlotCode || 'Prime Slot SH-A1-R2-C3'}
                    </div>
                    <div style={{ fontSize: '0.72rem', color: '#4338ca' }}>{scanResult.recommendedShelfCode || 'Shelf SH-A1'}</div>
                  </div>
                </div>

                {/* Reason */}
                <div style={{ background: '#ecfdf5', border: '1px solid #a7f3d0', padding: '0.75rem', borderRadius: '8px', color: '#065f46', fontSize: '0.8rem', marginBottom: '1rem' }}>
                  <strong>💡 Placement Reason:</strong> {scanResult.recommendationReason}
                </div>

                {/* Quick Billing Controls for Scanned Product */}
                <div style={{ background: '#f8fafc', border: '1px solid #e2e8f0', borderRadius: '10px', padding: '0.85rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.75rem' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                    <span style={{ fontSize: '0.78rem', fontWeight: 700, color: '#334155' }}>Bill Qty:</span>
                    <button
                      type="button"
                      onClick={() => setBillQty((q) => Math.max(1, q - 1))}
                      className="btn btn-secondary"
                      style={{ padding: '0.25rem 0.5rem' }}
                    >
                      <Minus size={13} />
                    </button>
                    <span style={{ minWidth: '24px', textAlign: 'center', fontWeight: 800, fontSize: '0.9rem' }}>{billQty}</span>
                    <button
                      type="button"
                      onClick={() => setBillQty((q) => Math.min(Math.max(1, scanResult.stockQuantity || 1), q + 1))}
                      className="btn btn-secondary"
                      style={{ padding: '0.25rem 0.5rem' }}
                    >
                      <Plus size={13} />
                    </button>
                  </div>

                  <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                    <button
                      type="button"
                      onClick={() => handleAddToBill(scanResult, billQty)}
                      className="btn btn-secondary"
                      style={{ fontSize: '0.8rem', padding: '0.45rem 0.85rem' }}
                    >
                      <Plus size={14} /> Add to Bill
                    </button>
                    <button
                      type="button"
                      onClick={() => handleGenerateSingleBill(scanResult, billQty)}
                      disabled={isBilling || (scanResult.stockQuantity ?? 0) <= 0}
                      className="btn btn-success"
                      style={{ fontSize: '0.8rem', padding: '0.45rem 0.95rem' }}
                    >
                      <Receipt size={15} /> {isBilling ? 'Generating...' : `Generate Bill (${formatRupees((scanResult.sellingPrice || 0) * billQty)})`}
                    </button>
                  </div>
                </div>
              </div>
            ) : (
              <div style={{ textAlign: 'center', padding: '2rem', color: '#dc2626' }}>
                <AlertCircle size={36} style={{ margin: '0 auto 0.5rem' }} />
                <h4 style={{ fontSize: '1rem', fontWeight: 700 }}>Barcode Not Found</h4>
                <p style={{ fontSize: '0.82rem', color: '#64748b', marginTop: '0.25rem' }}>
                  Code '{scanResult.barcode}' is not registered in the supermarket database.
                </p>
              </div>
            )
          ) : (
            <div style={{ textAlign: 'center', padding: '3.5rem 1rem', color: '#94a3b8' }}>
              <ScanLine size={48} strokeWidth={1.5} style={{ margin: '0 auto 0.75rem', opacity: 0.5 }} />
              <h4 style={{ fontSize: '1rem', fontWeight: 600 }}>Ready to Scan</h4>
              <p style={{ fontSize: '0.82rem', maxWidth: '300px', margin: '0 auto' }}>
                Scan a barcode or type a code to instantly view product location and shelf optimization guidance.
              </p>
            </div>
          )}
        </div>
      </div>

      {/* Interactive Scannable Barcodes & QR Testing Sheet */}
      <div className="card" style={{ marginTop: '2rem' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', flexWrap: 'wrap', gap: '0.75rem' }}>
          <div>
            <h3 className="card-title" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Barcode size={20} color="#4f46e5" /> Scannable Product Barcodes & QR Codes
            </h3>
            <p style={{ fontSize: '0.8rem', color: '#64748b' }}>
              Point your camera scanner, mobile phone, or hardware scanner gun directly at the barcodes below to test real-time recognition.
            </p>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '1rem' }}>
          {[
            {
              name: 'Red Bull Energy Drink 250ml',
              brand: 'Red Bull',
              category: 'Beverages',
              price: '₹245.65',
              code: '9002490100070',
              qr: 'QR-BEV-REDBULL-250',
              img: 'https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=100'
            },
            {
              name: 'Nutella Hazelnut Spread 350g',
              brand: 'Ferrero',
              category: 'Staples & Groceries',
              price: '₹364.65',
              code: '8000500179864',
              qr: 'QR-STP-NUTELLA-350',
              img: 'https://images.unsplash.com/photo-1589733955941-5eeaf752f6dd?w=100'
            },
            {
              name: 'Doritos Nacho Cheese 150g',
              brand: 'Doritos',
              category: 'Snacks',
              price: '₹211.65',
              code: '8710398601637',
              qr: 'QR-SNK-DORITOS-150',
              img: 'https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=100'
            },
            {
              name: 'Oreo Sandwich Cookies 154g',
              brand: 'Oreo',
              category: 'Snacks',
              price: '₹169.15',
              code: '7622210449283',
              qr: 'QR-SNK-OREO-154',
              img: 'https://images.unsplash.com/photo-1587314168485-3236d6710814?w=100'
            },
            {
              name: 'Head & Shoulders Shampoo 400ml',
              brand: 'P&G',
              category: 'Personal Care',
              price: '₹509.15',
              code: '8001090076241',
              qr: 'QR-PC-HEADSHOULDERS-400',
              img: 'https://images.unsplash.com/photo-1535585209827-a15fcdbc4c2d?w=100'
            },
            {
              name: 'Ferrero Rocher Chocolates 200g',
              brand: 'Ferrero',
              category: 'Confectionery',
              price: '₹636.65',
              code: '8000500003787',
              qr: 'QR-SNK-FERRERO-200',
              img: 'https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=100'
            },
            {
              name: 'Tropicana Orange Juice 1L',
              brand: 'Tropicana',
              category: 'Beverages',
              price: '₹279.65',
              code: '5410188002660',
              qr: 'QR-BEV-TROPICANA-1L',
              img: 'https://images.unsplash.com/photo-1613478223719-2ab802602423?w=100'
            },
            {
              name: 'Organic Fairtrade Coffee 250g',
              brand: 'AromaCraft',
              category: 'Beverages',
              price: '₹721.65',
              code: '890103',
              qr: 'QR-BEV-COFFEE-250',
              img: 'https://images.unsplash.com/photo-1559056199-641a0ac8b55e?w=100'
            }
          ].map((item) => (
            <div
              key={item.code}
              style={{
                background: '#ffffff',
                border: '1px solid #e2e8f0',
                borderRadius: '10px',
                padding: '1rem',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                textAlign: 'center',
                boxShadow: '0 2px 6px rgba(0,0,0,0.03)'
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', width: '100%', marginBottom: '0.75rem', textAlign: 'left' }}>
                <img
                  src={item.img}
                  alt={item.name}
                  style={{ width: '38px', height: '38px', borderRadius: '6px', objectFit: 'cover' }}
                />
                <div style={{ flex: 1, minWidth: 0 }}>
                  <div style={{ fontSize: '0.82rem', fontWeight: 700, color: '#0f172a', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>
                    {item.name}
                  </div>
                  <div style={{ fontSize: '0.7rem', color: '#64748b' }}>
                    {item.brand} • <strong style={{ color: '#0f172a' }}>{item.price}</strong>
                  </div>
                </div>
              </div>

              {/* Scannable SVG Barcode */}
              <div style={{ background: '#fff', padding: '4px', border: '1px solid #f1f5f9', borderRadius: '6px', width: '100%', display: 'flex', justifyContent: 'center', overflow: 'hidden' }}>
                <BarcodeSvg value={item.code} height={55} showText={true} />
              </div>

              {/* Action buttons */}
              <div style={{ display: 'flex', gap: '0.4rem', width: '100%', marginTop: '0.75rem' }}>
                <button
                  type="button"
                  onClick={() => handleQuickTest(item.code)}
                  className="btn btn-primary"
                  style={{ flex: 1, fontSize: '0.72rem', padding: '0.35rem 0.5rem' }}
                >
                  <Search size={13} /> Simulate Scan
                </button>
                <button
                  type="button"
                  onClick={() => {
                    navigator.clipboard.writeText(item.code);
                    showSuccess(`Copied ${item.code}`);
                  }}
                  className="btn btn-secondary"
                  style={{ fontSize: '0.72rem', padding: '0.35rem 0.5rem' }}
                  title="Copy Barcode"
                >
                  <Copy size={13} />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
      {/* Generated Bill Modal */}
      <BillModal
        isOpen={!!generatedBill}
        onClose={() => setGeneratedBill(null)}
        bill={generatedBill}
      />
    </div>
  );
};
