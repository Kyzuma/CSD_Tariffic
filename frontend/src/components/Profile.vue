<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-slate-900">Profile</h1>
      <p class="text-slate-500">
        Manage your personal info, security and connected accounts.
      </p>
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

          <div class="grid grid-cols-1 gap-4 md:grid-cols-3 items-start">
            <!-- Avatar -->
            <div class="md:col-span-1">
              <div class="flex items-center gap-4">
                <img
                  :src="avatarPreview || placeholderAvatar"
                  alt="Avatar"
                  class="h-16 w-16 rounded-full object-cover border border-slate-200"
                />
                <div class="space-x-2">
                  <label
                    class="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50 cursor-pointer"
                  >
                    <input
                      type="file"
                      accept="image/*"
                      class="hidden"
                      @change="onAvatarChange"
                    />
                    <span>Upload</span>
                  </label>
                  <button
                    class="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
                    type="button"
                    @click="removeAvatar"
                  >
                    Remove
                  </button>
                </div>
              </div>
              <p class="mt-2 text-xs text-slate-500">
                JPG or PNG, max ~2MB recommended.
              </p>
            </div>

            <!-- Fields -->
            <div class="md:col-span-2 grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Full name</label
                >
                <input
                  v-model.trim="form.fullName"
                  type="text"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                  placeholder="Jane Doe"
                />
              </div>
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Username</label
                >
                <input
                  v-model.trim="form.username"
                  type="text"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                  placeholder="janedoe"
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
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Phone</label
                >
                <input
                  v-model.trim="form.phone"
                  type="tel"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                  placeholder="+65 9123 4567"
                />
              </div>
            </div>
          </div>

          <div class="mt-4 flex gap-2">
            <button
              class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
              type="button"
              @click="saveProfile"
            >
              Save changes
            </button>
            <button
              class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50"
              type="button"
              @click="resetProfile"
            >
              Reset
            </button>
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
                <input
                  v-model="security.currentPassword"
                  type="password"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                />
              </div>
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >New password</label
                >
                <input
                  v-model="security.newPassword"
                  type="password"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                />
              </div>
              <div>
                <label class="block text-xs font-semibold text-slate-600 mb-1"
                  >Confirm new password</label
                >
                <input
                  v-model="security.confirmPassword"
                  type="password"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                />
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
              <p v-if="passwordError" class="mt-2 text-xs text-warning">
                {{ passwordError }}
              </p>
            </div>
          </div>

          <div class="border-t border-slate-200 pt-4">
            <h2 class="mb-2 text-sm font-semibold text-slate-700">
              Two-Factor Authentication (2FA)
            </h2>
            <div
              class="flex items-center justify-between rounded-xl border border-slate-200 p-3"
            >
              <p class="text-sm text-slate-600">
                Add an extra layer of security to your account.
              </p>
              <!-- toggle -->
              <button
                type="button"
                class="relative inline-flex h-6 w-11 items-center rounded-full transition-colors"
                :class="security.twoFA ? 'bg-brand-600' : 'bg-slate-300'"
                @click="security.twoFA = !security.twoFA"
              >
                <span
                  class="inline-block h-5 w-5 transform rounded-full bg-white transition-transform"
                  :class="security.twoFA ? 'translate-x-5' : 'translate-x-1'"
                />
              </button>
            </div>
            <div class="mt-3">
              <button
                class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50"
                type="button"
                @click="configure2FA"
              >
                Configure 2FA
              </button>
            </div>
          </div>
        </div>

        <!-- Connections -->
        <div
          v-show="tab === 'connections'"
          class="rounded-2xl border border-slate-200 bg-white p-4"
        >
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Connected Accounts
          </h2>

          <ul class="space-y-3">
            <li
              class="flex items-center justify-between rounded-xl border border-slate-200 p-3"
            >
              <div class="flex items-center gap-3">
                <div
                  class="h-8 w-8 rounded bg-slate-100 grid place-items-center"
                >
                  G
                </div>
                <div>
                  <div class="text-sm font-medium text-slate-800">Google</div>
                  <div class="text-xs text-slate-500">
                    Use Google to sign in
                  </div>
                </div>
              </div>
              <div class="space-x-2">
                <button
                  v-if="!connections.google"
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700"
                  type="button"
                  @click="connect('google')"
                >
                  Connect
                </button>
                <button
                  v-else
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
                  type="button"
                  @click="disconnect('google')"
                >
                  Disconnect
                </button>
              </div>
            </li>

            <li
              class="flex items-center justify-between rounded-xl border border-slate-200 p-3"
            >
              <div class="flex items-center gap-3">
                <div
                  class="h-8 w-8 rounded bg-slate-100 grid place-items-center"
                >
                  GH
                </div>
                <div>
                  <div class="text-sm font-medium text-slate-800">GitHub</div>
                  <div class="text-xs text-slate-500">
                    Use GitHub to sign in
                  </div>
                </div>
              </div>
              <div class="space-x-2">
                <button
                  v-if="!connections.github"
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700"
                  type="button"
                  @click="connect('github')"
                >
                  Connect
                </button>
                <button
                  v-else
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
                  type="button"
                  @click="disconnect('github')"
                >
                  Disconnect
                </button>
              </div>
            </li>

            <li
              class="flex items-center justify-between rounded-xl border border-slate-200 p-3"
            >
              <div class="flex items-center gap-3">
                <div
                  class="h-8 w-8 rounded bg-slate-100 grid place-items-center"
                >
                  in
                </div>
                <div>
                  <div class="text-sm font-medium text-slate-800">LinkedIn</div>
                  <div class="text-xs text-slate-500">
                    Use LinkedIn to sign in
                  </div>
                </div>
              </div>
              <div class="space-x-2">
                <button
                  v-if="!connections.linkedin"
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700"
                  type="button"
                  @click="connect('linkedin')"
                >
                  Connect
                </button>
                <button
                  v-else
                  class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
                  type="button"
                  @click="disconnect('linkedin')"
                >
                  Disconnect
                </button>
              </div>
            </li>
          </ul>
        </div>
      </div>

      <!-- Side panel (summary / actions) -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="flex items-center gap-3">
              <img
                :src="avatarPreview || placeholderAvatar"
                class="h-10 w-10 rounded-full object-cover border border-slate-200"
                alt="Avatar small"
              />
              <div>
                <div class="text-sm font-semibold text-slate-900">
                  {{ form.fullName || "Your name" }}
                </div>
                <div class="text-xs text-slate-500">
                  @{{ form.username || "username" }}
                </div>
              </div>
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
              <div class="text-xs text-slate-600">
                2FA:
                <span
                  class="font-medium"
                  :class="security.twoFA ? 'text-brand-700' : 'text-slate-700'"
                  >{{ security.twoFA ? "Enabled" : "Disabled" }}</span
                >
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
import { reactive, ref, computed, onBeforeUnmount } from "vue";

/** Tabs */
const tabs = [
  { key: "profile", label: "Profile" },
  { key: "security", label: "Security" },
  { key: "connections", label: "Connected Accounts" },
];
const tab = ref("profile");

/** Placeholder avatar (fallback) */
const placeholderAvatar =
  "data:image/svg+xml;utf8," +
  encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="80" height="80">
    <rect width="100%" height="100%" rx="10" fill="#f1f5f9"/>
    <circle cx="40" cy="30" r="14" fill="#cbd5e1"/>
    <rect x="16" y="50" width="48" height="20" rx="10" fill="#cbd5e1"/>
  </svg>`);

/** Profile form */
const form = reactive({
  fullName: "Jane Doe",
  username: "janedoe",
  email: "jane@example.com", // disabled (login)
  phone: "",
});

/** Security form */
const security = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: "",
  twoFA: false,
});
const passwordError = ref("");

/** Connections (simulate) */
const connections = reactive({
  google: false,
  github: true,
  linkedin: false,
});

/** Avatar handling */
const avatarFile = ref(null);
const avatarPreview = ref("");
let objectUrl = "";

const onAvatarChange = (e) => {
  const file = e.target.files?.[0];
  if (!file) return;
  avatarFile.value = file;
  if (objectUrl) URL.revokeObjectURL(objectUrl);
  objectUrl = URL.createObjectURL(file);
  avatarPreview.value = objectUrl;
};
const removeAvatar = () => {
  avatarFile.value = null;
  if (objectUrl) {
    URL.revokeObjectURL(objectUrl);
    objectUrl = "";
  }
  avatarPreview.value = "";
};
onBeforeUnmount(() => {
  if (objectUrl) URL.revokeObjectURL(objectUrl);
});

/** Actions (wire these to your API) */
const emitSavePayload = () => ({
  profile: {
    fullName: form.fullName,
    username: form.username,
    email: form.email,
    phone: form.phone,
  },
  security: {
    twoFA: security.twoFA,
  },
  connections: { ...connections },
  hasNewAvatar: !!avatarFile.value,
});

const saveProfile = () => {
  console.log("Save profile", emitSavePayload());
  // await api.saveProfile(...)
};

const resetProfile = () => {
  // Example reset; replace with real initial values from your store/API
  form.fullName = "Jane Doe";
  form.username = "janedoe";
  form.phone = "";
  removeAvatar();
};

const changePassword = () => {
  passwordError.value = "";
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
  // await api.changePassword(...)
  console.log("Change password", { ...security });
  security.currentPassword = "";
  security.newPassword = "";
  security.confirmPassword = "";
};

const configure2FA = () => {
  // Navigate to 2FA setup or open modal
  console.log("Configure 2FA");
};

const connect = (provider) => {
  connections[provider] = true;
  console.log("Connect", provider);
};
const disconnect = (provider) => {
  connections[provider] = false;
  console.log("Disconnect", provider);
};

const saveAll = () => {
  console.log("Save all", emitSavePayload());
  // await api.saveAll(...)
};
</script>
