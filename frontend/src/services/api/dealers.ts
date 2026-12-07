import { apiClient } from './client';
import type { Page, UserView } from '@/types/api';

export interface SellerProfileView {
  userId: number;
  sellerType: string;
  verificationStatus: string;
  verifiedAt: string | null;
  rejectionReason: string | null;
}

export const dealersApi = {
  async me(): Promise<SellerProfileView> {
    const { data } = await apiClient.get<SellerProfileView>('/dealers/me');
    return data;
  },
  async create(): Promise<SellerProfileView> {
    const { data } = await apiClient.post<SellerProfileView>('/dealers');
    return data;
  },
  async detail(id: number): Promise<SellerProfileView> {
    const { data } = await apiClient.get<SellerProfileView>(`/dealers/${id}`);
    return data;
  },
};

export interface AdminUserView extends UserView {
  id: number;
}

export const adminApi = {
  async users(page = 0, size = 20): Promise<Page<AdminUserView>> {
    const { data } = await apiClient.get<Page<AdminUserView>>('/admin/users', { params: { page, size } });
    return data;
  },
  async changeStatus(id: number, status: string): Promise<AdminUserView> {
    const { data } = await apiClient.patch<AdminUserView>(`/admin/users/${id}/status`, { status });
    return data;
  },
};