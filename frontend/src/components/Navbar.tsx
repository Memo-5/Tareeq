"use client";

import React, { useEffect, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { Compass, Globe2, Languages, LogOut, Map, Newspaper, UserCircle2 } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { clearAuthSession, getStoredUser, UserSummary } from "@/lib/api";

export function Navbar() {
  const { pick, toggleLang, lang } = useI18n();
  const pathname = usePathname();
  const router = useRouter();
  const [user, setUser] = useState<UserSummary | null>(null);

  useEffect(() => {
    setUser(getStoredUser());
  }, [pathname]);

  const handleLogout = () => {
    clearAuthSession();
    setUser(null);
    router.push("/auth");
  };

  const navItems = [
    { href: "/fields", label: pick("Fields & Match", "المجالات والترشيح"), icon: Compass },
    { href: "/roadmap", label: pick("My Roadmap", "خريطتي"), icon: Map },
    { href: "/news", label: pick("Tech News Impact", "أخبار التقنية"), icon: Newspaper },
    { href: "/opportunities", label: pick("Global Opportunities", "الفرص العالمية"), icon: Globe2 },
    { href: "/onboarding", label: pick("My Profile", "ملفي وظروفي"), icon: UserCircle2 },
  ];

  return (
    <header className="sticky top-0 z-40 border-b border-slate-800/80 bg-[#0b1020]/90 backdrop-blur-md">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3">
        <Link href="/" className="flex items-center gap-2.5">
          <div className="flex h-9 w-9 items-center justify-center rounded-xl bg-gradient-to-br from-blue-500 to-emerald-500 font-bold text-white shadow-lg shadow-blue-500/25">
            ط
          </div>
          <div>
            <span className="text-lg font-extrabold tracking-tight text-white">
              {pick("Tareeq", "طريق")}
            </span>
            <span className="hidden text-xs text-slate-400 sm:block">
              {pick("Career Mentor & Adaptive Roadmap", "مرشدك المهني وخريطتك التفصيلية")}
            </span>
          </div>
        </Link>

        <nav className="hidden items-center gap-1 md:flex">
          {navItems.map((item) => {
            const Icon = item.icon;
            const active = pathname === item.href;
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`flex items-center gap-1.5 rounded-lg px-3 py-2 text-sm font-medium transition ${
                  active
                    ? "bg-blue-600/20 text-blue-300 ring-1 ring-blue-500/40"
                    : "text-slate-300 hover:bg-slate-800/70 hover:text-white"
                }`}
              >
                <Icon className="h-4 w-4" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="flex items-center gap-2">
          <button
            onClick={toggleLang}
            type="button"
            className="flex items-center gap-1.5 rounded-lg border border-slate-700 bg-slate-900/80 px-3 py-1.5 text-xs font-semibold text-slate-200 transition hover:border-blue-500"
          >
            <Languages className="h-3.5 w-3.5 text-blue-400" />
            <span>{lang === "ar" ? "English" : "العربية"}</span>
          </button>

          {user ? (
            <button
              onClick={handleLogout}
              type="button"
              title={user.fullName}
              className="flex items-center gap-1.5 rounded-lg border border-slate-700 bg-slate-900/80 px-3 py-1.5 text-xs font-medium text-slate-300 transition hover:border-rose-500 hover:text-rose-300"
            >
              <LogOut className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">{pick("Sign out", "خروج")}</span>
            </button>
          ) : (
            <Link
              href="/auth"
              className="rounded-lg bg-blue-600 px-3.5 py-1.5 text-xs font-semibold text-white transition hover:bg-blue-500"
            >
              {pick("Sign in", "دخول")}
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
