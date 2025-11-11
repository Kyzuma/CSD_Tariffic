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
              ? "Add a new user and set their access."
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
          @click="toggleDisabled"
        >
          {{ form.status === "disabled" ? "Activate" : "Disable" }}
        </button>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Main form -->
      <div class="space-y-6 lg:col-span-2">
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">Information</h2>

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

            <!-- Email (username for create; read-only after create) -->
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
                placeholder="+6591234567"
              />
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Role</label
              >
              <select
                v-model="form.role"
                :disabled="loading || !isCreate"
                :class="
                  isCreate
                    ? 'w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400'
                    : 'w-full rounded-xl border border-slate-200 px-3 py-2 text-sm bg-slate-50 cursor-not-allowed text-slate-700'
                "
              >
                <option value="admin">Admin</option>
                <option value="user">User</option>
              </select>
              <p v-if="!isCreate" class="mt-1 text-[11px] text-slate-500">
                (Role is derived from Cognito groups. Change groups via admin
                endpoints.)
              </p>
            </div>
          </div>

          <!-- Create note: temp password emailed by Cognito -->
          <div
            v-if="isCreate"
            class="mt-3 rounded-xl bg-slate-50 border border-slate-200 p-3 text-xs text-slate-600"
          >
            The user will receive a
            <span class="font-medium text-slate-800"
              >temporary password by email</span
            >. They must change it on their first sign-in.
          </div>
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
              {{ cognitoUsername || "username" }}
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
              <div v-if="groups.length" class="text-slate-600">
                Groups:
                <span class="font-mono text-slate-800">{{
                  groups.join(", ")
                }}</span>
              </div>
            </div>
          </div>

          <div class="flex gap-2">
            <button
              class="w-full rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400 disabled:opacity-50"
              type="button"
              :disabled="saving || loading || (!isCreate && !isDirty)"
              @click="save"
            >
              {{ isCreate ? "Create" : "Save" }}
            </button>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { inject, reactive, ref, computed, watch, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";
import { useAppUtils } from "@/composables/useAppUtils";

const showMessage = inject("showMessage"); // showMessage(type, text)

/** Route & mode */
const route = useRoute();
const router = useRouter();
const { safeBack } = useAppUtils();
const cognitoUsername = computed(() => route.params.uuid ?? null);
const isCreate = computed(() => !cognitoUsername.value);

const clone = (value) =>
  typeof structuredClone === "function"
    ? structuredClone(value)
    : JSON.parse(JSON.stringify(value));

/** Side data */
const groups = ref([]); // from AdminListGroupsForUser

/** Form state */
const initial = {
  name: "",
  email: "",
  phone: "",
  role: "user", // admin | user
  status: "pending", // active | pending | disabled (UI)
};
const form = reactive(clone(initial));

/** UI state */
const loading = ref(false);
const saving = ref(false);

/** Validation */
const errors = reactive({
  name: "",
  email: "",
});
const fieldClass = (key, required = true) => {
  const base = "border-slate-300";
  if (!required) return base;
  return errors[key] ? "border-warning" : base;
};

const validate = () => {
  errors.name = form.name ? "" : "Full name is required.";
  if (isCreate.value) {
    errors.email = /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.email)
      ? ""
      : "Valid email is required.";
  } else {
    errors.email = "";
  }
  return !Object.values(errors).some(Boolean);
};

/** Dirty tracking */
const snapshot = ref("");
const takeSnapshot = () => (snapshot.value = JSON.stringify(form));
const isDirty = computed(() => JSON.stringify(form) !== snapshot.value);

/** Pretty UI helpers */
const prettyRole = (r) => ({ admin: "Admin", user: "User" })[r] || r;
const prettyStatus = (s) =>
  ({ active: "Active", pending: "Pending", disabled: "Disabled" })[s] || s;
const statusChip = (s) =>
  ({
    active: "bg-brand-50 text-brand-800",
    pending: "bg-amber-50 text-amber-800",
    disabled: "bg-rose-50 text-rose-800",
  })[s] || "bg-slate-100 text-slate-700";

/** Mappers (backend -> UI) */
function mapCognitoStatusToUi(s) {
  const S = (s || "").toUpperCase();
  if (S === "CONFIRMED") return "active";
  if (["UNCONFIRMED", "FORCE_CHANGE_PASSWORD", "RESET_REQUIRED"].includes(S))
    return "pending";
  if (["ARCHIVED", "COMPROMISED"].includes(S)) return "disabled"; // treat as disabled
  return "pending";
}

function splitName(full) {
  const parts = (full || "").trim().split(/\s+/);
  const given = parts[0] || "";
  const family = parts.slice(1).join(" ");
  return { given, family };
}

/** Load existing user */
async function loadUser(username) {
  loading.value = true;
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.ADMIN_USERS}/${encodeURIComponent(username)}`,
      {
        params: { includeGroups: true },
      },
    );
    // data: { username, enabled, status, attributes: {..}, groups: [...], role }
    const attrs = data.attributes || {};
    const given = attrs.given_name || "";
    const family = attrs.family_name || "";
    form.name =
      [given, family].filter(Boolean).join(" ").trim() ||
      attrs.email ||
      attrs.phone_number ||
      username;
    form.email = attrs.email || "";
    form.phone = attrs.phone_number || "";
    form.role = (data.role || "user").toLowerCase();

    // enabled=false forces "disabled", else derive from Cognito status
    form.status =
      data?.enabled === false ? "disabled" : mapCognitoStatusToUi(data.status);

    groups.value = Array.isArray(data.groups) ? data.groups : [];
    takeSnapshot();
  } catch (err) {
    const p = parseHttpError(err);
    showMessage?.("warning", p.message || "Failed to load user.");
  } finally {
    loading.value = false;
  }
}

/** Save (create or update) */
async function save() {
  if (!validate()) return;
  saving.value = true;
  try {
    if (isCreate.value) {
      // Create via admin API (no password in payload; Cognito emails temp password)
      const { given, family } = splitName(form.name);

      // If role is "user", omit it so backend won't add to any group.
      const roleToSend = form.role === "user" ? undefined : form.role;

      const payload = {
        username: form.email, // using email as username
        email: form.email,
        phoneNumber: form.phone || undefined, // E.164 if used
        ...(roleToSend ? { role: roleToSend } : {}), // only send if not "user"
        attributes: {
          ...(given ? { given_name: given } : {}),
          ...(family ? { family_name: family } : {}),
        },
      };

      const { data } = await http.post(
        API_CONFIG.ENDPOINTS.ADMIN_USERS,
        payload,
      );
      const newUsername = data?.username || form.email;

      showMessage?.(
        "success",
        "User created. Invitation email sent (temporary password delivered).",
      );
      router.replace({
        path: `/admin/users/${encodeURIComponent(newUsername)}`,
      });
    } else {
      // Update attributes on edit
      const { given, family } = splitName(form.name);
      const update = {
        attributes: {
          ...(form.email ? { email: form.email } : {}),
          ...(form.phone ? { phone_number: form.phone } : { phone_number: "" }),
          ...(given ? { given_name: given } : { given_name: "" }),
          ...(family ? { family_name: family } : { family_name: "" }),
        },
      };
      await http.put(
        `${API_CONFIG.ENDPOINTS.ADMIN_USERS}/${encodeURIComponent(cognitoUsername.value)}/attributes`,
        update,
      );
      showMessage?.("success", "Profile updated.");
      takeSnapshot();
    }
  } catch (err) {
    const p = parseHttpError(err);
    showMessage?.("warning", p.message || "Failed to save.");
  } finally {
    saving.value = false;
  }
}

/** Toggle disable/activate via AdminDisableUser/AdminEnableUser */
async function toggleDisabled() {
  if (!cognitoUsername.value) return;
  saving.value = true;
  try {
    if (form.status === "disabled") {
      await http.post(
        `${API_CONFIG.ENDPOINTS.ADMIN_USERS}/${encodeURIComponent(cognitoUsername.value)}/enable`,
      );
      form.status = "active";
      showMessage?.("success", "User activated.");
    } else {
      await http.post(
        `${API_CONFIG.ENDPOINTS.ADMIN_USERS}/${encodeURIComponent(cognitoUsername.value)}/disable`,
      );
      form.status = "disabled";
      showMessage?.("success", "User disabled.");
    }
    takeSnapshot();
  } catch (err) {
    const p = parseHttpError(err);
    showMessage?.("warning", p.message || "Failed to update status.");
  } finally {
    saving.value = false;
  }
}

/** Reset password via AdminResetUserPassword (send email/SMS) */
async function resetPassword() {
  if (!cognitoUsername.value) return;
  saving.value = true;
  try {
    await http.post(
      `${API_CONFIG.ENDPOINTS.ADMIN_USERS}/${encodeURIComponent(cognitoUsername.value)}/reset-password`,
    );
    showMessage?.(
      "success",
      "Password reset message sent to the user (email/SMS).",
    );
  } catch (err) {
    const p = parseHttpError(err);
    showMessage?.("warning", p.message || "Failed to send reset message.");
  } finally {
    saving.value = false;
  }
}

/** Nav */
function goBack() {
  safeBack("/admin/users");
}

/** Init */
onMounted(() => {
  if (!isCreate.value) {
    loadUser(cognitoUsername.value);
  } else {
    Object.assign(form, clone(initial));
    takeSnapshot();
  }
});

watch(cognitoUsername, (v) => v && loadUser(v));
</script>
