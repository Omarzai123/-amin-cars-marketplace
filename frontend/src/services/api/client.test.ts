import { describe, expect, it } from 'vitest';
import { toApiError } from '@/services/api/client';

describe('toApiError', () => {
  it('wraps a generic error', () => {
    const result = toApiError(new Error('boom'));
    expect(result.errorCode).toBe('UNKNOWN_ERROR');
    expect(result.message).toBe('boom');
    expect(result.status).toBe(0);
  });

  it('produces a network error shape for non-axios errors', () => {
    const result = toApiError('string failure');
    expect(result.errorCode).toBe('UNKNOWN_ERROR');
    expect(result.details).toEqual([]);
  });
});