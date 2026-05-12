import api from './client';
import type { AiQueryRequest, AiQueryResponse, AiHistoryPage } from '@/types/ai';

export const aiApi = {
  query: async (data: AiQueryRequest): Promise<AiQueryResponse> => {
    const res = await api.post<AiQueryResponse>('/ai/query', data);
    return res.data;
  },

  history: async (page = 0, size = 10): Promise<AiHistoryPage> => {
    const res = await api.get<AiHistoryPage>('/ai/history', { params: { page, size } });
    return res.data;
  },

  historyItem: async (id: number): Promise<AiQueryResponse> => {
    const res = await api.get<AiQueryResponse>(`/ai/history/${id}`);
    return res.data;
  },
};
