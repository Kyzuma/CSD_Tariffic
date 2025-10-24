<template>
  <div class="page">
    <section class="header">
      <div>
        <span class="badge">Contact</span>
        <h1>We're here to help you operationalise trade policy</h1>
        <p>
          Whether you need onboarding assistance, bespoke analysis, or
          governance support, the TARIFF team will connect you with the right
          specialist.
        </p>
      </div>
      <div class="card">
        <h2>Office hours</h2>
        <p>Monday – Friday, 08:00 to 18:00 GMT</p>
        <p class="note">Emergency escalations monitored around the clock.</p>
      </div>
    </section>

    <section class="channels">
      <article>
        <h3>Email</h3>
        <p>Route structured questions and documentation to our shared inbox.</p>
        <a class="link" href="mailto:tariff-support@example.com"
          >tariff-support@example.com</a
        >
      </article>
      <article>
        <h3>Advisory workshop</h3>
        <p>
          Book a guided session to map your import exposure and prioritise
          actions.
        </p>
        <a
          class="link"
          href="https://cal.example.com/tariff"
          target="_blank"
          rel="noreferrer"
          >Schedule time</a
        >
      </article>
      <article>
        <h3>Knowledge base</h3>
        <p>Browse implementation playbooks, API docs, and release notes.</p>
        <RouterLink class="link" to="/Tariffs"
          >Jump to documentation</RouterLink
        >
      </article>
    </section>

    <section class="form">
      <div>
        <h2>Send a quick brief</h2>
        <p>
          Share the trade lane, HS scope, and desired outcome. We'll reply
          within one business day.
        </p>
      </div>
      <form @submit.prevent="submit">
        <label>
          Name
          <input
            v-model="form.name"
            type="text"
            required
            placeholder="Ada Lovelace"
          />
        </label>
        <label>
          Work email
          <input
            v-model="form.email"
            type="email"
            required
            placeholder="ada@company.com"
          />
        </label>
        <label>
          Topic
          <select v-model="form.topic" required>
            <option disabled value="">Select a topic</option>
            <option>Onboarding & training</option>
            <option>Tariff dispute</option>
            <option>Scenario modelling</option>
            <option>Data integration</option>
          </select>
        </label>
        <label>
          Summary
          <textarea
            v-model="form.summary"
            rows="4"
            required
            placeholder="Outline the trade lane, the issue you're tackling, and any deadlines."
          ></textarea>
        </label>
        <button type="submit" class="submit">Submit request</button>
        <p v-if="submitted" class="confirmation">
          Thanks! We'll review and respond shortly.
        </p>
      </form>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue";
import { RouterLink } from "vue-router";
import { showMessage } from "@/lib/snackbar";

const form = reactive({
  name: "",
  email: "",
  topic: "",
  summary: "",
});

const submitted = ref(false);

const submit = () => {
  submitted.value = true;
  showMessage("success", "We'll reach out soon.");
  form.name = "";
  form.email = "";
  form.topic = "";
  form.summary = "";
};
</script>

<style scoped>
.page {
  display: flex;
  flex-direction: column;
  gap: clamp(2.5rem, 4vw, 3.5rem);
  padding: clamp(1.5rem, 4vw, 2.5rem);
  color: #0f172a;
}

.header {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: clamp(1.5rem, 4vw, 2.5rem);
  align-items: start;
}

.badge {
  display: inline-flex;
  padding: 0.35rem 0.75rem;
  border-radius: 999px;
  background: rgba(59, 130, 246, 0.12);
  color: #1d4ed8;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  font-size: 0.75rem;
}

.header h1 {
  font-size: clamp(2rem, 3.4vw, 2.6rem);
  margin: 1rem 0;
}

.header p {
  color: #334155;
  line-height: 1.65;
  max-width: 60ch;
}

.card {
  background: linear-gradient(
    160deg,
    rgba(15, 23, 42, 0.92),
    rgba(30, 64, 175, 0.85)
  );
  color: #f8fafc;
  border-radius: 22px;
  padding: 1.75rem;
  box-shadow: 0 18px 36px rgba(15, 23, 42, 0.25);
}

.card h2 {
  font-size: 1.3rem;
  margin-bottom: 0.75rem;
}

.card p {
  margin: 0.35rem 0;
}

.card .note {
  color: rgba(241, 245, 249, 0.7);
  font-size: 0.9rem;
}

.channels {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 1.25rem;
}

.channels article {
  background: #f8fafc;
  border-radius: 20px;
  padding: 1.5rem;
  border: 1px solid rgba(148, 163, 184, 0.25);
  box-shadow: 0 14px 32px rgba(15, 23, 42, 0.08);
}

.channels h3 {
  font-size: 1.1rem;
  margin-bottom: 0.5rem;
}

.channels p {
  color: #475569;
  margin-bottom: 0.75rem;
}

.link {
  font-weight: 600;
  color: #1d4ed8;
  text-decoration: none;
}

.link:hover {
  text-decoration: underline;
}

.form {
  background: linear-gradient(
    135deg,
    rgba(37, 99, 235, 0.1),
    rgba(56, 189, 248, 0.1)
  );
  border-radius: 24px;
  padding: clamp(2rem, 4vw, 2.75rem);
  display: grid;
  gap: 1.5rem;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  align-items: start;
}

.form h2 {
  font-size: clamp(1.6rem, 3vw, 2.1rem);
  margin-bottom: 0.75rem;
}

form {
  display: grid;
  gap: 1rem;
}

label {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  font-size: 0.9rem;
  font-weight: 600;
  color: #1e293b;
}

input,
select,
textarea {
  border-radius: 14px;
  border: 1px solid rgba(148, 163, 184, 0.6);
  padding: 0.65rem 0.85rem;
  font: inherit;
  color: inherit;
  background: #fff;
  transition:
    border 0.2s ease,
    box-shadow 0.2s ease;
}

input:focus,
select:focus,
textarea:focus {
  outline: none;
  border-color: #2563eb;
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.15);
}

textarea {
  resize: vertical;
}

.submit {
  justify-self: start;
  padding: 0.75rem 1.5rem;
  border-radius: 999px;
  background: #0f172a;
  color: #f8fafc;
  font-weight: 600;
  border: none;
  cursor: pointer;
  box-shadow: 0 16px 32px rgba(15, 23, 42, 0.18);
}

.submit:hover {
  transform: translateY(-2px);
}

.confirmation {
  font-size: 0.9rem;
  color: #1d4ed8;
}
</style>
