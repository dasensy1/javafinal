import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

const PROTECTED = ['/admin', '/profile', '/posts/new', '/ai'];
const AUTH_ONLY = ['/login', '/register'];

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl;

  // Check auth store cookie (zustand persist)
  const authCookie = request.cookies.get('auth-store');
  let isAuthenticated = false;
  let isAdmin = false;

  if (authCookie?.value) {
    try {
      const state = JSON.parse(decodeURIComponent(authCookie.value));
      isAuthenticated = state?.state?.isAuthenticated ?? false;
      isAdmin = state?.state?.user?.role === 'ADMIN';
    } catch {
      // ignore parse errors
    }
  }

  const isProtected = PROTECTED.some((p) => pathname.startsWith(p));
  const isAuthRoute = AUTH_ONLY.some((p) => pathname.startsWith(p));

  if (isProtected && !isAuthenticated) {
    return NextResponse.redirect(new URL('/login', request.url));
  }

  if (pathname.startsWith('/admin') && !isAdmin) {
    if (isAuthenticated) return NextResponse.redirect(new URL('/', request.url));
    return NextResponse.redirect(new URL('/login', request.url));
  }

  if (isAuthRoute && isAuthenticated) {
    return NextResponse.redirect(new URL('/', request.url));
  }

  return NextResponse.next();
}

export const config = {
  matcher: ['/((?!api|_next/static|_next/image|favicon.ico).*)'],
};
