# Cashew Management — Frontend

Vite + React 19 + TypeScript frontend for the Cashew Supply Chain backend.

## Stack

- **Vite 6** + `@vitejs/plugin-react`
- **React 19** + **React Router 7**
- **TanStack Query v5** (server state) + **Axios** (single configured client)
- **React Hook Form** + **Zod** (forms & validation)
- **Tailwind CSS v4** + **Headless UI** + **Heroicons**

> Node note: Vite 7/8 require Node ≥ 20.19. This project targets **Vite 6** so it runs on Node 20.17.x.
> Bump to Vite 7+ once Node is upgraded.

## Getting started

```bash
npm install
npm run dev        # http://localhost:3000
```

The dev server proxies `/api` → `http://localhost:8080`, so the browser stays same-origin and CORS is
a non-issue in dev. Start the backend (Jetty on 8080 with Postgres + Redis) first; confirm
`GET /api/health` returns `{ "data": { "status": "UP" } }`.

## Scripts

| Script | Purpose |
| --- | --- |
| `npm run dev` | Start dev server on port 3000 |
| `npm run build` | Type-check (`tsc -b`) + production build |
| `npm run lint` | ESLint (flat config) |
| `npm run format` | Prettier write |
| `npm run preview` | Preview the production build |

## Backend contract (as implemented)

The backend uses **two** success envelopes; both nest the payload under `data`:

- `ApiResponse<T> = { success, message, data }` — cashew-types, suppliers, purchase-batches, inventory, health
- `DataResponse<T> = { data, pagination }` — auth (login/refresh), users (register, `/me`, admin list)

Errors are `ErrorResponse = { code, message, errors? }` where `code` is a stable machine code and
`errors` is `[{ field, message }]` (present only for request-body validation). `logout` and admin
`delete user` return **204 No Content**. See `src/lib/apiClient.ts` and `src/types/api.ts`.
