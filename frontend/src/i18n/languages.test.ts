import { describe, expect, it } from 'vitest';
import { directionFor, isRtl } from '@/i18n/languages';

describe('language helpers', () => {
  it('treats Pashto and Dari as RTL', () => {
    expect(isRtl('ps')).toBe(true);
    expect(isRtl('fa')).toBe(true);
    expect(isRtl('en')).toBe(false);
  });

  it('maps direction correctly', () => {
    expect(directionFor('en')).toBe('ltr');
    expect(directionFor('ps')).toBe('rtl');
    expect(directionFor('fa')).toBe('rtl');
  });
});