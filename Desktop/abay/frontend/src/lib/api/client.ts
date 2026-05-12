'use client';

import axios, { AxiosError, InternalAxiosRequestConfig } from 'axios';
import { toast } from 'sonner';

const BASE_URL = process.env.NEXT_PUBLIC_API_URL || '/api/backend';

const api = axios.create({
  baseURL: BASE_URL,
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
});

let isRefreshing = false;
let refreshQueue: Array<(token: string) => void> = [];

api.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  if (typeof window !== 'undefined') {
    const stored = sessionStorage.getItem('auth-tokens');
    if (stored) {
      const tokens = JSON.parse(stored);
      if (tokens?.accessToken) {
        config.headers.Authorization = `Bearer ${tokens.accessToken}`;
      }
    }
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  async (error: AxiosError) => {
    const original = error.config as InternalAxiosRequestConfig & { _retry?: boolean };

    if (error.response?.status === 401 && !original._retry) {
      if (isRefreshing) {
        return new Promise((resolve) => {
          refreshQueue.push((token) => {
            original.headers.Authorization = `Bearer ${token}`;
            resolve(api(original));
          });
        });
      }

      original._retry = true;
      isRefreshing = true;

      try {
        const stored = sessionStorage.getItem('auth-tokens');
        if (!stored) throw new Error('No tokens');
        const tokens = JSON.parse(stored);

        const { data } = await axios.post(`${BASE_URL}/auth/refresh`, {
          refreshToken: tokens.refreshToken,
        });

        sessionStorage.setItem('auth-tokens', JSON.stringify(data));
        refreshQueue.forEach((cb: (t: string) => void) => cb(data.accessToken));
        refreshQueue = [];

        original.headers.Authorization = `Bearer ${data.accessToken}`;
        return api(original);
      } catch {
        sessionStorage.removeItem('auth-tokens');
        window.location.href = '/login';
      } finally {
        isRefreshing = false;
      }
    }

    if (error.response?.status === 429) {
      toast.error('Rate limit exceeded. Please wait before making more requests.');
    }

    return Promise.reject(error);
  }
);

export default api;
