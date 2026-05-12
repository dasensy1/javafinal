import api from './client';
import type { Post, CreatePostRequest, UpdatePostRequest, PostsPage } from '@/types/post';

export const postsApi = {
  list: async (page = 0, size = 10): Promise<PostsPage> => {
    const res = await api.get<PostsPage>('/posts', { params: { page, size } });
    return res.data;
  },

  listByUser: async (userId: number, page = 0, size = 10): Promise<PostsPage> => {
    const res = await api.get<PostsPage>(`/posts/user/${userId}`, { params: { page, size } });
    return res.data;
  },

  get: async (id: number): Promise<Post> => {
    const res = await api.get<Post>(`/posts/${id}`);
    return res.data;
  },

  create: async (data: CreatePostRequest): Promise<Post> => {
    const res = await api.post<Post>('/posts', data);
    return res.data;
  },

  update: async (id: number, data: UpdatePostRequest): Promise<Post> => {
    const res = await api.put<Post>(`/posts/${id}`, data);
    return res.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/posts/${id}`);
  },
};
