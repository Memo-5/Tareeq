"use client";

import React, { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { CheckCircle2, Sparkles } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, getToken, LearnerProfile } from "@/lib/api";

const COMMON_SKILLS = [
  "git", "html", "css", "javascript", "typescript", "react", "java",
  "python", "sql", "linux", "networking", "docker", "math",
];

const RESOURCE_FORMATS = [
  { id: "VIDEO", en: "Videos", ar: "فيديوهات" },
  { id: "ARTICLE", en: "Articles", ar: "مقالات" },
  { id: "COURSE", en: "Structured Courses", ar: "كورسات متكاملة" },
  { id: "PROJECT", en: "Hands-on Projects", ar: "مشاريع عملية" },
  { id: "DOCUMENTATION", en: "Official Docs", ar: "توثيق رسمي" },
];

export default function OnboardingPage() {
  const { pick } = useI18n();
  const router = useRouter();
  const [loading, setLoading] = useState(false);
  const [savedNotice, setSavedNotice] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const [form, setForm] = useState<LearnerProfile>({
    age: 23,
    countryCode: "EG",
    city: "Cairo",
    educationLevel: "BACHELORS",
    academicMajor: "Computer Science",
    yearsOfExperience: 0,
    currentRole: "",
    priorSkills: ["git"],
    weeklyHoursAvailable: 14,
    budgetLevel: "FREE",
    primaryGoal: "JOB",
    preferredResourceTypes: ["VIDEO", "PROJECT"],
    preferredLanguage: "ar",
    relocationWillingness: "OPEN",
    englishProficiency: "INTERMEDIATE",
    bioNotes: "",
  });

  useEffect(() => {
    if (!getToken()) {
      router.push("/auth");
      return;
    }
    api.getProfile()
      .then((existing) => setForm({
        ...existing,
        city: existing.city || "",
        academicMajor: existing.academicMajor || "",
        currentRole: existing.currentRole || "",
        bioNotes: existing.bioNotes || "",
      }))
      .catch(() => {});
  }, [router]);

  const toggleItem = (list: string[], value: string) =>
    list.includes(value) ? list.filter((v) => v !== value) : [...list, value];

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const payload: LearnerProfile = {
        ...form,
        preferredResourceTypes:
          form.preferredResourceTypes.length > 0 ? form.preferredResourceTypes : ["VIDEO", "ARTICLE"],
      };
      await api.upsertProfile(payload);
      setSavedNotice(true);
      setTimeout(() => router.push("/fields"), 700);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Failed to save profile");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-4xl space-y-6">
      <div className="glass-card rounded-3xl p-6 sm:p-8">
        <div className="mb-6 flex items-center gap-3">
          <div className="rounded-xl bg-blue-500/15 p-3 text-blue-400">
            <Sparkles className="h-6 w-6" />
          </div>
          <div>
            <h1 className="text-2xl font-extrabold text-white">
              {pick("Tell Tareeq About Your Circumstances", "عرّف منصة طريق على خلفيتك وظروفك")}
            </h1>
            <p className="text-sm text-slate-400">
              {pick(
                "Your education, work background, age, time, and country guide both your field choice and global opportunities.",
                "خلفيتك الدراسية والمهنية وسنك ووقتك وبلدك بتساعدنا نوجهك للمجال الأنسب ونبني لك خطة دقيقة."
              )}
            </p>
          </div>
        </div>

        {error && (
          <div className="mb-4 rounded-xl border border-rose-500/40 bg-rose-500/10 p-3 text-sm text-rose-300">
            {error}
          </div>
        )}
        {savedNotice && (
          <div className="mb-4 flex items-center gap-2 rounded-xl border border-emerald-500/40 bg-emerald-500/10 p-3 text-sm text-emerald-300">
            <CheckCircle2 className="h-4 w-4" />
            <span>{pick("Profile saved! Finding your best career matches...", "تم حفظ بياناتك! جاري ترشيح أنسب المجالات...")}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">{pick("Age", "العمر")}</label>
              <input
                type="number"
                min={13}
                max={85}
                required
                value={form.age}
                onChange={(e) => setForm({ ...form, age: Number(e.target.value) })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">{pick("Country", "الدولة الحالية")}</label>
              <select
                value={form.countryCode}
                onChange={(e) => setForm({ ...form, countryCode: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="EG">{pick("Egypt", "مصر")}</option>
                <option value="SA">{pick("Saudi Arabia", "السعودية")}</option>
                <option value="AE">{pick("UAE", "الإمارات")}</option>
                <option value="JO">{pick("Jordan", "الأردن")}</option>
                <option value="MA">{pick("Morocco", "المغرب")}</option>
                <option value="DE">{pick("Germany", "ألمانيا")}</option>
                <option value="UK">{pick("United Kingdom", "المملكة المتحدة")}</option>
                <option value="US">{pick("United States", "الولايات المتحدة")}</option>
                <option value="OTHER">{pick("Other", "أخرى")}</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">{pick("City", "المدينة")}</label>
              <input
                type="text"
                value={form.city}
                onChange={(e) => setForm({ ...form, city: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Education Level", "المؤهل الدراسي")}
              </label>
              <select
                value={form.educationLevel}
                onChange={(e) => setForm({ ...form, educationLevel: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="HIGH_SCHOOL">{pick("High School / Student", "ثانوية / طالب")}</option>
                <option value="DIPLOMA">{pick("Technical Diploma", "دبلوم / معهد")}</option>
                <option value="BACHELORS">{pick("Bachelor's Degree", "بكالوريوس / ليسانس")}</option>
                <option value="MASTERS">{pick("Master's / PhD", "ماجستير / دكتوراه")}</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Academic Major / Field of Study", "التخصص الدراسي")}
              </label>
              <input
                type="text"
                value={form.academicMajor}
                onChange={(e) => setForm({ ...form, academicMajor: e.target.value })}
                placeholder={pick("e.g. Computer Science, Commerce, Engineering", "مثال: حاسبات، تجارة، هندسة، علوم")}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Years of Work Experience (Any Field)", "سنوات الخبرة المهنية (في أي مجال)")}
              </label>
              <input
                type="number"
                min={0}
                max={45}
                value={form.yearsOfExperience}
                onChange={(e) => setForm({ ...form, yearsOfExperience: Number(e.target.value) })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Current / Previous Role", "الوظيفة الحالية أو السابقة")}
              </label>
              <input
                type="text"
                value={form.currentRole}
                onChange={(e) => setForm({ ...form, currentRole: e.target.value })}
                placeholder={pick("e.g. Student, Accountant, IT Support", "مثال: طالب، محاسب، دعم فني")}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              />
            </div>
          </div>

          <div>
            <label className="mb-2 block text-xs font-semibold text-slate-300">
              {pick("Skills You Already Know (we'll fast-track these in your roadmap)", "مهارات تعرفها مسبقاً (سنقوم بتسريعها في خريطتك)")}
            </label>
            <div className="flex flex-wrap gap-2">
              {COMMON_SKILLS.map((skill) => {
                const selected = form.priorSkills.includes(skill);
                return (
                  <button
                    key={skill}
                    type="button"
                    onClick={() => setForm({ ...form, priorSkills: toggleItem(form.priorSkills, skill) })}
                    className={`rounded-lg border px-3 py-1.5 text-xs font-semibold transition ${
                      selected
                        ? "border-emerald-500 bg-emerald-500/20 text-emerald-300"
                        : "border-slate-700 bg-slate-900 text-slate-300 hover:border-slate-500"
                    }`}
                  >
                    {skill}
                  </button>
                );
              })}
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Weekly Hours Available", "الساعات المتاحة أسبوعياً")}:{" "}
                <span className="text-blue-400">{form.weeklyHoursAvailable}h</span>
              </label>
              <input
                type="range"
                min={3}
                max={50}
                value={form.weeklyHoursAvailable}
                onChange={(e) => setForm({ ...form, weeklyHoursAvailable: Number(e.target.value) })}
                className="mt-2 w-full accent-blue-500"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Learning Budget", "الميزانية المتاحة للتعلم")}
              </label>
              <select
                value={form.budgetLevel}
                onChange={(e) => setForm({ ...form, budgetLevel: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="FREE">{pick("Free Resources Only", "مصادر مجانية فقط")}</option>
                <option value="LOW">{pick("Low Budget", "ميزانية محدودة")}</option>
                <option value="FLEXIBLE">{pick("Flexible", "ميزانية مرنة")}</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Primary Goal", "الهدف الأساسي")}
              </label>
              <select
                value={form.primaryGoal}
                onChange={(e) => setForm({ ...form, primaryGoal: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="JOB">{pick("Full-Time Tech Job", "وظيفة بدوام كامل")}</option>
                <option value="CAREER_SHIFT">{pick("Career Shift", "تحول مهني لمجال التقنية")}</option>
                <option value="FREELANCE">{pick("Freelance & Remote Work", "عمل حر وعن بُعد")}</option>
                <option value="RELOCATION">{pick("Work Abroad / Relocation", "فرصة سفر وعمل بالخارج")}</option>
                <option value="STARTUP">{pick("Build My Own Product", "بناء مشروعي الخاص")}</option>
              </select>
            </div>
          </div>

          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("English Level", "مستوى الإنجليزية")}
              </label>
              <select
                value={form.englishProficiency}
                onChange={(e) => setForm({ ...form, englishProficiency: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="BEGINNER">{pick("Beginner", "مبتدئ")}</option>
                <option value="INTERMEDIATE">{pick("Intermediate", "متوسط")}</option>
                <option value="ADVANCED">{pick("Advanced", "متقدم")}</option>
                <option value="FLUENT">{pick("Fluent", "طليق")}</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Relocation Preference", "الاستعداد للسفر أو العمل عن بُعد")}
              </label>
              <select
                value={form.relocationWillingness}
                onChange={(e) => setForm({ ...form, relocationWillingness: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="OPEN">{pick("Open to Travel & Remote", "منفتح للسفر والعمل عن بُعد")}</option>
                <option value="REMOTE_ONLY">{pick("Remote Only", "عمل عن بُعد فقط")}</option>
                <option value="LOCAL_ONLY">{pick("Local Country Only", "العمل داخل بلدي فقط")}</option>
              </select>
            </div>

            <div>
              <label className="mb-1 block text-xs font-semibold text-slate-300">
                {pick("Preferred Resource Language", "لغة المصادر المفضلة")}
              </label>
              <select
                value={form.preferredLanguage}
                onChange={(e) => setForm({ ...form, preferredLanguage: e.target.value })}
                className="w-full rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
              >
                <option value="ar">{pick("Arabic First (+ English)", "العربية أولاً + الإنجليزية")}</option>
                <option value="en">{pick("English First", "الإنجليزية أولاً")}</option>
              </select>
            </div>
          </div>

          <div>
            <label className="mb-2 block text-xs font-semibold text-slate-300">
              {pick("Preferred Learning Formats", "طريقة التعلم والمصادر التي تفضلها")}
            </label>
            <div className="flex flex-wrap gap-2">
              {RESOURCE_FORMATS.map((fmt) => {
                const selected = form.preferredResourceTypes.includes(fmt.id);
                return (
                  <button
                    key={fmt.id}
                    type="button"
                    onClick={() =>
                      setForm({
                        ...form,
                        preferredResourceTypes: toggleItem(form.preferredResourceTypes, fmt.id),
                      })
                    }
                    className={`rounded-lg border px-3 py-1.5 text-xs font-semibold transition ${
                      selected
                        ? "border-blue-500 bg-blue-500/20 text-blue-300"
                        : "border-slate-700 bg-slate-900 text-slate-300 hover:border-slate-500"
                    }`}
                  >
                    {pick(fmt.en, fmt.ar)}
                  </button>
                );
              })}
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-xl bg-gradient-to-r from-blue-600 to-emerald-600 py-3.5 text-sm font-bold text-white shadow-lg transition hover:opacity-95 disabled:opacity-50"
          >
            {loading
              ? pick("Saving & Analyzing...", "جاري الحفظ والتحليل...")
              : pick("Save Profile & See Recommended Fields", "احفظ ظروفي ورشّح لي أنسب المجالات")}
          </button>
        </form>
      </div>
    </div>
  );
}
