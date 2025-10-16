<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{ isCreate ? "Create User" : "User Details" }}
        </h1>
        <p class="text-slate-500">
          {{
            isCreate
              ? "Add a new user and set their role and status."
              : "View or update the user’s profile and access."
          }}
        </p>
      </div>

      <div class="flex items-center gap-2">
        <button
          class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
          type="button"
          :disabled="saving || loading"
          @click="goBack"
        >
          Back
        </button>

        <button
          v-if="!isCreate"
          class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
          type="button"
          :disabled="saving || loading"
          @click="resetPassword"
        >
          Reset Password
        </button>

        <button
          v-if="!isCreate"
          class="rounded-xl border border-slate-300 px-4 py-2 text-sm disabled:opacity-50 bg-warning text-background hover:bg-warning/90"
          type="button"
          :disabled="saving || loading"
          @click="toggleSuspend"
        >
          {{ form.status === "suspended" ? "Activate" : "Suspend" }}
        </button>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Main form -->
      <div class="space-y-6 lg:col-span-2">
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Basic Information
          </h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Full name</label
              >
              <input
                v-model.trim="form.name"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('name')"
                placeholder="Jane Doe"
              />
              <p v-if="errors.name" class="mt-1 text-xs text-warning">
                {{ errors.name }}
              </p>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Username</label
              >
              <input
                v-model.trim="form.username"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('username')"
                placeholder="janedoe"
              />
              <p v-if="errors.username" class="mt-1 text-xs text-warning">
                {{ errors.username }}
              </p>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Email</label
              >
              <input
                v-model.trim="form.email"
                type="email"
                :disabled="loading || !isCreate"
                class="w-full rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400 border"
                :class="
                  isCreate
                    ? fieldClass('email')
                    : 'border-slate-200 bg-slate-50 cursor-not-allowed text-slate-700'
                "
                placeholder="jane@example.com"
              />
              <p v-if="errors.email" class="mt-1 text-xs text-warning">
                {{ errors.email }}
              </p>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Phone</label
              >
              <input
                v-model.trim="form.phone"
                type="tel"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('phone', false)"
                placeholder="+65 9123 4567"
              />
            </div>
          </div>
        </div>

        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">Access</h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-3">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Role</label
              >
              <select
                v-model="form.role"
                :disabled="loading"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
              >
                <option value="admin">Admin</option>
                <option value="agent">Agent</option>
                <option value="user">User</option>
              </select>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Status</label
              >
              <select
                v-model="form.status"
                :disabled="loading"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
              >
                <option value="active">Active</option>
                <option value="pending">Pending</option>
                <option value="suspended">Suspended</option>
              </select>
            </div>

            <div class="flex items-end">
              <label class="inline-flex items-center gap-2">
                <input
                  v-model="form.twoFA"
                  type="checkbox"
                  :disabled="loading"
                  class="h-4 w-4 rounded border-slate-300 text-brand-600 focus:ring-brand-400"
                />
                <span class="text-sm text-slate-700">Two-factor auth</span>
              </label>
            </div>
          </div>
        </div>

        <!-- Password (only for create) -->
        <div
          v-if="isCreate"
          class="rounded-2xl border border-slate-200 bg-white p-4"
        >
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Set Password
          </h2>
          <div class="grid grid-cols-1 gap-4 md:grid-cols-3">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Password</label
              >
              <input
                v-model="createPassword.password"
                type="password"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('password')"
                placeholder="Minimum 8 characters"
              />
              <p v-if="errors.password" class="mt-1 text-xs text-warning">
                {{ errors.password }}
              </p>
            </div>
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Confirm Password</label
              >
              <input
                v-model="createPassword.confirm"
                type="password"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('confirm')"
                placeholder="Re-enter password"
              />
              <p v-if="errors.confirm" class="mt-1 text-xs text-warning">
                {{ errors.confirm }}
              </p>
            </div>
          </div>
        </div>

        <!-- Connected accounts (optional) -->
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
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
              <button
                class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700 disabled:opacity-50"
                type="button"
                :disabled="loading"
                @click="toggleConnection('google')"
              >
                {{ form.connections.google ? "Disconnect" : "Connect" }}
              </button>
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
              <button
                class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700 disabled:opacity-50"
                type="button"
                :disabled="loading"
                @click="toggleConnection('github')"
              >
                {{ form.connections.github ? "Disconnect" : "Connect" }}
              </button>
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
              <button
                class="rounded-xl border border-slate-300 px-3 py-1.5 text-sm hover:bg-brand-50 hover:text-brand-700 disabled:opacity-50"
                type="button"
                :disabled="loading"
                @click="toggleConnection('linkedin')"
              >
                {{ form.connections.linkedin ? "Disconnect" : "Connect" }}
              </button>
            </li>
          </ul>
        </div>
      </div>

      <!-- Side info -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="text-sm font-semibold text-slate-900 mb-1">
              {{ isCreate ? "New user" : form.name || "User" }}
            </div>
            <div class="text-xs text-slate-500">
              @{{ form.username || "username" }}
            </div>

            <div class="mt-3 border-t border-slate-200 pt-3 space-y-1 text-xs">
              <div class="text-slate-600">
                Email:
                <span class="font-medium text-slate-800">{{
                  form.email || "—"
                }}</span>
              </div>
              <div class="text-slate-600">
                Phone:
                <span class="font-medium text-slate-800">{{
                  form.phone || "—"
                }}</span>
              </div>
              <div class="text-slate-600">
                Role:
                <span
                  class="inline-flex items-center rounded-full bg-brand-50 text-brand-800 px-2 py-0.5 font-medium"
                >
                  {{ prettyRole(form.role) }}
                </span>
              </div>
              <div class="text-slate-600">
                Status:
                <span
                  class="inline-flex items-center rounded-full px-2 py-0.5 font-medium"
                  :class="statusChip(form.status)"
                >
                  {{ prettyStatus(form.status) }}
                </span>
              </div>
              <div class="text-slate-600">
                2FA:
                <span
                  :class="form.twoFA ? 'text-brand-700' : 'text-slate-700'"
                  >{{ form.twoFA ? "Enabled" : "Disabled" }}</span
                >
              </div>
            </div>
          </div>

          <div class="flex gap-2">
            <button
              class="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
              type="button"
              :disabled="saving || loading"
              @click="goBack"
            >
              Cancel
            </button>
            <button
              class="w-full rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400 disabled:opacity-50"
              type="button"
              :disabled="saving || loading || (!isCreate && !isDirty)"
              @click="save"
            >
              {{ isCreate ? "Create" : "Save" }}
            </button>
          </div>

          <button
            v-if="!isCreate"
            class="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
            type="button"
            :disabled="saving || loading"
            @click="deleteUser"
          >
            Delete User
          </button>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, watch, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useAppUtils } from "@/composables/useAppUtils";

const { safeBack, notify } = useAppUtils();
const route = useRoute();
const router = useRouter();

/** Route mode */
const uuid = computed(() => route.params.uuid ?? null);
const isCreate = computed(() => !uuid.value);

/** Form state */
const initial = {
  name: "",
  username: "",
  email: "",
  phone: "",
  role: "user", // admin | agent | user
  status: "active", // active | pending | suspended
  twoFA: false,
  connections: { google: false, github: false, linkedin: false },
};
const form = reactive(structuredClone(initial));

/** Create-only password */
const createPassword = reactive({ password: "", confirm: "" });

/** UI state */
const loading = ref(false);
const saving = ref(false);

/** Validation */
const errors = reactive({
  name: "",
  username: "",
  email: "",
  password: "",
  confirm: "",
});

const validate = () => {
  errors.name = form.name ? "" : "Full name is required.";
  errors.username = form.username ? "" : "Username is required.";
  if (isCreate.value) {
    errors.email = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)
      ? ""
      : "Valid email is required.";
    errors.password =
      createPassword.password.length >= 8
        ? ""
        : "Password must be at least 8 characters.";
    errors.confirm =
      createPassword.confirm === createPassword.password
        ? ""
        : "Passwords do not match.";
  } else {
    errors.email = ""; // email locked in edit mode
    errors.password = "";
    errors.confirm = "";
  }
  return !Object.values(errors).some(Boolean);
};

const fieldClass = (key, required = true) => {
  const base = "border-slate-300";
  if (!required) return base;
  return errors[key] ? "border-warning" : base;
};

/** Dirty check (for edit mode) */
const snapshot = ref("");
const takeSnapshot = () => {
  snapshot.value = JSON.stringify(form);
};
const isDirty = computed(() => JSON.stringify(form) !== snapshot.value);

/** Derived labels */
const prettyRole = (r) =>
  ({ admin: "Admin", agent: "Agent", user: "User" })[r] || r;
const prettyStatus = (s) =>
  ({ active: "Active", pending: "Pending", suspended: "Suspended" })[s] || s;
const statusChip = (s) =>
  ({
    active: "bg-brand-50 text-brand-800",
    pending: "bg-amber-50 text-amber-800",
    suspended: "bg-slate-200 text-slate-800",
  })[s] || "bg-slate-100 text-slate-700";

/** Fetch existing user (simulate) */
const loadUser = async (id) => {
  loading.value = true;
  try {
    // TODO: replace with real API call
    const demo = {
      id,
      name: "Jane Doe",
      username: "janedoe",
      email: "jane@example.com",
      phone: "+65 9123 4567",
      role: "admin",
      status: "active",
      twoFA: true,
      connections: { google: true, github: false, linkedin: false },
    };
    Object.assign(form, demo);
    takeSnapshot();
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  if (!isCreate.value) {
    loadUser(uuid.value);
  } else {
    Object.assign(form, structuredClone(initial));
    createPassword.password = "";
    createPassword.confirm = "";
  }
});

watch(uuid, (val) => {
  if (val) loadUser(val);
});

/** Actions */
const save = async () => {
  if (!validate()) return;
  saving.value = true;
  try {
    if (isCreate.value) {
      // TODO: call API to create user
      // const { id } = await api.createUser({ ...form, password: createPassword.password })
      const newId = String(Date.now()).slice(-6); // demo id
      console.log("CREATE USER", {
        ...form,
        password: createPassword.password,
      });
      router.replace({ path: `/admin/users/${newId}` });
    } else {
      // TODO: call API to update user by uuid.value
      console.log("UPDATE USER", uuid.value, { ...form });
      takeSnapshot();
    }
  } finally {
    saving.value = false;
  }
};

const deleteUser = async () => {
  if (!uuid.value) return;
  if (!confirm("Delete this user? This cannot be undone.")) return;
  // TODO: await api.deleteUser(uuid.value)
  console.log("DELETE USER", uuid.value);
  router.replace({ path: "/admin/users" });
};

const resetPassword = async () => {
  if (!uuid.value) return;
  // TODO: await api.resetPassword(uuid.value)
  alert("Password reset link sent (demo).");
};

const toggleSuspend = async () => {
  form.status = form.status === "suspended" ? "active" : "suspended";
  // TODO: await api.updateStatus(uuid.value, form.status)
};

const toggleConnection = (provider) => {
  form.connections[provider] = !form.connections[provider];
  // TODO: call API to link/unlink provider
};

const goBack = () => {
  safeBack("/admin/users");
};
</script>
