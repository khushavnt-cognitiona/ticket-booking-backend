import Link from 'next/link';
import Image from 'next/image';
import { Product } from '@/types/api';

export default function ProductCard({ product }: { product: Product }) {
  const price = product.discountPrice ?? product.price;
  return (
    <div className="border rounded overflow-hidden hover:shadow">
      <Link href={`/product/${product.id}`}>
        <div className="relative w-full h-56 bg-gray-50">
          <Image src={product.images?.[0] || '/placeholder.png'} alt={product.name} fill className="object-contain" />
        </div>
        <div className="p-3">
          <div className="font-medium line-clamp-2 h-12">{product.name}</div>
          <div className="mt-2 flex items-center gap-2">
            <span className="text-lg font-semibold">₹{price}</span>
            {product.discountPrice && <span className="text-sm line-through text-gray-500">₹{product.price}</span>}
          </div>
        </div>
      </Link>
    </div>
  );
}