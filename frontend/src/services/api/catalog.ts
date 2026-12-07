import { apiClient } from './client';
import type { MakeView, ModelView } from '@/types/api';

export const catalogApi = {
  async makes(): Promise<MakeView[]> {
    const { data } = await apiClient.get<MakeView[]>('/public/vehicle-catalog/makes');
    return data;
  },
  async models(makeId: number): Promise<ModelView[]> {
    const { data } = await apiClient.get<ModelView[]>(`/public/vehicle-catalog/makes/${makeId}/models`);
    return data;
  },
};