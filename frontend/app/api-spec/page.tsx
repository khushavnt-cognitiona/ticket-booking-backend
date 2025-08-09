const swaggerUrl = process.env.NEXT_PUBLIC_API_BASE_URL ? `${process.env.NEXT_PUBLIC_API_BASE_URL}/swagger-ui.html` : 'http://localhost:8080/swagger-ui.html';

export default function ApiSpecPage() {
  return (
    <div>
      <h1 className="text-2xl font-semibold mb-4">API Specification</h1>
      <a href={swaggerUrl} className="text-brand-accent underline" target="_blank" rel="noreferrer">Open Swagger UI</a>
    </div>
  );
}