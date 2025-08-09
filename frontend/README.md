# YourShop Frontend (Next.js + TypeScript + Tailwind + React Query)

Production-ready e-commerce UI for YourShop. Connects to backend APIs for auth, products, cart, orders, payments.

## Stack
- Next.js (App Router), TypeScript
- Tailwind CSS
- TanStack Query (React Query)
- Axios
- Zustand (auth + cart)
- React Hook Form + Zod
- Jest + Testing Library

## Setup
1. Clone repo and switch to frontend branch or folder
2. Install deps
```bash
npm install
```
3. Configure environment
```bash
cp .env.example .env.local
# set NEXT_PUBLIC_API_BASE_URL to your backend (e.g., http://localhost:8080)
```
4. Run dev
```bash
npm run dev
```
5. Build
```bash
npm run build
npm start
```

## Routes
- `/` Home with product listing, pagination, search
- `/product/[id]` Product details with add to cart
- `/cart` Cart management
- `/checkout` Checkout (order + payment simulation)
- `/auth/login`, `/auth/register`, `/auth/forgot-password`
- `/account/orders`, `/account/profile`
- `/vendor`, `/admin` (stubs)
- `/api-spec` (link to backend Swagger)

## Deployment
- Vercel with `vercel.json`
- Docker: multi-stage `Dockerfile`

## Testing
```bash
npm test
```