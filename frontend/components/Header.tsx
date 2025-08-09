'use client';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { useState } from 'react';

export default function Header() {
  const router = useRouter();
  const [q, setQ] = useState('');
  return (
    <header className="border-b">
      <div className="max-w-7xl mx-auto px-4 py-3 flex items-center gap-4">
        <Link href="/" className="font-bold text-xl text-brand">YourShop</Link>
        <div className="flex-1">
          <input
            value={q}
            onChange={(e) => setQ(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && router.push(`/?q=${encodeURIComponent(q)}`)}
            placeholder="Search for products"
            className="w-full border rounded px-3 py-2"
          />
        </div>
        <nav className="flex items-center gap-4">
          <Link href="/cart">Cart</Link>
          <Link href="/account/orders">Orders</Link>
          <Link href="/auth/login">Login</Link>
        </nav>
      </div>
    </header>
  );
}