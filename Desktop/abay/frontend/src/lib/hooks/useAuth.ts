'use client';

import { useAuthStore } from '@/lib/store/authStore';
import { authApi } from '@/lib/api/auth';
import { useRouter } from 'next/navigation';
import { toast } from 'sonner';
import type { LoginRequest, RegisterRequest } from '@/types/api';

function decodeJwtPayload(token: string) {
  const payload = token.split('.')[1];
  const base64 = payload.replace(/-/g, '+').replace(/_/g, '/');
  const padded = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
  return JSON.parse(atob(padded));
}

function getAuthErrorMessage(error: unknown) {
  const err = error as { response?: { status?: number; data?: { message?: string } }; message?: string };
  if (err.response?.status === 401 || err.response?.status === 404) return 'Invalid email or password';
  if (err.response?.data?.message) return err.response.data.message;
  return err.message || 'Unable to sign in';
}

export function useAuth() {
  const { user, tokens, isAuthenticated, setAuth, logout } = useAuthStore();
  const router = useRouter();

  const login = async (data: LoginRequest) => {
    try {
      const tokens = await authApi.login(data);
      const payload = decodeJwtPayload(tokens.accessToken);
      const user = {
        id: payload.userId ?? 0,
        email: payload.sub || data.email,
        role: payload.role || 'USER',
        oauthProvider: null,
        requestCount: 0,
        requestLimit: 50,
        createdAt: new Date().toISOString(),
      };
      setAuth(user, tokens);
      toast.success('Logged in successfully');
      router.push('/');
    } catch (error) {
      toast.error(getAuthErrorMessage(error));
      throw error;
    }
  };

  const register = async (data: RegisterRequest) => {
    try {
      const tokens = await authApi.register(data);
      const payload = decodeJwtPayload(tokens.accessToken);
      const user = {
        id: payload.userId ?? 0,
        email: payload.sub || data.email,
        role: payload.role || 'USER',
        oauthProvider: null,
        requestCount: 0,
        requestLimit: 50,
        createdAt: new Date().toISOString(),
      };
      setAuth(user, tokens);
      toast.success('Account created successfully');
      router.push('/');
    } catch (error) {
      toast.error(getAuthErrorMessage(error));
      throw error;
    }
  };

  const signOut = () => {
    logout();
    toast.success('Logged out');
    router.push('/login');
  };

  const isAdmin = user?.role === 'ADMIN';
  const isEditor = user?.role === 'EDITOR' || isAdmin;

  return { user, tokens, isAuthenticated, login, register, signOut, isAdmin, isEditor };
}
