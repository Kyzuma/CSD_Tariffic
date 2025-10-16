<template>
  <header class="sticky top-0 z-40 bg-white/90 backdrop-blur border-b border-slate-200">
    <div class="mx-auto flex h-14 items-center gap-3 px-4">
      <!-- Left: sidebar toggle -->
      <button
        class="inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-600 hover:text-brand-700 hover:bg-brand-50 transition-colors"
        type="button" @click="$emit('toggle-sidebar')">
        <span class="sr-only">Toggle sidebar</span>
        <!-- Burger -->
        <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"
          stroke-width="2">
          <path stroke-linecap="round" stroke-linejoin="round" d="M4 6h16M4 12h16M4 18h16" />
        </svg>
      </button>

      <!-- Title (optional) -->
      <h1 class="text-sm font-semibold text-slate-800 hidden sm:block">
        Dashboard
      </h1>

      <div class="ml-auto flex items-center gap-3">
        <!-- If no JWT cookie: show Login button -->
        <template v-if="!isLoggedIn">
          <RouterLink to="/login"
            class="rounded-xl px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-700 transition-colors">
            Login
          </RouterLink>
        </template>

        <!-- Else: show profile -->
        <template v-else>
          <div class="relative" @mouseenter="showLogout = true" @mouseleave="showLogout = false">
            <RouterLink to="/profile"
              class="group flex items-center gap-3 rounded-xl px-2 py-1 transition-colors hover:bg-brand-50">
              <div class="h-8 w-8 rounded-full bg-brand-600 grid place-items-center text-white">
                <!-- replace with <img> for a real avatar -->
                <span class="text-xs font-bold">
                  {{ profileInitial }}
                </span>
              </div>
              <div class="hidden sm:block text-left">
                <div class="text-sm font-medium text-slate-800 leading-none">
                  {{ profileName }}
                </div>
                <div class="text-xs text-slate-500 leading-none mt-0.5">
                  {{ profileRole }}
                </div>
              </div>
            </RouterLink>

            <!-- Logout button that appears on hover -->
            <transition enter-active-class="transition ease-out duration-100"
              enter-from-class="transform opacity-0 scale-95" enter-to-class="transform opacity-100 scale-100"
              leave-active-class="transition ease-in duration-75" leave-from-class="transform opacity-100 scale-100"
              leave-to-class="transform opacity-0 scale-95">
              <div v-if="showLogout"
                class="absolute right-0 top-full mt-2 w-48 bg-white rounded-lg shadow-lg border border-slate-200 py-1 z-50">
                <button class="w-full text-left px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 transition-colors"
                  @click="handleLogout">
                  Logout
                </button>
              </div>
            </transition>
          </div>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { RouterLink } from "vue-router";
import { http } from "@/lib/http";

defineEmits(["toggle-sidebar"]);

const isLoggedIn = ref(false);
const profileName = ref("Guest");
const profileRole = ref("Guest");
const showLogout = ref(false);

/* ---------------- Helpers ---------------- */
function readMeFromStorage() {
  const raw = sessionStorage.getItem("me");
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    // Corrupted JSON; clear and treat as logged out
    sessionStorage.removeItem("me");
    return null;
  }
}

function applyMe(me) {
  if (!me) {
    isLoggedIn.value = false;
    profileName.value = "Guest";
    profileRole.value = "Guest";
    showLogout.value = false;
    return;
  }

  isLoggedIn.value = true;
  showLogout.value = true;

  profileName.value =
    me.name ||
    me.preferred_username ||
    me["cognito:username"] ||
    (me.email ? me.email.split("@")[0] : "User");

  const groups = Array.isArray(me["cognito:groups"]) ? me["cognito:groups"] : [];
  profileRole.value = groups[0] || "User";
}

function onStorage(e) {
  if (e.storageArea === sessionStorage && e.key === "me") {
    applyMe(readMeFromStorage());
  }
}

/* ---------------- Lifecycle ---------------- */
onMounted(() => {
  applyMe(readMeFromStorage());
  // Keep header in sync if another tab logs in/out
  window.addEventListener("storage", onStorage);
});

onBeforeUnmount(() => {
  window.removeEventListener("storage", onStorage);
});

/* ---------------- Computed ---------------- */
const profileInitial = computed(() =>
  (profileName.value || "G").charAt(0).toUpperCase()
);

/* ---------------- Actions ---------------- */
async function handleLogout() {
  try {
    // If your backend expects a POST to /auth/logout that clears the cookie
    await http.post("/auth/logout");
  } catch (error) {
    // It's okay if this fails; we'll still clear client state
    console.error("Logout failed (client will clear state anyway):", error);
  } finally {
    sessionStorage.removeItem("me");
    // Force a fresh app state (adjust path if you prefer a dedicated /login route)
    window.location.href = "/";
  }
}
</script>

