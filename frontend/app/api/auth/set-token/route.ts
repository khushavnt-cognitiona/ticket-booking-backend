import { NextRequest, NextResponse } from 'next/server';

export async function POST(req: NextRequest) {
  const body = await req.json();
  const access = body?.accessToken || '';
  const refresh = body?.refreshToken || '';
  const res = NextResponse.json({ ok: true });
  if (access) res.cookies.set('access_token', access, { httpOnly: true, sameSite: 'lax', path: '/', secure: true, maxAge: 60 * 60 });
  if (refresh) res.cookies.set('refresh_token', refresh, { httpOnly: true, sameSite: 'lax', path: '/', secure: true, maxAge: 60 * 60 * 24 * 7 });
  return res;
}