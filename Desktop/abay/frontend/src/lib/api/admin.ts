import api from './client';
import type { User } from '@/types/user';
import type { Page, LlmConfigRequest, UpdateRoleRequest } from '@/types/api';

export const adminApi = {
  listUsers: async (page = 0, size = 10): Promise<Page<User>> => {
    const res = await api.get<Page<User>>('/admin/users', { params: { page, size } });
    return res.data;
  },

  updateRole: async (id: number, data: UpdateRoleRequest): Promise<User> => {
    const res = await api.put<User>(`/admin/users/${id}/role`, data);
    return res.data;
  },

  updateLlmConfig: async (data: LlmConfigRequest): Promise<Record<string, string>> => {
    const res = await api.put<Record<string, string>>('/admin/config/llm', data);
    return res.data;
  },
};
