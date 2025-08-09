import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import api, { setAccessToken } from '@/lib/api';
import { useAuthStore } from '@/store/authStore';

export function useMe() {
  return useQuery({
    queryKey: ['me'],
    queryFn: async () => {
      const { data } = await api.get('/api/auth/me');
      return data.data as { id: number; name: string; email: string; roles: string[] };
    },
  });
}

export function useLogin() {
  const setTokens = useAuthStore((s) => s.setTokens);
  return useMutation({
    mutationFn: async (payload: { email: string; password: string }) => {
      const { data } = await api.post('/api/auth/login', payload);
      return data.data as { accessToken: string; refreshToken: string };
    },
    onSuccess: async (tokens) => {
      setAccessToken(tokens.accessToken);
      setTokens(tokens.accessToken, tokens.refreshToken);
      try {
        await fetch('/api/auth/set-token', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(tokens),
        });
      } catch {}
    },
  });
}

export function useRegister() {
  const setTokens = useAuthStore((s) => s.setTokens);
  return useMutation({
    mutationFn: async (payload: { name: string; email: string; password: string }) => {
      const { data } = await api.post('/api/auth/register', payload);
      return data.data as { accessToken: string; refreshToken: string };
    },
    onSuccess: async (tokens) => {
      setAccessToken(tokens.accessToken);
      setTokens(tokens.accessToken, tokens.refreshToken);
      try {
        await fetch('/api/auth/set-token', {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(tokens),
        });
      } catch {}
    },
  });
}