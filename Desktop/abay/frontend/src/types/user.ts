export type UserRole = 'USER' | 'EDITOR' | 'ADMIN';
export type OAuthProvider = 'google' | 'github' | null;

export interface User {
  id: number;
  email: string;
  role: UserRole;
  oauthProvider: OAuthProvider;
  requestCount: number;
  requestLimit: number;
  createdAt: string;
}

export interface AuthTokens {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresIn: number;
}

export interface AuthState {
  user: User | null;
  tokens: AuthTokens | null;
  isAuthenticated: boolean;
}
