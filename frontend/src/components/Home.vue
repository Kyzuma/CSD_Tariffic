<template>
  <div class="home-page">
    <!-- Hero -->
    <section class="hero">
      <div class="hero__grid">
        <div class="hero__copy">
          <span class="hero__badge"
            >Trade Term Hub · Bilateral Agreements for Imports &amp; Fees</span
          >
          <h1>Clarity for cross-border pricing decisions.</h1>
          <p>
            Trade Term Hub transforms dense agreements into actionable
            intelligence so policy teams can model, compare, and document import
            duties in minutes instead of days.
          </p>
          <div class="hero__actions">
            <RouterLink class="cta primary" to="/trade-term-calculation"
              >Start a calculation</RouterLink
            >
            <RouterLink class="cta secondary" to="/trade-terms"
              >Browse trade term library</RouterLink
            >
          </div>
          <div class="hero__stats" role="list">
            <div
              v-for="stat in heroStats"
              :key="stat.label"
              class="hero__stat"
              role="listitem"
            >
              <div class="stat__value">{{ stat.value }}</div>
              <div class="stat__label">{{ stat.label }}</div>
            </div>
          </div>
        </div>
        <div class="hero__panel">
          <div class="panel__title">Context flow</div>
          <ol class="panel__steps">
            <li v-for="step in workflow" :key="step.title">
              <div class="step__index">{{ step.index }}</div>
              <div>
                <div class="step__title">{{ step.title }}</div>
                <div class="step__copy">{{ step.copy }}</div>
              </div>
            </li>
          </ol>
          <p class="panel__footer">
            Everything captured in a consistent audit trail, ready to export
            when decisions go to committee.
          </p>
        </div>
      </div>
    </section>

    <!-- Insights -->
    <section class="insights">
      <header class="section-header">
        <div>
          <span class="eyebrow">Live trade picture</span>
          <h2>Where the numbers stand today</h2>
        </div>
        <button
          class="refresh"
          type="button"
          @click="fetchInsights"
          :disabled="loading"
        >
          <svg viewBox="0 0 20 20" aria-hidden="true">
            <path
              d="M10 4a6 6 0 00-5.196 3H3l2.5 3L8 7H6.32A4 4 0 1110 14a4 4 0 01-3.66-2.4H4.22A6 6 0 1010 4z"
              fill="currentColor"
            />
          </svg>
          Refresh
        </button>
      </header>

      <div class="insight-grid">
        <article class="insight-card">
          <h3>Total trade terms tracked</h3>
          <p class="insight-value">
            {{ formatNumber(activeInsights.totalTariffs) }}
          </p>
          <p class="insight-copy">
            Comprehensive coverage across
            {{ activeInsights.originMarkets }} origin markets and
            {{ activeInsights.destinationMarkets }} destinations.
          </p>
        </article>
        <article class="insight-card">
          <h3>Active trade lanes</h3>
          <p class="insight-value">
            {{ formatNumber(activeInsights.activeTariffs) }}
          </p>
          <p class="insight-copy">
            Agreements currently in force and monitored for compliance triggers.
          </p>
        </article>
        <article class="insight-card">
          <h3>Latest policy update</h3>
          <p class="insight-value">
            {{ lastUpdatedLabel }}
          </p>
          <p class="insight-copy">
            Timestamped automatically so global teams work from the same source
            of truth.
          </p>
        </article>
        <article class="insight-card">
          <h3>Coverage health</h3>
          <p class="insight-value">{{ coverageHealth }}</p>
          <p class="insight-copy">
            Weighted view of active routes versus overall catalog.
          </p>
        </article>
      </div>

      <div class="categories" v-if="categoryTrends.length">
        <h3>Strategic focus by HS category</h3>
        <div class="category-grid">
          <article
            v-for="trend in categoryTrends"
            :key="trend.categoryCode"
            class="category-card"
          >
            <div class="category-code">HS {{ trend.categoryCode }}</div>
            <div class="category-name">{{ trend.categoryDescription }}</div>
            <dl class="category-metrics">
              <div>
                <dt>Trade terms monitored</dt>
                <dd>{{ formatNumber(trend.tariffCount) }}</dd>
              </div>
              <div>
                <dt>Average rate</dt>
                <dd>{{ formatRate(trend.averageRate) }}</dd>
              </div>
            </dl>
          </article>
        </div>
      </div>

      <div class="timeline-grid">
        <section class="timeline-card">
          <header>
            <h3>Recent trade term decisions</h3>
            <p>New agreements or rate revisions captured in the last cycle.</p>
          </header>
          <ul>
            <li v-for="event in recentAdjustments" :key="event.tariffId">
              <div class="dot introduced"></div>
              <div class="timeline-content">
                <div class="timeline-title">
                  {{ hsLabel(event) }} ·
                  {{ summarize(event.description) }}
                </div>
                <div class="timeline-meta">
                  {{ event.origin }} → {{ event.destination }} ·
                  {{ formatDate(event.effectiveDate) }} ·
                  {{ formatRate(event.rate) }}
                </div>
              </div>
            </li>
            <li v-if="!recentAdjustments.length" class="empty">
              No changes recorded this month.
            </li>
          </ul>
        </section>

        <section class="timeline-card">
          <header>
            <h3>Upcoming reviews</h3>
            <p>
              Trade terms scheduled to expire – confirm replacements or
              renewals.
            </p>
          </header>
          <ul>
            <li v-for="event in upcomingReviews" :key="`end-${event.tariffId}`">
              <div class="dot expiring"></div>
              <div class="timeline-content">
                <div class="timeline-title">
                  {{ hsLabel(event) }} ·
                  {{ summarize(event.description) }}
                </div>
                <div class="timeline-meta">
                  {{ event.origin }} → {{ event.destination }} ·
                  {{ formatDate(event.effectiveDate) }} ·
                  {{ formatRate(event.rate) }}
                </div>
              </div>
            </li>
            <li v-if="!upcomingReviews.length" class="empty">
              Nothing in the expiry queue – keep monitoring for updates.
            </li>
          </ul>
        </section>
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted } from "vue";
import { RouterLink } from "vue-router";
import { useTariffInsights } from "@/composables/useTariffInsights";

const workflow = [
  {
    index: "01",
    title: "Define the scope",
    copy: "Set origin, destination, and HS focus to pull only relevant agreements.",
  },
  {
    index: "02",
    title: "Model obligations",
    copy: "Run calculations, apply scenarios, and surface rate impacts instantly.",
  },
  {
    index: "03",
    title: "Decide & document",
    copy: "Share exportable dossiers with finance, compliance, and legal teams.",
  },
];

const { insights, loading, fetchInsights } = useTariffInsights();

const defaultInsights = Object.freeze({
  totalTariffs: 0,
  activeTariffs: 0,
  originMarkets: 0,
  destinationMarkets: 0,
  lastUpdated: null,
  categoryTrends: [],
  recentAdjustments: [],
  upcomingReviews: [],
});

const activeInsights = computed(() => insights.value ?? defaultInsights);

const heroStats = computed(() => [
  {
    label: "Trade terms tracked",
    value: formatNumber(activeInsights.value.totalTariffs),
  },
  {
    label: "Active trade lanes",
    value: formatNumber(activeInsights.value.activeTariffs),
  },
  {
    label: "Markets covered",
    value: `${formatNumber(activeInsights.value.originMarkets)} origin · ${formatNumber(
      activeInsights.value.destinationMarkets,
    )} destination`,
  },
]);

const categoryTrends = computed(
  () => activeInsights.value.categoryTrends ?? [],
);
const recentAdjustments = computed(
  () => activeInsights.value.recentAdjustments ?? [],
);
const upcomingReviews = computed(
  () => activeInsights.value.upcomingReviews ?? [],
);

const lastUpdatedLabel = computed(() => {
  if (!activeInsights.value.lastUpdated) return "Awaiting data";
  return formatDate(activeInsights.value.lastUpdated);
});

const coverageHealth = computed(() => {
  if (!activeInsights.value.totalTariffs) return "0%";
  const ratio =
    activeInsights.value.activeTariffs / activeInsights.value.totalTariffs;
  return `${Math.round(ratio * 100)}% active`;
});

function formatNumber(value) {
  if (value == null) return "–";
  return new Intl.NumberFormat().format(value);
}

function formatRate(value) {
  if (value == null) return "–";
  return `${Number(value).toFixed(2)}%`;
}

function formatDate(value) {
  if (!value) return "-";
  const date = typeof value === "string" ? new Date(value) : value;
  if (Number.isNaN(date.getTime?.())) {
    return "-";
  }
  return date.toLocaleDateString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
}

function hsLabel(event) {
  const value = event?.hsCode;
  if (!value) return "HS";
  if (value === "ALL" || value === "All HS codes") return "All HS codes";
  return value;
}

function summarize(text) {
  if (!text) return "No description";
  if (text.length <= 80) return text;
  return `${text.slice(0, 77)}...`;
}

onMounted(() => {
  fetchInsights();
});
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: clamp(3rem, 6vw, 5rem);
  padding: clamp(1.5rem, 4vw, 2.5rem);
  color: #0f172a;
}

.hero {
  background: #0b1424 url("@/assets/hero-background.png") center/cover no-repeat;
  border-radius: 28px;
  padding: clamp(2.5rem, 5vw, 3.5rem);
  color: #f8fafc;
  position: relative;
  overflow: hidden;
}

.hero::before {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(11, 20, 36, 0.85),
    rgba(30, 64, 175, 0.55)
  );
  pointer-events: none;
}

.hero__grid {
  position: relative;
  display: grid;
  gap: clamp(2rem, 5vw, 3.5rem);
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  z-index: 1;
}

.hero__badge {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  padding: 0.35rem 0.85rem;
  border-radius: 999px;
  background: rgba(148, 163, 184, 0.15);
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #cbd5f5;
}

.hero h1 {
  font-size: clamp(2rem, 4vw, 3rem);
  font-weight: 700;
  margin: 1.25rem 0 1rem;
}

.hero p {
  font-size: clamp(1rem, 2.4vw, 1.1rem);
  line-height: 1.65;
  max-width: 44ch;
  color: rgba(248, 250, 252, 0.85);
}

.hero__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
  margin: 1.75rem 0 2rem;
}

.cta {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  padding: 0.75rem 1.35rem;
  border-radius: 999px;
  font-weight: 600;
  text-decoration: none;
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease,
    background 0.2s ease;
}

.cta.primary {
  background: #38bdf8;
  color: #0f172a;
  box-shadow: 0 12px 28px rgba(56, 189, 248, 0.35);
}

.cta.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 18px 36px rgba(56, 189, 248, 0.45);
}

.cta.secondary {
  background: rgba(15, 23, 42, 0.6);
  color: #f8fafc;
  border: 1px solid rgba(148, 163, 184, 0.35);
}

.cta.secondary:hover {
  background: rgba(15, 23, 42, 0.75);
  border-color: rgba(148, 163, 184, 0.55);
}

.cta.outline {
  border: 1px solid rgba(30, 64, 175, 0.4);
  background: transparent;
  color: #1e3a8a;
}

.cta.outline:hover {
  background: rgba(37, 99, 235, 0.08);
}

.hero__stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 1rem;
}

.hero__stat {
  padding: 1rem;
  background: rgba(15, 23, 42, 0.35);
  border-radius: 18px;
  border: 1px solid rgba(148, 163, 184, 0.25);
}

.stat__value {
  font-size: 1.35rem;
  font-weight: 600;
  letter-spacing: 0.01em;
}

.stat__label {
  font-size: 0.85rem;
  margin-top: 0.35rem;
  color: rgba(226, 232, 240, 0.8);
}

.hero__panel {
  background: rgba(15, 23, 42, 0.45);
  border-radius: 24px;
  padding: clamp(1.75rem, 4vw, 2rem);
  border: 1px solid rgba(148, 163, 184, 0.2);
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  backdrop-filter: blur(12px);
}

.panel__title {
  font-size: 0.85rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: rgba(191, 219, 254, 0.65);
}

.panel__steps {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  list-style: none;
  margin: 0;
  padding: 0;
}

.panel__steps li {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
}

.step__index {
  flex: 0 0 auto;
  height: clamp(1.75rem, 6vw, 2.25rem);
  width: clamp(1.75rem, 6vw, 2.25rem);
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.25);
  display: grid;
  place-items: center;
  font-weight: 600;
  color: #e0f2fe;
  font-size: clamp(0.85rem, 3.3vw, 1rem);
}

.step__title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 0.35rem;
}

.step__copy {
  font-size: 0.95rem;
  line-height: 1.6;
  color: rgba(226, 232, 240, 0.85);
}

.panel__footer {
  font-size: 0.85rem;
  color: rgba(226, 232, 240, 0.7);
}

@media (max-width: 1024px) {
  .hero {
    padding: clamp(2rem, 5vw, 3rem);
  }

  .hero__grid {
    grid-template-columns: 1fr;
  }

  .hero__panel {
    order: 2;
    backdrop-filter: none;
  }

  .hero__copy {
    order: 1;
  }
}

@media (max-width: 880px) {
  .hero__stats {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  }

  .timeline-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 640px) {
  .hero__actions {
    flex-direction: column;
    align-items: stretch;
  }

  .hero__actions .cta {
    width: 100%;
  }

  .hero__stats {
    grid-template-columns: 1fr;
  }

  .insight-grid {
    grid-template-columns: 1fr;
  }

  .category-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 520px) {
  .panel__steps li {
    gap: 0.75rem;
    align-items: center;
  }

  .step__title {
    font-size: 0.95rem;
  }

  .step__copy {
    font-size: 0.9rem;
  }
}

.insights {
  display: flex;
  flex-direction: column;
  gap: clamp(2rem, 4vw, 3rem);
}

.section-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 1rem;
  justify-content: space-between;
}

.eyebrow {
  font-size: 0.75rem;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #64748b;
}

.section-header h2 {
  font-size: clamp(1.75rem, 3vw, 2.25rem);
  margin-top: 0.25rem;
}

.refresh {
  display: inline-flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0.55rem 1rem;
  background: #e2e8f0;
  color: #0f172a;
  border-radius: 999px;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition:
    background 0.2s ease,
    transform 0.2s ease;
}

.refresh svg {
  width: 1rem;
  height: 1rem;
}

.refresh:hover:not(:disabled) {
  background: #cbd5f5;
  transform: translateY(-1px);
}

.refresh:disabled {
  opacity: 0.6;
  cursor: wait;
}

.insight-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.2rem;
}

.insight-card {
  background: #f8fafc;
  border-radius: 22px;
  padding: 1.5rem;
  box-shadow: 0 14px 30px rgba(15, 23, 42, 0.08);
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.insight-card h3 {
  font-size: 1rem;
  font-weight: 600;
  color: #0f172a;
}

.insight-value {
  font-size: 1.85rem;
  font-weight: 600;
  color: #1e3a8a;
}

.insight-copy {
  font-size: 0.9rem;
  color: #475569;
}

.categories {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(240px, 1fr));
  gap: 1.1rem;
}

.category-card {
  border-radius: 20px;
  padding: 1.4rem;
  background: linear-gradient(
    150deg,
    rgba(191, 219, 254, 0.45),
    rgba(59, 130, 246, 0.1)
  );
  border: 1px solid rgba(30, 64, 175, 0.1);
  display: flex;
  flex-direction: column;
  gap: 0.9rem;
}

.category-code {
  font-weight: 600;
  font-size: 0.95rem;
  color: #1d4ed8;
  text-transform: uppercase;
  letter-spacing: 0.06em;
}

.category-name {
  font-size: 1.1rem;
  font-weight: 600;
}

.category-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.75rem;
  margin-top: auto;
}

.category-metrics dt {
  font-size: 0.75rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #334155;
}

.category-metrics dd {
  margin: 0.35rem 0 0;
  font-size: 1.1rem;
  font-weight: 600;
  color: #0f172a;
}

.timeline-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: 1.25rem;
}

.timeline-card {
  background: #f8fafc;
  border-radius: 22px;
  padding: 1.65rem;
  box-shadow: 0 18px 38px rgba(15, 23, 42, 0.07);
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.timeline-card header h3 {
  font-size: 1.25rem;
  margin-bottom: 0.35rem;
}

.timeline-card header p {
  color: #475569;
  font-size: 0.9rem;
}

.timeline-card ul {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.timeline-card li {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 0.85rem;
  align-items: flex-start;
}

.dot {
  width: 10px;
  height: 10px;
  border-radius: 999px;
  margin-top: 0.4rem;
}

.dot.introduced {
  background: #22d3ee;
}

.dot.expiring {
  background: #f59e0b;
}

.timeline-title {
  font-weight: 600;
  color: #0f172a;
}

.timeline-meta {
  font-size: 0.85rem;
  color: #475569;
  margin-top: 0.35rem;
}

.timeline-card .empty {
  color: #94a3b8;
  font-style: italic;
}

.support {
  background: linear-gradient(
    135deg,
    rgba(37, 99, 235, 0.12),
    rgba(56, 189, 248, 0.12)
  );
  border-radius: 24px;
  padding: clamp(2rem, 4vw, 2.75rem);
  display: flex;
  flex-wrap: wrap;
  gap: 1.5rem;
  align-items: center;
  justify-content: space-between;
  border: 1px solid rgba(37, 99, 235, 0.2);
}

.support__content h2 {
  font-size: clamp(1.6rem, 3vw, 2rem);
  margin-bottom: 0.75rem;
}

.support__content p {
  max-width: 42ch;
  color: #1e3a8a;
}

.support__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.75rem;
}

@media (max-width: 768px) {
  .hero__stats {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  }

  .timeline-card li {
    grid-template-columns: 1fr;
  }

  .dot {
    display: none;
  }
}
</style>
