'use client';

import { useQuery, useMutation, useQueryClient, useInfiniteQuery } from '@tanstack/react-query';
import { postsApi } from '@/lib/api/posts';
import type { CreatePostRequest, UpdatePostRequest } from '@/types/post';
import { toast } from 'sonner';

function getErrorMessage(error: unknown, fallback: string) {
  const err = error as { response?: { data?: { message?: string } }; message?: string };
  return err.response?.data?.message || err.message || fallback;
}

export function usePosts(page = 0, size = 10) {
  return useQuery({
    queryKey: ['posts', page, size],
    queryFn: () => postsApi.list(page, size),
  });
}

export function useInfinitePosts(size = 10) {
  return useInfiniteQuery({
    queryKey: ['posts', 'infinite'],
    queryFn: ({ pageParam = 0 }) => postsApi.list(pageParam as number, size),
    initialPageParam: 0,
    getNextPageParam: (last) => (last.last ? undefined : last.number + 1),
  });
}

export function useInfiniteUserPosts(userId: number, size = 10) {
  return useInfiniteQuery({
    queryKey: ['posts', 'user', userId, 'infinite'],
    queryFn: ({ pageParam = 0 }) => postsApi.listByUser(userId, pageParam as number, size),
    initialPageParam: 0,
    getNextPageParam: (last) => (last.last ? undefined : last.number + 1),
    enabled: !!userId,
  });
}

export function usePost(id: number) {
  return useQuery({
    queryKey: ['post', id],
    queryFn: () => postsApi.get(id),
    enabled: !!id,
  });
}

export function useCreatePost() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: CreatePostRequest) => postsApi.create(data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['posts'] });
      toast.success('Post created');
    },
    onError: (error) => toast.error(getErrorMessage(error, 'Failed to create post')),
  });
}

export function useUpdatePost(id: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: UpdatePostRequest) => postsApi.update(id, data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['post', id] });
      qc.invalidateQueries({ queryKey: ['posts'] });
      toast.success('Post updated');
    },
    onError: (error) => toast.error(getErrorMessage(error, 'Failed to update post')),
  });
}

export function useDeletePost() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => postsApi.delete(id),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['posts'] });
      toast.success('Post deleted');
    },
    onError: (error) => toast.error(getErrorMessage(error, 'Failed to delete post')),
  });
}
