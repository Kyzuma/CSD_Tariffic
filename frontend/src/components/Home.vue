<!-- src/views/Home.vue -->
<template>
  <section class="p-8">
    <div class="max-w-3xl mx-auto text-center">
      <h1 class="text-4xl font-bold text-slate-900 mb-4">
        Welcome to Your App
      </h1>
      <p class="text-slate-600 mb-8">
        This is the home page. From here you can navigate to your admin
        dashboard, manage users, or explore other features.
      </p>

      <div class="flex justify-center gap-4">
        <div class="space-y-2 p-4">
  <div class="p-3 text-white rounded bg-primary">bg-primary (bb67ff)</div>
  <div class="p-3 text-white rounded bg-slate-500">bg-slate-500 (bb67ff)</div>
  <div class="p-3 text-white rounded bg-brand-700">bg-brand-700</div>
  <div class="p-3 rounded bg-background text-header">bg-background / text-header</div>
</div>
      </div>
    </div>
  </section>
</template>

<script setup>
// No special logic needed yet
</script>

<style scoped>
/* You can add custom styles if needed */
</style>
