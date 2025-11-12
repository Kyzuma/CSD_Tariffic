<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Users</h1>
        <p class="text-slate-500">Browse, filter and manage user accounts.</p>
      </div>
      <div class="flex items-center gap-2">
        <RouterLink
          to="/admin/users/add"
          class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
          role="button"
        >
          + New User
        </RouterLink>
      </div>
    </div>

    <!-- Filters -->
    <div class="mb-4 grid grid-cols-1 gap-3 md:grid-cols-2 lg:grid-cols-3">
      <!-- Search -->
      <div>
        <label class="mb-1 block text-xs font-semibold text-slate-600"
          >Search</label
        >
        <div class="relative">
          <input
            v-model="searchInput"
            type="text"
            placeholder="Name, email, phone, or attribute…"
            class="w-full rounded-xl border border-slate-300 px-9 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
          />
          <svg
            class="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400"
            xmlns="http://www.w3.org/2000/svg"
            viewBox="0 0 20 20"
            fill="currentColor"
          >
            <path
              fill-rule="evenodd"
              d="M8.5 3.5a5 5 0 013.9 8.2l3.45 3.45a.75.75 0 01-1.06 1.06L11.3 12.8A5 5 0 118.5 3.5zm0 1.5a3.5 3.5 0 100 7 3.5 3.5 0 000-7z"
              clip-rule="evenodd"
            />
          </svg>
        </div>
      </div>

      <!-- Role -->
      <div>
        <label class="mb-1 block text-xs font-semibold text-slate-600"
          >Role</label
        >
        <select
          v-model="filters.role"
          class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
        >
          <option value="">All</option>
          <option value="admin">Admin</option>
          <option value="user">User</option>
        </select>
      </div>

      <!-- Status -->
      <div>
        <label class="mb-1 block text-xs font-semibold text-slate-600"
          >Status</label
        >
        <select
          v-model="filters.status"
          class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
        >
          <option value="">All</option>
          <option value="active">Active</option>
          <option value="pending">Pending</option>
          <option value="disabled">Disabled</option>
        </select>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="mb-3 flex items-center justify-between gap-3">
      <div class="text-xs text-slate-600">
        Showing
        <span class="font-medium text-slate-800">{{ paged.items.length }}</span>
        of
        <span class="font-medium text-slate-800">{{
          filteredAndSorted.length
        }}</span>
        users
      </div>

      <div class="flex items-center gap-2">
        <label class="text-xs text-slate-600">Sort by</label>
        <select
          v-model="sort.key"
          class="rounded-xl border border-slate-300 px-2 py-1.5 text-sm focus:ring-2 focus:ring-brand-400"
        >
          <option value="name">Name</option>
          <option value="email">Email</option>
          <option value="role">Role</option>
          <option value="status">Status</option>
          <option value="phone">Phone</option>
          <option value="givenName">Given name</option>
          <option value="familyName">Family name</option>
          <option value="emailVerified">Email verified</option>
          <option value="phoneVerified">Phone verified</option>
        </select>
        <button
          class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
          :aria-label="`Sort ${sort.dir === 'asc' ? 'descending' : 'ascending'}`"
          type="button"
          @click="sort.dir = sort.dir === 'asc' ? 'desc' : 'asc'"
        >
          <span v-if="sort.dir === 'asc'">▲</span><span v-else>▼</span>
        </button>

        <div class="ml-3 flex items-center gap-1">
          <label class="text-xs text-slate-600">Per page</label>
          <select
            v-model.number="page.size"
            class="rounded-xl border border-slate-300 px-2 py-1.5 text-sm focus:ring-2 focus:ring-brand-400"
          >
            <option :value="10">10</option>
            <option :value="25">25</option>
            <option :value="50">50</option>
          </select>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="overflow-x-auto rounded-2xl border border-slate-200 bg-white">
      <table class="min-w-full text-sm">
        <thead class="bg-slate-50 text-slate-600">
          <tr>
            <th class="px-4 py-3 text-left font-semibold">Name</th>
            <th class="px-4 py-3 text-left font-semibold">Email</th>
            <th class="px-4 py-3 text-left font-semibold">Role</th>
            <th class="px-4 py-3 text-left font-semibold">Status</th>
            <th class="px-4 py-3 text-left font-semibold">Phone</th>
            <th class="px-4 py-3 text-left font-semibold">Given</th>
            <th class="px-4 py-3 text-left font-semibold">Family</th>
            <th class="px-4 py-3 text-left font-semibold">Email Verified</th>
            <th class="px-4 py-3 text-left font-semibold">Phone Verified</th>
            <th class="px-4 py-3 text-right font-semibold">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="u in paged.items"
            :key="u.id"
            class="border-t border-slate-100 hover:bg-brand-50/50 transition-colors"
          >
            <!-- Name -->
            <td class="px-4 py-3">
              <div class="flex items-center gap-3">
                <div>
                  <div class="font-medium text-slate-900">
                    {{ u.name || "—" }}
                  </div>
                  <div class="text-[11px] text-slate-500">{{ u.id }}</div>
                </div>
              </div>
            </td>

            <td class="px-4 py-3 text-slate-700">{{ u.email || "—" }}</td>

            <td class="px-4 py-3">
              <span
                class="inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium"
                :class="roleChip(u.role)"
              >
                {{ prettyRole(u.role) }}
              </span>
            </td>

            <td class="px-4 py-3">
              <span :class="statusChip(u.status)">{{
                prettyStatus(u.status)
              }}</span>
            </td>

            <td class="px-4 py-3 text-slate-700">{{ u.phone || "—" }}</td>
            <td class="px-4 py-3 text-slate-700">{{ u.givenName || "—" }}</td>
            <td class="px-4 py-3 text-slate-700">{{ u.familyName || "—" }}</td>
            <td class="px-4 py-3">
              <span
                :class="u.emailVerified ? 'text-emerald-700' : 'text-slate-500'"
              >
                {{ u.emailVerified ? "Yes" : "No" }}
              </span>
            </td>
            <td class="px-4 py-3">
              <span
                :class="u.phoneVerified ? 'text-emerald-700' : 'text-slate-500'"
              >
                {{ u.phoneVerified ? "Yes" : "No" }}
              </span>
            </td>

            <!-- Actions -->
            <td class="px-4 py-3 text-right">
              <div class="inline-flex items-center gap-2">
                <RouterLink
                  :to="`/admin/users/${u.id}`"
                  class="inline-flex items-center justify-center rounded-lg border border-slate-300 p-2 transition-colors hover:border-brand-400 hover:bg-slate-50"
                  role="button"
                  :aria-label="`View or edit ${u.name || u.id}`"
                >
                  <svg
                    xmlns="http://www.w3.org/2000/svg"
                    class="h-4 w-4 text-slate-600"
                    fill="none"
                    viewBox="0 0 24 24"
                    stroke="currentColor"
                    stroke-width="2"
                  >
                    <path
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      d="M11 5H6a2 2 0 00-2 2v11a2 2 0 002 2h11a2 2 0 002-2v-5m-1.414-9.414a2 2 0 112.828 2.828L11.828 15H9v-2.828l8.586-8.586z"
                    />
                  </svg>
                </RouterLink>
              </div>
            </td>
          </tr>

          <tr v-if="!loading && !paged.items.length">
            <td colspan="10" class="px-4 py-10 text-center text-slate-500">
              No users found. Adjust filters or search terms.
            </td>
          </tr>

          <tr v-if="loading">
            <td colspan="10" class="px-4 py-10 text-center text-slate-500">
              Loading…
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination + Load more -->
    <div class="mt-4 flex items-center justify-between">
      <div class="text-xs text-slate-600">
        Page
        <span class="font-medium text-slate-800">{{ page.index + 1 }}</span> of
        <span class="font-medium text-slate-800">{{ paged.totalPages }}</span>
      </div>
      <div class="flex items-center gap-2">
        <button
          class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50 disabled:opacity-50"
          :disabled="page.index === 0"
          type="button"
          @click="prevPage"
        >
          Prev
        </button>
        <button
          class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50 disabled:opacity-50"
          :disabled="page.index >= paged.totalPages - 1"
          type="button"
          @click="nextPage"
        >
          Next
        </button>
        <button
          v-if="nextToken"
          class="ml-2 rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
          type="button"
          @click="loadMore"
        >
          Load more
        </button>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, watch, onMounted, inject } from "vue";
import { RouterLink } from "vue-router";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";

const showMessage = inject("showMessage");

/** ---------- API integration ---------- */
const loading = ref(false);
const nextToken = ref(null);
const users = ref([]);

/** Map Cognito API user → flat row */
function toRow(u) {
  const attrs = u.attributes || {};
  const given = attrs.given_name || "";
  const family = attrs.family_name || "";
  const email = attrs.email || "";
  const phone = attrs.phone_number || "";

  // Role from cognito:groups (first group wins; fallback "user")
  const groupsRaw = u.groups;
  const groupsStr = Array.isArray(groupsRaw)
    ? groupsRaw.join(",")
    : String(groupsRaw || "");
  const firstGroup = groupsStr.split(/[,\s]+/).filter(Boolean)[0] || "user";
  const role = firstGroup.toLowerCase();

  const name =
    [given, family].filter(Boolean).join(" ").trim() ||
    (email ? email.split("@")[0] : "") ||
    phone ||
    u.username;

  const mapStatus = (s) => {
    const S = (s || "").toUpperCase();
    if (S === "CONFIRMED") return "active";
    if (["UNCONFIRMED", "FORCE_CHANGE_PASSWORD", "RESET_REQUIRED"].includes(S))
      return "pending";
    if (["ARCHIVED", "COMPROMISED"].includes(S)) return "disabled"; // standardise to disabled
    return "pending";
  };

  const bool = (v) => String(v ?? "").toLowerCase() === "true";

  // If enabled is explicitly false, force "disabled" regardless of Cognito status
  const effectiveStatus =
    u?.enabled === false ? "disabled" : mapStatus(u.status);

  return {
    id: u.username, // internal navigation
    name,
    email: email || "",
    role,
    status: effectiveStatus,
    phone,
    givenName: given,
    familyName: family,
    emailVerified: bool(attrs.email_verified),
    phoneVerified: bool(attrs.phone_number_verified),
    // keep raw attributes around if you need them elsewhere
    attributes: attrs,
  };
}

async function fetchUsers(token = null) {
  loading.value = true;
  try {
    const params = {};
    if (token) params.paginationToken = token;

    const { data } = await http.get(API_CONFIG.ENDPOINTS.ADMIN_USERS, {
      params,
    });
    const rows = (data?.users || []).map(toRow);
    users.value = token ? users.value.concat(rows) : rows;
    nextToken.value = data?.nextToken || null;
  } catch (err) {
    const e = parseHttpError(err);
    showMessage?.(
      "warning",
      e.message || "Failed to load users, please retry.",
    );
  } finally {
    loading.value = false;
  }
}

onMounted(() => fetchUsers());
async function loadMore() {
  if (nextToken.value) await fetchUsers(nextToken.value);
}

/** ---------- Filters / sort / paging ---------- */
// search
const searchInput = ref("");
const search = ref("");
let t;
watch(searchInput, (v) => {
  clearTimeout(t);
  t = setTimeout(() => {
    search.value = v.trim().toLowerCase();
  }, 250);
});

// filters
const filters = reactive({ role: "", status: "" });

// sort
const sort = reactive({
  key: "name", // name | email | role | status | phone | givenName | familyName | emailVerified | phoneVerified
  dir: "asc",
});

// paging
const page = reactive({ index: 0, size: 10 });

// combine
const filteredAndSorted = computed(() => {
  let list = users.value.slice();

  // search across all visible columns + raw attributes (for completeness)
  if (search.value) {
    list = list.filter((u) => {
      const rawAttrs = Object.entries(u.attributes || {})
        .map(([k, v]) => `${k}:${v}`)
        .join(" ")
        .toLowerCase();
      const hay =
        `${u.name} ${u.email} ${u.role} ${u.status} ${u.phone} ${u.givenName} ${u.familyName} ${u.emailVerified} ${u.phoneVerified} ${rawAttrs}`.toLowerCase();
      return hay.includes(search.value);
    });
  }

  if (filters.role) list = list.filter((u) => u.role === filters.role);
  if (filters.status) list = list.filter((u) => u.status === filters.status);

  list.sort((a, b) => {
    let A = a[sort.key],
      B = b[sort.key];

    // booleans: false < true
    if (sort.key === "emailVerified" || sort.key === "phoneVerified") {
      const cmpBool = A === B ? 0 : A ? 1 : -1;
      return sort.dir === "asc" ? cmpBool : -cmpBool;
    }

    if (A == null && B == null) return 0;
    if (A == null) return 1;
    if (B == null) return -1;
    const cmp = String(A).localeCompare(String(B));
    return sort.dir === "asc" ? cmp : -cmp;
  });

  return list;
});

const paged = computed(() => {
  const start = page.index * page.size;
  const end = start + page.size;
  const total = filteredAndSorted.value.length;
  return {
    items: filteredAndSorted.value.slice(start, end),
    totalPages: Math.max(1, Math.ceil(total / page.size)),
  };
});

watch(
  [
    () => filters.role,
    () => filters.status,
    search,
    () => sort.key,
    () => sort.dir,
    () => page.size,
  ],
  () => {
    page.index = 0;
  },
);

/** UI helpers */
const prettyRole = (r) => ({ admin: "Admin", user: "User" })[r] || r || "User";
const prettyStatus = (s) =>
  ({ active: "Active", pending: "Pending", disabled: "Disabled" })[s] ||
  s ||
  "Pending";

const roleChip = (r) =>
  ({
    admin: "bg-brand-100 text-brand-800",
    user: "bg-slate-100 text-slate-700",
  })[r] || "bg-slate-100 text-slate-700";

const statusChip = (s) =>
  ({
    active:
      "inline-flex items-center rounded-full bg-brand-50 text-brand-800 px-2.5 py-0.5 text-xs font-medium",
    pending:
      "inline-flex items-center rounded-full bg-amber-50 text-amber-800 px-2.5 py-0.5 text-xs font-medium",
    disabled:
      "inline-flex items-center rounded-full bg-rose-50 text-rose-800 px-2.5 py-0.5 text-xs font-medium",
  })[s] ||
  "inline-flex items-center rounded-full bg-slate-100 text-slate-700 px-2.5 py-0.5 text-xs font-medium";

const nextPage = () => {
  if (page.index < paged.value.totalPages - 1) page.index++;
};
const prevPage = () => {
  if (page.index > 0) page.index--;
};
</script>
