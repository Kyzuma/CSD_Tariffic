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
        <!-- If no JWT cookie: show Login button -->
        <template v-if="!isLoggedIn">
          <RouterLink
            to="/login"
            class="rounded-xl px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-700 transition-colors"
          >
            Login
          </RouterLink>
        </template>

        <!-- Else: show profile -->
        <template v-else>
          <RouterLink
            to="/profile"
            class="group flex items-center gap-3 rounded-xl px-2 py-1 transition-colors hover:bg-brand-50"
          >
            <div class="h-8 w-8 rounded-full bg-brand-600 grid place-items-center text-white">
              <!-- replace with <img> for a real avatar -->
              <span class="text-xs font-bold">
                {{ profileInitial }}
              </span>
            </div>
            <div class="hidden sm:block text-left">
              <div class="text-sm font-medium text-slate-800 leading-none">{{ profileName }}</div>
              <div class="text-xs text-slate-500 leading-none mt-0.5">{{ profileRole }}</div>
            </div>
          </RouterLink>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { RouterLink } from 'vue-router'

const props = defineProps({
  profileName: { type: String, default: 'Jane Doe' },
  profileRole: { type: String, default: 'Administrator' },
})

defineEmits(['toggle-sidebar'])

const isLoggedIn = ref(false)

// placeholder for JWT cookie check
onMounted(() => {
  // TODO: Replace this with real cookie check logic
  // e.g., isLoggedIn.value = !!getCookie('jwt')
  isLoggedIn.value = false
})

const profileInitial = computed(() => props.profileName.charAt(0).toUpperCase())
</script>
