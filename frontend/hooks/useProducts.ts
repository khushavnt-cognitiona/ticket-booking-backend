import { useQuery } from '@tanstack/react-query';
import api from '@/lib/api';
import { Paginated, Product } from '@/types/api';

export function useProducts(params: Record<string, any>) {
  return useQuery({
    queryKey: ['products', params],
    queryFn: async () => {
      const { data } = await api.get('/api/products', { params });
      return data.data as Paginated<Product>;
    },
  });
}

export function useProduct(id: string | number) {
  return useQuery({
    queryKey: ['product', id],
    queryFn: async () => {
      const { data } = await api.get(`/api/products/${id}`);
      return data.data as Product;
    },
  });
}