"use client";

import React, { useState } from "react";
import { useRouter } from "next/navigation";
import { Lock, Mail, User } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, setAuthSession } from "@/lib/api";

export default function AuthPage() {
  const { pick } = useI18n();
  const router = useRouter();
  const [mode, setMode] = useState<"login" | "register">("register");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const res =
        mode === "register"
          ? await api.register({ fullName, email, password })
          : await api.login({ email, password });
      setAuthSession(res);
      router.push(mode === "register" ? "/onboarding" : "/roadmap");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Authentication failed");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto max-w-md py-8">
      <div className="glass-card rounded-3xl p-8">
        <div className="mb-6 flex rounded-xl bg-slate-900/90 p-1">
          <button
            type="button"
            onClick={() => setMode("register")}
            className={`flex-1 rounded-lg py-2 text-sm font-bold transition ${
              mode === "register" ? "bg-blue-600 text-white" : "text-slate-400 hover:text-white"
            }`}
          >
            {pick("Create Account", "حساب جديد")}
          </button>
          <button
            type="button"
            onClick={() => setMode("login")}
            className={`flex-1 rounded-lg py-2 text-sm font-bold transition ${
              mode === "login" ? "bg-blue-600 text-white" : "text-slate-400 hover:text-white"
            }`}
          >
            {pick("Sign In", "تسجيل الدخول")}
          </button>
        </div>

        <h1 className="mb-2 text-2xl font-extrabold text-white">
          {mode === "register"
            ? pick("Start your guided tech path", "ابدأ رحلتك التعليمية الموجهة")
            : pick("Welcome back to Tareeq", "أهلاً بعودتك إلى طريق")}
        </h1>
        <p className="mb-6 text-sm text-slate-400">
          {mode === "register"
            ? pick("Create an account to save your profile, roadmap, and daily streak.", "أنشئ حساباً لحفظ ظروفك وخريطة طريقك ومتابعتك اليومية.")
            : pick("Sign in to continue your roadmap and daily progress.", "سجل دخولك لمتابعة خطتك وتقدمك اليومي.")}
        </p>

        {error && (
          <div className="mb-4 rounded-xl border border-rose-500/40 bg-rose-500/10 p-3 text-sm text-rose-300">
            {error}
          </div>
        )}

        <form onSubmit={submit} className="space-y-4">
          {mode === "register" && (
            <div>
              <label className="mb-1.5 block text-xs font-semibold text-slate-300">
                {pick("Full Name", "الاسم الكامل")}
              </label>
              <div className="relative">
                <User className="pointer-events-none absolute top-3 start-3 h-4 w-4 text-slate-400" />
                <input
                  type="text"
                  required
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  placeholder={pick("e.g. Mahmoud Ahmed", "مثال: محمود أحمد")}
                  className="w-full rounded-xl border border-slate-700 bg-slate-900/90 py-2.5 ps-10 pe-3 text-sm text-white focus:border-blue-500 focus:outline-none"
                />
              </div>
            </div>
          )}

          <div>
            <label className="mb-1.5 block text-xs font-semibold text-slate-300">
              {pick("Email", "البريد الإلكتروني")}
            </label>
            <div className="relative">
              <Mail className="pointer-events-none absolute top-3 start-3 h-4 w-4 text-slate-400" />
              <input
                type="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="name@example.com"
                className="w-full rounded-xl border border-slate-700 bg-slate-900/90 py-2.5 ps-10 pe-3 text-sm text-white focus:border-blue-500 focus:outline-none"
              />
            </div>
          </div>

          <div>
            <label className="mb-1.5 block text-xs font-semibold text-slate-300">
              {pick("Password", "كلمة المرور")}
            </label>
            <div className="relative">
              <Lock className="pointer-events-none absolute top-3 start-3 h-4 w-4 text-slate-400" />
              <input
                type="password"
                required
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••"
                className="w-full rounded-xl border border-slate-700 bg-slate-900/90 py-2.5 ps-10 pe-3 text-sm text-white focus:border-blue-500 focus:outline-none"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-xl bg-blue-600 py-3 text-sm font-bold text-white transition hover:bg-blue-500 disabled:opacity-50"
          >
            {loading
              ? pick("Please wait...", "جاري التنفيذ...")
              : mode === "register"
              ? pick("Create Account & Continue", "إنشاء الحساب والمتابعة")
              : pick("Sign In", "دخول")}
          </button>
        </form>
      </div>
    </div>
  );
}
