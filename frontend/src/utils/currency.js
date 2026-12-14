/**
 * Formats a numeric amount in Indian Rupees (₹) using en-IN grouping.
 */
export function formatRupees(value) {
  const num = Number(value || 0);
  if (Number.isNaN(num)) return '₹0.00';
  return `₹${num.toLocaleString('en-IN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`;
}
