const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080/api";

export interface UserSummary {
  id: number;
  email: string;
  fullName: string;
  role: string;
}

export interface AuthResponse {
  token: string;
  user: UserSummary;
}

export interface LearnerProfile {
  id?: number;
  age: number;
  countryCode: string;
  city: string;
  educationLevel: string;
  academicMajor: string;
  yearsOfExperience: number;
  currentRole: string;
  priorSkills: string[];
  weeklyHoursAvailable: number;
  budgetLevel: string;
  primaryGoal: string;
  preferredResourceTypes: string[];
  preferredLanguage: string;
  relocationWillingness: string;
  englishProficiency: string;
  bioNotes: string;
}

export interface CareerFieldSummary {
  id: number;
  slug: string;
  titleEn: string;
  titleAr: string;
  taglineEn: string;
  taglineAr: string;
  descriptionEn: string;
  descriptionAr: string;
  category: string;
  mathIntensity: number;
  codingIntensity: number;
  designIntensity: number;
  beginnerFriendliness: number;
  globalDemandScore: number;
  remoteFriendliness: number;
  avgMonthsToJobReady: number;
  coreSkills: string[];
  iconName: string;
}

export interface FieldRecommendation {
  field: CareerFieldSummary;
  fitScore: number;
  estimatedMonthsForYou: number;
  matchedPriorSkills: string[];
  rationaleEn: string;
  rationaleAr: string;
}

export interface ResourceView {
  id: number;
  titleEn: string;
  titleAr: string;
  resourceType: string;
  provider: string;
  url: string;
  language: string;
  isFree: boolean;
  durationMinutes: number;
  qualityNoteEn: string;
  qualityNoteAr: string;
  matchesPreference: boolean;
}

export interface StepView {
  id: number;
  stepOrder: number;
  titleEn: string;
  titleAr: string;
  descriptionEn: string;
  descriptionAr: string;
  checklistEn: string[];
  checklistAr: string[];
  estimatedHours: number;
  skillTag: string;
  status: "NOT_STARTED" | "IN_PROGRESS" | "COMPLETED" | "SKIPPED";
  fastTracked: boolean;
  mentorTipEn: string;
  mentorTipAr: string;
  userNotes: string | null;
  completedAt: string | null;
  resources: ResourceView[];
}

export interface PhaseView {
  id: number;
  phaseOrder: number;
  titleEn: string;
  titleAr: string;
  descriptionEn: string;
  descriptionAr: string;
  estimatedWeeks: number;
  completedSteps: number;
  totalSteps: number;
  steps: StepView[];
}

export interface CheckInView {
  id: number;
  checkInDate: string;
  minutesStudied: number;
  mood: string;
  reflectionNote: string | null;
}

export interface NextBestAction {
  stepId: number | null;
  phaseTitleEn: string;
  phaseTitleAr: string;
  stepTitleEn: string;
  stepTitleAr: string;
  guidanceEn: string;
  guidanceAr: string;
  topResources: ResourceView[];
}

export interface RoadmapView {
  id: number;
  fieldSlug: string;
  fieldTitleEn: string;
  fieldTitleAr: string;
  titleEn: string;
  titleAr: string;
  mentorSummaryEn: string;
  mentorSummaryAr: string;
  weeklyHoursCommitted: number;
  estimatedTotalWeeks: number;
  completionPercentage: number;
  completedSteps: number;
  totalSteps: number;
  remainingHours: number;
  currentStreakDays: number;
  totalMinutesStudied: number;
  nextBestAction: NextBestAction;
  phases: PhaseView[];
  recentCheckIns: CheckInView[];
  createdAt: string;
}

export interface ImpactView {
  fieldSlug: string;
  fieldTitleEn: string;
  fieldTitleAr: string;
  impactType: string;
  impactScore: number;
  explanationEn: string;
  explanationAr: string;
  recommendedActionEn: string;
  recommendedActionAr: string;
}

export interface NewsArticleView {
  id: number;
  titleEn: string;
  titleAr: string;
  summaryEn: string;
  summaryAr: string;
  sourceName: string;
  sourceUrl: string;
  tags: string[];
  publishedAt: string;
  impacts: ImpactView[];
  primaryPersonalImpact: ImpactView | null;
}

export interface OpportunityView {
  id: number;
  fieldSlug: string;
  fieldTitleEn: string;
  fieldTitleAr: string;
  countryCode: string;
  countryNameEn: string;
  countryNameAr: string;
  demandLevel: string;
  demandScore: number;
  entrySalaryUsdRange: string;
  midSalaryUsdRange: string;
  visaAccessibility: string;
  requiresBachelors: boolean;
  remoteFriendly: boolean;
  topHiringSkills: string[];
  marketSummaryEn: string;
  marketSummaryAr: string;
  pathwayTipEn: string;
  pathwayTipAr: string;
  personalFitScore: number;
  readinessStatus: string;
  personalNoteEn: string;
  personalNoteAr: string;
}

export function getToken(): string | null {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("tareeq_token");
}

export function setAuthSession(res: AuthResponse) {
  localStorage.setItem("tareeq_token", res.token);
  localStorage.setItem("tareeq_user", JSON.stringify(res.user));
}

export function clearAuthSession() {
  localStorage.removeItem("tareeq_token");
  localStorage.removeItem("tareeq_user");
}

export function getStoredUser(): UserSummary | null {
  if (typeof window === "undefined") return null;
  const raw = localStorage.getItem("tareeq_user");
  if (!raw) return null;
  try {
    return JSON.parse(raw) as UserSummary;
  } catch {
    return null;
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
    ...(options.headers as Record<string, string> | undefined),
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (!res.ok) {
    let message = `HTTP ${res.status}`;
    try {
      const errBody = await res.json();
      message = errBody.message || message;
    } catch {
      // ignore non-json errors
    }
    throw new Error(message);
  }
  return res.json() as Promise<T>;
}

export const api = {
  register: (body: { email: string; password: string; fullName: string }) =>
    request<AuthResponse>("/auth/register", { method: "POST", body: JSON.stringify(body) }),

  login: (body: { email: string; password: string }) =>
    request<AuthResponse>("/auth/login", { method: "POST", body: JSON.stringify(body) }),

  getProfile: () => request<LearnerProfile>("/profile"),

  upsertProfile: (body: LearnerProfile) =>
    request<LearnerProfile>("/profile", { method: "PUT", body: JSON.stringify(body) }),

  listFields: () => request<CareerFieldSummary[]>("/fields"),

  recommendFields: () => request<FieldRecommendation[]>("/fields/recommend"),

  generateRoadmap: (fieldSlug: string) =>
    request<RoadmapView>("/roadmaps/generate", {
      method: "POST",
      body: JSON.stringify({ fieldSlug }),
    }),

  getActiveRoadmap: () => request<RoadmapView>("/roadmaps/active"),

  updateStep: (stepId: number, status: string, userNotes?: string) =>
    request<RoadmapView>(`/roadmaps/steps/${stepId}`, {
      method: "PATCH",
      body: JSON.stringify({ status, userNotes }),
    }),

  logCheckIn: (roadmapId: number, body: { minutesStudied: number; mood: string; reflectionNote?: string }) =>
    request<RoadmapView>(`/roadmaps/${roadmapId}/check-ins`, {
      method: "POST",
      body: JSON.stringify(body),
    }),

  listNews: (fieldSlug?: string) =>
    request<NewsArticleView[]>(`/news${fieldSlug ? `?fieldSlug=${encodeURIComponent(fieldSlug)}` : ""}`),

  personalizedNews: (fieldSlug?: string) =>
    request<NewsArticleView[]>(`/news/personalized${fieldSlug ? `?fieldSlug=${encodeURIComponent(fieldSlug)}` : ""}`),

  syncNews: () => request<{ addedArticles: number }>("/news/sync", { method: "POST" }),

  listOpportunities: (fieldSlug?: string) =>
    request<OpportunityView[]>(`/opportunities${fieldSlug ? `?fieldSlug=${encodeURIComponent(fieldSlug)}` : ""}`),

  personalizedOpportunities: (fieldSlug?: string) =>
    request<OpportunityView[]>(
      `/opportunities/personalized${fieldSlug ? `?fieldSlug=${encodeURIComponent(fieldSlug)}` : ""}`
    ),
};
