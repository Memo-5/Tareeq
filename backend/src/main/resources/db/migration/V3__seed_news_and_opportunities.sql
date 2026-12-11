-- Seed Tech News Articles, Field Impacts, and Global Country Opportunities

INSERT INTO tech_news_articles (
    external_id, title_en, title_ar, summary_en, summary_ar, source_name, source_url, tags, published_at
) VALUES
('seed-news-1',
 'Java 23 & Spring Boot 3.4 Accelerate Cloud-Native & Virtual Threads Adoption',
 'إطلاق Java 23 وSpring Boot 3.4 يسرّع اعتماد الـ Virtual Threads والأنظمة السحابية',
 'Enterprise teams are upgrading backend workloads to Java 21-23 Virtual Threads and Spring Boot 3.4 for higher throughput with lower cloud memory costs.',
 'تتسارع الشركات الكبرى نحو الترقية إلى Java 21-23 وSpring Boot 3.4 للاستفادة من الـ Virtual Threads وتقليل استهلاك الذاكرة في السحابة بنسبة ملحوظة.',
 'Spring Blog', 'https://spring.io/blog', 'java,spring-boot,backend,cloud', '2026-12-10 10:00:00+00'),

('seed-news-2',
 'AI Coding Assistants Shift Junior Hiring Toward System Design & Verification Skills',
 'مساعدات البرمجة بالذكاء الاصطناعي تغيّر متطلبات التوظيف نحو التصميم المعماري والاختبارات',
 'Companies report that writing boilerplate is faster than ever, making code review, security auditing, SQL tuning, and architecture the key differentiators.',
 'تؤكد تقارير التوظيف أن كتابة الأكواد الروتينية أصبحت أسرع، مما يجعل فهم المعمارية وكتابة الاختبارات والأمان وتحسين قواعد البيانات هي الميزة التنافسية الأهم.',
 'InfoQ Engineering', 'https://www.infoq.com', 'ai,career,backend,fullstack,testing', '2026-12-09 10:00:00+00'),

('seed-news-3',
 'EU & Gulf Enterprises Expand Demand for Sovereign AI, RAG & Data Governance Engineers',
 'أوروبا ودول الخليج توسعان الاستثمار في الذكاء الاصطناعي المؤسسي وهندسة البيانات',
 'Major digital transformation initiatives in Saudi Arabia, UAE, and Germany are prioritizing engineers who can connect private databases safely to LLMs.',
 'تشهد السعودية والإمارات وألمانيا توسعاً كبيراً في طلب مهندسي البيانات والذكاء الاصطناعي القادرين على ربط قواعد البيانات الخاصة بالنماذج اللغوية بأمان.',
 'TechCrunch / MENA Tech', 'https://techcrunch.com', 'ai,llm,rag,data-engineering,gulf,europe', '2026-12-08 10:00:00+00'),

('seed-news-4',
 'Next.js 15 & React Server Components Become Default Standard for Modern SaaS Teams',
 'Next.js 15 ومكونات الخادم تصبح المعيار الأساسي لفرق تطوير الويب الحديثة',
 'Startups and remote agencies increasingly standardize on TypeScript + Next.js App Router for unified full-stack delivery and faster MVP cycles.',
 'تعتمد الشركات الناشئة وفرق العمل عن بُعد بشكل متزايد على TypeScript وNext.js لتوحيد تطوير الواجهة والخادم وإطلاق المنتجات بسرعة.',
 'Vercel Engineering', 'https://nextjs.org/blog', 'nextjs,react,typescript,fullstack', '2026-12-07 10:00:00+00'),

('seed-news-5',
 'Zero-Trust Cloud & API Security Incidents Drive 30% Spike in AppSec & DevSecOps Roles',
 'تزايد هجمات الـ API يرفع الطلب بنسبة 30% على مهندسي الأمن السيبراني وDevSecOps',
 'Organizations moving fast with microservices and AI APIs need engineers trained in OWASP API Security, Kubernetes hardening, and automated CI/CD scanning.',
 'مع التوسع السريع في الخدمات السحابية وواجهات الـ API، تبحث الشركات بشدة عن متخصصين في تأمين الواجهات والحاويات وفحص الأكواد تلقائياً.',
 'The Hacker News', 'https://thehackernews.com', 'cybersecurity,devops,kubernetes,owasp', '2026-12-06 10:00:00+00');

-- Map news impacts to Career Fields (using subqueries on external_id so IDs remain safe)
INSERT INTO news_field_impacts (
    article_id, field_id, impact_type, impact_score, explanation_en, explanation_ar, recommended_action_en, recommended_action_ar
) VALUES
((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-1'), 1,
 'HIGH_OPPORTUNITY', 92,
 'Your Java & Spring Boot track is gaining even stronger enterprise traction as Virtual Threads eliminate old concurrency bottlenecks.',
 'مسار Java وSpring Boot يزداد قوة في الشركات الكبرى لأن ميزة Virtual Threads تحل مشاكل الأداء العالي بأقل موارد.',
 'Focus on Spring Boot 3.4 features and write clean REST + PostgreSQL benchmarks in your capstone.',
 'ركز على مميزات Spring Boot 3.4 الحديثة وأضف قياسات أداء في مشروع تخرجك.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-1'), 5,
 'TREND_WATCH', 74,
 'Leaner JVM containers mean smaller Kubernetes pod footprints and new cloud cost-optimization work.',
 'تخفيف استهلاك ذاكرة تطبيقات Java يقلل تكاليف تشغيل حاويات Kubernetes.',
 'Learn multi-stage Docker builds and JVM memory limits in Kubernetes.',
 'تعلّم إعداد Docker متعدد المراحل وضبط استهلاك الذاكرة في Kubernetes.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-2'), 1,
 'SKILL_SHIFT', 85,
 'Employers test backend candidates less on syntax memorization and more on API design, security, and integration tests.',
 'أصبح التركيز في المقابلات على تصميم الـ API والأمان وكتابة الاختبارات بدلاً من حفظ القواعد.',
 'Do not skip the JUnit 5 testing & Spring Security steps in your roadmap.',
 'لا تتخطَّ خطوات الاختبارات الآلية وتأمين التطبيقات في خريطتك.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-2'), 2,
 'SKILL_SHIFT', 82,
 'Full-stack developers who understand TypeScript architecture and end-to-end product thinking stand out above prompt-only coders.',
 'مطورو الويب الذين يفهمون معمارية TypeScript وتجربة المستخدم يتفوقون بوضوح في سوق العمل.',
 'Build a complete project with real authentication and clean component architecture.',
 'ابنِ مشروعاً متكاملاً بمصادقة حقيقية وهيكلة كود نظيفة.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-3'), 3,
 'HIGH_OPPORTUNITY', 95,
 'Massive regional & European hiring wave for engineers who can build safe, grounded RAG and enterprise AI systems.',
 'موجة توظيف قوية في الخليج وأوروبا لمهندسي الذكاء الاصطناعي القادرين على بناء أنظمة RAG موثوقة.',
 'Prioritize your RAG & FastAPI deployment step and document accuracy metrics.',
 'اجعل خطوة بناء نظام RAG وقياس دقته أولوية قصوى في ملف أعمالك.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-3'), 4,
 'HIGH_OPPORTUNITY', 90,
 'AI projects fail without clean data pipelines—making SQL, ETL, and Airflow engineers essential first hires.',
 'مشاريع الذكاء الاصطناعي تفشل بدون بيانات نظيفة، مما يجعل مهندسي البيانات هم الأساس الأول للتوظيف.',
 'Emphasize data quality validation and clean warehouse modeling in your portfolio.',
 'أبرز مهاراتك في التحقق من جودة البيانات ونمذجة المستودعات.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-4'), 2,
 'HIGH_OPPORTUNITY', 91,
 'Standardization on Next.js + TypeScript widens remote freelance and startup opportunities globally.',
 'اعتماد Next.js وTypeScript عالمياً يفتح أبواب العمل الحر والشركات الناشئة عن بُعد.',
 'Publish a live Next.js App Router project with responsive Arabic/English UI.',
 'انشر مشروع Next.js حقيقي يدعم العربية والإنجليزية ليكون واجهتك المهنية.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-5'), 6,
 'HIGH_OPPORTUNITY', 94,
 'Security budgets are growing faster than general IT—especially for OWASP API security and cloud SOC monitoring.',
 'ميزانيات الأمن السيبراني تنمو أسرع من غيرها، خاصة في تأمين الـ API ومراقبة السحابة.',
 'Complete the PortSwigger API/Auth labs and document 3 clear vulnerability writeups.',
 'أنهِ مختبرات PortSwigger للأمان واكتب 3 تقارير احترافية عن الثغرات.'),

((SELECT id FROM tech_news_articles WHERE external_id = 'seed-news-5'), 5,
 'SKILL_SHIFT', 84,
 'DevOps roles increasingly require DevSecOps habits like container scanning and least-privilege IAM.',
 'أصبح متوقعاً من مهندس DevOps فهم أساسيات الأمان وفحص الحاويات وصلاحيات السحابة.',
 'Add automated security/lint checks into your GitHub Actions CI/CD step.',
 'أضف خطوات فحص أمان تلقائية داخل GitHub Actions في مشاريعك.');

-- Global & Regional Opportunities across Markets
INSERT INTO country_opportunities (
    id, field_id, country_code, country_name_en, country_name_ar, demand_level, demand_score,
    entry_salary_usd_range, mid_salary_usd_range, visa_accessibility, requires_bachelors, remote_friendly,
    ideal_max_age, min_english_level, top_hiring_skills, market_summary_en, market_summary_ar, pathway_tip_en, pathway_tip_ar
) VALUES
-- Field 1: Java Spring Boot
(1, 1, 'EG', 'Egypt', 'مصر', 'VERY_HIGH', 90, '$6k - $14k', '$15k - $32k', 'LOCAL_NO_VISA', FALSE, TRUE, NULL, 'INTERMEDIATE',
 'Java, Spring Boot, PostgreSQL, Microservices, Docker',
 'Strong fintech, banking, and outsourcing hubs in Cairo & Alexandria actively hire Spring Boot engineers.',
 'طلب مرتفع جداً في البنوك وشركات التكنولوجيا المالية وشركات البرمجيات المصدرة في القاهرة والإسكندرية.',
 'Target fintechs, telecoms, and software houses; strong OOP + SQL + live Spring Boot GitHub project opens doors quickly.',
 'استهدف شركات التكنولوجيا المالية والاتصالات؛ مشروع Spring Boot حقيقي مع SQL نظيف يفتح الأبواب سريعاً.'),

(2, 1, 'SA', 'Saudi Arabia', 'السعودية', 'VERY_HIGH', 95, '$24k - $42k', '$45k - $78k', 'MODERATE_SPONSORSHIP', TRUE, FALSE, 45, 'INTERMEDIATE',
 'Java 17+, Spring Boot, Kafka, Microservices, Cloud',
 'Vision 2030 banking, government platforms, and enterprise digitization heavily rely on Java Spring Boot.',
 'مشاريع رؤية 2030 والقطاع المصرفي والمنصات الحكومية تعتمد بقوة على Java وSpring Boot.',
 'Having a bachelor degree + 1-2 solid enterprise-style projects significantly eases work visa sponsorship.',
 'وجود مؤهل جامعي مع مشاريع تحاكي أنظمة الشركات يسهّل الحصول على عقد عمل وتأشيرة.'),

(3, 1, 'AE', 'United Arab Emirates', 'الإمارات', 'HIGH', 88, '$28k - $48k', '$52k - $88k', 'MODERATE_SPONSORSHIP', FALSE, TRUE, NULL, 'ADVANCED',
 'Java, Spring Boot, AWS, Redis, Security',
 'Dubai & Abu Dhabi host regional fintech and e-commerce headquarters paying tax-free competitive packages.',
 'تضم دبي وأبوظبي مقرات شركات إقليمية في التجارة الإلكترونية والتكنولوجيا المالية برواتب معفاة من الضرائب.',
 'Highlight clean API security, Docker, and cloud readiness with crisp English communication.',
 'أبرز خبرتك في أمان الـ API وDocker والعمل السحابي مع إجادة الإنجليزية.'),

(4, 1, 'DE', 'Germany', 'ألمانيا', 'VERY_HIGH', 92, '$48k - $65k', '$68k - $95k', 'OPEN_SKILLED_VISA', TRUE, TRUE, 45, 'INTERMEDIATE',
 'Java, Spring Boot, PostgreSQL, Docker, Kubernetes',
 'Germany suffers a chronic shortage of Java/Spring engineers across automotive, fintech, and SaaS; Opportunity Card & EU Blue Card support relocation.',
 'تعاني ألمانيا من نقص كبير في مهندسي Java وSpring مع مسارات تأشيرة واضحة مثل بطاقة الفرص والبطاقة الزرقاء.',
 'A recognized degree (or 3+ yrs verified experience) + solid Spring Boot & Docker portfolio qualifies for EU Blue Card / Chancenkarte.',
 'شهادة جامعية معترف بها أو خبرة 3 سنوات مع ملف مشاريع قوي تؤهلك لفيزا العمل أو بطاقة الفرص الألمانية.'),

(5, 1, 'REMOTE', 'Global Remote', 'عمل عن بُعد عالمياً', 'HIGH', 85, '$18k - $36k', '$40k - $75k', 'NO_VISA_REQUIRED', FALSE, TRUE, NULL, 'ADVANCED',
 'Java, Spring Boot, REST API, Automated Testing, Git',
 'International startups and distributed teams hire remote backend contractors regardless of location or degree.',
 'توظف الشركات العالمية الموزعة مهندسي باك إند عن بُعد بغض النظر عن الموقع أو الشهادة إذا أثبتّ كفاءتك.',
 'Strong English async communication + well-tested open-source/portfolio repos matter more than certificates.',
 'إجادة الإنجليزية وكتابة اختبارات قوية ومشاريع واضحة على GitHub أهم من الشهادات.'),

-- Field 2: Full-Stack Web
(6, 2, 'EG', 'Egypt', 'مصر', 'VERY_HIGH', 91, '$5k - $13k', '$14k - $30k', 'LOCAL_NO_VISA', FALSE, TRUE, NULL, 'INTERMEDIATE',
 'TypeScript, React, Next.js, Node/Java, Tailwind',
 'High startup, agency, and remote-export activity makes Full-Stack JS/TS the fastest entry track locally.',
 'أسرع مسار لدخول السوق المصري سواء في الشركات الناشئة أو العمل الحر أو التصدير للخارج.',
 'Build 2 deployed bilingual apps and start applying to startups & freelance clients early.',
 'ابنِ تطبيقين منشورين ثنائيي اللغة وابدأ التقديم للشركات الناشئة والعمل الحر مبكراً.'),

(7, 2, 'AE', 'United Arab Emirates', 'الإمارات', 'HIGH', 86, '$25k - $44k', '$48k - $82k', 'MODERATE_SPONSORSHIP', FALSE, TRUE, NULL, 'ADVANCED',
 'Next.js, TypeScript, React, Tailwind, Cloud',
 'Digital agencies, prop-tech, and e-commerce platforms in UAE seek fast product-minded full-stack builders.',
 'الوكالات الرقمية ومنصات العقارات والتجارة الإلكترونية في الإمارات تبحث عن مطورين يفهمون المنتج سريعاً.',
 'Showcase polished UI/UX craft and live product demos in your portfolio.',
 'اعرض مشاريع حية بتجربة مستخدم مصقولة وتصميم احترافي.'),

(8, 2, 'NL', 'Netherlands', 'هولندا', 'HIGH', 85, '$46k - $62k', '$65k - $92k', 'OPEN_SKILLED_VISA', FALSE, TRUE, NULL, 'ADVANCED',
 'TypeScript, React, Next.js, GraphQL/REST, Testing',
 'Amsterdam & Rotterdam have thriving English-first tech startups with the Highly Skilled Migrant visa program.',
 'تتميز أمستردام ببيئة شركات ناشئة ناطقة بالإنجليزية مع برنامج تأشيرة المهارات العالية.',
 'Strong TypeScript + testing + product ownership helps stand out for English-speaking Dutch teams.',
 'الجمع بين TypeScript وكتابة الاختبارات وفهم المنتج يميزك في السوق الهولندي.'),

(9, 2, 'REMOTE', 'Global Remote / Freelance', 'عمل حر وعن بُعد عالمياً', 'VERY_HIGH', 95, '$15k - $35k', '$38k - $75k', 'NO_VISA_REQUIRED', FALSE, TRUE, NULL, 'INTERMEDIATE',
 'Next.js, React, TypeScript, Tailwind, Stripe/Auth',
 'The #1 track for location-independent freelancing, SaaS building, and remote agency contracts regardless of age.',
 'المسار رقم 1 للعمل الحر وبناء المنتجات الرقمية من أي مكان في العالم بغض النظر عن العمر أو الشهادة.',
 'Ship live demos on Vercel, collect testimonials, and focus on niche SaaS/MVP delivery.',
 'انشر نماذج حية وأطلق مشاريع صغيرة واضحة لجذب العملاء والشركات عن بُعد.'),

-- Field 3: AI & ML
(10, 3, 'SA', 'Saudi Arabia', 'السعودية', 'VERY_HIGH', 94, '$30k - $50k', '$55k - $95k', 'MODERATE_SPONSORSHIP', TRUE, FALSE, 45, 'ADVANCED',
 'Python, LLMs, RAG, PyTorch, Cloud AI',
 'Massive national AI initiatives (SDAIA, NEOM, enterprise AI) create high demand for applied AI & LLM engineers.',
 'مبادرات الذكاء الاصطناعي الوطنية الكبرى في السعودية تخلق طلباً مرتفعاً جداً على مهندسي الـ AI والـ RAG.',
 'Combine solid ML fundamentals with Arabic/English LLM RAG case studies.',
 'ادمج أساسيات تعلم الآلة مع مشاريع RAG تدعم العربية والإنجليزية.'),

(11, 3, 'UK', 'United Kingdom', 'المملكة المتحدة', 'HIGH', 89, '$50k - $72k', '$75k - $115k', 'MODERATE_SPONSORSHIP', TRUE, TRUE, NULL, 'ADVANCED',
 'Python, PyTorch, NLP, MLOps, FastAPI',
 'London is Europe''s largest AI hub with Global Talent and Skilled Worker visa routes for qualified engineers.',
 'تعد لندن أكبر مركز أوروبي للذكاء الاصطناعي مع مسارات تأشيرة للمواهب والمهندسين المؤهلين.',
 'Open-source contributions, reproducible benchmarks, and clear writeups carry major weight.',
 'المساهمات مفتوحة المصدر وتقارير التقييم الواضحة ترفع فرصك بشدة.'),

(12, 3, 'CA', 'Canada', 'كندا', 'HIGH', 86, '$52k - $72k', '$75k - $110k', 'POINTS_IMMIGRATION', TRUE, TRUE, 38, 'ADVANCED',
 'Python, ML, Deep Learning, MLOps, SQL',
 'Toronto, Montreal, and Vancouver host major AI research & applied teams with points-based Express Entry pathways.',
 'تضم كندا مراكز عالمية للذكاء الاصطناعي مع نظام هجرة بالنقاط يفضل من هم دون سن 35-38 بمؤهل جامعي.',
 'Strong English + Bachelor/Master degree + applied AI portfolio maximizes Express Entry eligibility.',
 'إجادة الإنجليزية والمؤهل الجامعي مع مشاريع AI تطبيقية تزيد نقاط الهجرة بوضوح.'),

-- Field 4: Data Engineering
(13, 4, 'EG', 'Egypt', 'مصر', 'HIGH', 85, '$6k - $14k', '$15k - $32k', 'LOCAL_NO_VISA', FALSE, TRUE, NULL, 'INTERMEDIATE',
 'SQL, Python, Airflow, dbt, Cloud Warehouses',
 'Telecoms, banks, and regional e-commerce analytics teams in Egypt steadily hire data engineers.',
 'شركات الاتصالات والبنوك والتجارة الإلكترونية في مصر تطلب مهندسي بيانات باستمرار.',
 'Build an end-to-end Airflow + Postgres/Warehouse project to stand out from Excel-only analysts.',
 'ابنِ مشروع ETL متكامل بـ Airflow وPostgreSQL لتتفوق في المقابلات.'),

(14, 4, 'DE', 'Germany', 'ألمانيا', 'HIGH', 87, '$48k - $65k', '$68k - $92k', 'OPEN_SKILLED_VISA', TRUE, TRUE, 45, 'INTERMEDIATE',
 'SQL, Python, Spark, Airflow, AWS/GCP',
 'Manufacturing, logistics, and fintech companies across Germany modernize data stacks rapidly.',
 'تتجه شركات الصناعة واللوجستيات والتكنولوجيا المالية في ألمانيا بقوة نحو تحديث أنظمة البيانات.',
 'Show clean data modeling, GDPR-aware pipelines, and containerized Airflow setups.',
 'أظهر فهماً جيداً لنمذجة البيانات وتشغيل Airflow عبر الحاويات.'),

(15, 4, 'REMOTE', 'Global Remote', 'عمل عن بُعد عالمياً', 'HIGH', 84, '$20k - $38k', '$42k - $78k', 'NO_VISA_REQUIRED', FALSE, TRUE, NULL, 'ADVANCED',
 'SQL, dbt, Python, Snowflake/BigQuery, Airflow',
 'Remote SaaS companies hire data engineers to keep analytics, billing, and product metrics reliable.',
 'تعتمد شركات الـ SaaS العالمية على مهندسي بيانات عن بُعد لضبط تحليلات المنتجات والفوترة.',
 'Showcase clean dbt/SQL models and clear documentation.',
 'اعرض مشاريع SQL/dbt منظمة مع توثيق واضح لجودة البيانات.'),

-- Field 5: DevOps & Cloud
(16, 5, 'AE', 'United Arab Emirates', 'الإمارات', 'VERY_HIGH', 90, '$28k - $48k', '$54k - $90k', 'MODERATE_SPONSORSHIP', FALSE, TRUE, NULL, 'ADVANCED',
 'Linux, Docker, Kubernetes, AWS, Terraform',
 'Cloud migration and high-availability fintech infrastructure make DevOps one of the highest-paid roles in UAE.',
 'التحول السحابي في الإمارات يجعل مهندسي DevOps والسحابة من الأعلى أجراً وطلباً.',
 'Hands-on Terraform + Kubernetes + AWS/Azure labs matter hugely in technical interviews.',
 'الخبرة العملية في Terraform وKubernetes والسحابة هي مفتاح اجتياز المقابلات.'),

(17, 5, 'DE', 'Germany', 'ألمانيا', 'VERY_HIGH', 91, '$50k - $68k', '$72k - $98k', 'OPEN_SKILLED_VISA', TRUE, TRUE, 45, 'INTERMEDIATE',
 'Linux, Kubernetes, Terraform, CI/CD, Prometheus',
 'Cloud-native engineering teams across Berlin, Munich, and Frankfurt have persistent DevOps openings.',
 'تشهد برلين وميونخ وفرانكفورت طلباً مستمراً على مهندسي DevOps وKubernetes.',
 'Document a reproducible GitOps/Terraform repository with monitoring dashboards.',
 'جهز مستودعاً عملياً يطبق Terraform وKubernetes مع لوحة مراقبة حية.'),

(18, 5, 'REMOTE', 'Global Remote', 'عمل عن بُعد عالمياً', 'HIGH', 88, '$24k - $45k', '$48k - $85k', 'NO_VISA_REQUIRED', FALSE, TRUE, NULL, 'ADVANCED',
 'Docker, Kubernetes, GitHub Actions, AWS, Terraform',
 'Distributed engineering teams hire remote SRE/DevOps specialists to keep deployments smooth 24/7.',
 'توظف الفرق الهندسية العالمية متخصصي DevOps عن بُعد لضمان استقرار التشغيل والنشر.',
 'Highlight reliability metrics, zero-downtime deploys, and clear incident runbooks.',
 'أبرز خبرتك في النشر المستقر دون توقف وتوثيق خطط الطوارئ.'),

-- Field 6: Cybersecurity
(19, 6, 'SA', 'Saudi Arabia', 'السعودية', 'VERY_HIGH', 96, '$26k - $46k', '$52k - $90k', 'MODERATE_SPONSORSHIP', TRUE, FALSE, 45, 'INTERMEDIATE',
 'SOC/SIEM, Network Security, OWASP, Cloud IAM',
 'Strict NCA cybersecurity compliance across Saudi banks, energy, and government drives exceptional demand.',
 'معايير الهيئة الوطنية للأمن السيبراني في السعودية تخلق طلباً استثنائياً على المتخصصين.',
 'Recognized hands-on certs/labs (Security+, eJPT, Blue Team) plus clean reporting stand out.',
 'الشهادات العملية وتقارير المختبرات الواضحة ترفع فرصك بشكل كبير.'),

(20, 6, 'US', 'United States (Remote / Skilled)', 'الولايات المتحدة (عمل عن بُعد / استشارات)', 'HIGH', 88, '$55k - $80k', '$85k - $130k', 'STRICT_VISA', TRUE, TRUE, NULL, 'ADVANCED',
 'AppSec, Cloud Security, SIEM, Python, Bug Bounty',
 'While US work visas are competitive, remote AppSec consulting, bug bounties, and global security vendors offer pathways.',
 'رغم صعوبة التأشيرة الأمريكية، إلا أن العمل الأمني عن بُعد وبرامج اكتشاف الثغرات تتيح فرصاً قوية.',
 'Build public vulnerability writeups and secure code auditing skills.',
 'ركّز على نشر تقارير احترافية ومهارات فحص الأكواد وتأمين السحابة.'),

(21, 6, 'EG', 'Egypt', 'مصر', 'HIGH', 87, '$6k - $15k', '$16k - $35k', 'LOCAL_NO_VISA', FALSE, TRUE, NULL, 'INTERMEDIATE',
 'Networking, Linux, OWASP, SIEM, Penetration Testing',
 'Growing regional MSSPs and banking security teams in Egypt provide strong entry-level SOC & AppSec roles.',
 'تتوسع مراكز الأمن السيبراني والبنوك في مصر في توظيف محللي SOC واختبار الاختراق.',
 'Combine strong TCP/IP networking with PortSwigger & Wazuh home lab practice.',
 'ادمج أساسيات الشبكات القوية مع تطبيقات PortSwigger ومختبر Wazuh المنزلي.');
