import { apiClient } from './client';
import type { Conversation, Message, Page } from '@/types/api';

export const messagingApi = {
  async conversations(page = 0, size = 20): Promise<Page<Conversation>> {
    const { data } = await apiClient.get<Page<Conversation>>('/conversations', { params: { page, size } });
    return data;
  },
  async start(sellerId: number, listingId: number): Promise<Conversation> {
    const { data } = await apiClient.post<Conversation>('/conversations', { sellerId, listingId });
    return data;
  },
  async messages(conversationId: number, page = 0, size = 50): Promise<Page<Message>> {
    const { data } = await apiClient.get<Page<Message>>(`/conversations/${conversationId}/messages`, {
      params: { page, size },
    });
    return data;
  },
  async send(conversationId: number, content: string): Promise<Message> {
    const { data } = await apiClient.post<Message>(`/conversations/${conversationId}/messages`, { content });
    return data;
  },
  async markRead(conversationId: number): Promise<void> {
    await apiClient.patch(`/conversations/${conversationId}/read`);
  },
};