import type { Metadata } from "next";
import "./globals.css";
import { I18nProvider } from "@/lib/i18n";
import { Navbar } from "@/components/Navbar";

export const metadata: Metadata = {
  title: "Tareeq | طريق - Career Mentor & Adaptive Roadmap",
  description:
    "Discover your best tech field, follow an adaptive roadmap with curated videos & articles, track tech news impact, and explore global opportunities.",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="ar" dir="rtl">
      <body className="antialiased">
        <I18nProvider>
          <Navbar />
          <main className="mx-auto max-w-7xl px-4 py-8">{children}</main>
        </I18nProvider>
      </body>
    </html>
  );
}
