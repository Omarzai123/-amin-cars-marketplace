export function formatPrice(amount: number | null, currency: string): string {
  if (amount === null || amount === undefined) return '—';
  const formatted = new Intl.NumberFormat('en-US', { maximumFractionDigits: 2 }).format(amount);
  return `${formatted} ${currency}`;
}

export function formatDate(value: string | null): string {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return '—';
  return date.toLocaleDateString();
}

export function formatMileage(km: number): string {
  return `${new Intl.NumberFormat('en-US').format(km)} km`;
}