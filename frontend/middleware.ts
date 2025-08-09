import { NextResponse } from 'next/server';
import type { NextRequest } from 'next/server';

export function middleware(request: NextRequest) {
  const token = request.cookies.get('access_token');
  const protectedPaths = ['/checkout', '/account', '/vendor', '/admin'];
  if (protectedPaths.some((p) => request.nextUrl.pathname.startsWith(p)) && !token) {
    const url = request.nextUrl.clone();
    url.pathname = '/auth/login';
    return NextResponse.redirect(url);
  }
  return NextResponse.next();
}

export const config = {
  matcher: ['/checkout/:path*', '/account/:path*', '/vendor/:path*', '/admin/:path*'],
};