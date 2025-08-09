import { act } from 'react';
import { useCartStore } from '@/store/cartStore';

beforeEach(() => {
  useCartStore.setState({ items: [] });
});

test('adds to cart and updates quantity', () => {
  act(() => {
    useCartStore.getState().add({ productId: 1, name: 'Phone', price: 100, quantity: 1 });
  });
  expect(useCartStore.getState().items.length).toBe(1);
  act(() => {
    useCartStore.getState().add({ productId: 1, name: 'Phone', price: 100, quantity: 2 });
  });
  expect(useCartStore.getState().items[0].quantity).toBe(3);
});