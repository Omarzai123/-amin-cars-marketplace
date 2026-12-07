import { apiClient } from './client';
import type { MediaView } from '@/types/api';

/**
 * Listing media adapter.
 *
 * Media is owned by the Listing aggregate (the sellable advertisement), not by the
 * Vehicle. The backend exposes listing media endpoints under
 * /listings/{listingId}/media. Listing responses embed the same media as
 * `images` and `primaryImage`.
 */
export interface ListingMediaUpload {
  file: File;
  type: 'IMAGE' | 'VIDEO';
}

export const mediaAdapter = {
  async list(listingId: number): Promise<MediaView[]> {
    const { data } = await apiClient.get<MediaView[]>(`/listings/${listingId}/media`);
    return data;
  },
  async upload(listingId: number, upload: ListingMediaUpload): Promise<MediaView> {
    const form = new FormData();
    form.append('file', upload.file);
    form.append('type', upload.type);
    const { data } = await apiClient.post<MediaView>(`/listings/${listingId}/media`, form, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return data;
  },
  async remove(listingId: number, mediaId: number): Promise<void> {
    await apiClient.delete(`/listings/${listingId}/media/${mediaId}`);
  },
  async setPrimary(listingId: number, mediaId: number): Promise<MediaView> {
    const { data } = await apiClient.patch<MediaView>(
      `/listings/${listingId}/media/${mediaId}/primary`,
    );
    return data;
  },
};