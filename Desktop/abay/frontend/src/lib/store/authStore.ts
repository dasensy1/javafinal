import { create } from 'zustand';
import { createJSONStorage, persist } from 'zustand/middleware';
import type { User, AuthTokens } from '@/types/user';

interface AuthStore {
  user: User | null;
  tokens: AuthTokens | null;
  isAuthenticated: boolean;
  setAuth: (user: User, tokens: AuthTokens) => void;
  setUser: (user: User) => void;
  logout: () => void;
}

// Cookie-based storage so Next.js middleware can read auth state
const cookieStorage = {
  getItem: (name: string): string | null => {
    if (typeof document === 'undefined') return null;
    const match = document.cookie
      .split('; ')
      .find((row) => row.startsWith(`${name}=`));
    return match ? decodeURIComponent(match.split('=').slice(1).join('=')) : null;
  },
  setItem: (name: string, value: string): void => {
    if (typeof document !== 'undefined') {
      document.cookie = `${name}=${encodeURIComponent(value)};path=/;max-age=86400;SameSite=Lax`;
    }
  },
  removeItem: (name: string): void => {
    if (typeof document !== 'undefined') {
      document.cookie = `${name}=;path=/;max-age=0`;
    }
  },
};

export const useAuthStore = create<AuthStore>()(
  persist(
    (set) => ({
      user: null,
      tokens: null,
      isAuthenticated: false,

      setAuth: (user, tokens) => {
        if (typeof window !== 'undefined') {
          sessionStorage.setItem('auth-tokens', JSON.stringify(tokens));
        }
        set({ user, tokens, isAuthenticated: true });
      },

      setUser: (user) => set({ user }),

      logout: () => {
        if (typeof window !== 'undefined') {
          sessionStorage.removeItem('auth-tokens');
        }
        set({ user: null, tokens: null, isAuthenticated: false });
      },
    }),
    {
      name: 'auth-store',
      storage: createJSONStorage(() => cookieStorage),
      partialize: (state) => ({ user: state.user, isAuthenticated: state.isAuthenticated }),
    }
  )
);
