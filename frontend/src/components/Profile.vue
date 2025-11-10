<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-slate-900">Profile</h1>
      <p class="text-slate-500">Manage your personal info and security.</p>
    </div>

    <!-- Tabs -->
    <div class="mb-4 flex gap-2 border-b border-slate-200">
      <button
        v-for="t in tabs"
        :key="t.key"
        class="px-4 py-2 text-sm font-medium rounded-t-lg transition-colors"
        :class="
          tab === t.key
            ? 'bg-brand-50 text-brand-800 border border-b-transparent border-slate-200'
            : 'text-slate-600 hover:bg-slate-50'
        "
        type="button"
        @click="tab = t.key"
      >
        {{ t.label }}
      </button>
    </div>

    <!-- Content -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Main panel -->
      <div class="lg:col-span-2 space-y-6">
        <!-- Profile Info -->
        <div
          v-show="tab === 'profile'"
          class="rounded-2xl border border-slate-200 bg-white p-4"
        >
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Basic Information
          </h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="block text-xs font-semibold text-slate-600 mb-1"
                >First name</label
              >
              <input
                v-model.trim="form.givenName"
                type="text"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                placeholder="Jane"
              />
            </div>
            <div>
              <label class="block text-xs font-semibold text-slate-600 mb-1"
                >Last name</label
              >
              <input
                v-model.trim="form.familyName"
                type="text"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                placeholder="Doe"
              />
            </div>

            <div>
              <label class="block text-xs font-semibold text-slate-600 mb-1"
                >Username</label
              >
              <input
                v-model.trim="form.username"
                type="text"
                disabled
                class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
              />
            </div>
            <div>
              <label class="block text-xs font-semibold text-slate-600 mb-1"
                >Email (login)</label
              >
              <input
                v-model="form.email"
                type="email"
                disabled
                class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
              />
            </div>

            <div class="md:col-span-2">
              <label class="block text-xs font-semibold text-slate-600 mb-1"
                >Phone</label
              >
              <input
                v-model.trim="form.phone"
                type="tel"
                disabled
                class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
                placeholder="+65 9123 4567"
              />
              <p class="mt-1 text-xs text-slate-500">
                Contact support if you need to change email/phone.
              </p>
            </div>
          </div>

          <div class="mt-4 flex flex-col gap-2">
            <div
              v-if="profileMsg"
              class="text-xs text-emerald-700 bg-emerald-50 border border-emerald-200 rounded-lg px-3 py-2"
            >
              {{ profileMsg }}
            </div>
            <div
              v-if="profileErr"
              class="text-xs text-red-700 bg-red-50 border border-red-200 rounded-lg px-3 py-2"
            >
              {{ profileErr }}
            </div>

            <div class="flex gap-2">
              <button
                class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400 disabled:opacity-60"
                type="button"
                :disabled="savingProfile"
                @click="saveProfile"
              >
                {{ savingProfile ? "Saving…" : "Save changes" }}
              </button>
              <button
                class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50"
                type="button"
                :disabled="savingProfile"
                @click="resetProfile"
              >
                Reset
              </button>
            </div>
          </div>
        </div>

        <!-- Security -->
        <div
          v-show="tab === 'security'"
          class="rounded-2xl border border-slate-200 bg-white p-4 space-y-6"
        >
          <div>
            <h2 class="mb-2 text-sm font-semibold text-slate-700">
              Change Password
            </h2>
            <div class="grid grid-cols-1 gap-4 md:grid-cols-3">
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Current password</label
                >
                <div class="relative">
                  <input
                    v-model="security.currentPassword"
                    :type="showCurrentPwd ? 'text' : 'password'"
                    class="w-full rounded-xl border border-slate-300 px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                  />
                  <button
                    type="button"
                    class="absolute right-2 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showCurrentPwd = !showCurrentPwd"
                  >
                    <!-- eye -->
                    <svg
                      v-if="!showCurrentPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <!-- eye-off -->
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >New password</label
                >
                <div class="relative">
                  <input
                    v-model="security.newPassword"
                    :type="showNewPwd ? 'text' : 'password'"
                    class="w-full rounded-xl border border-slate-300 px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                  />
                  <button
                    type="button"
                    class="absolute right-2 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showNewPwd = !showNewPwd"
                  >
                    <svg
                      v-if="!showNewPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>

              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Confirm new password</label
                >
                <div class="relative">
                  <input
                    v-model="security.confirmPassword"
                    :type="showConfirmPwd ? 'text' : 'password'"
                    class="w-full rounded-xl border border-slate-300 px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                  />
                  <button
                    type="button"
                    class="absolute right-2 top-1/2 -translate-y-1/2 p-1 text-slate-500 hover:text-slate-700"
                    aria-label="Toggle password visibility"
                    @click="showConfirmPwd = !showConfirmPwd"
                  >
                    <svg
                      v-if="!showConfirmPwd"
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M2.036 12.322a1.012 1.012 0 010-.644C3.423 7.51 7.36 5 12 5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644C20.577 16.49 16.64 19 12 19c-4.64 0-8.577-2.51-9.964-6.678z"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                    </svg>
                    <svg
                      v-else
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      stroke-width="1.5"
                    >
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M3 3l18 18"
                      />
                      <path
                        stroke-linecap="round"
                        stroke-linejoin="round"
                        d="M10.584 10.587A3 3 0 0013.414 13.41M9.88 4.64A9.53 9.53 0 0112 4.5c4.64 0 8.577 2.51 9.964 6.678.07.207.07.435 0 .644a11.79 11.79 0 01-3.052 4.44M6.62 6.62C4.9 7.66 3.57 9.14 2.036 11.678a1.01 1.01 0 000 .644A11.79 11.79 0 005.55 16.76M9.88 19.36A9.53 9.53 0 0012 19.5c.996 0 1.958-.124 2.87-.358"
                      />
                    </svg>
                  </button>
                </div>
              </div>
            </div>

            <div class="mt-3">
              <button
                class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
                type="button"
                @click="changePassword"
              >
                Update password
              </button>
              <p v-if="passwordError" class="mt-2 text-xs text-red-600">
                {{ passwordError }}
              </p>
              <p v-if="passwordMsg" class="mt-2 text-xs text-emerald-700">
                {{ passwordMsg }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- Side panel -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="text-sm font-semibold text-slate-900">
              {{ fullNameComputed || "Your name" }}
            </div>
            <div class="text-xs text-slate-500">
              @{{ form.username || "username" }}
            </div>

            <div class="mt-3 border-t border-slate-200 pt-3 space-y-1">
              <div class="text-xs text-slate-600">
                Email:
                <span class="font-medium text-slate-800">{{ form.email }}</span>
              </div>
              <div class="text-xs text-slate-600">
                Phone:
                <span class="font-medium text-slate-800">{{
                  form.phone || "—"
                }}</span>
              </div>
            </div>
          </div>

          <button
            class="w-full rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
            type="button"
            @click="saveAll"
          >
            Save All
          </button>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, onMounted } from "vue";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";

/** Tabs */
const tabs = [
  { key: "profile", label: "Profile" },
  { key: "security", label: "Security" },
];
const tab = ref("profile");

/** Profile form (only given/family editable) */
const form = reactive({
  givenName: "",
  familyName: "",
  username: "",
  email: "",
  phone: "",
});

/** Security form */
const security = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: "",
});
const passwordError = ref("");
const passwordMsg = ref("");

/** Eye toggles */
const showCurrentPwd = ref(false);
const showNewPwd = ref(false);
const showConfirmPwd = ref(false);

/** Derived */
const fullNameComputed = computed(() => {
  const f = form.givenName?.trim();
  const l = form.familyName?.trim();
  return [f, l].filter(Boolean).join(" ");
});

/** Feedback */
const profileMsg = ref("");
const profileErr = ref("");
const savingProfile = ref(false);

/** Load profile from /auth/me */
async function loadProfile() {
  try {
    const { data } = await http.get(`${API_CONFIG.ENDPOINTS.AUTH}/me`);
    form.email = data.email || "";
    form.username =
      data["cognito:username"] || data.preferred_username || data.email || "";
    form.phone = data.phone_number || "";
    form.givenName = data.given_name || "";
    form.familyName = data.family_name || "";
  } catch (err) {
    const parsed = parseHttpError(err);
    profileErr.value = parsed.message;
  }
}
onMounted(loadProfile);

/** Save given_name & family_name via PUT /auth/profile */
async function saveProfile() {
  profileMsg.value = "";
  profileErr.value = "";
  savingProfile.value = true;
  try {
    await http.put(`${API_CONFIG.ENDPOINTS.AUTH}/profile`, {
      givenName: form.givenName || "",
      familyName: form.familyName || "",
    });
    profileMsg.value = "Profile updated.";
  } catch (err) {
    profileErr.value = parseHttpError(err).message;
  } finally {
    savingProfile.value = false;
  }
}

/** Reset names to server values */
async function resetProfile() {
  profileMsg.value = "";
  profileErr.value = "";
  await loadProfile();
}

/** Change password via PUT /auth/password */
async function changePassword() {
  passwordError.value = "";
  passwordMsg.value = "";

  if (
    !security.currentPassword ||
    !security.newPassword ||
    !security.confirmPassword
  ) {
    passwordError.value = "Please fill out all password fields.";
    return;
  }
  if (security.newPassword !== security.confirmPassword) {
    passwordError.value = "New passwords do not match.";
    return;
  }

  try {
    await http.put(`${API_CONFIG.ENDPOINTS.AUTH}/password`, {
      currentPassword: security.currentPassword,
      newPassword: security.newPassword,
    });
    passwordMsg.value = "Password changed.";
    security.currentPassword = "";
    security.newPassword = "";
    security.confirmPassword = "";
  } catch (err) {
    passwordError.value = parseHttpError(err).message;
  }
}

/** Save All currently just saves names */
function saveAll() {
  saveProfile();
}
</script>
