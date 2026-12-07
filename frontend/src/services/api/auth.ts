import { apiClient } from './client';
import type { AuthResponse, LoginRequest, RegisterRequest, RefreshRequest, UserView } from '@/types/api';

export const authApi = {
  async login(payload: LoginRequest): Promise<AuthResponse> {
    const { data } = await apiClient.post<AuthResponse>('/auth/login', payload);
    return data;
  },
  async register(payload: RegisterRequest): Promise<AuthResponse> {
    const { data } = await apiClient.post<AuthResponse>('/auth/register', payload);
    return data;
  },
  async refresh(payload: RefreshRequest): Promise<AuthResponse> {
    const { data } = await apiClient.post<AuthResponse>('/auth/refresh', payload);
    return data;
  },
  async logout(payload: RefreshRequest): Promise<void> {
    await apiClient.post('/auth/logout', payload);
  },
  async me(): Promise<UserView> {
    const { data } = await apiClient.get<UserView>('/users/me');
    return data;
  },
};