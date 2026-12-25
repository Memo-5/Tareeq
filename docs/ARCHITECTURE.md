# Tareeq (طريق) — Architecture & Technical Overview

## 1. Tech Stack

| Layer | Technology |
|-------|------------|
| **Frontend** | Next.js 15 (App Router), TypeScript, Tailwind CSS (RTL Arabic / LTR English) |
| **Backend** | Java, Spring Boot 3.4, Spring Security (JWT), Spring Data JPA |
| **Database** | PostgreSQL 17 + Flyway Migrations |
| **API Docs** | Springdoc OpenAPI / Swagger UI (`/swagger-ui.html`) |
| **AI Layer** | Hybrid AI (`HybridAiAdvisorService`) — deterministic offline fallback + optional Gemini / OpenAI |

---

## 2. Backend Modules (`backend/src/main/java/com/tareeq`)

- **`auth`**: User registration, login, and JWT token generation/validation.
- **`profile`**: Learner profile management (age, country, education, experience, prior skills, weekly hours, budget, primary goal, English level).
- **`career`**: Career fields catalog and recommendation scoring (`fitScore`, estimated months).
- **`roadmap`**: Adaptive roadmap generator, step fast-tracking based on prior skills, `nextBestAction`, and `daily_check_ins` streak tracking.
- **`ai`**: `AiAdvisorService` & `HybridAiAdvisorService` — provides bilingual (EN/AR) career rationales and roadmap summaries. Uses deterministic logic by default and enriches responses when `TAREEQ_AI_PROVIDER` (`gemini` or `openai`) is configured.
- **`news`**: Tech news sync (scheduled cron every 6 hours + manual sync) and personal field impact mapping.
- **`opportunities`**: Global & regional country opportunity matcher (salaries, visa requirements, remote friendliness, readiness score).
- **`config` & `common`**: Application properties (`TareeqProperties`), CORS, security configuration, and shared utilities/exceptions.

---

## 3. Database Migrations (`backend/src/main/resources/db/migration`)

- `V1__init_schema.sql`: Core tables (users, learner profiles, career fields, roadmaps, steps, daily check-ins, news, opportunities).
- `V2__seed_fields_and_curriculum.sql`: Initial career tracks, curriculum steps, and learning resources.
- `V3__seed_news_and_opportunities.sql`: Initial tech news items and country opportunity data.

---

## 4. Key Endpoints

- `POST /api/auth/register`, `POST /api/auth/login`
- `GET/PUT /api/profile`
- `GET /api/fields/recommend`
- `GET/POST /api/roadmaps`, `POST /api/roadmaps/check-in`
- `GET /api/news`, `POST /api/news/sync`
- `GET /api/opportunities/personalized`

Full interactive API documentation is available at `/swagger-ui.html` when the backend is running.
