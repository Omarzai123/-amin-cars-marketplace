import { describe, expect, it } from 'vitest';
import { formatMileage, formatPrice } from '@/utils/format';

describe('format utilities', () => {
  it('formats price with currency', () => {
    expect(formatPrice(25000.5, 'AFN')).toBe('25,000.5 AFN');
  });

  it('returns dash for null price', () => {
    expect(formatPrice(null, 'AFN')).toBe('—');
  });

  it('formats mileage', () => {
    expect(formatMileage(15000)).toBe('15,000 km');
  });
});