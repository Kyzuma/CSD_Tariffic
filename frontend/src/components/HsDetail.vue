<template>
  <section class="p-6">
    <div class="mb-6">
      <RouterLink
        to="/hs"
        class="text-sm text-slate-600 hover:text-slate-900 mb-2 inline-block"
      >
        ← Back to HS Codes
      </RouterLink>
      <h1 class="text-2xl font-bold text-slate-900">HS Code Detail</h1>
      <p class="text-slate-500">Viewing {{ level }}: {{ code }}</p>
    </div>

    <div class="rounded-2xl border border-slate-200 bg-white p-6">
      <p class="text-slate-600">Detail view for {{ level }} {{ code }}</p>
      <!-- Add your detail content here -->
    </div>
  </section>
</template>

<script setup>
import { computed } from "vue";
import { useRoute, RouterLink } from "vue-router";

const route = useRoute();
const code = computed(() => route.params.code);
const level = computed(() => route.name?.replace("hs-", "") || "item");
</script>
