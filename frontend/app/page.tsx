import ProductGrid from '@/components/ProductGrid';
import Link from 'next/link';

async function fetchProducts(searchParams: Record<string, string | string[] | undefined>) {
  const base = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';
  const qs = new URLSearchParams();
  if (searchParams.q) qs.set('q', String(searchParams.q));
  if (searchParams.page) qs.set('page', String(searchParams.page));
  if (searchParams.size) qs.set('size', String(searchParams.size));
  if (searchParams.sort) qs.set('sort', String(searchParams.sort));
  const res = await fetch(`${base}/api/products?${qs.toString()}`, { next: { revalidate: 60 } });
  const json = await res.json();
  return json.data as { content: any[]; totalPages: number; number: number };
}

export default async function Home({ searchParams }: { searchParams: Record<string, any> }) {
  const pageData = await fetchProducts(searchParams);
  return (
    <div className="space-y-6">
      <ProductGrid products={pageData.content as any[]} />
      <div className="flex items-center gap-2 justify-center">
        {Array.from({ length: pageData.totalPages }).map((_, idx) => (
          <Link key={idx} href={`/?page=${idx}`} className={`px-3 py-1 border rounded ${pageData.number === idx ? 'bg-gray-200' : ''}`}>
            {idx + 1}
          </Link>
        ))}
      </div>
    </div>
  );
}