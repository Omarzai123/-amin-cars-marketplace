import { apiClient } from './client';
import type { Favorite, Page } from '@/types/api';

export const favoritesApi = {
  async list(page = 0, size = 20): Promise<Page<Favorite>> {
    const { data } = await apiClient.get<Page<Favorite>>('/favorites', { params: { page, size } });
    return data;
  },
  async add(listingId: number): Promise<Favorite> {
    const { data } = await apiClient.post<Favorite>(`/favorites/${listingId}`);
    return data;
  },
  async remove(listingId: number): Promise<void> {
    await apiClient.delete(`/favorites/${listingId}`);
  },
  async status(listingId: number): Promise<boolean> {
    const { data } = await apiClient.get<boolean>(`/favorites/${listingId}/status`);
    return data;
  },
};