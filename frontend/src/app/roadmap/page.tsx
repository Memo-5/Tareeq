"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import {
  BookOpen, CheckCircle2, Circle, Clock, ExternalLink, Flame,
  PlayCircle, Rocket, Sparkles, StickyNote, Wrench
} from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, getToken, ResourceView, RoadmapView, StepView } from "@/lib/api";

export default function RoadmapPage() {
  const { pick } = useI18n();
  const router = useRouter();
  const [roadmap, setRoadmap] = useState<RoadmapView | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [activeNotes, setActiveNotes] = useState<Record<number, string>>({});
  const [minutesStudied, setMinutesStudied] = useState(60);
  const [mood, setMood] = useState("ENERGIZED");
  const [reflection, setReflection] = useState("");
  const [savingCheckIn, setSavingCheckIn] = useState(false);

  useEffect(() => {
    if (!getToken()) {
      router.push("/auth");
      return;
    }
    api.getActiveRoadmap()
      .then((data) => {
        setRoadmap(data);
        const notesMap: Record<number, string> = {};
        data.phases.forEach((p) =>
          p.steps.forEach((s) => {
            if (s.userNotes) notesMap[s.id] = s.userNotes;
          })
        );
        setActiveNotes(notesMap);
      })
      .catch((err) => setError(err instanceof Error ? err.message : "No active roadmap"))
      .finally(() => setLoading(false));
  }, [router]);

  const updateStepStatus = async (step: StepView, nextStatus: string) => {
    try {
      const updated = await api.updateStep(step.id, nextStatus, activeNotes[step.id] ?? step.userNotes ?? "");
      setRoadmap(updated);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Update failed");
    }
  };

  const saveStepNote = async (step: StepView) => {
    try {
      const updated = await api.updateStep(step.id, step.status, activeNotes[step.id] ?? "");
      setRoadmap(updated);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not save note");
    }
  };

  const submitCheckIn = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!roadmap) return;
    setSavingCheckIn(true);
    try {
      const updated = await api.logCheckIn(roadmap.id, {
        minutesStudied,
        mood,
        reflectionNote: reflection,
      });
      setRoadmap(updated);
      setReflection("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Check-in failed");
    } finally {
      setSavingCheckIn(false);
    }
  };

  const resourceIcon = (type: string) => {
    switch (type) {
      case "VIDEO":
        return <PlayCircle className="h-4 w-4 text-rose-400" />;
      case "PROJECT":
        return <Wrench className="h-4 w-4 text-emerald-400" />;
      default:
        return <BookOpen className="h-4 w-4 text-blue-400" />;
    }
  };

  if (loading) {
    return <div className="py-16 text-center text-slate-400">{pick("Loading your roadmap...", "جاري تحميل خريطتك...")}</div>;
  }

  if (!roadmap) {
    return (
      <div className="glass-card mx-auto max-w-xl rounded-3xl p-8 text-center">
        <h1 className="mb-2 text-2xl font-bold text-white">
          {pick("No Active Roadmap Yet", "لا توجد خريطة طريق نشطة بعد")}
        </h1>
        <p className="mb-6 text-sm text-slate-400">
          {error || pick("Choose your career field to generate a step-by-step personalized roadmap.", "اختر مجالك التقني لنبني لك خريطة تفصيلية خطوة بخطوة.")}
        </p>
        <Link
          href="/fields"
          className="inline-flex rounded-xl bg-blue-600 px-6 py-3 text-sm font-bold text-white hover:bg-blue-500"
        >
          {pick("Choose My Field", "اختيار المجال")}
        </Link>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Header Summary */}
      <section className="glass-card rounded-3xl p-6 sm:p-8">
        <div className="flex flex-wrap items-start justify-between gap-6">
          <div className="max-w-2xl space-y-2">
            <span className="inline-flex items-center gap-1.5 rounded-full bg-blue-500/15 px-3 py-1 text-xs font-bold text-blue-300">
              <Sparkles className="h-3.5 w-3.5" />
              {pick(roadmap.fieldTitleEn, roadmap.fieldTitleAr)}
            </span>
            <h1 className="text-2xl font-black text-white sm:text-3xl">
              {pick(roadmap.titleEn, roadmap.titleAr)}
            </h1>
            <p className="text-sm leading-relaxed text-slate-300">
              {pick(roadmap.mentorSummaryEn, roadmap.mentorSummaryAr)}
            </p>
          </div>

          <div className="grid grid-cols-3 gap-3 text-center">
            <div className="rounded-2xl bg-slate-900/90 px-4 py-3 ring-1 ring-slate-800">
              <div className="text-2xl font-black text-emerald-400">{roadmap.completionPercentage}%</div>
              <div className="text-[11px] text-slate-400">{pick("Progress", "الإنجاز")}</div>
            </div>
            <div className="rounded-2xl bg-slate-900/90 px-4 py-3 ring-1 ring-slate-800">
              <div className="flex items-center justify-center gap-1 text-2xl font-black text-amber-400">
                <Flame className="h-5 w-5" />
                <span>{roadmap.currentStreakDays}</span>
              </div>
              <div className="text-[11px] text-slate-400">{pick("Day Streak", "أيام متواصلة")}</div>
            </div>
            <div className="rounded-2xl bg-slate-900/90 px-4 py-3 ring-1 ring-slate-800">
              <div className="text-2xl font-black text-blue-400">{roadmap.remainingHours}h</div>
              <div className="text-[11px] text-slate-400">{pick("Remaining", "ساعات متبقية")}</div>
            </div>
          </div>
        </div>

        <div className="mt-5 h-2.5 w-full overflow-hidden rounded-full bg-slate-800">
          <div
            className="h-full rounded-full bg-gradient-to-r from-blue-500 to-emerald-500 transition-all"
            style={{ width: `${roadmap.completionPercentage}%` }}
          />
        </div>
      </section>

      {/* Next Best Action + Daily Check-In ("Never Leave You Alone") */}
      <div className="grid gap-6 lg:grid-cols-3">
        <section className="glass-card rounded-3xl p-6 lg:col-span-2">
          <div className="mb-3 flex items-center gap-2 text-xs font-bold uppercase tracking-wider text-emerald-400">
            <Rocket className="h-4 w-4" />
            <span>{pick("Your Next Best Action Today", "خطوتك القادمة الآن (متابعة مستمرة)")}</span>
          </div>
          <h2 className="text-xl font-bold text-white">
            {pick(roadmap.nextBestAction.stepTitleEn, roadmap.nextBestAction.stepTitleAr)}
          </h2>
          <p className="mt-1 text-xs text-slate-400">
            {pick(roadmap.nextBestAction.phaseTitleEn, roadmap.nextBestAction.phaseTitleAr)}
          </p>
          <p className="mt-3 rounded-xl bg-slate-900/80 p-3.5 text-sm text-slate-200">
            {pick(roadmap.nextBestAction.guidanceEn, roadmap.nextBestAction.guidanceAr)}
          </p>

          {roadmap.nextBestAction.topResources.length > 0 && (
            <div className="mt-4 space-y-2">
              <div className="text-xs font-semibold text-slate-400">
                {pick("Top Picked Resources For You:", "أفضل المصادر المختارة لظروفك:")}
              </div>
              <div className="grid gap-2 sm:grid-cols-2">
                {roadmap.nextBestAction.topResources.map((r: ResourceView) => (
                  <a
                    key={r.id}
                    href={r.url}
                    target="_blank"
                    rel="noreferrer"
                    className="flex items-center justify-between gap-2 rounded-xl border border-slate-700/80 bg-slate-900/80 p-3 text-xs transition hover:border-blue-500"
                  >
                    <div className="flex items-center gap-2 overflow-hidden">
                      {resourceIcon(r.resourceType)}
                      <div className="truncate">
                        <div className="truncate font-semibold text-white">{pick(r.titleEn, r.titleAr)}</div>
                        <div className="text-[11px] text-slate-400">
                          {r.provider} • {r.isFree ? pick("Free", "مجاني") : pick("Paid", "مدفوع")} • {r.language.toUpperCase()}
                        </div>
                      </div>
                    </div>
                    <ExternalLink className="h-3.5 w-3.5 shrink-0 text-slate-400" />
                  </a>
                ))}
              </div>
            </div>
          )}
        </section>

        <section className="glass-card rounded-3xl p-6">
          <h2 className="mb-1 text-lg font-bold text-white">
            {pick("Daily Check-In", "تسجيل المتابعة اليومية")}
          </h2>
          <p className="mb-4 text-xs text-slate-400">
            {pick("Log today's study session to keep your mentor streak alive.", "سجّل وقت مذاكرتك اليوم للحفاظ على استمراريتك.")}
          </p>
          <form onSubmit={submitCheckIn} className="space-y-3">
            <div>
              <label className="mb-1 block text-xs text-slate-300">
                {pick("Minutes Studied Today", "عدد دقائق الدراسة اليوم")}
              </label>
              <input
                type="number"
                min={5}
                max={720}
                value={minutesStudied}
                onChange={(e) => setMinutesStudied(Number(e.target.value))}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs text-slate-300">{pick("How did it feel?", "كيف كان مستواك اليوم؟")}</label>
              <select
                value={mood}
                onChange={(e) => setMood(e.target.value)}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="ENERGIZED">{pick("Energized & Clear", "متحمس ومركز")}</option>
                <option value="STEADY">{pick("Steady Progress", "تقدم ثابت")}</option>
                <option value="TIRED">{pick("Tired but Showed Up", "متعب لكن استمررت")}</option>
                <option value="STUCK">{pick("Need Help / Stuck", "متوقف وأحتاج مراجعة")}</option>
              </select>
            </div>
            <div>
              <input
                type="text"
                value={reflection}
                onChange={(e) => setReflection(e.target.value)}
                placeholder={pick("Quick note on what you learned...", "ملاحظة سريعة عما تعلمته اليوم...")}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>
            <button
              type="submit"
              disabled={savingCheckIn}
              className="w-full rounded-xl bg-emerald-600 py-2.5 text-sm font-bold text-white transition hover:bg-emerald-500 disabled:opacity-50"
            >
              {savingCheckIn ? pick("Saving...", "جاري الحفظ...") : pick("Log Today's Session", "سجّل جلسة اليوم")}
            </button>
          </form>
          <div className="mt-3 text-xs text-slate-400">
            {pick("Total logged:", "إجمالي وقتك المسجل:")}{" "}
            <span className="font-bold text-slate-200">{roadmap.totalMinutesStudied} min</span>
          </div>
        </section>
      </div>

      {/* Phases & Steps */}
      <div className="space-y-6">
        {roadmap.phases.map((phase) => (
          <section key={phase.id} className="glass-card rounded-3xl p-6">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-2 border-b border-slate-800 pb-4">
              <div>
                <span className="text-xs font-bold uppercase text-blue-400">
                  {pick(`Phase ${phase.phaseOrder}`, `المرحلة ${phase.phaseOrder}`)} • ~{phase.estimatedWeeks}{" "}
                  {pick("weeks", "أسابيع")}
                </span>
                <h3 className="text-xl font-bold text-white">{pick(phase.titleEn, phase.titleAr)}</h3>
                <p className="text-xs text-slate-400">{pick(phase.descriptionEn, phase.descriptionAr)}</p>
              </div>
              <div className="rounded-xl bg-slate-900 px-3 py-1.5 text-xs font-semibold text-slate-200">
                {phase.completedSteps} / {phase.totalSteps} {pick("done", "مكتملة")}
              </div>
            </div>

            <div className="space-y-4">
              {phase.steps.map((step) => {
                const isDone = step.status === "COMPLETED";
                const isProg = step.status === "IN_PROGRESS";
                const checklist = pick(step.checklistEn.join("|||"), step.checklistAr.join("|||")).split("|||").filter(Boolean);

                return (
                  <div
                    key={step.id}
                    className={`rounded-2xl border p-5 transition ${
                      isDone
                        ? "border-emerald-500/30 bg-emerald-500/5"
                        : isProg
                        ? "border-blue-500/50 bg-blue-500/5"
                        : "border-slate-800 bg-slate-900/60"
                    }`}
                  >
                    <div className="flex flex-wrap items-start justify-between gap-4">
                      <div className="space-y-1">
                        <div className="flex flex-wrap items-center gap-2">
                          {isDone ? (
                            <CheckCircle2 className="h-5 w-5 text-emerald-400" />
                          ) : (
                            <Circle className={`h-5 w-5 ${isProg ? "text-blue-400" : "text-slate-500"}`} />
                          )}
                          <h4 className="text-base font-bold text-white">{pick(step.titleEn, step.titleAr)}</h4>
                          {step.fastTracked && (
                            <span className="rounded-full bg-emerald-500/20 px-2.5 py-0.5 text-[11px] font-bold text-emerald-300">
                              {pick("Fast-tracked", "تم تسريعها")}
                            </span>
                          )}
                          <span className="inline-flex items-center gap-1 text-xs text-slate-400">
                            <Clock className="h-3 w-3" /> {step.estimatedHours}h
                          </span>
                        </div>
                        <p className="text-sm text-slate-300">{pick(step.descriptionEn, step.descriptionAr)}</p>
                      </div>

                      <div className="flex items-center gap-2">
                        {!isProg && !isDone && (
                          <button
                            type="button"
                            onClick={() => updateStepStatus(step, "IN_PROGRESS")}
                            className="rounded-lg bg-blue-600/20 px-3 py-1.5 text-xs font-semibold text-blue-300 ring-1 ring-blue-500/40 hover:bg-blue-600/30"
                          >
                            {pick("Start Step", "ابدأ الآن")}
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => updateStepStatus(step, isDone ? "NOT_STARTED" : "COMPLETED")}
                          className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                            isDone
                              ? "bg-slate-800 text-slate-300 hover:bg-slate-700"
                              : "bg-emerald-600 text-white hover:bg-emerald-500"
                          }`}
                        >
                          {isDone ? pick("Reopen", "إعادة فتح") : pick("Mark Complete", "تم الإنجاز")}
                        </button>
                      </div>
                    </div>

                    <div className="mt-4 grid gap-4 md:grid-cols-2">
                      <div>
                        <div className="mb-1.5 text-xs font-bold text-slate-400">
                          {pick("Action Checklist", "الخطوات العملية المطلوبة")}
                        </div>
                        <ul className="space-y-1 text-xs text-slate-300">
                          {checklist.map((item) => (
                            <li key={item} className="flex items-start gap-2">
                              <span className="mt-1 h-1.5 w-1.5 shrink-0 rounded-full bg-blue-400" />
                              <span>{item}</span>
                            </li>
                          ))}
                        </ul>
                        <p className="mt-3 rounded-lg bg-slate-950/60 p-2.5 text-xs text-blue-200">
                          {pick(step.mentorTipEn, step.mentorTipAr)}
                        </p>
                      </div>

                      <div>
                        <div className="mb-1.5 text-xs font-bold text-slate-400">
                          {pick("Curated Resources (Videos, Articles & Labs)", "المصادر المختارة (فيديوهات، مقالات، تطبيقات)")}
                        </div>
                        <div className="space-y-2">
                          {step.resources.map((r) => (
                            <a
                              key={r.id}
                              href={r.url}
                              target="_blank"
                              rel="noreferrer"
                              className="flex items-center justify-between gap-2 rounded-xl border border-slate-800 bg-slate-950/60 px-3 py-2 text-xs transition hover:border-blue-500/60"
                            >
                              <div className="flex items-center gap-2 overflow-hidden">
                                {resourceIcon(r.resourceType)}
                                <div className="truncate">
                                  <div className="truncate font-semibold text-slate-100">{pick(r.titleEn, r.titleAr)}</div>
                                  <div className="text-[11px] text-slate-400">
                                    {r.resourceType} • {r.provider} • {r.durationMinutes}m •{" "}
                                    {r.isFree ? pick("Free", "مجاني") : pick("Paid", "مدفوع")}
                                  </div>
                                </div>
                              </div>
                              <ExternalLink className="h-3.5 w-3.5 shrink-0 text-slate-400" />
                            </a>
                          ))}
                        </div>

                        <div className="mt-3 flex items-center gap-2">
                          <StickyNote className="h-4 w-4 shrink-0 text-slate-400" />
                          <input
                            type="text"
                            value={activeNotes[step.id] ?? ""}
                            onChange={(e) => setActiveNotes({ ...activeNotes, [step.id]: e.target.value })}
                            placeholder={pick("Add your personal study notes...", "أضف ملاحظاتك الشخصية...")}
                            className="flex-1 rounded-lg border border-slate-800 bg-slate-950/60 px-2.5 py-1.5 text-xs text-white"
                          />
                          <button
                            type="button"
                            onClick={() => saveStepNote(step)}
                            className="rounded-lg bg-slate-800 px-2.5 py-1.5 text-xs font-semibold text-slate-200 hover:bg-slate-700"
                          >
                            {pick("Save", "حفظ")}
                          </button>
                        </div>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </section>
        ))}
      </div>
    </div>
  );
}
