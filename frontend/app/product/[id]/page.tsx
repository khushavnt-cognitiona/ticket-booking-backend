import Image from 'next/image';
import { Product } from '@/types/api';
import AddToCart from './partials/AddToCart';

async function fetchProduct(id: string) {
  const base = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';
  const res = await fetch(`${base}/api/products/${id}`, { cache: 'no-store' });
  const json = await res.json();
  return json.data as Product;
}

export default async function ProductPage({ params }: { params: { id: string } }) {
  const product = await fetchProduct(params.id);
  const price = product.discountPrice ?? product.price;
  return (
    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
      <div className="relative w-full aspect-square bg-gray-50">
        <Image src={product.images?.[0] || '/placeholder.png'} alt={product.name} fill className="object-contain" />
      </div>
      <div>
        <h1 className="text-2xl font-semibold">{product.name}</h1>
        <div className="mt-2 flex items-center gap-2">
          <span className="text-2xl font-bold">₹{price}</span>
          {product.discountPrice && <span className="text-gray-500 line-through">₹{product.price}</span>}
        </div>
        <p className="mt-4 text-gray-700">{product.description}</p>
        <AddToCart product={product} />
      </div>
    </div>
  );
}