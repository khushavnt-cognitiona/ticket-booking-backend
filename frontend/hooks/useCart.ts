import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import api from '@/lib/api';
import { useAuthStore } from '@/store/authStore';
import { useCartStore } from '@/store/cartStore';

export function useCart() {
  const isLoggedIn = !!useAuthStore((s) => s.accessToken);
  const localCart = useCartStore();
  const qc = useQueryClient();
  const { data } = useQuery({
    queryKey: ['cart'],
    queryFn: async () => {
      if (!isLoggedIn) return { items: localCart.items, total: localCart.items.reduce((a, b) => a + b.price * b.quantity, 0) };
      const { data } = await api.get('/api/cart');
      return data.data as { items: any[]; total: number };
    },
  });

  const add = useMutation({
    mutationFn: async (payload: { productId: number; quantity: number; price?: number; name?: string; image?: string }) => {
      if (!isLoggedIn) {
        localCart.add({ productId: payload.productId, quantity: payload.quantity, price: payload.price || 0, name: payload.name || '', image: payload.image });
        return;
      }
      await api.post('/api/cart/items', { productId: payload.productId, quantity: payload.quantity });
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  });

  const update = useMutation({
    mutationFn: async (payload: { itemId?: number; productId?: number; quantity: number }) => {
      if (!isLoggedIn && payload.productId) {
        localCart.update(payload.productId, payload.quantity);
        return;
      }
      await api.put('/api/cart/items', payload);
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  });

  const remove = useMutation({
    mutationFn: async (payload: { itemId?: number; productId?: number }) => {
      if (!isLoggedIn && payload.productId) {
        localCart.remove(payload.productId);
        return;
      }
      await api.delete(`/api/cart/items/${payload.itemId}`);
    },
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  });

  return { cart: data, add, update, remove };
}