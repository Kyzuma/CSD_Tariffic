<template>
  <div class="page">
    <section class="intro">
      <div class="intro__content">
        <span class="badge">About Trade Term Studio</span>
        <h1>A governance cockpit for international duties</h1>
        <p>
          Trade Term Studio unifies regulatory research, operational workflows,
          and documentation into a single decision layer. Teams use it to
          understand exposure, simulate changes, and coordinate actions when
          policies shift.
        </p>
      </div>
      <div class="intro__illustration" aria-hidden="true">
        <div class="globe"></div>
        <div class="orbit orbit--one"></div>
        <div class="orbit orbit--two"></div>
      </div>
    </section>

    <section class="pillars">
      <h2>What the platform delivers</h2>
      <div class="pillar-grid">
        <article class="pillar">
          <h3>Clarity</h3>
          <p>
            Harmonized HS data, trade term history, and agreement metadata stitched
            together to give a single source of truth across regions.
          </p>
        </article>
        <article class="pillar">
          <h3>Confidence</h3>
          <p>
            Automated calculators, scenario planning, and alerts that surface
            when duties are about to change or thresholds are breached.
          </p>
        </article>
        <article class="pillar">
          <h3>Control</h3>
          <p>
            Approval workflows, audit packs, and integrations that keep
            compliance, logistics, and finance teams in lockstep.
          </p>
        </article>
      </div>
    </section>

    <section class="timeline">
      <h2>Context flow baked into the product</h2>
      <ol>
        <li>
          <span class="step">1</span>
          <div>
            <h3>Capture</h3>
            <p>
              Import agreements, HS references, exemptions, and supporting
              documents.
            </p>
          </div>
        </li>
        <li>
          <span class="step">2</span>
          <div>
            <h3>Compute</h3>
            <p>
              Apply trade term rules, preferential rates, and surcharges per
              corridor.
            </p>
          </div>
        </li>
        <li>
          <span class="step">3</span>
          <div>
            <h3>Communicate</h3>
            <p>Generate insights, comparisons, and playbooks for action.</p>
          </div>
        </li>
      </ol>
    </section>

    <section class="modules">
      <h2>Core modules</h2>
      <div class="module-grid">
        <article>
          <h3>Trade term intelligence</h3>
          <p>
            Real-time tracking of rates, expiries, and renegotiation cycles.
          </p>
        </article>
        <article>
          <h3>Scenario studio</h3>
          <p>
            Model landed cost sensitivities and what-if pathways with pinned
            assumptions.
          </p>
        </article>
        <article>
          <h3>Agreement navigator</h3>
          <p>
            Search trade deals by HS taxonomy, country pairings, and review
            stage.
          </p>
        </article>
        <article>
          <h3>Control tower</h3>
          <p>
            Push outcomes to downstream systems and build dashboards tailored to
            leadership.
          </p>
        </article>
      </div>
    </section>

    <section class="cta">
      <div>
        <h2>See how Trade Term Studio supports your mandate</h2>
        <p>
          Take a guided tour or jump directly into a live trade term assessment.
        </p>
      </div>
        <RouterLink class="cta-button" to="/trade-term-calculation"
        >Launch the calculator</RouterLink
      >
    </section>
  </div>
</template>

<script setup>
import { RouterLink } from "vue-router";
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: clamp(2.5rem, 4vw, 3.5rem);
  padding: clamp(1.5rem, 4vw, 2.5rem);
  color: #0f172a;
}

.intro {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: clamp(2rem, 5vw, 3rem);
  background:
    radial-gradient(
      circle at top left,
      rgba(37, 99, 235, 0.12),
      transparent 60%
    ),
    #f8fafc;
  border-radius: 28px;
  padding: clamp(2rem, 4vw, 3rem);
  align-items: center;
}

.badge {
  display: inline-flex;
  padding: 0.35rem 0.75rem;
  border-radius: 999px;
  background: rgba(37, 99, 235, 0.12);
  color: #1d4ed8;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-size: 0.75rem;
}

.intro h1 {
  font-size: clamp(2rem, 3.8vw, 2.8rem);
  margin: 1rem 0;
  line-height: 1.15;
}

.intro p {
  color: #334155;
  line-height: 1.7;
  max-width: 60ch;
}

.intro__illustration {
  position: relative;
  min-height: 240px;
}

.globe {
  width: min(240px, 60%);
  aspect-ratio: 1;
  background: radial-gradient(circle at 30% 30%, #38bdf8, #1e3a8a);
  border-radius: 50%;
  margin: auto;
  box-shadow: 0 18px 30px rgba(15, 23, 42, 0.15);
}

.orbit {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 1px dashed rgba(30, 64, 175, 0.35);
}

.orbit--one {
  transform: scale(1.35);
}

.orbit--two {
  transform: scale(1.65);
  border-style: solid;
  border-color: rgba(56, 189, 248, 0.3);
}

.pillars h2,
.timeline h2,
.modules h2 {
  font-size: clamp(1.75rem, 3vw, 2.25rem);
  margin-bottom: 1.5rem;
}

.pillar-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}

.pillar {
  background: #eef2ff;
  border-radius: 22px;
  padding: 1.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  border: 1px solid rgba(79, 70, 229, 0.12);
}

.pillar h3 {
  font-size: 1.25rem;
  color: #4338ca;
}

.pillar p {
  color: #312e81;
  line-height: 1.6;
}

.timeline ol {
  list-style: none;
  padding: 0;
  margin: 0;
  display: grid;
  gap: 1.25rem;
}

.timeline li {
  display: flex;
  gap: 1rem;
  align-items: flex-start;
  background: #f8fafc;
  border-radius: 20px;
  padding: 1.25rem 1.5rem;
  border: 1px solid rgba(148, 163, 184, 0.2);
}

.timeline .step {
  height: 2.5rem;
  width: 2.5rem;
  border-radius: 50%;
  background: #38bdf8;
  color: #0f172a;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.modules .module-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1rem;
}

.modules article {
  background: linear-gradient(
    140deg,
    rgba(59, 130, 246, 0.18),
    rgba(37, 99, 235, 0.08)
  );
  border-radius: 18px;
  padding: 1.4rem;
  border: 1px solid rgba(30, 64, 175, 0.1);
}

.modules h3 {
  font-size: 1.1rem;
  margin-bottom: 0.6rem;
}

.modules p {
  color: #1e3a8a;
  line-height: 1.55;
}

.cta {
  background: #0f172a;
  color: #f8fafc;
  border-radius: 24px;
  padding: clamp(2rem, 4vw, 2.75rem);
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
}

.cta h2 {
  font-size: clamp(1.8rem, 3vw, 2.3rem);
  margin-bottom: 0.5rem;
}

.cta p {
  color: rgba(148, 163, 184, 0.85);
  max-width: 40ch;
}

.cta-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.75rem 1.5rem;
  background: #38bdf8;
  color: #0f172a;
  border-radius: 999px;
  font-weight: 600;
  text-decoration: none;
  box-shadow: 0 16px 32px rgba(56, 189, 248, 0.25);
}

.cta-button:hover {
  transform: translateY(-2px);
}

@media (max-width: 768px) {
  .timeline li {
    flex-direction: column;
  }
}
</style>
