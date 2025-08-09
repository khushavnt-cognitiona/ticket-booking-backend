'use client';
import { Product } from '@/types/api';
import { useCart } from '@/hooks/useCart';
import { useState } from 'react';

export default function AddToCart({ product }: { product: Product }) {
  const { add } = useCart();
  const [qty, setQty] = useState(1);
  return (
    <div className="mt-6 flex items-center gap-3">
      <input type="number" min={1} value={qty} onChange={(e) => setQty(parseInt(e.target.value))} className="w-20 border rounded px-2 py-1" />
      <button className="bg-brand-accent text-white px-4 py-2 rounded" onClick={() => add.mutate({ productId: product.id, quantity: qty, price: Number(product.discountPrice ?? product.price), name: product.name, image: product.images?.[0] })}>
        Add to Cart
      </button>
    </div>
  );
}