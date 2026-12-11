"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { ArrowLeft, ArrowRight, Compass, Globe2, Map, Newspaper, Sparkles } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, CareerFieldSummary, getToken } from "@/lib/api";

export default function HomePage() {
  const { pick, isRtl } = useI18n();
  const [fields, setFields] = useState<CareerFieldSummary[]>([]);
  const [loggedIn, setLoggedIn] = useState(false);

  useEffect(() => {
    setLoggedIn(Boolean(getToken()));
    api.listFields().then(setFields).catch(() => {});
  }, []);

  const Arrow = isRtl ? ArrowLeft : ArrowRight;

  const pillars = [
    {
      icon: Compass,
      title: pick("1. Smart Field Guidance", "1. توجيه ذكي للمجال المناسب"),
      desc: pick(
        "We evaluate your age, degree, experience, weekly hours, and budget to rank the best tech career tracks for your exact life stage.",
        "نحلل عمرك وخلفيتك الدراسية والمهنية وساعاتك المتاحة وميزانيتك لنرشح لك أنسب مجالات التكنولوجيا بدقة."
      ),
      color: "text-blue-400 bg-blue-500/10 border-blue-500/30",
    },
    {
      icon: Map,
      title: pick("2. Roadmap That Never Leaves You", "2. رود ماب متسيبكش لحظة"),
      desc: pick(
        "Every step adapts to your pace, fast-tracks what you already know, recommends Videos/Articles/Projects, and tracks daily streaks.",
        "خطة تتكيف مع وقتك، تسرّع ما تعرفه مسبقاً، تزودك بفيديوهات ومقالات ومشاريع، وتتابعك يومياً بخطوة واضحة."
      ),
      color: "text-emerald-400 bg-emerald-500/10 border-emerald-500/30",
    },
    {
      icon: Newspaper,
      title: pick("3. Live Tech News & Field Impact", "3. أخبار التكنولوجيا وتأثيرها عليك"),
      desc: pick(
        "Stay ahead of industry shifts and see directly how new AI, frameworks, or market news impacts your chosen field and roadmap.",
        "تابع أخبار التقنية أولاً بأول واعرف كيف يؤثر كل خبر أو تحول تقني على مجالك والخطوات المطلوبة منك."
      ),
      color: "text-amber-400 bg-amber-500/10 border-amber-500/30",
    },
    {
      icon: Globe2,
      title: pick("4. Global Opportunities For Your Profile", "4. الفرص العالمية حسب ظروفك"),
      desc: pick(
        "Compare opportunities across Egypt, Gulf, Europe, North America, and Remote markets tailored to your age, degree, and readiness.",
        "قارن الفرص والرواتب ومتطلبات التأشيرة في مصر والخليج وأوروبا وأمريكا والعمل عن بُعد نسبةً لظروفك الحقيقية."
      ),
      color: "text-purple-400 bg-purple-500/10 border-purple-500/30",
    },
  ];

  return (
    <div className="space-y-14">
      <section className="glass-card relative overflow-hidden rounded-3xl p-8 sm:p-12">
        <div className="max-w-3xl space-y-6">
          <div className="inline-flex items-center gap-2 rounded-full border border-blue-500/40 bg-blue-500/10 px-4 py-1.5 text-xs font-semibold text-blue-300">
            <Sparkles className="h-3.5 w-3.5" />
            <span>
              {pick(
                "Adaptive Educational Mentor • Built with Spring Boot & Next.js",
                "منصة تعليمية وتوجيهية متكاملة • مدعومة بـ Spring Boot"
              )}
            </span>
          </div>

          <h1 className="text-3xl font-black leading-tight text-white sm:text-5xl">
            {pick(
              "Choose the right tech path. Follow a roadmap built around your life.",
              "اختار مجالك الصح، وامشي على خريطة طريق متفصّلة على ظروفك."
            )}
          </h1>

          <p className="text-base leading-relaxed text-slate-300 sm:text-lg">
            {pick(
              "Tell Tareeq about your education, career history, age, available time, and goals. Get a living roadmap with curated videos, articles, daily check-ins, real-time tech news impact, and global market pathways.",
              "احكي لمنصة طريق عن دراستك وخبراتك وسنك ووقتك وظروفك، وهتوجّهك للمجال الأنسب وتعملك رود ماب تفصيلية بمصادرها ومتابعة يومية، مع متابعة أخبار التكنولوجيا وتأثيرها على مجالك وفرصك في مختلف دول العالم."
            )}
          </p>

          <div className="flex flex-wrap gap-3 pt-2">
            <Link
              href={loggedIn ? "/onboarding" : "/auth"}
              className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-6 py-3 text-sm font-bold text-white shadow-lg shadow-blue-600/30 transition hover:bg-blue-500"
            >
              <span>
                {loggedIn
                  ? pick("Update Profile & Get Recommendations", "حدّث ظروفك واكتشف مجالك")
                  : pick("Start Your Free Assessment", "ابدأ رحلتك وحدد مجالك")}
              </span>
              <Arrow className="h-4 w-4" />
            </Link>
            <Link
              href="/fields"
              className="inline-flex items-center gap-2 rounded-xl border border-slate-700 bg-slate-900/70 px-6 py-3 text-sm font-semibold text-slate-200 transition hover:border-slate-500"
            >
              <span>{pick("Explore All Fields", "استكشف كل المجالات")}</span>
            </Link>
          </div>
        </div>
      </section>

      <section className="grid gap-5 md:grid-cols-2">
        {pillars.map((p) => {
          const Icon = p.icon;
          return (
            <div key={p.title} className="glass-card rounded-2xl p-6 transition hover:border-blue-500/40">
              <div className={`mb-4 inline-flex rounded-xl border p-3 ${p.color}`}>
                <Icon className="h-6 w-6" />
              </div>
              <h2 className="mb-2 text-lg font-bold text-white">{p.title}</h2>
              <p className="text-sm leading-relaxed text-slate-300">{p.desc}</p>
            </div>
          );
        })}
      </section>

      {fields.length > 0 && (
        <section className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-2xl font-bold text-white">
              {pick("Available Career Tracks", "المسارات التقنية المتاحة")}
            </h2>
            <Link href="/fields" className="text-sm font-semibold text-blue-400 hover:text-blue-300">
              {pick("Compare & Match →", "قارن واختر الأنسب ←")}
            </Link>
          </div>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            {fields.map((f) => (
              <div key={f.id} className="glass-card rounded-2xl p-5">
                <div className="mb-2 flex items-center justify-between">
                  <span className="rounded-md bg-slate-800 px-2.5 py-1 text-xs font-semibold text-blue-300">
                    {f.avgMonthsToJobReady} {pick("months avg", "أشهر متوسط")}
                  </span>
                  <span className="text-xs font-medium text-emerald-400">
                    {pick("Demand", "الطلب")}: {f.globalDemandScore}%
                  </span>
                </div>
                <h3 className="mb-1 text-base font-bold text-white">{pick(f.titleEn, f.titleAr)}</h3>
                <p className="mb-3 text-xs leading-relaxed text-slate-400">{pick(f.taglineEn, f.taglineAr)}</p>
                <div className="flex flex-wrap gap-1.5">
                  {f.coreSkills.slice(0, 5).map((s) => (
                    <span key={s} className="rounded-md border border-slate-700 bg-slate-900/70 px-2 py-0.5 text-[11px] text-slate-300">
                      {s}
                    </span>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
