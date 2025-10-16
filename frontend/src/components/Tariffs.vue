<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Tariffs</h1>
        <p class="text-slate-500">Browse, filter and manage tariffs.</p>
      </div>
      <div class="flex items-center gap-2">
        <RouterLink
          to="/Tariffs/add"
          class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
          role="button"
        >
          + New Tariff
        </RouterLink>
      </div>
    </div>

    <!-- Filters -->
    <div class="mb-8 grid grid-cols-6 gap-3">
      <!-- Search -->
      <div class="col-span-1">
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
      <div class="col-span-1">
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
      <div class="col-span-1">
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
      <div class="col-span-1">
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
      <div class="col-span-1">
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
      <div class="col-span-1">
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
    <div class="mb-3 flex items-center justify-between gap-3">
      <div class="text-xs text-slate-600">
        Showing
        <span class="font-medium text-slate-800">{{ paged.items.length }}</span>
        of
        <span class="font-medium text-slate-800">{{
          filteredAndSorted.length
        }}</span>
        tariffs
      </div>

      <div class="flex items-center gap-2">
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
      <table class="min-w-full text-sm table-fixed">
        <colgroup>
          <col class="w-[15%]" />
          <col class="w-[10%]" />
          <col class="w-[10%]" />
          <col class="w-[8%]" />
          <col class="w-[8%]" />
          <col class="w-[9%]" />
          <col class="w-[9%]" />
          <col class="w-[23%]" />
          <col class="w-[8%]" />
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
        <tbody>
          <tr
            v-for="t in paged.items"
            :key="rowKey(t)"
            :class="[
              'border-t border-slate-100 hover:bg-brand-50/50 transition-colors',
              isExpired(t) ? 'opacity-50' : '',
            ]"
          >
            <td class="px-4 py-3">
              <RouterLink
                :to="`/Tariffs/${t._id}`"
                class="text-brand-800 hover:underline"
              >
                {{ hs(t) || "—" }}
              </RouterLink>
              <div
                v-if="t.hsCode?.description"
                class="text-xs text-slate-400 mt-0.5"
              >
                {{ t.hsCode.description }}
              </div>
            </td>

            <td class="px-4 py-3 text-slate-700">
              {{ originIso(t) || "—" }}
              <div v-if="t.originCountry?.name" class="text-xs text-slate-500">
                {{ t.originCountry.name }}
              </div>
            </td>

            <td class="px-4 py-3 text-slate-700">
              {{ destIso(t) || "—" }}
              <div
                v-if="t.destinationCountry?.name"
                class="text-xs text-slate-500"
              >
                {{ t.destinationCountry.name }}
              </div>
            </td>

            <td class="px-4 py-3 text-slate-700">{{ formatRate(t.rate) }}</td>
            <td class="px-4 py-3">
              <span :class="statusChip(getTariffStatus(t))">{{
                prettyStatus(getTariffStatus(t))
              }}</span>
            </td>
            <td class="px-4 py-3 text-slate-700">
              {{ formatDate(t.startDate) }}
            </td>
            <td class="px-4 py-3 text-slate-700">
              {{ formatDate(t.endDate) || "-" }}
            </td>

            <td class="px-4 py-3 text-slate-700">
              <span :title="t.description">{{
                truncate(t.description, 64)
              }}</span>
            </td>

            <td class="px-4 py-3 text-right">
              <RouterLink
                :to="`/Tariffs/${t._id}`"
                class="inline-flex items-center justify-center rounded-lg border border-slate-300 p-2 hover:bg-slate-50 hover:border-brand-400 transition-colors"
                role="button"
                :aria-label="`Edit tariff ${hs(t)}`"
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
            </td>
          </tr>

          <tr v-if="!paged.items.length">
            <td colspan="9" class="px-4 py-10 text-center text-slate-500">
              No tariffs found.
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
import { inject, onMounted, reactive, ref, computed, watch } from "vue";
import { http, parseHttpError } from "@/lib/http";
import { LoadingScreen } from "@/components/LoadingScreen";

const showMessage = inject("showMessage");

let loadingScreen = null;

const rows = ref([]);
const loading = ref(true);
const loadError = ref("");

const isExpired = (tariff) => {
  if (!tariff.endDate) return false;
  const endDate = new Date(tariff.endDate);
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return endDate < today;
};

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

async function loadAll() {
  loading.value = true;
  loadError.value = "";

  // Show loading screen
  if (!loadingScreen) {
    loadingScreen = new LoadingScreen();
  }
  loadingScreen.show();

  try {
    const { data } = await http.get("/tariffs/public");

    // Simulate progress updates (since we don't have real progress tracking)
    let progress = 0;
    const progressInterval = setInterval(() => {
      progress += 20;
      loadingScreen.updateProgress(progress);
      if (progress >= 100) {
        clearInterval(progressInterval);
      }
    }, 100);

    rows.value = (data || []).map((t, idx) => ({ ...t, _id: idx + 1 }));

    // Complete the progress
    loadingScreen.updateProgress(100);
  } catch (err) {
    loadingScreen.hide(); // Hide on error
    const e = parseHttpError(err);
    loadError.value = e.message;
    showMessage && showMessage("danger", e.message);
  } finally {
    loading.value = false;
  }
}

/** Quick getters for nested props */
const hs = (r) => r?.hsCode?.hscode ?? "";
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
const sort = reactive({ key: "startDate", dir: "desc" }); // keys: 'hs' | 'origin' | 'destination' | 'rate' | 'startDate' | 'endDate'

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
        r?.hsCode?.description ?? "",
        r?.description ?? "",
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
  `${hs(r) || "NA"}-${originIso(r) || "NA"}-${destIso(r) || "NA"}-${r.startDate || "NA"}`;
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
const formatRate = (val) =>
  val == null
    ? "—"
    : `${(Number(val) <= 1 ? Number(val) * 100 : Number(val)).toFixed(2)}%`;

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

onMounted(loadAll);
</script>
