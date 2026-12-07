import { apiClient } from './client';
import type { Page, Vehicle, VehicleRequest } from '@/types/api';

export interface VehicleSearchParams {
  makeId?: number;
  modelId?: number;
  fuelType?: string;
  transmission?: string;
  color?: string;
  minYear?: number;
  maxYear?: number;
  minMileage?: number;
  maxMileage?: number;
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: 'ASC' | 'DESC';
}

function toQuery(params: VehicleSearchParams): Record<string, string | number> {
  const query: Record<string, string | number> = {};
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value;
    }
  }
  return query;
}

export const vehiclesApi = {
  async list(params: VehicleSearchParams): Promise<Page<Vehicle>> {
    const { data } = await apiClient.get<Page<Vehicle>>('/vehicles', { params: toQuery(params) });
    return data;
  },
  async detail(id: number): Promise<Vehicle> {
    const { data } = await apiClient.get<Vehicle>(`/vehicles/${id}`);
    return data;
  },
  async myListings(page = 0, size = 20): Promise<Page<Vehicle>> {
    const { data } = await apiClient.get<Page<Vehicle>>('/vehicles/my-listings', { params: { page, size } });
    return data;
  },
  async create(payload: VehicleRequest): Promise<Vehicle> {
    const { data } = await apiClient.post<Vehicle>('/vehicles', payload);
    return data;
  },
  async update(id: number, payload: VehicleRequest): Promise<Vehicle> {
    const { data } = await apiClient.put<Vehicle>(`/vehicles/${id}`, payload);
    return data;
  },
  async remove(id: number): Promise<void> {
    await apiClient.delete(`/vehicles/${id}`);
  },
};