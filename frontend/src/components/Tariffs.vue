<template>
  <section class="tariffs-wrapper">
    <!-- Header -->
    <div class="header-section">
      <div>
        <h1 class="page-title">Tariffs</h1>
        <p class="page-subtitle">Browse, filter and manage tariffs.</p>
      </div>
      <div class="header-actions">
        <RouterLink to="/Tariffs/add" class="add-button" role="button">
          + New Tariff
        </RouterLink>
      </div>
    </div>

    <!-- Filters -->
    <div class="filters-grid">
      <!-- Search -->
      <div class="filter-item">
        <label class="filter-label">Search</label>
        <div class="search-input-wrapper">
          <input
            v-model="searchInput"
            type="text"
            placeholder="HS code, country or description…"
            class="filter-input search-input"
          />
          <svg
            class="search-icon"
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
      <div class="filter-item">
        <label class="filter-label">Origin (ISO)</label>
        <input
          v-model="filters.originIso"
          type="text"
          placeholder="e.g. CN"
          class="filter-input"
        />
      </div>

      <!-- Destination ISO -->
      <div class="filter-item">
        <label class="filter-label">Destination (ISO)</label>
        <input
          v-model="filters.destIso"
          type="text"
          placeholder="e.g. HU"
          class="filter-input"
        />
      </div>

      <!-- From Date -->
      <div class="filter-item">
        <label class="filter-label">From</label>
        <input v-model="filters.from" type="date" class="filter-input" />
      </div>

      <!-- To Date -->
      <div class="filter-item">
        <label class="filter-label">To</label>
        <input v-model="filters.to" type="date" class="filter-input" />
      </div>

      <!-- Status -->
      <div class="filter-item">
        <label class="filter-label">Status</label>
        <select v-model="filters.status" class="filter-input">
          <option value="">All</option>
          <option value="incoming">Incoming</option>
          <option value="active">Active</option>
          <option value="expired">Expired</option>
        </select>
      </div>
    </div>

    <!-- Toolbar -->
    <div class="toolbar">
      <div class="toolbar-info">
        Showing
        <span class="toolbar-number">{{ paged.items.length }}</span>
        of
        <span class="toolbar-number">{{ filteredAndSorted.length }}</span>
        tariffs
      </div>

      <div class="toolbar-controls">
        <label class="toolbar-label">Sort by</label>
        <select v-model="sort.key" class="toolbar-select">
          <option value="hs">HS Code</option>
          <option value="origin">Origin (ISO)</option>
          <option value="destination">Destination (ISO)</option>
          <option value="rate">Rate</option>
          <option value="status">Status</option>
          <option value="startDate">Start Date</option>
          <option value="endDate">End Date</option>
        </select>
        <button
          class="sort-button"
          :aria-label="`Sort ${sort.dir === 'asc' ? 'descending' : 'ascending'}`"
          type="button"
          @click="sort.dir = sort.dir === 'asc' ? 'desc' : 'asc'"
        >
          <span v-if="sort.dir === 'asc'">▲</span><span v-else>▼</span>
        </button>

        <div class="per-page-wrapper">
          <label class="toolbar-label">Per page</label>
          <select v-model.number="page.size" class="toolbar-select">
            <option :value="10">10</option>
            <option :value="25">25</option>
            <option :value="50">50</option>
          </select>
        </div>
      </div>
    </div>

    <!-- Table -->
    <div class="table-container">
      <table class="tariffs-table">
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
        <thead class="table-header">
          <tr>
            <th class="table-th" @click.stop="toggleSort('hs')">
              <div class="th-content">
                HS Code
                <span v-if="sort.key === 'hs'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('origin')">
              <div class="th-content">
                Origin
                <span v-if="sort.key === 'origin'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('destination')">
              <div class="th-content">
                Destination
                <span
                  v-if="sort.key === 'destination'"
                  class="sort-indicator"
                  >{{ sort.dir === "asc" ? "▲" : "▼" }}</span
                >
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('rate')">
              <div class="th-content">
                Rate
                <span v-if="sort.key === 'rate'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('status')">
              <div class="th-content">
                Status
                <span v-if="sort.key === 'status'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('startDate')">
              <div class="th-content">
                Start
                <span v-if="sort.key === 'startDate'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th" @click.stop="toggleSort('endDate')">
              <div class="th-content">
                End
                <span v-if="sort.key === 'endDate'" class="sort-indicator">{{
                  sort.dir === "asc" ? "▲" : "▼"
                }}</span>
              </div>
            </th>
            <th class="table-th no-sort">Description</th>
            <th class="table-th no-sort text-right">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr
            v-for="t in paged.items"
            :key="rowKey(t)"
            :class="['table-row', isExpired(t) ? 'expired-row' : '']"
          >
            <td class="table-td">
              <RouterLink :to="`/Tariffs/${t._id}`" class="table-link">
                {{ hs(t) || "—" }}
              </RouterLink>
              <div v-if="t.hsCode?.description" class="table-subtitle">
                {{ t.hsCode.description }}
              </div>
            </td>

            <td class="table-td">
              {{ originIso(t) || "—" }}
              <div v-if="t.originCountry?.name" class="table-subtitle">
                {{ t.originCountry.name }}
              </div>
            </td>

            <td class="table-td">
              {{ destIso(t) || "—" }}
              <div v-if="t.destinationCountry?.name" class="table-subtitle">
                {{ t.destinationCountry.name }}
              </div>
            </td>

            <td class="table-td">{{ formatRate(t.rate) }}</td>
            <td class="table-td">
              <span :class="statusChip(getTariffStatus(t))">{{
                prettyStatus(getTariffStatus(t))
              }}</span>
            </td>
            <td class="table-td">
              {{ formatDate(t.startDate) }}
            </td>
            <td class="table-td">
              {{ formatDate(t.endDate) || "-" }}
            </td>

            <td class="table-td">
              <span :title="t.description">{{
                truncate(t.description, 64)
              }}</span>
            </td>

            <td class="table-td text-right">
              <RouterLink
                :to="`/Tariffs/${t._id}`"
                class="action-button"
                role="button"
                :aria-label="`Edit tariff ${hs(t)}`"
              >
                <svg
                  xmlns="http://www.w3.org/2000/svg"
                  class="action-icon"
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
            <td colspan="9" class="empty-state">No tariffs found.</td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Pagination -->
    <div class="pagination">
      <div class="pagination-info">
        Page
        <span class="pagination-number">{{ page.index + 1 }}</span> of
        <span class="pagination-number">{{ paged.totalPages }}</span>
      </div>
      <div class="pagination-controls">
        <button
          class="pagination-button"
          :disabled="page.index === 0"
          type="button"
          @click="prevPage"
        >
          Prev
        </button>
        <button
          class="pagination-button"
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

const showMessage = inject("showMessage");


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

  try {
    const { data } = await http.get("/tariffs/public");
    rows.value = (data || []).map((t, idx) => ({ ...t, _id: idx + 1 }));
  } catch (err) {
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
let searchTimeout;
watch(searchInput, (v) => {
  if (searchTimeout) {
    window.clearTimeout(searchTimeout);
  }
  searchTimeout = window.setTimeout(() => {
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

<style scoped>
* {
  box-sizing: border-box;
}

.tariffs-wrapper {
  height: 100%;
  padding: 24px;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
  background: #ebe7d1;
}

/* Header */
.header-section {
  margin-bottom: 24px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
}

.page-title {
  font-size: 28px;
  font-weight: 600;
  color: #3d3530;
  letter-spacing: -0.5px;
  margin-bottom: 4px;
}

.page-subtitle {
  font-size: 14px;
  color: rgba(109, 98, 86, 0.7);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.add-button {
  background: linear-gradient(135deg, #c17b63 0%, #a65f47 100%);
  color: white;
  padding: 10px 18px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.3);
}

.add-button:hover {
  background: linear-gradient(135deg, #d08b73 0%, #b66f57 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(193, 123, 99, 0.4);
}

/* Filters */
.filters-grid {
  margin-bottom: 20px;
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.filter-item {
  display: flex;
  flex-direction: column;
}

.filter-label {
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 600;
  color: rgba(109, 98, 86, 0.8);
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.filter-input {
  width: 100%;
  padding: 8px 12px;
  border-radius: 10px;
  border: 1px solid rgba(139, 125, 107, 0.2);
  background: rgba(255, 255, 255, 0.8);
  color: #3d3530;
  font-size: 13px;
  transition: all 0.2s ease;
}

.filter-input:focus {
  outline: none;
  border-color: #c17b63;
  background: white;
  box-shadow: 0 0 0 3px rgba(193, 123, 99, 0.1);
}

.search-input-wrapper {
  position: relative;
}

.search-input {
  padding-left: 36px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: rgba(109, 98, 86, 0.5);
  pointer-events: none;
}

/* Toolbar */
.toolbar {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.toolbar-info {
  font-size: 12px;
  color: rgba(109, 98, 86, 0.7);
}

.toolbar-number {
  font-weight: 600;
  color: #5a5046;
}

.toolbar-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.toolbar-label {
  font-size: 12px;
  color: rgba(109, 98, 86, 0.7);
}

.toolbar-select {
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid rgba(139, 125, 107, 0.2);
  background: rgba(255, 255, 255, 0.8);
  color: #3d3530;
  font-size: 13px;
  transition: all 0.2s ease;
}

.toolbar-select:focus {
  outline: none;
  border-color: #c17b63;
  box-shadow: 0 0 0 3px rgba(193, 123, 99, 0.1);
}

.sort-button {
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid rgba(139, 125, 107, 0.2);
  background: rgba(255, 255, 255, 0.8);
  color: #5a5046;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.sort-button:hover {
  background: white;
  border-color: rgba(139, 125, 107, 0.3);
}

.per-page-wrapper {
  margin-left: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* Table */
.table-container {
  border-radius: 16px;
  overflow: hidden;
  background: rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.tariffs-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.table-header {
  background: rgba(139, 125, 107, 0.08);
}

.table-th {
  padding: 14px 16px;
  text-align: left;
  font-weight: 600;
  color: #5a5046;
  cursor: pointer;
  transition: background 0.2s ease;
  user-select: none;
}

.table-th:hover {
  background: rgba(139, 125, 107, 0.12);
}

.table-th.no-sort {
  cursor: default;
}

.table-th.no-sort:hover {
  background: rgba(139, 125, 107, 0.08);
}

.table-th.text-right {
  text-align: right;
}

.th-content {
  display: flex;
  align-items: center;
  gap: 6px;
}

.sort-indicator {
  font-size: 10px;
  color: #c17b63;
}

.table-row {
  border-top: 1px solid rgba(139, 125, 107, 0.1);
  transition: all 0.2s ease;
}

.table-row:hover {
  background: rgba(193, 123, 99, 0.05);
}

.table-row.expired-row {
  opacity: 0.5;
}

.table-td {
  padding: 14px 16px;
  color: #5a5046;
}

.table-td.text-right {
  text-align: right;
}

.table-link {
  color: #c17b63;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.2s ease;
}

.table-link:hover {
  color: #a65f47;
  text-decoration: underline;
}

.table-subtitle {
  font-size: 11px;
  color: rgba(109, 98, 86, 0.6);
  margin-top: 2px;
}

/* Status Chips */
.status-chip {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.3px;
}

.status-incoming {
  background: rgba(59, 130, 246, 0.15);
  color: #2563eb;
}

.status-active {
  background: rgba(193, 123, 99, 0.15);
  color: #a65f47;
}

.status-expired {
  background: rgba(139, 125, 107, 0.15);
  color: #6d6256;
}

/* Action Button */
.action-button {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 8px;
  border-radius: 8px;
  border: 1px solid rgba(139, 125, 107, 0.2);
  background: rgba(255, 255, 255, 0.5);
  transition: all 0.2s ease;
  text-decoration: none;
}

.action-button:hover {
  background: white;
  border-color: #c17b63;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(193, 123, 99, 0.2);
}

.action-icon {
  width: 16px;
  height: 16px;
  color: #5a5046;
}

/* Empty State */
.empty-state {
  padding: 48px 16px;
  text-align: center;
  color: rgba(109, 98, 86, 0.6);
  font-size: 14px;
}

/* Pagination */
.pagination {
  margin-top: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.pagination-info {
  font-size: 12px;
  color: rgba(109, 98, 86, 0.7);
}

.pagination-number {
  font-weight: 600;
  color: #5a5046;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-button {
  padding: 8px 16px;
  border-radius: 8px;
  border: 1px solid rgba(139, 125, 107, 0.2);
  background: rgba(255, 255, 255, 0.8);
  color: #5a5046;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pagination-button:hover:not(:disabled) {
  background: white;
  border-color: rgba(139, 125, 107, 0.3);
  transform: translateY(-1px);
}

.pagination-button:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

/* Responsive */
@media (max-width: 1400px) {
  .filters-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1024px) {
  .filters-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .tariffs-wrapper {
    padding: 16px;
  }

  .header-section {
    flex-direction: column;
    align-items: flex-start;
  }

  .filters-grid {
    grid-template-columns: 1fr;
    padding: 16px;
  }

  .toolbar {
    flex-direction: column;
    align-items: flex-start;
  }

  .toolbar-controls {
    width: 100%;
    flex-wrap: wrap;
  }

  .table-container {
    overflow-x: auto;
  }

  .tariffs-table {
    min-width: 800px;
  }

  .pagination {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
}
</style>
