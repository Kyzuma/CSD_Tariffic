<template>
  <header class="sticky top-0 z-40 bg-white/90 backdrop-blur border-b border-slate-200">
    <div class="mx-auto flex h-14 items-center gap-3 px-4">
      <!-- Left: sidebar toggle -->
      <button
        class="inline-flex h-9 w-9 items-center justify-center rounded-lg
               text-slate-600 hover:text-brand-700 hover:bg-brand-50 transition-colors"
        @click="$emit('toggle-sidebar')"
        type="button"
      >
        <span class="sr-only">Toggle sidebar</span>
        <!-- Burger -->
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none"
             viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
          <path stroke-linecap="round" stroke-linejoin="round"
                d="M4 6h16M4 12h16M4 18h16"/>
        </svg>
      </button>

      <!-- Title (optional) -->
      <h1 class="text-sm font-semibold text-slate-800 hidden sm:block">
        Dashboard
      </h1>

      <div class="ml-auto flex items-center gap-3">
        <!-- Profile: link to /profile -->
        <RouterLink
          to="/profile"
          class="group flex items-center gap-3 rounded-xl px-2 py-1 transition-colors hover:bg-brand-50"
        >
          <div class="h-8 w-8 rounded-full bg-brand-600 grid place-items-center text-white">
            <!-- replace with <img> for a real avatar -->
            <span class="text-xs font-bold">P</span>
          </div>
          <div class="hidden sm:block text-left">
            <div class="text-sm font-medium text-slate-800 leading-none">{{ profileName }}</div>
            <div class="text-xs text-slate-500 leading-none mt-0.5">{{ profileRole }}</div>
          </div>
        </RouterLink>
      </div>
    </div>
  </header>
</template>

<script setup>
import { RouterLink } from 'vue-router'

const props = defineProps({
  profileName: { type: String, default: 'Jane Doe' },
  profileRole: { type: String, default: 'Administrator' },
})

defineEmits(['toggle-sidebar'])
</script>
