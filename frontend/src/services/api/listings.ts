import { apiClient } from './client';
import type {
  ListingRequest,
  ListingSearchParams,
  ListingStatus,
  ListingView,
  Page,
} from '@/types/api';

function toQuery(params: ListingSearchParams): Record<string, string | number> {
  const query: Record<string, string | number> = {};
  for (const [key, value] of Object.entries(params)) {
    if (value !== undefined && value !== null && value !== '') {
      query[key] = value;
    }
  }
  return query;
}

export const listingsApi = {
  async search(params: ListingSearchParams): Promise<Page<ListingView>> {
    const { data } = await apiClient.get<Page<ListingView>>('/listings', { params: toQuery(params) });
    return data;
  },
  async detail(id: number): Promise<ListingView> {
    const { data } = await apiClient.get<ListingView>(`/listings/${id}`);
    return data;
  },
  async myListings(page = 0, size = 20): Promise<Page<ListingView>> {
    const { data } = await apiClient.get<Page<ListingView>>('/listings/my-listings', {
      params: { page, size },
    });
    return data;
  },
  async create(payload: ListingRequest): Promise<ListingView> {
    const { data } = await apiClient.post<ListingView>('/listings', payload);
    return data;
  },
  async update(id: number, payload: ListingRequest): Promise<ListingView> {
    const { data } = await apiClient.put<ListingView>(`/listings/${id}`, payload);
    return data;
  },
  async changeStatus(id: number, status: ListingStatus): Promise<ListingView> {
    const { data } = await apiClient.patch<ListingView>(`/listings/${id}/status`, { status });
    return data;
  },
  async remove(id: number): Promise<void> {
    await apiClient.delete(`/listings/${id}`);
  },
  async duplicate(id: number): Promise<ListingView> {
    const { data } = await apiClient.post<ListingView>(`/listings/${id}/duplicate`);
    return data;
  },
};