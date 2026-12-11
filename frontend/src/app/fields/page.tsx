"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { ArrowLeft, ArrowRight, CheckCircle2, Clock, Sparkles, TrendingUp } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, CareerFieldSummary, FieldRecommendation, getToken } from "@/lib/api";

export default function FieldsPage() {
  const { pick, isRtl } = useI18n();
  const router = useRouter();
  const [recommendations, setRecommendations] = useState<FieldRecommendation[] | null>(null);
  const [publicFields, setPublicFields] = useState<CareerFieldSummary[]>([]);
  const [needsProfile, setNeedsProfile] = useState(false);
  const [generatingSlug, setGeneratingSlug] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    const token = getToken();
    if (token) {
      api.recommendFields()
        .then((recs) => setRecommendations(recs))
        .catch(() => {
          setNeedsProfile(true);
          api.listFields().then(setPublicFields).catch(() => {});
        });
    } else {
      api.listFields().then(setPublicFields).catch(() => {});
    }
  }, []);

  const chooseField = async (slug: string) => {
    if (!getToken()) {
      router.push("/auth");
      return;
    }
    setError(null);
    setGeneratingSlug(slug);
    try {
      await api.generateRoadmap(slug);
      router.push("/roadmap");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not generate roadmap");
      setGeneratingSlug(null);
    }
  };

  const Arrow = isRtl ? ArrowLeft : ArrowRight;

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-white">
            {recommendations
              ? pick("Best Tech Fields For Your Profile", "أنسب المجالات التقنية لخلفيتك وظروفك")
              : pick("Explore Tech Career Fields", "استكشف المجالات التقنية المتاحة")}
          </h1>
          <p className="mt-1 text-sm text-slate-400">
            {recommendations
              ? pick(
                  "Ranked by your academic major, prior skills, weekly time, age, and career goals.",
                  "مرتبة بناءً على دراستك وخبراتك ومهاراتك وساعاتك الأسبوعية وأهدافك المهنية."
                )
              : pick(
                  "Sign in and complete your profile to get personalized fit scores and timelines.",
                  "سجل دخولك وأكمل بيانات ظروفك للحصول على نسبة توافق وخطة زمنية مخصصة لك."
                )}
          </p>
        </div>

        <Link
          href={getToken() ? "/onboarding" : "/auth"}
          className="rounded-xl border border-blue-500/40 bg-blue-500/15 px-4 py-2 text-sm font-semibold text-blue-300 transition hover:bg-blue-500/25"
        >
          {getToken()
            ? pick("Edit My Circumstances", "تعديل ظروفي وبياناتي")
            : pick("Sign In For Personal Match", "دخول للحصول على ترشيح شخصي")}
        </Link>
      </div>

      {needsProfile && (
        <div className="rounded-2xl border border-amber-500/40 bg-amber-500/10 p-4 text-sm text-amber-200">
          {pick("Complete your profile first so Tareeq can calculate your match scores: ", "أكمل ملفك أولاً لتتمكن منصة طريق من حساب نسبة التوافق لكل مجال: ")}
          <Link href="/onboarding" className="font-bold underline">
            {pick("Complete Profile →", "إكمال البيانات ←")}
          </Link>
        </div>
      )}

      {error && (
        <div className="rounded-xl border border-rose-500/40 bg-rose-500/10 p-3 text-sm text-rose-300">
          {error}
        </div>
      )}

      {recommendations ? (
        <div className="grid gap-5 md:grid-cols-2">
          {recommendations.map((rec, idx) => {
            const f = rec.field;
            const isTop = idx === 0;
            return (
              <div
                key={f.id}
                className={`glass-card flex flex-col justify-between rounded-2xl p-6 transition ${
                  isTop ? "ring-2 ring-emerald-500/70" : ""
                }`}
              >
                <div className="space-y-4">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      {isTop && (
                        <span className="mb-2 inline-flex items-center gap-1 rounded-full bg-emerald-500/20 px-3 py-0.5 text-xs font-bold text-emerald-300">
                          <Sparkles className="h-3 w-3" />
                          {pick("Top Recommendation For You", "أفضل ترشيح لك")}
                        </span>
                      )}
                      <h2 className="text-xl font-bold text-white">{pick(f.titleEn, f.titleAr)}</h2>
                      <p className="mt-1 text-xs text-slate-400">{pick(f.taglineEn, f.taglineAr)}</p>
                    </div>
                    <div className="shrink-0 rounded-2xl bg-blue-600/20 px-3.5 py-2 text-center ring-1 ring-blue-500/40">
                      <div className="text-xl font-black text-blue-300">{rec.fitScore}%</div>
                      <div className="text-[10px] font-semibold text-slate-400">{pick("Fit", "التوافق")}</div>
                    </div>
                  </div>

                  <p className="rounded-xl bg-slate-900/80 p-3.5 text-sm leading-relaxed text-slate-200">
                    {pick(rec.rationaleEn, rec.rationaleAr)}
                  </p>

                  <div className="flex flex-wrap gap-3 text-xs text-slate-300">
                    <span className="inline-flex items-center gap-1 rounded-lg bg-slate-800 px-2.5 py-1">
                      <Clock className="h-3.5 w-3.5 text-blue-400" />
                      {pick(`~${rec.estimatedMonthsForYou} months for you`, `~${rec.estimatedMonthsForYou} أشهر حسب وقتك`)}
                    </span>
                    <span className="inline-flex items-center gap-1 rounded-lg bg-slate-800 px-2.5 py-1">
                      <TrendingUp className="h-3.5 w-3.5 text-emerald-400" />
                      {pick(`Demand ${f.globalDemandScore}%`, `الطلب العالمي ${f.globalDemandScore}%`)}
                    </span>
                  </div>

                  {rec.matchedPriorSkills.length > 0 && (
                    <div className="flex flex-wrap items-center gap-1.5 text-xs">
                      <CheckCircle2 className="h-3.5 w-3.5 text-emerald-400" />
                      <span className="text-emerald-300">{pick("Fast-tracked skills:", "مهارات ستُسرّع لك:")}</span>
                      {rec.matchedPriorSkills.map((s) => (
                        <span key={s} className="rounded bg-emerald-500/15 px-2 py-0.5 text-emerald-200">
                          {s}
                        </span>
                      ))}
                    </div>
                  )}
                </div>

                <button
                  type="button"
                  disabled={generatingSlug === f.slug}
                  onClick={() => chooseField(f.slug)}
                  className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-3 text-sm font-bold text-white transition hover:bg-blue-500 disabled:opacity-50"
                >
                  <span>
                    {generatingSlug === f.slug
                      ? pick("Building Your Roadmap...", "جاري بناء خريطتك...")
                      : pick("Choose This Field & Build Roadmap", "اختر هذا المجال وابنِ خريطتي")}
                  </span>
                  <Arrow className="h-4 w-4" />
                </button>
              </div>
            );
          })}
        </div>
      ) : (
        <div className="grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          {publicFields.map((f) => (
            <div key={f.id} className="glass-card flex flex-col justify-between rounded-2xl p-6">
              <div>
                <h2 className="text-lg font-bold text-white">{pick(f.titleEn, f.titleAr)}</h2>
                <p className="mt-2 text-sm text-slate-300">{pick(f.descriptionEn, f.descriptionAr)}</p>
                <div className="mt-4 flex flex-wrap gap-1.5">
                  {f.coreSkills.map((s) => (
                    <span key={s} className="rounded bg-slate-800 px-2 py-0.5 text-xs text-slate-300">
                      {s}
                    </span>
                  ))}
                </div>
              </div>
              <button
                type="button"
                onClick={() => chooseField(f.slug)}
                className="mt-5 rounded-xl bg-blue-600 py-2.5 text-sm font-bold text-white hover:bg-blue-500"
              >
                {pick("Start This Track", "ابدأ هذا المسار")}
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
