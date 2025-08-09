'use client';
import Image from 'next/image';
import Link from 'next/link';
import { useCart } from '@/hooks/useCart';

export default function CartPage() {
  const { cart, update, remove } = useCart();
  const items = (cart?.items as any[]) || [];
  const total = (cart as any)?.total || items.reduce((a: number, b: any) => a + (b.subtotal || b.price * b.quantity), 0);
  return (
    <div>
      <h1 className="text-2xl font-semibold mb-4">Your Cart</h1>
      <div className="space-y-3">
        {items.map((i: any) => (
          <div key={i.id || i.productId} className="flex items-center gap-3 border p-3 rounded">
            <div className="relative w-20 h-20 bg-gray-50">
              <Image src={i.image || '/placeholder.png'} alt={i.productName || i.name} fill className="object-contain" />
            </div>
            <div className="flex-1">
              <div className="font-medium">{i.productName || i.name}</div>
              <div className="text-sm text-gray-600">Qty: <input className="w-16 border rounded px-1" type="number" min={1} defaultValue={i.quantity} onBlur={(e) => update.mutate({ itemId: i.id, productId: i.productId, quantity: parseInt(e.target.value) })} /></div>
            </div>
            <button className="text-red-600" onClick={() => remove.mutate({ itemId: i.id, productId: i.productId })}>Remove</button>
          </div>
        ))}
      </div>
      <div className="mt-6 flex justify-between items-center">
        <div className="text-xl font-semibold">Total: ₹{total}</div>
        <Link href="/checkout" className="bg-brand-accent text-white px-4 py-2 rounded">Checkout</Link>
      </div>
    </div>
  );
}