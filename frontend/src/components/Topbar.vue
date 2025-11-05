<template>
  <header
    class="sticky top-0 z-30 bg-white/90 backdrop-blur border-b border-slate-200"
  >
    <div class="mx-auto flex h-14 items-center gap-3 px-4">
      <!-- Left: sidebar toggle -->
      <button
        class="inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-600 hover:text-brand-700 hover:bg-brand-50 transition-colors shrink-0"
        type="button"
        @click="$emit('toggle-sidebar')"
      >
        <span class="sr-only">Toggle sidebar</span>
        <svg
          xmlns="http://www.w3.org/2000/svg"
          class="h-5 w-5"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
          stroke-width="2"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            d="M4 6h16M4 12h16M4 18h16"
          />
        </svg>
      </button>

      <!-- Title (optional) -->
      <h1 class="text-sm font-semibold text-slate-800 hidden sm:block truncate">
        {{ pageTitle }}
      </h1>

      <div class="ml-auto flex items-center gap-2 sm:gap-3 min-w-0">
        <!-- If no JWT cookie: show Login button -->
        <template v-if="!isLoggedIn">
          <RouterLink
            to="/login"
            class="rounded-xl px-3 sm:px-4 py-2 text-sm font-medium text-white bg-brand-600 hover:bg-brand-700 transition-colors whitespace-nowrap"
          >
            Login
          </RouterLink>
        </template>

        <!-- Else: show profile -->
        <template v-else>
          <div
            class="relative min-w-0"
            @mouseenter="showLogout = true"
            @mouseleave="showLogout = false"
          >
            <RouterLink
              to="/profile"
              class="group flex items-center gap-2 sm:gap-3 rounded-xl px-2 py-1 transition-colors hover:bg-brand-50 min-w-0"
            >
              <div
                class="h-8 w-8 rounded-full bg-brand-600 grid place-items-center text-white shrink-0"
              >
                <span class="text-xs font-bold">
                  {{ profileInitial }}
                </span>
              </div>
              <div class="hidden sm:block text-left min-w-0">
                <div
                  class="text-sm font-medium text-slate-800 leading-none truncate"
                >
                  {{ profileName }}
                </div>
                <div
                  class="text-xs text-slate-500 leading-none mt-0.5 truncate"
                >
                  {{ profileRole }}
                </div>
              </div>
            </RouterLink>

            <!-- Logout button that appears on hover (desktop) or tap (mobile) -->
            <transition
              enter-active-class="transition ease-out duration-100"
              enter-from-class="transform opacity-0 scale-95"
              enter-to-class="transform opacity-100 scale-100"
              leave-active-class="transition ease-in duration-75"
              leave-from-class="transform opacity-100 scale-100"
              leave-to-class="transform opacity-0 scale-95"
            >
              <div
                v-if="showLogout"
                class="absolute right-0 top-full mt-2 w-48 bg-white rounded-lg shadow-lg border border-slate-200 py-1 z-50"
              >
                <button
                  class="w-full text-left px-4 py-2 text-sm text-slate-700 hover:bg-slate-50 transition-colors flex items-center gap-2"
                  @click="handleLogout"
                >
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    class="h-4 w-4"
                    fill="none"
                    viewBox="0 0 24 24"
                    stroke="currentColor"
                    stroke-width="2"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"
                    />
                  </svg>
                  Logout
                </button>
              </div>
            </transition>
          </div>

          <!-- Mobile: logout button as separate icon -->
          <button
            class="sm:hidden inline-flex h-9 w-9 items-center justify-center rounded-lg text-slate-600 hover:text-brand-700 hover:bg-brand-50 transition-colors shrink-0"
            @click="handleLogout"
          >
            <span class="sr-only">Logout</span>
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="h-5 w-5"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              stroke-width="2"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="M17 16l4-4m0 0l-4-4m4 4H7m6 4v1a3 3 0 01-3 3H6a3 3 0 01-3-3V7a3 3 0 013-3h4a3 3 0 013 3v1"
              />
            </svg>
          </button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from "vue";
import { useRouter, useRoute, RouterLink } from "vue-router";
import { http } from "@/lib/http";
import { API_CONFIG } from "@/config/api";
import { useAuthStore } from "@/stores/auth";

defineEmits(["toggle-sidebar"]);

const isLoggedIn = ref(false);
const profileName = ref("Guest");
const profileRole = ref("Guest");
const showLogout = ref(false);
const router = useRouter();
const route = useRoute();

const auth = useAuthStore();

const pageTitle = computed(
  () => route.meta?.pageTitle || route.name || "Dashboard",
);

// react to reactive auth.me - watch the ref directly from the store
watch(
  () => auth.me,
  (val) => applyMe(val),
  { immediate: true, deep: false },
);
/* ---------------- Helpers ---------------- */
function applyMe(me) {
  // console.log("[Topbar] applyMe called with:", me);
  if (!me) {
    isLoggedIn.value = false;
    profileName.value = "Guest";
    profileRole.value = "Guest";
    showLogout.value = false;
    return;
  }

  isLoggedIn.value = true;
  // console.log("User info:", me);
  const fullName = [me?.given_name, me?.family_name]
    .filter(Boolean)
    .join(" ")
    .trim();

  profileName.value =
    (fullName && fullName !== "" ? fullName : null) ||
    me?.name ||
    (me?.email ? me.email.split("@")[0] : "User");

  const groups = Array.isArray(me["cognito:groups"])
    ? me["cognito:groups"]
    : [];
  profileRole.value = groups[0] || "User";
}

/* ---------------- Lifecycle ---------------- */
onMounted(() => {
  // console.log("[Topbar] Mounted, calling fetchAndSetMe");
  // try to refresh claims from server on mount
  auth.fetchAndSetMe();
});

onBeforeUnmount(() => {});

/* ---------------- Computed ---------------- */
const profileInitial = computed(() =>
  (profileName.value || "G").charAt(0).toUpperCase(),
);

/* ---------------- Actions ---------------- */
async function handleLogout() {
  try {
  await http.post(`${API_CONFIG.ENDPOINTS.AUTH}/logout`);
  } catch (error) {
    console.error("Logout failed (client will clear state anyway):", error);
  } finally {
    auth.setMe(null);
    router.push("/");
  }
}
</script>
