<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Users</h1>
        <p class="text-slate-500">Browse, filter and manage user accounts.</p>
      </div>
      <div class="flex items-center gap-2">
        <!-- Use RouterLink instead of router.push -->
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
    <div class="mb-4 grid grid-cols-1 gap-3 md:grid-cols-2 lg:grid-cols-5">
      <!-- Search -->
      <div class="lg:col-span-2">
        <label class="mb-1 block text-xs font-semibold text-slate-600"
          >Search</label
        >
        <div class="relative">
          <input
            v-model="searchInput"
            type="text"
            placeholder="Name, email or username…"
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
          <option value="agent">Agent</option>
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
          <option value="suspended">Suspended</option>
          <option value="pending">Pending</option>
        </select>
      </div>

      <!-- Date range -->
      <div class="grid grid-cols-2 gap-2">
        <div>
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >From</label
          >
          <input
            v-model="filters.from"
            type="date"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>
        <div>
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >To</label
          >
          <input
            v-model="filters.to"
            type="date"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>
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
          <option value="createdAt">Created</option>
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
            <th class="px-4 py-3 text-left font-semibold">Username</th>
            <th class="px-4 py-3 text-left font-semibold">Role</th>
            <th class="px-4 py-3 text-left font-semibold">Status</th>
            <th class="px-4 py-3 text-left font-semibold">Created</th>
            <th class="px-4 py-3 text-right font-semibold">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="u in paged.items"
            :key="u.id"
            class="border-t border-slate-100 hover:bg-brand-50/50 transition-colors"
          >
            <td class="px-4 py-3">
              <div class="flex items-center gap-3">
                <div
                  class="h-8 w-8 rounded-full bg-brand-600 text-white grid place-items-center text-xs font-bold"
                >
                  {{ initials(u.name) }}
                </div>
                <div>
                  <div class="font-medium text-slate-900">{{ u.name }}</div>
                  <div class="text-xs text-slate-500">#{{ u.id }}</div>
                </div>
              </div>
            </td>
            <td class="px-4 py-3 text-slate-700">{{ u.email }}</td>
            <td class="px-4 py-3 text-slate-700">@{{ u.username }}</td>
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
            <td class="px-4 py-3 text-slate-700">
              {{ formatDate(u.createdAt) }}
            </td>
            <td class="px-4 py-3 text-right">
              <div class="inline-flex items-center gap-2">
                <!-- Dynamic RouterLink for view/edit -->
                <RouterLink
                  :to="`/admin/users/${u.id}`"
                  class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                  role="button"
                >
                  View / Edit
                </RouterLink>
              </div>
            </td>
          </tr>

          <tr v-if="!paged.items.length">
            <td colspan="7" class="px-4 py-10 text-center text-slate-500">
              No users found. Adjust filters or search terms.
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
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
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, watch } from "vue";

/** Fake data (replace with API fetch) */
const users = ref([
  {
    id: 101,
    name: "Jane Doe",
    email: "jane@example.com",
    username: "janedoe",
    role: "admin",
    status: "active",
    createdAt: "2025-02-10",
  },
  {
    id: 102,
    name: "John Smith",
    email: "john@example.com",
    username: "johnsmith",
    role: "agent",
    status: "pending",
    createdAt: "2025-03-04",
  },
  {
    id: 103,
    name: "Alex Lee",
    email: "alex@example.com",
    username: "alexlee",
    role: "user",
    status: "active",
    createdAt: "2025-01-20",
  },
  {
    id: 104,
    name: "Priya Tan",
    email: "priya@example.com",
    username: "priya",
    role: "agent",
    status: "suspended",
    createdAt: "2025-05-19",
  },
  {
    id: 105,
    name: "Marco Wu",
    email: "marco@example.com",
    username: "marco",
    role: "user",
    status: "active",
    createdAt: "2025-07-01",
  },
  {
    id: 106,
    name: "Sara Ong",
    email: "sara@example.com",
    username: "saraong",
    role: "user",
    status: "active",
    createdAt: "2025-08-14",
  },
  {
    id: 107,
    name: "Ken Lim",
    email: "ken@example.com",
    username: "kenlim",
    role: "admin",
    status: "active",
    createdAt: "2025-04-26",
  },
  {
    id: 108,
    name: "Maya Rao",
    email: "maya@example.com",
    username: "mayarao",
    role: "agent",
    status: "pending",
    createdAt: "2025-06-09",
  },
]);

/** Search (debounced) */
const searchInput = ref("");
const search = ref("");
let t;
watch(searchInput, (v) => {
  clearTimeout(t);
  t = setTimeout(() => {
    search.value = v.trim().toLowerCase();
  }, 250);
});

/** Filters */
const filters = reactive({
  role: "",
  status: "",
  from: "",
  to: "",
});

/** Sorting */
const sort = reactive({
  key: "createdAt", // name | email | role | createdAt
  dir: "desc", // asc | desc
});

/** Pagination */
const page = reactive({
  index: 0,
  size: 10,
});

/** Derived: filter + sort */
const filteredAndSorted = computed(() => {
  let list = users.value.slice();

  // search
  if (search.value) {
    list = list.filter((u) => {
      const hay = `${u.name} ${u.email} ${u.username}`.toLowerCase();
      return hay.includes(search.value);
    });
  }

  // role/status
  if (filters.role) list = list.filter((u) => u.role === filters.role);
  if (filters.status) list = list.filter((u) => u.status === filters.status);

  // date range
  if (filters.from) {
    list = list.filter((u) => new Date(u.createdAt) >= new Date(filters.from));
  }
  if (filters.to) {
    const end = new Date(filters.to);
    end.setHours(23, 59, 59, 999);
    list = list.filter((u) => new Date(u.createdAt) <= end);
  }

  // sort
  list.sort((a, b) => {
    const A = a[sort.key];
    const B = b[sort.key];
    if (A == null && B == null) return 0;
    if (A == null) return 1;
    if (B == null) return -1;

    let cmp = 0;
    if (sort.key === "createdAt") {
      cmp = new Date(A) - new Date(B);
    } else {
      cmp = String(A).localeCompare(String(B));
    }
    return sort.dir === "asc" ? cmp : -cmp;
  });

  return list;
});

/** Paged slice */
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
    () => filters.from,
    () => filters.to,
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
const initials = (name = "") => {
  const parts = name.trim().split(/\s+/);
  return (
    (parts[0]?.[0] || "").toUpperCase() + (parts[1]?.[0] || "").toUpperCase()
  );
};

const prettyRole = (r) =>
  ({ admin: "Admin", agent: "Agent", user: "User" })[r] || r;
const prettyStatus = (s) =>
  ({ active: "Active", pending: "Pending", suspended: "Suspended" })[s] || s;

const roleChip = (r) =>
  ({
    admin: "bg-brand-100 text-brand-800",
    agent: "bg-slate-100 text-slate-700",
    user: "bg-slate-100 text-slate-700",
  })[r] || "bg-slate-100 text-slate-700";

const statusChip = (s) =>
  ({
    active:
      "inline-flex items-center rounded-full bg-brand-50 text-brand-800 px-2.5 py-0.5 text-xs font-medium",
    pending:
      "inline-flex items-center rounded-full bg-amber-50 text-amber-800 px-2.5 py-0.5 text-xs font-medium",
    suspended:
      "inline-flex items-center rounded-full bg-slate-200 text-slate-800 px-2.5 py-0.5 text-xs font-medium",
  })[s] ||
  "inline-flex items-center rounded-full bg-slate-100 text-slate-700 px-2.5 py-0.5 text-xs font-medium";

const formatDate = (iso) =>
  new Date(iso).toLocaleDateString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
  });

/** Paging controls */
const nextPage = () => {
  if (page.index < paged.value.totalPages - 1) page.index++;
};
const prevPage = () => {
  if (page.index > 0) page.index--;
};
</script>
