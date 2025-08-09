import { render, screen } from '@testing-library/react';
import ProductCard from '@/components/ProductCard';

test('renders product name and price', () => {
  render(
    <ProductCard
      product={{ id: 1, name: 'Phone', sku: 'SKU', price: 1000, stockQuantity: 5, images: [], categoryId: 1 }}
    />
  );
  expect(screen.getByText('Phone')).toBeInTheDocument();
  expect(screen.getByText('₹1000')).toBeInTheDocument();
});