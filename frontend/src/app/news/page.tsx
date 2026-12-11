"use client";

import React, { useEffect, useState } from "react";
import { ExternalLink, Newspaper, RefreshCw, Sparkles, TrendingUp } from "lucide-react";
import { useI18n } from "@/lib/i18n";
import { api, CareerFieldSummary, getToken, NewsArticleView } from "@/lib/api";

export default function NewsPage() {
  const { pick } = useI18n();
  const [articles, setArticles] = useState<NewsArticleView[]>([]);
  const [fields, setFields] = useState<CareerFieldSummary[]>([]);
  const [selectedField, setSelectedField] = useState<string>("");
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);
  const [syncMessage, setSyncMessage] = useState<string | null>(null);
  const [hasToken, setHasToken] = useState(false);

  const loadNews = async (fieldSlug?: string) => {
    setLoading(true);
    try {
      const token = getToken();
      setHasToken(Boolean(token));
      const data = token
        ? await api.personalizedNews(fieldSlug || undefined)
        : await api.listNews(fieldSlug || undefined);
      setArticles(data);
    } catch {
      setArticles([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    api.listFields().then(setFields).catch(() => {});
    loadNews();
  }, []);

  const handleFilter = (slug: string) => {
    setSelectedField(slug);
    loadNews(slug);
  };

  const handleSync = async () => {
    setSyncing(true);
    setSyncMessage(null);
    try {
      const res = await api.syncNews();
      setSyncMessage(
        res.addedArticles > 0
          ? pick(`Added ${res.addedArticles} fresh tech articles!`, `تمت إضافة ${res.addedArticles} أخبار تقنية جديدة!`)
          : pick("Feed is already up to date.", "الأخبار محدثة بالفعل.")
      );
      await loadNews(selectedField);
    } catch {
      setSyncMessage(pick("Sign in to sync live articles.", "سجل دخولك لتحديث الأخبار المباشرة."));
    } finally {
      setSyncing(false);
    }
  };

  const impactBadgeColor = (type: string) => {
    switch (type) {
      case "HIGH_OPPORTUNITY":
        return "bg-emerald-500/20 text-emerald-300 border-emerald-500/40";
      case "SKILL_SHIFT":
        return "bg-amber-500/20 text-amber-300 border-amber-500/40";
      default:
        return "bg-blue-500/20 text-blue-300 border-blue-500/40";
    }
  };

  return (
    <div className="space-y-8">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="flex items-center gap-2 text-3xl font-extrabold text-white">
            <Newspaper className="h-7 w-7 text-amber-400" />
            <span>{pick("Tech News & Career Impact Radar", "أخبار التكنولوجيا وتأثيرها على مجالك")}</span>
          </h1>
          <p className="mt-1 text-sm text-slate-400">
            {pick(
              "Follow industry updates and understand how each shift affects your field and roadmap steps.",
              "تابع أحدث أخبار التقنية واعرف تأثير كل خبر على مسارك والخطوات التي يجب التركيز عليها."
            )}
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <select
            value={selectedField}
            onChange={(e) => handleFilter(e.target.value)}
            className="rounded-xl border border-slate-700 bg-slate-900 px-3 py-2 text-sm text-white"
          >
            <option value="">{pick("All Fields (Personalized First)", "كل المجالات (الأقرب لمجالك أولاً)")}</option>
            {fields.map((f) => (
              <option key={f.slug} value={f.slug}>
                {pick(f.titleEn, f.titleAr)}
              </option>
            ))}
          </select>

          {hasToken && (
            <button
              type="button"
              onClick={handleSync}
              disabled={syncing}
              className="flex items-center gap-1.5 rounded-xl bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-500 disabled:opacity-50"
            >
              <RefreshCw className={`h-4 w-4 ${syncing ? "animate-spin" : ""}`} />
              <span>{pick("Sync Live News", "تحديث الأخبار")}</span>
            </button>
          )}
        </div>
      </div>

      {syncMessage && (
        <div className="rounded-xl border border-blue-500/40 bg-blue-500/10 p-3 text-sm text-blue-200">
          {syncMessage}
        </div>
      )}

      {loading ? (
        <div className="py-16 text-center text-slate-400">{pick("Loading tech news...", "جاري تحميل الأخبار...")}</div>
      ) : (
        <div className="space-y-5">
          {articles.map((article) => (
            <article key={article.id} className="glass-card rounded-3xl p-6">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div className="max-w-3xl space-y-2">
                  <div className="flex flex-wrap items-center gap-2 text-xs text-slate-400">
                    <span className="font-bold text-blue-300">{article.sourceName}</span>
                    <span>•</span>
                    <span>{new Date(article.publishedAt).toLocaleDateString()}</span>
                    {article.tags.slice(0, 4).map((tag) => (
                      <span key={tag} className="rounded bg-slate-800 px-2 py-0.5 text-[11px] text-slate-300">
                        #{tag}
                      </span>
                    ))}
                  </div>
                  <h2 className="text-xl font-bold text-white">{pick(article.titleEn, article.titleAr)}</h2>
                  <p className="text-sm leading-relaxed text-slate-300">{pick(article.summaryEn, article.summaryAr)}</p>
                </div>

                <a
                  href={article.sourceUrl}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-1.5 rounded-xl border border-slate-700 bg-slate-900 px-3.5 py-2 text-xs font-semibold text-slate-200 hover:border-blue-500"
                >
                  <span>{pick("Read Source", "المصدر")}</span>
                  <ExternalLink className="h-3.5 w-3.5" />
                </a>
              </div>

              {article.primaryPersonalImpact && (
                <div className="mt-4 rounded-2xl border border-emerald-500/40 bg-emerald-500/10 p-4">
                  <div className="mb-1 flex flex-wrap items-center gap-2 text-xs font-bold text-emerald-300">
                    <Sparkles className="h-4 w-4" />
                    <span>
                      {pick("Impact On Your Track:", "تأثير هذا الخبر على مسارك:")}{" "}
                      {pick(article.primaryPersonalImpact.fieldTitleEn, article.primaryPersonalImpact.fieldTitleAr)}
                    </span>
                    <span className="rounded-full bg-emerald-500/20 px-2 py-0.5">
                      {article.primaryPersonalImpact.impactScore}/100
                    </span>
                  </div>
                  <p className="text-sm text-emerald-100">
                    {pick(article.primaryPersonalImpact.explanationEn, article.primaryPersonalImpact.explanationAr)}
                  </p>
                  <p className="mt-1.5 text-xs font-semibold text-white">
                    {pick("Recommended Next Step: ", "الخطوة المقترحة لك: ")}
                    {pick(
                      article.primaryPersonalImpact.recommendedActionEn,
                      article.primaryPersonalImpact.recommendedActionAr
                    )}
                  </p>
                </div>
              )}

              {article.impacts.length > 0 && (
                <div className="mt-4 grid gap-3 md:grid-cols-2">
                  {article.impacts.map((imp) => (
                    <div key={`${article.id}-${imp.fieldSlug}`} className="rounded-xl bg-slate-900/80 p-3.5 ring-1 ring-slate-800">
                      <div className="mb-1.5 flex items-center justify-between gap-2">
                        <span className="text-xs font-bold text-white">{pick(imp.fieldTitleEn, imp.fieldTitleAr)}</span>
                        <span className={`inline-flex items-center gap-1 rounded-full border px-2 py-0.5 text-[10px] font-bold ${impactBadgeColor(imp.impactType)}`}>
                          <TrendingUp className="h-3 w-3" />
                          {imp.impactType} ({imp.impactScore}%)
                        </span>
                      </div>
                      <p className="text-xs text-slate-300">{pick(imp.explanationEn, imp.explanationAr)}</p>
                    </div>
                  ))}
                </div>
              )}
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
