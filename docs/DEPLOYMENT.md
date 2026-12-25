# Tareeq (طريق) — Production Deployment Guide

## 1. Environment Variables Checklist

Ensure the following environment variables are configured in your production environment (never commit `.env` to Git):

### Database (PostgreSQL 17)
- `DB_URL`: JDBC connection string (e.g., `jdbc:postgresql://<host>:5432/tareeq`)
- `POSTGRES_USER`: Database username
- `POSTGRES_PASSWORD`: Strong database password

### Security & CORS
- `JWT_SECRET`: **Must be changed** from the dev default to a strong random string (minimum 32 characters).
- `CORS_ALLOWED_ORIGINS`: Set to your production frontend URL(s), e.g. `https://tareeq.example.com`.

### AI Provider (Optional / Recommended)
- `TAREEQ_AI_PROVIDER`: `gemini` (recommended free tier) | `openai` | `none`
- `TAREEQ_AI_MODEL`: e.g. `gemini-2.5-flash`
- `TAREEQ_AI_API_KEY`: Your API key from Google AI Studio or OpenAI

### News Sync
- `TAREEQ_NEWS_SYNC_ENABLED`: `true` (runs every 6 hours per `application.yml`)

### Frontend (Next.js)
- `NEXT_PUBLIC_API_URL`: Public URL of the backend API (e.g., `https://api.tareeq.example.com/api`)

---

## 2. Deployment Options

### Option A: Cloud PaaS (Recommended for simplicity)
1. **PostgreSQL**: Provision a managed database on Neon, Supabase, or Railway.
2. **Backend**: Deploy `backend/` to Railway, Render, or Fly.io with the environment variables above. Flyway will automatically run migrations on startup (`ddl-auto: validate`).
3. **Frontend**: Deploy `frontend/` to Vercel and set `NEXT_PUBLIC_API_URL` to your backend URL.

### Option B: Single VPS with Docker
1. Clone the repository on your VPS and create `.env` with production values.
2. Run PostgreSQL via `docker-compose.yml` (or a managed DB) and run the Spring Boot + Next.js services behind a reverse proxy (Nginx or Caddy) with HTTPS enabled.

---

## 3. Pre-Launch Verification
- [ ] `mvn test` passes in `backend/`
- [ ] `npm run build` succeeds in `frontend/`
- [ ] `JWT_SECRET` is rotated and `CORS_ALLOWED_ORIGINS` matches the production domain
- [ ] Swagger UI (`/swagger-ui.html`) or `/api/news` responds as expected
