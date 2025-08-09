async function fetchProfile() {
  const base = process.env.NEXT_PUBLIC_API_BASE_URL || 'http://localhost:8080';
  const res = await fetch(`${base}/api/auth/me`, { cache: 'no-store', credentials: 'include' } as any);
  const json = await res.json();
  return json.data as { id: number; name: string; email: string; roles: string[] };
}

export default async function ProfilePage() {
  const me = await fetchProfile();
  return (
    <div>
      <h1 className="text-2xl font-semibold mb-4">My Profile</h1>
      <div className="space-y-1">
        <div><b>Name:</b> {me.name}</div>
        <div><b>Email:</b> {me.email}</div>
        <div><b>Roles:</b> {me.roles?.join(', ')}</div>
      </div>
    </div>
  );
}