<template>
  <section
    class="p-6 h-full flex items-center justify-center text-center text-slate-600"
  >
    <div class="max-w-md space-y-4">
      <div>
        <h1 class="text-xl font-semibold text-slate-900">Swagger API docs</h1>
        <!-- <p class="text-sm text-slate-500 mt-1">
          Swagger UI forbids embedding because the backend sets
          <code>X-Frame-Options: deny</code>. Use the button below to open it in
          a new tab.
        </p> -->
      </div>

      <button
        type="button"
        class="inline-flex items-center justify-center gap-2 w-full px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-700 rounded-lg shadow-sm transition-colors"
        @click="openInNewTab"
      >
        <svg
          xmlns="http://www.w3.org/2000/svg"
          class="h-4 w-4"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          stroke-linejoin="round"
        >
          <path d="M8 8h8v8" />
          <path d="M16 8l-8 8" />
        </svg>
        Open Swagger UI
      </button>

      <p class="text-xs text-slate-500">
        URL:
        <a
          class="text-brand-600 hover:text-brand-700 underline"
          :href="swaggerUrl"
          target="_blank"
          rel="noopener"
        >
          {{ swaggerUrl }}
        </a>
      </p>
    </div>
  </section>
</template>

<script setup>
import { computed, onMounted } from "vue";
import { API_CONFIG } from "@/config/api";

const swaggerUrl = computed(() => {
  const base =
    API_CONFIG.BASE_URL ||
    (typeof window !== "undefined" ? window.location.origin : "");
  try {
    return new URL("/swagger-ui/index.html", base).toString();
  } catch (err) {
    console.warn("Falling back to relative Swagger path", err);
    return "/swagger-ui/index.html";
  }
});

const openInNewTab = () => {
  if (typeof window === "undefined") return;
  window.open(swaggerUrl.value, "_blank", "noopener");
};

onMounted(() => {
  // try to be helpful by opening automatically the first time
  openInNewTab();
});
</script>
