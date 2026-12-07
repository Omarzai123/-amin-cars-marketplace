export const env = {
  apiBaseUrl: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080',
  apiPrefix: import.meta.env.VITE_API_PREFIX ?? '/api/v1',
} as const;

export const API_BASE = `${env.apiBaseUrl}${env.apiPrefix}`;