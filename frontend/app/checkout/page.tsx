'use client';
import { useCart } from '@/hooks/useCart';
import api from '@/lib/api';
import { useRouter } from 'next/navigation';
import { useState } from 'react';

export default function CheckoutPage() {
  const { cart } = useCart();
  const router = useRouter();
  const [address, setAddress] = useState('');
  const [loading, setLoading] = useState(false);

  const placeOrder = async () => {
    setLoading(true);
    try {
      const { data } = await api.post('/api/orders/checkout', { shippingAddress: address });
      const order = data.data;
      await api.post('/api/payments/initiate', { orderId: order.id, provider: 'STRIPE' });
      router.push('/account/orders');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-2xl mx-auto">
      <h1 className="text-2xl font-semibold mb-4">Checkout</h1>
      <div className="space-y-3">
        <div>
          <label className="block text-sm mb-1">Shipping Address</label>
          <textarea className="w-full border rounded px-3 py-2" value={address} onChange={(e) => setAddress(e.target.value)} />
        </div>
        <button disabled={loading} className="bg-brand-accent text-white px-4 py-2 rounded" onClick={placeOrder}>{loading ? 'Placing...' : 'Place Order'}</button>
      </div>
    </div>
  );
}