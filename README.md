# Tareeq | طريق

منصة تعليمية وتوجيهية متكاملة مبنية باستخدام **Java Spring Boot 3.4** و**PostgreSQL 17** و**Next.js 15** (ثنائية اللغة: عربي RTL + إنجليزي LTR).

## الفكرة الأساسية والمميزات (Core Pillars)

1. **تحليل الخلفية والظروف الشخصية (`/api/profile`)**
   - العمر، الدولة والمدينة، المؤهل والتخصص الدراسي، سنوات الخبرة والوظيفة الحالية، المهارات السابقة، الساعات الأسبوعية المتاحة، الميزانية (مجاني/منخفض/مرن)، الهدف المهني، مستوى الإنجليزية، والاستعداد للسفر أو العمل عن بُعد.
2. **توجيه ذكي للمجال الأنسب (`/api/fields/recommend`)**
   - محرك ترشيح يحسب نسبة التوافق (`fitScore`) والمدة التقديرية المناسبة لوقتك مع شرح ثنائي اللغة، ويدعم وضع **Hybrid AI** (يعمل أوفلاين بالكامل + دعم اختياري لـ Gemini أو OpenAI).
3. **خريطة طريق تفصيلية متسيبكش لحظة (`/api/roadmaps`)**
   - تسريع تلقائي للمهارات التي تعرفها مسبقاً (`fastTracked`).
   - تقسيم زمني للمراحل حسب ساعاتك الأسبوعية.
   - قائمة مهام عملية لكل خطوة + مصادر منتقاة (فيديوهات، مقالات، كورسات، مشاريع، توثيق رسمي) مرتبة حسب لغتك وميزانيتك.
   - بطاقة **"خطوتك القادمة الآن"** (`nextBestAction`) + تسجيل المتابعة اليومية (`daily_check_ins`) وحساب الـ Streak والملاحظات الشخصية.
4. **أخبار التكنولوجيا وتأثيرها على مجالك (`/api/news`)**
   - متابعة الأخبار التقنية (مع مزامنة تلقائية أو يدوية من Dev.to) وربط كل خبر بتأثيره المباشر على مجالك والخطوة المقترحة في خريطتك.
5. **الفرص العالمية والمحلية حسب ظروفك (`/api/opportunities/personalized`)**
   - مقارنة الأسواق والرواتب ومتطلبات التأشيرة والعمل عن بُعد عبر مصر، السعودية، الإمارات، ألمانيا، بريطانيا، هولندا، كندا، أمريكا، والعمل عن بُعد عالمياً، مع تقييم الجاهزية الشخصي.

---

## هيكل المشروع (Project Structure)

```text
Tareeq/
├── docker-compose.yml        # PostgreSQL 17
├── .env.example              # Environment template
├── backend/                  # Spring Boot 3.4 + Flyway + Spring Security (JWT) + JPA
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/tareeq/
│       │   ├── ai/           # Hybrid AI advisor (deterministic + optional Gemini/OpenAI)
│       │   ├── auth/         # JWT registration & login
│       │   ├── career/       # Career fields & recommendation scoring
│       │   ├── news/         # Tech news sync & personal field impact
│       │   ├── opportunities/# Global country opportunity matcher
│       │   ├── profile/      # Learner background & circumstances
│       │   └── roadmap/      # Adaptive roadmap generator & daily check-ins
│       └── main/resources/db/migration/
│           ├── V1__init_schema.sql
│           ├── V2__seed_fields_and_curriculum.sql
│           └── V3__seed_news_and_opportunities.sql
└── frontend/                 # Next.js 15 App Router + TypeScript + Tailwind CSS (RTL/LTR)
```

---

## التشغيل محلياً (Quick Start)

### 1. قاعدة البيانات (PostgreSQL 17)
عبر Docker:
```bash
docker compose up -d
```
أو باستخدام PostgreSQL 17 المثبت محلياً بإنشاء قاعدة بيانات باسم `tareeq` ومستخدم `tareeq` (أو تعديل متغيرات `.env`).

### 2. تشغيل الـ Backend (Spring Boot)
```bash
cd backend
mvn spring-boot:run
```
- API Base: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

لتشغيل الاختبارات الآلية (تعمل بـ H2 بدون الحاجة لـ Postgres شغال):
```bash
cd backend
mvn test
```

### 3. تشغيل الـ Frontend (Next.js)
```bash
cd frontend
npm install
npm run dev
```
افتح المتصفح على: `http://localhost:3000`
