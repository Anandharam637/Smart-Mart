import React from 'react';

// ISO/IEC 15417 Standard Code 128 Patterns
const CODE128_PATTERNS = [
  "212222", "222122", "222221", "121223", "121322", "131222", "122213", "122312", "132212", "221213",
  "221312", "231212", "112232", "122132", "122231", "113222", "123122", "123221", "223211", "221132",
  "221231", "213212", "223112", "312131", "311222", "321122", "321221", "312212", "322112", "322211",
  "212123", "212321", "232121", "111323", "131123", "131321", "112313", "132113", "132311", "211313",
  "231113", "231311", "112133", "112331", "132131", "113123", "113321", "133121", "313121", "211331",
  "231131", "213113", "213311", "213131", "311123", "311321", "331121", "312113", "312311", "332111",
  "314111", "221411", "431111", "111224", "111422", "121124", "121421", "141122", "141221", "112214",
  "112412", "122114", "122411", "142112", "142211", "241211", "221114", "413111", "241112", "134111",
  "111242", "121142", "121241", "114212", "124112", "124211", "411212", "421112", "421211", "212141",
  "214121", "412121", "111143", "111341", "131141", "114113", "114311", "411113", "411311", "113141",
  "114131", "311141", "411131", "211412", "211214", "211232", "2331112"
];

export const generateCode128Bars = (text) => {
  if (!text) return [];
  const cleanText = String(text).trim();
  
  // Start Code B is index 104
  const START_B = 104;
  const STOP = 106;
  
  const codes = [START_B];
  let checkSum = START_B;

  for (let i = 0; i < cleanText.length; i++) {
    const charCode = cleanText.charCodeAt(i);
    let val = charCode - 32;
    if (val < 0 || val > 95) val = 0; // Fallback
    codes.push(val);
    checkSum += val * (i + 1);
  }

  const checkVal = checkSum % 103;
  codes.push(checkVal);
  codes.push(STOP);

  // Convert codes to bar pattern string
  let patternStr = "";
  codes.forEach((code) => {
    patternStr += CODE128_PATTERNS[code] || "212222";
  });

  // Convert pattern string into x-offset bars
  const bars = [];
  let currentX = 10; // Quiet zone margin
  let isBar = true;

  for (let i = 0; i < patternStr.length; i++) {
    const width = parseInt(patternStr[i], 10) * 2; // scale factor
    if (isBar) {
      bars.push({ x: currentX, width });
    }
    currentX += width;
    isBar = !isBar;
  }

  return { bars, totalWidth: currentX + 10 };
};

export const BarcodeSvg = ({ value, height = 65, showText = true, className = '' }) => {
  const { bars, totalWidth } = generateCode128Bars(value);

  return (
    <div style={{ display: 'inline-flex', flexDirection: 'column', alignItems: 'center', background: '#fff', padding: '6px 10px', borderRadius: '6px' }} className={className}>
      <svg
        width={totalWidth}
        height={height}
        viewBox={`0 0 ${totalWidth} ${height}`}
        style={{ display: 'block' }}
      >
        <rect width={totalWidth} height={height} fill="#ffffff" />
        {bars.map((bar, idx) => (
          <rect
            key={idx}
            x={bar.x}
            y={2}
            width={bar.width}
            height={height - 4}
            fill="#000000"
          />
        ))}
      </svg>
      {showText && (
        <div style={{ fontFamily: 'monospace', fontSize: '11px', fontWeight: 700, letterSpacing: '2px', color: '#0f172a', marginTop: '3px' }}>
          {value}
        </div>
      )}
    </div>
  );
};

export const QrCodeDisplay = ({ value, size = 120 }) => {
  const qrUrl = `https://api.qrserver.com/v1/create-qr-code/?size=${size}x${size}&margin=4&data=${encodeURIComponent(value || '')}`;
  
  return (
    <div style={{ display: 'inline-flex', flexDirection: 'column', alignItems: 'center', background: '#fff', padding: '8px', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
      <img
        src={qrUrl}
        alt={`QR Code for ${value}`}
        style={{ width: `${size}px`, height: `${size}px`, display: 'block' }}
        onError={(e) => {
          // Fallback if offline
          e.target.style.display = 'none';
        }}
      />
      <div style={{ fontFamily: 'monospace', fontSize: '10px', fontWeight: 600, color: '#64748b', marginTop: '4px', maxWidth: `${size}px`, overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
        {value}
      </div>
    </div>
  );
};
