async function fetchOrders() {
  const base = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';
  const res = await fetch(`${base}/api/orders/me?page=0&size=20`, { cache: 'no-store', credentials: 'include' } as any);
  const json = await res.json();
  return json.data as { content: any[] };
}

export default async function OrdersPage() {
  const data = await fetchOrders();
  return (
    <div>
      <h1 className="text-2xl font-semibold mb-4">My Orders</h1>
      <div className="space-y-3">
        {data.content.map((o) => (
          <div key={o.id} className="border p-3 rounded">
            <div className="font-medium">Order #{o.orderNumber}</div>
            <div className="text-sm text-gray-600">Status: {o.status}</div>
          </div>
        ))}
      </div>
    </div>
  );
}