# Tareeq (طريق) — UML Diagrams

## 1. System Architecture (Component Diagram)

```mermaid
flowchart LR
    Client["Next.js 15 Frontend (RTL/LTR)"] -->|REST API + JWT| Security["Spring Security (JWT Filter)"]
    Security --> Controllers["REST Controllers (auth, profile, career, roadmap, news, opportunities)"]
    Controllers --> Services["Domain Services"]
    Services --> AI["HybridAiAdvisorService"]
    AI -->|Optional| Gemini["Google Gemini API"]
    AI -->|Optional| OpenAI["OpenAI API"]
    Services --> JPA["Spring Data JPA + Flyway"]
    JPA --> DB[("PostgreSQL 17")]
```

---

## 2. Core Domain & Service Class Diagram

```mermaid
classDiagram
    class User {
        +Long id
        +String email
        +String passwordHash
    }
    class LearnerProfile {
        +Long id
        +int age
        +String countryCode
        +String educationLevel
        +int yearsOfExperience
        +String priorSkills
        +int weeklyHoursAvailable
        +String budgetLevel
        +String primaryGoal
    }
    class CareerField {
        +Long id
        +String titleEn
        +String titleAr
        +int remoteFriendliness
        +int beginnerFriendliness
    }
    class AiAdvisorService {
        <<interface>>
        +explainFieldRecommendation(profile, field, fitScore, estimatedMonths) BilingualAdvice
        +summarizePersonalizedRoadmap(profile, field, totalWeeks, fastTrackedCount) BilingualAdvice
    }
    class HybridAiAdvisorService {
        +explainFieldRecommendation(...) BilingualAdvice
        +summarizePersonalizedRoadmap(...) BilingualAdvice
        -tryCallLlm(prompt) Optional~String~
    }

    User "1" --> "1" LearnerProfile : owns
    AiAdvisorService <|.. HybridAiAdvisorService : implements
    HybridAiAdvisorService ..> LearnerProfile : reads
    HybridAiAdvisorService ..> CareerField : reads
```

---

## 3. Sequence Diagram — Field Recommendation (Hybrid AI)

```mermaid
sequenceDiagram
    actor Learner
    participant Frontend as Next.js Frontend
    participant Controller as CareerController
    participant Service as FieldRecommendationService
    participant AI as HybridAiAdvisorService
    participant LLM as Gemini / OpenAI API

    Learner->>Frontend: Request career recommendations
    Frontend->>Controller: GET /api/fields/recommend (JWT)
    Controller->>Service: recommendFields(userId)
    Service->>AI: explainFieldRecommendation(profile, field, fitScore, months)
    alt TAREEQ_AI_PROVIDER != none
        AI->>LLM: Send bilingual prompt
        LLM-->>AI: EN + AR rationale
    else Offline / API failure
        AI->>AI: Build deterministic EN + AR advice
    end
    AI-->>Service: BilingualAdvice
    Service-->>Controller: Recommendations list
    Controller-->>Frontend: 200 OK (JSON)
    Frontend-->>Learner: Display fitScore & bilingual advice
```

---

## 4. Sequence Diagram — Authentication (JWT)

```mermaid
sequenceDiagram
    actor User
    participant Frontend as Next.js Frontend
    participant Auth as AuthController
    participant DB as PostgreSQL

    User->>Frontend: Submit login / register
    Frontend->>Auth: POST /api/auth/login
    Auth->>DB: Verify user credentials
    DB-->>Auth: User record
    Auth-->>Frontend: 200 OK (JWT Token)
    Frontend->>Frontend: Store JWT & attach to API requests
```

---

## 5. Entity-Relationship Diagram (ER Diagram)

```mermaid
erDiagram
    USERS ||--|| LEARNER_PROFILES : "has"
    USERS ||--o{ ROADMAPS : "owns"
    CAREER_FIELDS ||--o{ ROADMAPS : "defines"
    CAREER_FIELDS ||--o{ CURRICULUM_STEPS : "contains"
    ROADMAPS ||--o{ ROADMAP_STEPS : "tracks"
    ROADMAPS ||--o{ DAILY_CHECK_INS : "logs"
    CAREER_FIELDS ||--o{ TECH_NEWS : "impacts"
    CAREER_FIELDS ||--o{ OPPORTUNITIES : "matches"

    USERS {
        bigint id PK
        string email
        string password_hash
    }
    LEARNER_PROFILES {
        bigint id PK
        bigint user_id FK
        int age
        string country_code
        int weekly_hours_available
        string budget_level
        string primary_goal
    }
    CAREER_FIELDS {
        bigint id PK
        string title_en
        string title_ar
        int remote_friendliness
        int beginner_friendliness
    }
    ROADMAPS {
        bigint id PK
        bigint user_id FK
        bigint field_id FK
        int total_weeks
    }
    DAILY_CHECK_INS {
        bigint id PK
        bigint roadmap_id FK
        date check_in_date
        string notes
    }
```

---

## 6. Use Case Diagram

```mermaid
flowchart LR
    Learner(["Learner / User"])
    Scheduler(["System Scheduler"])

    subgraph Tareeq["Tareeq Platform"]
        UC1["Register & Login (JWT)"]
        UC2["Manage Learner Profile"]
        UC3["Get Career Field Recommendations (Hybrid AI)"]
        UC4["Generate & Follow Adaptive Roadmap"]
        UC5["Log Daily Check-ins & Streak"]
        UC6["View Personalized Global Opportunities"]
        UC7["Browse Tech News & Field Impact"]
        UC8["Sync Tech News from Dev.to"]
    end

    Learner --> UC1
    Learner --> UC2
    Learner --> UC3
    Learner --> UC4
    Learner --> UC5
    Learner --> UC6
    Learner --> UC7
    Scheduler --> UC8
```
