import axios, { AxiosError, AxiosHeaders, InternalAxiosRequestConfig } from 'axios';
import { API_BASE } from '@/config/env';
import type { ApiError } from '@/types/api';

const ACCESS_TOKEN_KEY = 'amin-cars.accessToken';
const REFRESH_TOKEN_KEY = 'amin-cars.refreshToken';

interface TokenStore {
  getAccess(): string | null;
  getRefresh(): string | null;
  set(accessToken: string, refreshToken: string): void;
  clear(): void;
}

let inMemoryAccessToken: string | null = null;
let inMemoryRefreshToken: string | null = null;

export const tokenStore: TokenStore = {
  getAccess() {
    if (inMemoryAccessToken) return inMemoryAccessToken;
    try {
      inMemoryAccessToken = window.localStorage.getItem(ACCESS_TOKEN_KEY);
    } catch {
      inMemoryAccessToken = null;
    }
    return inMemoryAccessToken;
  },
  getRefresh() {
    if (inMemoryRefreshToken) return inMemoryRefreshToken;
    try {
      inMemoryRefreshToken = window.localStorage.getItem(REFRESH_TOKEN_KEY);
    } catch {
      inMemoryRefreshToken = null;
    }
    return inMemoryRefreshToken;
  },
  set(accessToken: string, refreshToken: string) {
    inMemoryAccessToken = accessToken;
    inMemoryRefreshToken = refreshToken;
    try {
      window.localStorage.setItem(ACCESS_TOKEN_KEY, accessToken);
      window.localStorage.setItem(REFRESH_TOKEN_KEY, refreshToken);
    } catch {
      /* storage unavailable; keep in-memory only */
    }
  },
  clear() {
    inMemoryAccessToken = null;
    inMemoryRefreshToken = null;
    try {
      window.localStorage.removeItem(ACCESS_TOKEN_KEY);
      window.localStorage.removeItem(REFRESH_TOKEN_KEY);
    } catch {
      /* ignore */
    }
  },
};

type UnauthorizedHandler = () => void;
let unauthorizedHandler: UnauthorizedHandler | null = null;

export function setUnauthorizedHandler(handler: UnauthorizedHandler | null): void {
  unauthorizedHandler = handler;
}

let isRefreshing = false;
let refreshPromise: Promise<string> | null = null;

function buildRefreshPromise(): Promise<string> {
  return new Promise((resolve, reject) => {
    const refreshToken = tokenStore.getRefresh();
    if (!refreshToken) {
      reject(new Error('No refresh token'));
      return;
    }
    // Import dynamically to avoid circular dependency
    import('./auth').then(({ authApi }) => {
      authApi.refresh({ refreshToken })
        .then(response => {
          tokenStore.set(response.accessToken, response.refreshToken);
          isRefreshing = false;
          refreshPromise = null;
          resolve(response.accessToken);
        })
        .catch(err => {
          isRefreshing = false;
          refreshPromise = null;
          tokenStore.clear();
          unauthorizedHandler?.();
          reject(err);
        });
    });
  });
}

export const apiClient = axios.create({
  baseURL: API_BASE,
  headers: { 'Content-Type': 'application/json' },
  timeout: 20000,
});

apiClient.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  const token = tokenStore.getAccess();
  if (token) {
    const headers = AxiosHeaders.from(config.headers);
    headers.set('Authorization', `Bearer ${token}`);
    config.headers = headers;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  async (error: AxiosError<ApiError>) => {
    const originalRequest = error.config as InternalAxiosRequestConfig & { _retry?: boolean };
    
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true;
      
      if (!isRefreshing) {
        isRefreshing = true;
        refreshPromise = buildRefreshPromise();
      }
      
      try {
        const newAccessToken = await refreshPromise!;
        const headers = AxiosHeaders.from(originalRequest.headers);
        headers.set('Authorization', `Bearer ${newAccessToken}`);
        originalRequest.headers = headers;
        return apiClient(originalRequest);
      } catch {
        // Refresh failed, error will be propagated
        return Promise.reject(error);
      }
    }
    
    if (error.response?.status === 401) {
      tokenStore.clear();
      unauthorizedHandler?.();
    }
    return Promise.reject(error);
  },
);

export function toApiError(error: unknown): ApiError {
  if (axios.isAxiosError(error)) {
    const response = error.response;
    if (response?.data && typeof response.data === 'object') {
      return response.data as ApiError;
    }
    return {
      timestamp: new Date().toISOString(),
      status: response?.status ?? 0,
      errorCode: error.code ?? 'NETWORK_ERROR',
      message: error.message ?? 'Unexpected error',
      path: response?.config?.url ?? '',
      details: [],
    };
  }
  return {
    timestamp: new Date().toISOString(),
    status: 0,
    errorCode: 'UNKNOWN_ERROR',
    message: error instanceof Error ? error.message : 'Unexpected error',
    path: '',
    details: [],
  };
}