<template>
  <section class="p-4 sm:p-6">
    <div class="mx-auto max-w-7xl space-y-6">
      <!-- Header -->
      <div
        class="flex flex-col gap-4 md:flex-row md:items-end md:justify-between"
      >
        <div>
          <h1 class="text-2xl font-bold text-slate-900">
            Bilateral Trade Terms
          </h1>
          <p class="text-slate-500">
            Browse, filter and manage bilateral trade terms.
          </p>
        </div>
        <!-- Only allow creation for admins; show a disabled affordance otherwise -->
        <div>
          <RouterLink
            v-if="isAdmin"
            to="/trade-terms/add"
            class="inline-flex w-full items-center justify-center rounded-xl bg-primary px-4 py-2 text-sm font-medium text-white shadow-sm transition hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400 md:w-auto"
            role="button"
          >
            + New Bilateral Trade Term
          </RouterLink>

          <!-- <button
            v-else
            type="button"
            class="inline-flex w-full items-center justify-center rounded-xl bg-slate-100 px-4 py-2 text-sm font-medium text-slate-400 shadow-sm md:w-auto cursor-not-allowed"
            aria-disabled="true"
            title="Admins only"
            disabled
          >
            + New Bilateral Trade Term
          </button> -->
        </div>
      </div>

      <!-- Filters -->
      <div class="grid gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6">
        <!-- Search -->
        <div class="space-y-1 xl:col-span-2">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >Search</label
          >
          <div class="relative">
            <input
              v-model="searchInput"
              type="text"
              placeholder="HS code, country or description…"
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

        <!-- Origin ISO -->
        <div class="space-y-1">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >Origin (ISO)</label
          >
          <input
            v-model="filters.originIso"
            type="text"
            placeholder="e.g. CN"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>

        <!-- Destination ISO -->
        <div class="space-y-1">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >Destination (ISO)</label
          >
          <input
            v-model="filters.destIso"
            type="text"
            placeholder="e.g. HU"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>

        <!-- From Date -->
        <div class="space-y-1">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >From</label
          >
          <input
            v-model="filters.from"
            type="date"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>

        <!-- To Date -->
        <div class="space-y-1">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >To</label
          >
          <input
            v-model="filters.to"
            type="date"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          />
        </div>

        <!-- Status -->
        <div class="space-y-1">
          <label class="mb-1 block text-xs font-semibold text-slate-600"
            >Status</label
          >
          <select
            v-model="filters.status"
            class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
          >
            <option value="">All</option>
            <option value="incoming">Incoming</option>
            <option value="active">Active</option>
            <option value="expired">Expired</option>
          </select>
        </div>
      </div>

      <!-- Toolbar -->
      <div
        class="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm md:flex-row md:items-center md:justify-between"
      >
        <div class="flex flex-wrap items-center gap-1 text-xs text-slate-600">
          <span>Showing</span>
          <span class="font-medium text-slate-800">{{
            paged.items.length
          }}</span>
          <span>of</span>
          <span class="font-medium text-slate-800">{{
            filteredAndSorted.length
          }}</span>
          <span>bilateral trade terms</span>
        </div>

        <div class="flex flex-wrap items-center gap-2">
          <label class="text-xs text-slate-600">Sort by</label>
          <select
            v-model="sort.key"
            class="rounded-xl border border-slate-300 px-2 py-1.5 text-sm focus:ring-2 focus:ring-brand-400"
          >
            <option value="hs">HS Code</option>
            <option value="origin">Origin (ISO)</option>
            <option value="destination">Destination (ISO)</option>
            <option value="rate">Rate</option>
            <option value="status">Status</option>
            <option value="startDate">Start Date</option>
            <option value="endDate">End Date</option>
          </select>
          <button
            class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
            :aria-label="`Sort ${sort.dir === 'asc' ? 'descending' : 'ascending'}`"
            type="button"
            @click="sort.dir = sort.dir === 'asc' ? 'desc' : 'asc'"
          >
            <span v-if="sort.dir === 'asc'">▲</span><span v-else>▼</span>
          </button>

          <div class="flex items-center gap-1">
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

      <div
        v-if="loadError"
        class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700"
      >
        {{ loadError }}
      </div>

      <!-- Table -->
      <div
        class="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm"
      >
        <div class="overflow-x-auto">
          <table class="min-w-[920px] w-full table-fixed text-sm">
            <colgroup>
              <col class="w-[15%]" />
              <col class="w-[10%]" />
              <col class="w-[10%]" />
              <col class="w-[8%]" />
              <col class="w-[10%]" />
              <col class="w-[8%]" />
              <col class="w-[9%]" />
              <col class="w-[9%]" />
              <col class="w-[21%]" />
              <col class="w-[10%]" />
            </colgroup>
            <thead class="bg-slate-50 text-slate-600">
              <tr>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('hs')"
                >
                  <div class="flex items-center gap-1">
                    HS Code
                    <span v-if="sort.key === 'hs'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('origin')"
                >
                  <div class="flex items-center gap-1">
                    Origin
                    <span v-if="sort.key === 'origin'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('destination')"
                >
                  <div class="flex items-center gap-1">
                    Destination
                    <span v-if="sort.key === 'destination'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('rate')"
                >
                  <div class="flex items-center gap-1">
                    Rate
                    <span v-if="sort.key === 'rate'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('type')"
                >
                  <div class="flex items-center gap-1">
                    Type
                    <span v-if="sort.key === 'type'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('status')"
                >
                  <div class="flex items-center gap-1">
                    Status
                    <span v-if="sort.key === 'status'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('startDate')"
                >
                  <div class="flex items-center gap-1">
                    Start
                    <span v-if="sort.key === 'startDate'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th
                  class="px-4 py-3 text-left font-semibold cursor-pointer hover:bg-slate-100 transition-colors"
                  @click.stop="toggleSort('endDate')"
                >
                  <div class="flex items-center gap-1">
                    End
                    <span v-if="sort.key === 'endDate'" class="text-xs">{{
                      sort.dir === "asc" ? "▲" : "▼"
                    }}</span>
                  </div>
                </th>
                <th class="px-4 py-3 text-left font-semibold">Description</th>
                <th class="px-4 py-3 text-right font-semibold">Actions</th>
              </tr>
            </thead>
            <tbody v-if="loading && !rows.length">
              <tr>
                <td colspan="10" class="px-4 py-10 text-center text-slate-500">
                  Loading bilateral trade terms…
                </td>
              </tr>
            </tbody>
            <tbody v-else>
              <tr
                v-for="tariff in paged.items"
                :key="rowKey(tariff)"
                :class="[
                  'border-t border-slate-100 transition-colors hover:bg-brand-50/50',
                  isExpired(tariff) ? 'opacity-60' : '',
                ]"
              >
                <td class="px-4 py-3">
                  <RouterLink
                    :to="`/trade-terms/${tariff.id}`"
                    class="text-brand-800 hover:underline"
                  >
                    {{ hs(tariff) || "—" }}
                  </RouterLink>
                  <div
                    v-if="tariff.appliesToAllHsCodes"
                    class="mt-0.5 text-xs text-slate-400"
                  >
                    Applies to all HS codes
                  </div>
                  <div
                    v-else-if="tariff.primaryHsCodeObj?.description"
                    class="mt-0.5 text-xs text-slate-400"
                  >
                    {{ tariff.primaryHsCodeObj.description }}
                  </div>
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ originIso(tariff) || "—" }}
                  <div
                    v-if="tariff.originCountry?.name"
                    class="text-xs text-slate-500"
                  >
                    {{ tariff.originCountry.name }}
                  </div>
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ destIso(tariff) || "—" }}
                  <div
                    v-if="tariff.destinationCountry?.name"
                    class="text-xs text-slate-500"
                  >
                    {{ tariff.destinationCountry.name }}
                  </div>
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ formatRate(tariff.rate) }}
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ formatType(tariff.type) }}
                </td>
                <td class="px-4 py-3">
                  <span :class="statusChip(getTariffStatus(tariff))">
                    {{ prettyStatus(getTariffStatus(tariff)) }}
                  </span>
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ formatDate(tariff.startDate) }}
                </td>
                <td class="px-4 py-3 text-slate-700">
                  {{ formatDate(tariff.endDate) || "-" }}
                </td>
                <td class="px-4 py-3 text-slate-700">
                  <span :title="tariff.description">{{
                    truncate(tariff.description, 64)
                  }}</span>
                </td>
                <td class="px-4 py-3 text-right">
                  <div class="flex items-center justify-end gap-2">
                    <button
                      v-if="isLoggedIn"
                      type="button"
                      :class="[
                        'inline-flex items-center justify-center rounded-lg border p-2 transition-colors',
                        subscribedTariffsMap[tariff.id]
                          ? 'border-blue-400 bg-blue-50 hover:bg-blue-100'
                          : 'border-slate-300 hover:border-brand-400 hover:bg-slate-50',
                      ]"
                      :aria-label="
                        subscribedTariffsMap[tariff.id]
                          ? `Unsubscribe from bilateral trade term ${hs(tariff)}`
                          : `Subscribe to bilateral trade term ${hs(tariff)}`
                      "
                      @click="toggleNotification(tariff.id)"
                    >
                      <svg
                        xmlns="http://www.w3.org/2000/svg"
                        :class="[
                          'h-4 w-4 transition-colors',
                          subscribedTariffsMap[tariff.id]
                            ? 'text-blue-600'
                            : 'text-slate-600',
                        ]"
                        :fill="
                          subscribedTariffsMap[tariff.id]
                            ? 'currentColor'
                            : 'none'
                        "
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                        stroke-width="2"
                      >
                        <path
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
                        />
                      </svg>
                    </button>
                    <button
                      v-else
                      type="button"
                      class="inline-flex items-center justify-center rounded-lg border p-2 transition-colors border-slate-200 text-slate-300 bg-slate-50 cursor-not-allowed"
                      aria-disabled="true"
                      :aria-label="`Login to manage subscription for ${hs(tariff)}`"
                      title="Log in to manage subscriptions"
                      disabled
                    >
                      <svg
                        xmlns="http://www.w3.org/2000/svg"
                        class="h-4 w-4 text-slate-300"
                        fill="none"
                        viewBox="0 0 24 24"
                        stroke="currentColor"
                        stroke-width="2"
                      >
                        <path
                          stroke-linecap="round"
                          stroke-linejoin="round"
                          d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9"
                        />
                      </svg>
                    </button>
                    <template v-if="isAdmin">
                      <RouterLink
                        :to="`/trade-terms/${tariff.id}`"
                        class="inline-flex items-center justify-center rounded-lg border border-slate-300 p-2 transition-colors hover:border-brand-400 hover:bg-slate-50"
                        role="button"
                        :aria-label="`Edit bilateral trade term ${hs(tariff)}`"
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
                    </template>
                    <template v-else>
                      <button
                        type="button"
                        class="inline-flex items-center justify-center rounded-lg border border-slate-200 p-2 text-slate-300 bg-slate-50 cursor-not-allowed"
                        aria-disabled="true"
                        :aria-label="`Edit bilateral trade term ${hs(tariff)} (admins only)`"
                        title="Admins only"
                        disabled
                      >
                        <svg
                          xmlns="http://www.w3.org/2000/svg"
                          class="h-4 w-4 text-slate-300"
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
                      </button>
                    </template>
                  </div>
                </td>
              </tr>

              <tr v-if="!paged.items.length">
                <td colspan="10" class="px-4 py-10 text-center text-slate-500">
                  No bilateral trade terms found.
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      <div
        v-if="(loadingMore || isPreloading) && rows.length"
        class="flex items-center gap-2 text-xs text-slate-500"
      >
        <svg class="h-4 w-4 animate-spin" viewBox="0 0 24 24" fill="none">
          <circle
            class="opacity-25"
            cx="12"
            cy="12"
            r="10"
            stroke="currentColor"
            stroke-width="4"
          ></circle>
          <path
            class="opacity-75"
            fill="currentColor"
            d="M4 12a8 8 0 018-8v4a4 4 0 00-4 4H4z"
          ></path>
        </svg>
        Loading additional bilateral trade terms… {{ rows.length }} loaded
      </div>

      <!-- Pagination -->
      <div
        class="flex flex-col gap-3 rounded-2xl border border-slate-200 bg-white px-4 py-3 shadow-sm sm:flex-row sm:items-center sm:justify-between"
      >
        <div class="text-xs text-slate-600">
          Page
          <span class="font-medium text-slate-800">{{ page.index + 1 }}</span>
          of
          <span class="font-medium text-slate-800">{{ paged.totalPages }}</span>
        </div>
        <div class="flex items-center gap-2">
          <button
            class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
            :disabled="page.index === 0"
            type="button"
            @click="prevPage"
          >
            Prev
          </button>
          <button
            class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm transition hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
            :disabled="page.index >= paged.totalPages - 1"
            type="button"
            @click="nextPage"
          >
            Next
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { inject, onMounted, reactive, ref, computed, watch } from "vue";
import { http, buildHttpErrorMessage } from "@/lib/http";
import { API_CONFIG } from "@/config/api";
import { useAuthStore } from "@/stores/auth";

const showMessage = inject("showMessage");
const authStore = useAuthStore();

// Determine admin privileges from common identity shapes.
const isAdmin = computed(() => {
  const me = authStore.me || {};
  if (!me) return false;
  // Common flags
  if (me.isAdmin === true || me.admin === true) return true;
  // role as string
  if (typeof me.role === "string" && me.role.toLowerCase() === "admin")
    return true;
  // roles as array or comma-separated string
  const roles = me.roles || me.role || "";
  if (Array.isArray(roles)) {
    if (
      roles.some(
        (r) =>
          String(r).toLowerCase() === "admin" ||
          String(r).toLowerCase() === "administrator",
      )
    )
      return true;
  } else if (typeof roles === "string") {
    const parts = roles
      .split(/[ ,;|]/)
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
    if (parts.includes("admin") || parts.includes("administrator")) return true;
  }
  // group membership
  if (
    Array.isArray(me.groups) &&
    me.groups.some((g) => String(g).toLowerCase().includes("admin"))
  )
    return true;
  // AWS Cognito often stores groups in the `cognito:groups` claim/key
  const cognitoGroups = me["cognito:groups"];
  if (
    Array.isArray(cognitoGroups) &&
    cognitoGroups.some((g) => String(g).toLowerCase().includes("admin"))
  )
    return true;
  if (typeof cognitoGroups === "string") {
    const parts = cognitoGroups
      .split(/[ ,;|]/)
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
    if (parts.includes("admin") || parts.includes("administrator")) return true;
  }
  return false;
});

// Simple logged-in check used to gate UI (presence of a user identifier)
const isLoggedIn = computed(() => {
  const me = authStore.me || {};
  return Boolean(me?.sub || me?.uuid || me?.id || me?.email);
});

const rows = ref([]);
const loading = ref(true);
const loadingMore = ref(false);
const isPreloading = ref(false);
const loadError = ref("");
const serverCursor = ref(null);
const serverHasMore = ref(true);
const SERVER_BATCH_SIZE = 150;
const knownTradeTermIds = new Set();

// Subscribed trade terms state
const subscribedTariffs = ref([]);
// Map for faster lookup on trade term table load
const subscribedTariffsMap = computed(() => {
  const map = {};
  subscribedTariffs.value.forEach((st) => {
    const tariffId = st.tariffId;
    map[tariffId] = st;
  });
  return map;
});

const isExpired = (tariff) => {
  if (!tariff.endDate) return false;
  const endDate = new Date(tariff.endDate);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return endDate < today;
};

const normalizeType = (value) => (value ?? "").toString().trim();
const formatType = (value) => normalizeType(value) || "—";

const getTariffStatus = (tariff) => {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const startDate = new Date(tariff.startDate);
  startDate.setHours(0, 0, 0, 0);

  if (startDate > today) return "incoming";
  if (!tariff.endDate) return "active";

  const endDate = new Date(tariff.endDate);
  endDate.setHours(0, 0, 0, 0);
  return endDate < today ? "expired" : "active";
};

const prettyStatus = (s) =>
  ({
    incoming: "Incoming",
    active: "Active",
    expired: "Expired",
  })[s] || s;

const statusChip = (s) =>
  ({
    incoming:
      "inline-flex items-center rounded-full bg-blue-50 text-blue-800 px-2.5 py-0.5 text-xs font-medium",
    active:
      "inline-flex items-center rounded-full bg-brand-50 text-brand-800 px-2.5 py-0.5 text-xs font-medium",
    expired:
      "inline-flex items-center rounded-full bg-slate-200 text-slate-800 px-2.5 py-0.5 text-xs font-medium",
  })[s] ||
  "inline-flex items-center rounded-full bg-slate-100 text-slate-700 px-2.5 py-0.5 text-xs font-medium";

const mapTariff = (tariff) => {
  if (!tariff) return null;
  const backendHs = tariff.hsCode
    ? {
        ...tariff.hsCode,
        hscode: tariff.hsCode?.hscode ?? tariff.hsCode?.hsCode ?? "",
      }
    : null;

  const normalizedHsCodes = Array.isArray(tariff.hsCodes)
    ? tariff.hsCodes
        .map((code) => ({
          ...code,
          hscode: code?.hscode ?? code?.hsCode ?? "",
        }))
        .filter((code) => code.hscode)
    : [];

  if (
    backendHs?.hscode &&
    !normalizedHsCodes.some((c) => c.hscode === backendHs.hscode)
  ) {
    normalizedHsCodes.unshift(backendHs);
  }

  const hsCodeLabel = tariff.appliesToAllHsCodes
    ? "All HS codes"
    : normalizedHsCodes.map((code) => code.hscode).join(", ");
  const primaryHsCodeObj = tariff.appliesToAllHsCodes
    ? null
    : normalizedHsCodes.length
      ? normalizedHsCodes[0]
      : backendHs;

  const fallbackId = `${hsCodeLabel || primaryHsCodeObj?.hscode || "NA"}-${tariff?.originCountry?.isocode ?? "NA"}-${tariff?.destinationCountry?.isocode ?? "NA"}-${tariff?.startDate ?? "NA"}`;
  const resolvedId = tariff.id ?? tariff.tariffId ?? fallbackId;
  return {
    ...tariff,
    type: normalizeType(tariff.type),
    id: resolvedId,
    hsCodes: normalizedHsCodes,
    hsCodeLabel,
    primaryHsCode: primaryHsCodeObj?.hscode ?? null,
    primaryHsCodeObj,
  };
};

async function fetchNextChunk({ initial = false } = {}) {
  const params = { limit: SERVER_BATCH_SIZE };
  const requestCursor = serverCursor.value;
  if (requestCursor != null) {
    params.cursor = requestCursor;
  }

  if (!initial) {
    loadingMore.value = true;
  }

  try {
    const { data } = await http.get(`${API_CONFIG.ENDPOINTS.TARIFFS}/public`, {
      params,
    });
    const items = Array.isArray(data?.items) ? data.items : [];

    const appended = [];
    for (const raw of items) {
      const normalized = mapTariff(raw);
      if (!normalized || knownTradeTermIds.has(normalized.id)) continue;
      knownTradeTermIds.add(normalized.id);
      appended.push(normalized);
    }

    if (appended.length) {
      rows.value = initial ? appended : rows.value.concat(appended);
    } else if (initial) {
      rows.value = [];
    }

    const hasMoreFlag = Boolean(data?.hasMore && items.length > 0);
    const lastRaw = items.length ? items[items.length - 1] : null;
    const fallbackCursor = lastRaw?.id ?? lastRaw?.tariffId ?? null;
    const proposedNextCursor = hasMoreFlag
      ? (data?.nextCursor ?? fallbackCursor)
      : null;
    const canAdvance =
      hasMoreFlag &&
      proposedNextCursor != null &&
      proposedNextCursor !== requestCursor;

    serverHasMore.value = canAdvance;
    serverCursor.value = canAdvance ? proposedNextCursor : null;

    return appended.length;
  } catch (err) {
    const { parsed, message } = buildHttpErrorMessage(err);
    if (initial) {
      loadError.value = parsed.message;
    }
    serverHasMore.value = false;
    serverCursor.value = null;
    showMessage && showMessage("danger", message);
    if (err && typeof err === "object") {
      // prevent duplicate surface in upstream catch blocks
      err.__notified = true;
    }
    throw err;
  } finally {
    if (!initial) {
      loadingMore.value = false;
    }
  }
}

async function preloadRemaining() {
  if (isPreloading.value || !serverHasMore.value) return;
  isPreloading.value = true;
  try {
    while (serverHasMore.value) {
      await fetchNextChunk();
    }
  } catch (err) {
    if (!err?.__notified) {
      const { message } = buildHttpErrorMessage(err);
      showMessage && showMessage("danger", message);
      if (err && typeof err === "object") err.__notified = true;
    }
  } finally {
    isPreloading.value = false;
  }
}

async function loadAll() {
  loading.value = true;
  loadError.value = "";
  rows.value = [];
  serverCursor.value = null;
  serverHasMore.value = true;
  knownTradeTermIds.clear();

  try {
    await fetchNextChunk({ initial: true });
    if (serverHasMore.value) {
      preloadRemaining();
    }
  } catch (err) {
    if (!err?.__notified) {
      const { message } = buildHttpErrorMessage(err);
      showMessage && showMessage("danger", message);
      if (err && typeof err === "object") err.__notified = true;
    }
  } finally {
    loading.value = false;
  }
}

/** Quick getters for nested props */
const hs = (r) => {
  if (r?.hsCodeLabel) return r.hsCodeLabel;
  if (r?.appliesToAllHsCodes) return "All HS codes";
  if (Array.isArray(r?.hsCodes) && r.hsCodes.length) {
    return r.hsCodes
      .map((c) => c.hscode ?? c.hsCode)
      .filter(Boolean)
      .join(", ");
  }
  return r?.primaryHsCode ?? r?.hsCode?.hscode ?? r?.hsCode?.hsCode ?? "";
};
const originIso = (r) => r?.originCountry?.isocode ?? "";
const destIso = (r) => r?.destinationCountry?.isocode ?? "";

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
  originIso: "",
  destIso: "",
  from: "",
  to: "",
  status: "",
});

/** Sorting */
const sort = reactive({ key: "startDate", dir: "desc" }); // keys: 'hs' | 'origin' | 'destination' | 'rate' | 'type' | 'status' | 'startDate' | 'endDate'

/** Pagination */
const page = reactive({ index: 0, size: 10 });

/** Derived */
const filteredAndSorted = computed(() => {
  let list = rows.value.slice();

  // search across hs code, desc, country names & ISO
  if (search.value) {
    list = list.filter((r) => {
      const hay = [
        hs(r),
        r?.primaryHsCodeObj?.description ?? "",
        Array.isArray(r?.hsCodes)
          ? r.hsCodes.map((c) => c?.description ?? "").join(" ")
          : "",
        r?.description ?? "",
        normalizeType(r?.type),
        r?.originCountry?.name ?? "",
        originIso(r),
        r?.destinationCountry?.name ?? "",
        destIso(r),
      ]
        .join(" ")
        .toLowerCase();
      return hay.includes(search.value);
    });
  }

  // filters (compare ISO codes)
  if (filters.originIso) {
    list = list.filter(
      (r) => originIso(r).toLowerCase() === filters.originIso.toLowerCase(),
    );
  }
  if (filters.destIso) {
    list = list.filter(
      (r) => destIso(r).toLowerCase() === filters.destIso.toLowerCase(),
    );
  }

  // date range on startDate
  if (filters.from) {
    list = list.filter(
      (r) => r.startDate && new Date(r.startDate) >= new Date(filters.from),
    );
  }
  if (filters.to) {
    const end = new Date(filters.to);
    end.setHours(23, 59, 59, 999);
    list = list.filter((r) => r.startDate && new Date(r.startDate) <= end);
  }

  // status filter
  if (filters.status) {
    list = list.filter((r) => getTariffStatus(r) === filters.status);
  }

  // sort
  list.sort((a, b) => {
    let A, B;
    switch (sort.key) {
      case "hs":
        A = hs(a);
        B = hs(b);
        break;
      case "origin":
        A = originIso(a);
        B = originIso(b);
        break;
      case "destination":
        A = destIso(a);
        B = destIso(b);
        break;
      case "rate":
        A = Number(a.rate);
        B = Number(b.rate);
        break;
      case "type":
        A = normalizeType(a.type);
        B = normalizeType(b.type);
        break;
      case "status":
        A = getTariffStatus(a);
        B = getTariffStatus(b);
        break;
      case "startDate":
        A = new Date(a.startDate);
        B = new Date(b.startDate);
        break;
      case "endDate":
        A = a.endDate ? new Date(a.endDate) : 0;
        B = b.endDate ? new Date(b.endDate) : 0;
        break;
    }
    if (A == null && B == null) return 0;
    if (A == null) return 1;
    if (B == null) return -1;
    const cmp =
      A instanceof Date
        ? A - B
        : typeof A === "number"
          ? A - B
          : String(A).localeCompare(String(B));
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
    () => filters.originIso,
    () => filters.destIso,
    () => filters.from,
    () => filters.to,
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

/** Helpers */
const rowKey = (r) =>
  r?.id ??
  `${hs(r) || "NA"}-${originIso(r) || "NA"}-${destIso(r) || "NA"}-${r?.startDate || "NA"}`;
const truncate = (s, n) =>
  s && s.length > n ? s.slice(0, n - 1) + "…" : s || "";
const formatDate = (iso) =>
  iso
    ? new Date(iso).toLocaleDateString(undefined, {
        year: "numeric",
        month: "short",
        day: "numeric",
      })
    : "";
const formatRate = (val) => {
  if (val == null) return "-";
  const numeric = Number(val);
  if (!Number.isFinite(numeric)) return "-";
  const display = Math.abs(numeric) <= 1 ? numeric * 100 : numeric;
  return `${display.toFixed(2)}%`;
};

const nextPage = () => {
  if (page.index < paged.value.totalPages - 1) page.index++;
};
const prevPage = () => {
  if (page.index > 0) page.index--;
};

const toggleSort = (key) => {
  if (sort.key === key) {
    sort.dir = sort.dir === "asc" ? "desc" : "asc";
  } else {
    sort.key = key;
    sort.dir = "asc";
  }
};

// Fetch user's subscribed trade terms from backend
async function fetchSubscribedTariffs() {
  const userUuid = authStore.me?.sub || authStore.me?.uuid;
  if (!userUuid) {
    return;
  }

  try {
    const { data } = await http.post(
      `${API_CONFIG.ENDPOINTS.USER_TARIFFS_SUBSCRIPTIONS}/usersubscriptions`,
      {
        userId: userUuid,
      },
    );
    // Store the data in the subscribedTariffs state
    subscribedTariffs.value = data;
  } catch (err) {
    subscribedTariffs.value = [];
    const { message } = buildHttpErrorMessage(err);
    showMessage &&
      showMessage("warning", message || "Failed to load subscriptions");
  }
}

// Save a trade term (subscribe)
async function saveTariff(tariff) {
  const userUuid = authStore.me?.sub || authStore.me?.uuid;
  if (!userUuid) {
    showMessage && showMessage("danger", "Please log in to save trade terms");
    return;
  }

  try {
    const { data } = await http.post(
      `${API_CONFIG.ENDPOINTS.USER_TARIFFS_SUBSCRIPTIONS}/subscribe`,
      null,
      {
        params: {
          userId: userUuid,
          tariffId: tariff.id,
        },
      },
    );
    // Refresh subscriptions list after subscribing
    await fetchSubscribedTariffs();
    showMessage &&
      showMessage(
        "success",
        "Successfully subscribed to bilateral trade term!",
      );
    return data;
  } catch (err) {
    const { message } = buildHttpErrorMessage(err);
    showMessage && showMessage("danger", `Failed to subscribe: ${message}`);
    throw err;
  }
}

// Unsubscribe from a trade term
async function deleteSubscribedTariff(userUuid, tariffId) {
  try {
    await http.post(
      `${API_CONFIG.ENDPOINTS.USER_TARIFFS_SUBSCRIPTIONS}/unsubscribe`,
      null,
      {
        params: {
          userId: userUuid,
          tariffId,
        },
      },
    );
    // Refresh subscriptions list after unsubscribing
    await fetchSubscribedTariffs();
    showMessage &&
      showMessage(
        "success",
        "Successfully unsubscribed from bilateral trade term",
      );
  } catch (err) {
    const { message } = buildHttpErrorMessage(err);
    showMessage && showMessage("danger", `Failed to unsubscribe: ${message}`);
    throw err;
  }
}

// Toggle save/unsave (subscribe/unsubscribe)
const toggleNotification = async (tariffId) => {
  const userUuid = authStore.me?.sub || authStore.me?.uuid;
  if (!userUuid) {
    showMessage &&
      showMessage("danger", "Please log in to manage subscriptions");
    return;
  }

  const savedRecord = subscribedTariffsMap.value[tariffId];

  try {
    if (savedRecord) {
      await deleteSubscribedTariff(userUuid, tariffId);
    } else {
      const tariff = rows.value.find((t) => t.id === tariffId);
      if (tariff) {
        await saveTariff(tariff);
      }
    }
  } catch (err) {
    if (!err?.__notified) {
      const { message } = buildHttpErrorMessage(err);
      showMessage && showMessage("danger", message);
      if (err && typeof err === "object") err.__notified = true;
    }
  }
};

onMounted(async () => {
  await loadAll();
  await fetchSubscribedTariffs();
});
</script>
