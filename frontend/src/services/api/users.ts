import { apiClient } from './client';
import type { UserView } from '@/types/api';

export const usersApi = {
  async updateMe(fullName: string): Promise<UserView> {
    const { data } = await apiClient.put<UserView>('/users/me', { fullName });
    return data;
  },
};