import axios from 'axios';
import type { AuthTokens } from '@/types/user';
import type { LoginRequest, RegisterRequest, RefreshTokenRequest } from '@/types/api';

const BASE_URL = process.env.NEXT_PUBLIC_API_URL || '/api/backend';

// Use plain axios for auth (no interceptor loop risk)
const authAxios = axios.create({ baseURL: BASE_URL, timeout: 30000 });

export const authApi = {
  login: async (data: LoginRequest): Promise<AuthTokens> => {
    const res = await authAxios.post<AuthTokens>('/auth/login', data);
    return res.data;
  },

  register: async (data: RegisterRequest): Promise<AuthTokens> => {
    const res = await authAxios.post<AuthTokens>('/auth/register', data);
    return res.data;
  },

  refresh: async (data: RefreshTokenRequest): Promise<AuthTokens> => {
    const res = await authAxios.post<AuthTokens>('/auth/refresh', data);
    return res.data;
  },

  getOAuthUrl: (provider: 'google' | 'github'): string => {
    const serverRoot =
      BASE_URL.startsWith('http') ? BASE_URL.replace(/\/api\/v1$/, '') : 'http://localhost:8080';
    return `${serverRoot}/oauth2/authorization/${provider}`;
  },
};
