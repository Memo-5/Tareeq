"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { CheckCircle2, Globe2, MapPin, ShieldAlert } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, CareerFieldSummary, getToken, OpportunityView } from "@/lib/api";

export default function OpportunitiesPage() {
  const { pick } = useI18n();
  const [items, setItems] = useState<OpportunityView[]>([]);
  const [fields, setFields] = useState<CareerFieldSummary[]>([]);
  const [selectedField, setSelectedField] = useState("");
  const [personalized, setPersonalized] = useState(false);
  const [loading, setLoading] = useState(true);

  const loadData = async (slug?: string) => {
    setLoading(true);
    try {
      if (getToken()) {
        try {
          const matched = await api.personalizedOpportunities(slug || undefined);
          setItems(matched);
          setPersonalized(true);
          return;
        } catch {
          // fallback if profile not yet completed
        }
      }
      const pub = await api.listOpportunities(slug || undefined);
      setItems(pub);
      setPersonalized(false);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    api.listFields().then(setFields).catch(() => {});
    loadData();
  }, []);

  const readinessBadge = (status: string) => {
    switch (status) {
      case "READY_TO_APPLY":
        return {
          cls: "bg-emerald-500/20 text-emerald-300 border-emerald-500/40",
          label: pick("Ready to Apply", "جاهز للتقديم"),
        };
      case "BUILDING_SKILLS":
        return {
          cls: "bg-blue-500/20 text-blue-300 border-blue-500/40",
          label: pick("Building Momentum", "قيد التجهيز"),
        };
      case "EARLY_STAGE":
        return {
          cls: "bg-amber-500/20 text-amber-300 border-amber-500/40",
          label: pick("Early Stage Roadmap", "في بداية الخريطة"),
        };
      default:
        return {
          cls: "bg-slate-800 text-slate-300 border-slate-700",
          label: pick("Market Preview", "عرض السوق"),
        };
    }
  };

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="flex items-center gap-2 text-3xl font-extrabold text-white">
            <Globe2 className="h-7 w-7 text-purple-400" />
            <span>{pick("Global & Regional Opportunities", "الفرص العالمية حسب ظروفك")}</span>
          </h1>
          <p className="mt-1 text-sm text-slate-400">
            {personalized
              ? pick(
                  "Scored specifically against your age, degree, English level, relocation preference, and roadmap progress.",
                  "مرتبة ومقيّمة بناءً على عمرك ومؤهلك ومستوى الإنجليزية ورغبتك في السفر وتقدمك في الخريطة."
                )
              : pick(
                  "Complete your profile to see your personal eligibility fit across countries.",
                  "أكمل ملف ظروفك لعرض تقييم جاهزيتك الشخصي في كل دولة."
                )}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <select
            value={selectedField}
            onChange={(e) => {
              setSelectedField(e.target.value);
              loadData(e.target.value);
            }}
            className="rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
          >
            <option value="">
              {personalized
                ? pick("My Active Track / All", "مساري النشط / الكل")
                : pick("All Tech Fields", "كل المجالات")}
            </option>
            {fields.map((f) => (
              <option key={f.slug} value={f.slug}>
                {pick(f.titleEn, f.titleAr)}
              </option>
            ))}
          </select>

          {!personalized && (
            <Link
              href={getToken() ? "/onboarding" : "/auth"}
              className="rounded-xl bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-500"
            >
              {pick("Personalize For Me", "خصّص الفرص لظروفي")}
            </Link>
          )}
        </div>
      </div>

      {loading ? (
        <div className="py-16 text-center text-slate-400">{pick("Analyzing global markets...", "جاري تحليل الأسواق العالمية...")}</div>
      ) : (
        <div className="grid gap-5 md:grid-cols-2">
          {items.map((opp) => {
            const badge = readinessBadge(opp.readinessStatus);
            return (
              <div key={opp.id} className="glass-card flex flex-col justify-between rounded-3xl p-6">
                <div className="space-y-4">
                  <div className="flex items-start justify-between gap-3">
                    <div>
                      <div className="flex items-center gap-2 text-xs font-semibold text-blue-300">
                        <MapPin className="h-3.5 w-3.5" />
                        <span>{pick(opp.fieldTitleEn, opp.fieldTitleAr)}</span>
                      </div>
                      <h2 className="mt-1 text-2xl font-extrabold text-white">
                        {pick(opp.countryNameEn, opp.countryNameAr)}
                      </h2>
                    </div>

                    <div className="text-end">
                      <div className="text-2xl font-black text-emerald-400">{opp.personalFitScore}%</div>
                      <span className={`inline-block rounded-full border px-2.5 py-0.5 text-[10px] font-bold ${badge.cls}`}>
                        {badge.label}
                      </span>
                    </div>
                  </div>

                  <p className="text-sm leading-relaxed text-slate-300">
                    {pick(opp.marketSummaryEn, opp.marketSummaryAr)}
                  </p>

                  <div className="grid grid-cols-2 gap-3 rounded-2xl bg-slate-900/80 p-3.5 text-xs">
                    <div>
                      <div className="text-slate-400">{pick("Entry Salary (USD/yr)", "راتب المبتدئ (سنوياً)")}</div>
                      <div className="mt-0.5 font-bold text-white">{opp.entrySalaryUsdRange}</div>
                    </div>
                    <div>
                      <div className="text-slate-400">{pick("Mid-Level (USD/yr)", "راتب الخبرة المتوسطة")}</div>
                      <div className="mt-0.5 font-bold text-emerald-300">{opp.midSalaryUsdRange}</div>
                    </div>
                    <div>
                      <div className="text-slate-400">{pick("Visa Pathway", "وضع التأشيرة")}</div>
                      <div className="mt-0.5 font-semibold text-slate-200">{opp.visaAccessibility}</div>
                    </div>
                    <div>
                      <div className="text-slate-400">{pick("Remote Friendly", "العمل عن بُعد")}</div>
                      <div className="mt-0.5 font-semibold text-slate-200">
                        {opp.remoteFriendly ? pick("Yes", "متاح") : pick("Mostly On-site", "حضوري غالباً")}
                      </div>
                    </div>
                  </div>

                  <div className="rounded-xl border border-blue-500/30 bg-blue-500/10 p-3.5 text-xs text-blue-100">
                    <div className="mb-1 flex items-center gap-1.5 font-bold text-blue-300">
                      {opp.personalFitScore >= 70 ? (
                        <CheckCircle2 className="h-4 w-4 text-emerald-400" />
                      ) : (
                        <ShieldAlert className="h-4 w-4 text-amber-400" />
                      )}
                      <span>{pick("Assessment For Your Profile", "تقييم الفرصة لظروفك")}</span>
                    </div>
                    <p>{pick(opp.personalNoteEn, opp.personalNoteAr)}</p>
                    <p className="mt-1.5 text-slate-300">
                      <span className="font-semibold text-white">{pick("Strategy: ", "نصيحة المسار: ")}</span>
                      {pick(opp.pathwayTipEn, opp.pathwayTipAr)}
                    </p>
                  </div>
                </div>

                <div className="mt-4 flex flex-wrap gap-1.5 pt-2">
                  {opp.topHiringSkills.map((skill) => (
                    <span key={skill} className="rounded-md bg-slate-800 px-2.5 py-1 text-[11px] text-slate-300">
                      {skill}
                    </span>
                  ))}
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
