<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{ isCreate ? "Create Tariff" : "Tariff Details" }}
        </h1>
        <p class="text-slate-500">
          {{
            isCreate
              ? "Add a new tariff record."
              : "View or update this tariff."
          }}
        </p>
      </div>
      <button
        class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
        type="button"
        :disabled="saving || loading"
        @click="goBack"
      >
        Back
      </button>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Main form -->
      <div class="space-y-6 lg:col-span-2">
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Tariff Information
          </h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <!-- Rate -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Rate</label
              >
              <input
                v-model.number="form.rate"
                type="number"
                step="0.01"
                min="0"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('rate')"
                placeholder="e.g. 5.00"
              />
              <p v-if="errors.rate" class="mt-1 text-xs text-warning">
                {{ errors.rate }}
              </p>
            </div>

            <!-- Start Date -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Start Date</label
              >
              <input
                v-model="startDateUTC"
                type="date"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('startDate')"
              />
              <p v-if="errors.startDate" class="mt-1 text-xs text-warning">
                {{ errors.startDate }}
              </p>
            </div>

            <!-- End Date -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >End Date</label
              >
              <input
                v-model="endDateUTC"
                type="date"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
              />
            </div>

            <!-- HS Code (searchable; disabled on edit) -->
            <div class="md:col-span-2 relative">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >HS Code</label
              >
              <input
                v-model="hsQuery"
                type="text"
                :disabled="loading || !isCreate || searchLoading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('hsCode')"
                placeholder="Search HS Code (type at least 2 characters)..."
                @input="onHsQueryChange"
                @focus="hsOpen = true"
                @keydown.down.prevent="moveHs(1)"
                @keydown.up.prevent="moveHs(-1)"
                @keydown.enter.prevent="chooseHs(activeHsIndex)"
                @keydown.esc="hsOpen = false"
              />
              <!-- Results -->
              <div
                v-if="hsOpen && hsQuery && hsQuery.trim().length >= 2"
                class="absolute z-20 mt-1 max-h-56 w-full overflow-auto rounded-md border border-slate-200 bg-white shadow"
                @mousedown.prevent
              >
                <!-- Loading state -->
                <div
                  v-if="searchLoading"
                  class="px-3 py-2 text-sm text-slate-500 text-center"
                >
                  Searching...
                </div>

                <!-- No results -->
                <div
                  v-else-if="!filteredHsCodes.length"
                  class="px-3 py-2 text-sm text-slate-500 text-center"
                >
                  No HS codes found for "{{ hsQuery }}"
                </div>

                <!-- Results list -->
                <ul v-else>
                  <li
                    v-for="(h, i) in filteredHsCodes"
                    :key="h.hscode"
                    class="px-3 py-2 text-sm hover:bg-slate-100 cursor-pointer border-b border-slate-100 last:border-b-0"
                    :class="i === activeHsIndex ? 'bg-slate-50' : ''"
                    @click="selectHs(h)"
                  >
                    <div class="font-medium text-slate-900">{{ h.hscode }}</div>
                    <div class="text-xs text-slate-600 mt-1">
                      {{ h.description }}
                    </div>
                    <div class="text-xs text-slate-400 mt-1">
                      {{ h.heading }} • {{ h.category }}
                    </div>
                  </li>
                </ul>
              </div>
              <p v-if="errors.hsCode" class="mt-1 text-xs text-warning">
                {{ errors.hsCode }}
              </p>
              <!-- Chosen pill -->
              <div
                v-if="form.hsCode"
                class="mt-2 inline-flex items-center gap-2 rounded-full bg-brand-50 px-3 py-1 text-xs text-brand-800"
              >
                HS {{ form.hsCode.hscode }}
                <button
                  v-if="isCreate"
                  class="text-slate-500 hover:text-slate-700"
                  type="button"
                  aria-label="Clear HS code"
                  @click="clearHs"
                >
                  ✕
                </button>
              </div>
            </div>

            <!-- Origin Country (searchable, optional) -->
            <div class="relative">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Origin Country (optional)</label
              >
              <input
                v-model="originQuery"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                placeholder="Search origin country..."
                @focus="originOpen = true"
                @keydown.down.prevent="moveOrigin(1)"
                @keydown.up.prevent="moveOrigin(-1)"
                @keydown.enter.prevent="chooseOrigin(activeOriginIndex)"
                @keydown.esc="originOpen = false"
              />
              <!-- Results -->
              <ul
                v-if="originOpen && originQuery && filteredOrigins.length"
                class="absolute z-20 mt-1 max-h-56 w-full overflow-auto rounded-md border border-slate-200 bg-white shadow"
                @mousedown.prevent
              >
                <li
                  v-for="(c, i) in filteredOrigins"
                  :key="`org-${c.isocode}`"
                  class="px-3 py-2 text-sm hover:bg-slate-100 cursor-pointer"
                  :class="i === activeOriginIndex ? 'bg-slate-50' : ''"
                  @click="selectOrigin(c)"
                >
                  {{ c.name }}
                  <span class="text-slate-400">({{ c.isocode }})</span>
                </li>
              </ul>
              <!-- Chosen pill -->
              <div
                v-if="form.originCountry"
                class="mt-2 inline-flex items-center gap-2 rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-800"
              >
                {{ form.originCountry.name }} ({{ form.originCountry.isocode }})
                <button
                  class="text-slate-500 hover:text-slate-700"
                  type="button"
                  aria-label="Clear Origin"
                  @click="clearOrigin"
                >
                  ✕
                </button>
              </div>
            </div>

            <!-- Destination Country (searchable, required) -->
            <div class="relative">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Destination Country</label
              >
              <input
                v-model="destQuery"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('destinationCountry')"
                placeholder="Search destination country..."
                @focus="destOpen = true"
                @keydown.down.prevent="moveDest(1)"
                @keydown.up.prevent="moveDest(-1)"
                @keydown.enter.prevent="chooseDest(activeDestIndex)"
                @keydown.esc="destOpen = false"
              />
              <!-- Results -->
              <ul
                v-if="destOpen && destQuery && filteredDestinations.length"
                class="absolute z-20 mt-1 max-h-56 w-full overflow-auto rounded-md border border-slate-200 bg-white shadow"
                @mousedown.prevent
              >
                <li
                  v-for="(c, i) in filteredDestinations"
                  :key="`dest-${c.isocode}`"
                  class="px-3 py-2 text-sm hover:bg-slate-100 cursor-pointer"
                  :class="i === activeDestIndex ? 'bg-slate-50' : ''"
                  @click="selectDest(c)"
                >
                  {{ c.name }}
                  <span class="text-slate-400">({{ c.isocode }})</span>
                </li>
              </ul>
              <p
                v-if="errors.destinationCountry"
                class="mt-1 text-xs text-warning"
              >
                {{ errors.destinationCountry }}
              </p>
              <!-- Chosen pill -->
              <div
                v-if="form.destinationCountry"
                class="mt-2 inline-flex items-center gap-2 rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-800"
              >
                {{ form.destinationCountry.name }} ({{
                  form.destinationCountry.isocode
                }})
                <button
                  class="text-slate-500 hover:text-slate-700"
                  type="button"
                  aria-label="Clear Destination"
                  @click="clearDest"
                >
                  ✕
                </button>
              </div>
            </div>

            <!-- Description -->
            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Description</label
              >
              <textarea
                v-model="form.description"
                rows="3"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('description')"
                placeholder="Describe the tariff…"
              />
              <p v-if="errors.description" class="mt-1 text-xs text-warning">
                {{ errors.description }}
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- Side info + actions -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4 text-sm">
            <div class="font-semibold text-slate-900 mb-1">
              {{ isCreate ? "New Tariff" : "Tariff #" + id }}
            </div>
            <div class="text-xs text-slate-500">
              {{
                form.hsCode?.hscode
                  ? `HS ${form.hsCode.hscode}`
                  : "No HS code selected"
              }}
            </div>
            <div class="mt-2 text-slate-600">
              Rate: <span class="font-medium">{{ form.rate ?? "—" }}</span>
            </div>
            <div class="text-slate-600">
              Origin:
              <span class="font-medium">{{
                form.originCountry?.name || "—"
              }}</span>
            </div>
            <div class="text-slate-600">
              Destination:
              <span class="font-medium">{{
                form.destinationCountry?.name || "—"
              }}</span>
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
              class="w-full rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 disabled:opacity-50"
              type="button"
              :disabled="saving || loading"
              @click="save"
            >
              {{ isCreate ? "Create" : "Save" }}
            </button>
          </div>
        </div>
      </aside>
    </div>

    <!-- Conflict Modal -->
    <div
      v-if="showConflictModal"
      class="fixed inset-0 z-50 flex items-center justify-center bg-black/40"
    >
      <div class="bg-white rounded-2xl shadow-lg p-6 w-[560px]">
        <h3 class="text-lg font-semibold mb-2">Conflict Detected</h3>
        <p class="text-sm text-slate-600 mb-4">{{ conflictMessage }}</p>

        <div class="rounded-2xl border border-slate-200 p-4 text-sm space-y-1">
          <div>
            <strong>HS Code:</strong> {{ conflictOldTariff.hsCode?.hscode }}
          </div>
          <div><strong>Rate:</strong> {{ conflictOldTariff.rate }}</div>
          <div>
            <strong>Origin:</strong>
            {{ conflictOldTariff.originCountry?.name }} ({{
              conflictOldTariff.originCountry?.isocode || "—"
            }})
          </div>
          <div>
            <strong>Destination:</strong>
            {{ conflictOldTariff.destinationCountry?.name }} ({{
              conflictOldTariff.destinationCountry?.isocode
            }})
          </div>
          <div>
            <strong>Start:</strong>
            {{ prettyDate(conflictOldTariff.startDate) || "—" }}
          </div>
          <div>
            <strong>End:</strong>
            {{ prettyDate(conflictOldTariff.endDate) || "—" }}
          </div>
          <div>
            <strong>Description:</strong> {{ conflictOldTariff.description }}
          </div>
        </div>

        <div class="mt-5 flex justify-end gap-2">
          <button
            class="px-4 py-2 rounded-md border"
            @click="showConflictModal = false"
          >
            Cancel
          </button>
          <button
            class="px-4 py-2 rounded-md bg-warning text-background"
            @click="confirmOverwrite"
          >
            Overwrite
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, onMounted, inject } from "vue";
import { useRoute, useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";
import { useAppUtils } from "@/composables/useAppUtils";

/** Utils */
const { safeBack } = useAppUtils();
const showMessage = inject("showMessage");

/** Router */
const route = useRoute();
const router = useRouter();
const id = computed(() => route.params.id ?? null);
const isCreate = computed(() => route.path.includes("/Tariffs/add"));

/** Form state */
const form = reactive({
  rate: null,
  description: "",
  startDate: "",
  endDate: "",
  hsCode: null, // { hscode, description, heading, category }
  originCountry: null, // { id, name, isocode }
  destinationCountry: null, // { id, name, isocode }
});

/** UTC Date computed properties for date inputs */
const startDateUTC = computed({
  get() {
    if (!form.startDate) return '';
    // Convert UTC date to local date string for input
    const date = new Date(form.startDate + 'T00:00:00.000Z');
    return date.toISOString().split('T')[0];
  },
  set(value) {
    if (!value) {
      form.startDate = '';
      return;
    }
    // Convert local date to UTC date string
    const date = new Date(value + 'T00:00:00.000Z');
    form.startDate = date.toISOString().split('T')[0];
  }
});

const endDateUTC = computed({
  get() {
    if (!form.endDate) return '';
    // Convert UTC date to local date string for input
    const date = new Date(form.endDate + 'T00:00:00.000Z');
    return date.toISOString().split('T')[0];
  },
  set(value) {
    if (!value) {
      form.endDate = '';
      return;
    }
    // Convert local date to UTC date string
    const date = new Date(value + 'T00:00:00.000Z');
    form.endDate = date.toISOString().split('T')[0];
  }
});

/** Data lists */
const hsCodes = ref([]);
const countries = ref([]);

/** Search dropdown states */
const hsQuery = ref("");
const originQuery = ref("");
const destQuery = ref("");
const hsOpen = ref(false);
const originOpen = ref(false);
const destOpen = ref(false);
const activeHsIndex = ref(-1);
const activeOriginIndex = ref(-1);
const activeDestIndex = ref(-1);

const filteredHsCodes = computed(() => {
  // Return search results directly since they're already filtered by the backend
  return hsCodes.value;
});
const filteredOrigins = computed(() => {
  const q = originQuery.value.trim().toLowerCase();
  if (!q) return [];
  return countries.value.filter((c) =>
    `${c.name} ${c.isocode}`.toLowerCase().includes(q),
  );
});
const filteredDestinations = computed(() => {
  const q = destQuery.value.trim().toLowerCase();
  if (!q) return [];
  return countries.value.filter((c) =>
    `${c.name} ${c.isocode}`.toLowerCase().includes(q),
  );
});

/** Errors / validation */
const errors = reactive({
  rate: "",
  description: "",
  startDate: "",
  hsCode: "",
  destinationCountry: "",
});
const fieldClass = (k) => (errors[k] ? "border-warning" : "border-slate-300");
function validate() {
  errors.rate =
    form.rate == null || Number.isNaN(Number(form.rate))
      ? "Rate is required."
      : "";
  errors.description = form.description?.trim()
    ? ""
    : "Description is required.";
  errors.startDate = form.startDate ? "" : "Start date is required.";
  errors.hsCode = form.hsCode?.hscode ? "" : "HS Code is required.";
  // originCountry is optional
  errors.destinationCountry = form.destinationCountry?.isocode
    ? ""
    : "Destination country is required.";
  return !Object.values(errors).some(Boolean);
}

/** Loaders */
const loading = ref(false);
const searchLoading = ref(false);

async function searchHsCodes(query) {
  if (!query || query.trim().length < 2) {
    hsCodes.value = [];
    return;
  }

  searchLoading.value = true;
  try {
    const { data } = await http.get("/hscodes/public/search", {
      params: {
        query: query.trim(),
        limit: 10, // Get top 10 matches for dropdown
      },
    });
    hsCodes.value = Array.isArray(data) ? data : [];
  } catch (err) {
    console.error("Search failed:", err);
    hsCodes.value = [];
    // Don't show error message for search failures, just return empty results
  } finally {
    searchLoading.value = false;
  }
}

// Debounce function to avoid too many API calls
let searchTimeout = null;
function debouncedSearch(query) {
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    searchHsCodes(query);
  }, 300); // Wait 300ms after user stops typing
}

async function loadCountries() {
  try {
    const { data } = await http.get("/country/public");
    countries.value = data || [];
  } catch {
    countries.value = [
      { id: 13, name: "China", isocode: "CN" },
      { id: 24, name: "Hungary", isocode: "HU" },
      { id: 1, name: "Singapore", isocode: "SG" },
    ];
    showMessage &&
      showMessage("warning", "Failed to load countries, using fallback.");
  }
}

function sliceDate(iso) {
  if (!iso) return "";
  return String(iso).slice(0, 10);
}

async function loadTariff() {
  if (!id.value || isCreate.value) return;
  loading.value = true;
  try {
    const { data } = await http.get(`/tariffs/public/${id.value}`);
    form.rate = data.rate ?? null;
    form.description = data.description ?? "";
    form.startDate = sliceDate(data.startDate);
    form.endDate = sliceDate(data.endDate);

    // HS (show label in input)
    if (data.hsCode) {
      form.hsCode = data.hsCode;
      hsQuery.value = `${data.hsCode.hscode} — ${data.hsCode.description}`;
    }

    // Origin
    if (data.originCountry) {
      const m = countries.value.find(
        (c) => c.isocode === data.originCountry.isocode,
      );
      form.originCountry = m || data.originCountry;
      originQuery.value = `${form.originCountry.name} (${form.originCountry.isocode})`;
    }

    // Destination
    if (data.destinationCountry) {
      const m = countries.value.find(
        (c) => c.isocode === data.destinationCountry.isocode,
      );
      form.destinationCountry = m || data.destinationCountry;
      destQuery.value = `${form.destinationCountry.name} (${form.destinationCountry.isocode})`;
    }
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    loading.value = false;
  }
}

/** Save */
const saving = ref(false);
function toIsoOrNull(d, isEndDate = false) {
  if (!d) return null;
  
  // Since form dates are now stored as UTC date strings (YYYY-MM-DD)
  // we just need to add the appropriate time
  const time = isEndDate ? 'T23:59:59.999Z' : 'T00:00:00.000Z';
  return d + time;
}

async function save() {
  if (!validate()) return;
  saving.value = true;
  try {
    const payload = {
      rate: form.rate == null ? null : Number(form.rate),
      description: form.description || "",
      startDate: toIsoOrNull(form.startDate, false),
      endDate: toIsoOrNull(form.endDate, true),
      hsCode: form.hsCode
        ? {
            hscode: form.hsCode.hscode,
            description: form.hsCode.description,
            heading: form.hsCode.heading,
            category: form.hsCode.category,
          }
        : null,
      originCountry: form.originCountry
        ? {
            id: form.originCountry.id,
            name: form.originCountry.name,
            isocode: form.originCountry.isocode,
          }
        : null,
      destinationCountry: form.destinationCountry
        ? {
            id: form.destinationCountry.id,
            name: form.destinationCountry.name,
            isocode: form.destinationCountry.isocode,
          }
        : null,
    };

    if (isCreate.value) {
      await http.post("/tariffs", payload);
      showMessage && showMessage("success", "Tariff created");
    } else {
      await http.put(`/tariffs/${id.value}`, payload);
      showMessage && showMessage("success", "Tariff updated");
    }
    router.replace("/Tariffs");
  } catch (err) {
    if (err?.response?.status === 409 && err.response.data) {
      // { code, message, oldTariff }
      const { message, oldTariff } = err.response.data;
      conflictMessage.value = message || "A conflicting tariff already exists.";
      conflictOldTariff.value = oldTariff || {};
      showConflictModal.value = true;
    } else {
      showMessage && showMessage("danger", parseHttpError(err).message);
    }
  } finally {
    saving.value = false;
  }
}

/** Overwrite flow: POST /tariffs?confirm=true */
async function confirmOverwrite() {
  try {
    const payload = {
      rate: form.rate == null ? null : Number(form.rate),
      description: form.description || "",
      startDate: toIsoOrNull(form.startDate, false),
      endDate: toIsoOrNull(form.endDate, true),
      hsCode: form.hsCode
        ? {
            hscode: form.hsCode.hscode,
            description: form.hsCode.description,
            heading: form.hsCode.heading,
            category: form.hsCode.category,
          }
        : null,
      originCountry: form.originCountry
        ? {
            id: form.originCountry.id,
            name: form.originCountry.name,
            isocode: form.originCountry.isocode,
          }
        : null,
      destinationCountry: form.destinationCountry
        ? {
            id: form.destinationCountry.id,
            name: form.destinationCountry.name,
            isocode: form.destinationCountry.isocode,
          }
        : null,
    };
    await http.post("/tariffs?confirm=true", payload);
    showMessage && showMessage("success", "Tariff overwritten");
    router.replace("/Tariffs");
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    showConflictModal.value = false;
  }
}

/** Modal / conflict state */
const showConflictModal = ref(false);
const conflictMessage = ref("");
const conflictOldTariff = ref({});

/** UI helpers */
function prettyDate(iso) {
  if (!iso) return "";
  const d = new Date(iso);
  if (isNaN(d)) return String(iso).slice(0, 10);
  return d.toLocaleDateString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
}
function goBack() {
  safeBack("/Tariffs");
}

/** HS search handlers */
function onHsQueryChange() {
  if (hsQuery.value.trim().length >= 2) {
    hsOpen.value = true;
    activeHsIndex.value = -1;
    debouncedSearch(hsQuery.value);
  } else {
    hsOpen.value = false;
    hsCodes.value = [];
  }
}

function selectHs(h) {
  form.hsCode = h;
  hsQuery.value = `${h.hscode} — ${h.description}`;
  hsOpen.value = false;
  hsCodes.value = []; // Clear search results after selection
}

function clearHs() {
  form.hsCode = null;
  hsQuery.value = "";
  hsOpen.value = false;
  hsCodes.value = [];
}

function moveHs(step) {
  if (!filteredHsCodes.value.length) return;
  activeHsIndex.value =
    (activeHsIndex.value + step + filteredHsCodes.value.length) %
    filteredHsCodes.value.length;
}

function chooseHs(i) {
  if (i < 0 || i >= filteredHsCodes.value.length) return;
  selectHs(filteredHsCodes.value[i]);
}

/** Origin search handlers */
function selectOrigin(c) {
  form.originCountry = c;
  originQuery.value = `${c.name} (${c.isocode})`;
  originOpen.value = false;
}
function clearOrigin() {
  form.originCountry = null;
  originQuery.value = "";
  originOpen.value = false;
}
function moveOrigin(step) {
  if (!filteredOrigins.value.length) return;
  activeOriginIndex.value =
    (activeOriginIndex.value + step + filteredOrigins.value.length) %
    filteredOrigins.value.length;
}
function chooseOrigin(i) {
  if (i < 0 || i >= filteredOrigins.value.length) return;
  selectOrigin(filteredOrigins.value[i]);
}

/** Destination search handlers */
function selectDest(c) {
  form.destinationCountry = c;
  destQuery.value = `${c.name} (${c.isocode})`;
  destOpen.value = false;
}
function clearDest() {
  form.destinationCountry = null;
  destQuery.value = "";
  destOpen.value = false;
}
function moveDest(step) {
  if (!filteredDestinations.value.length) return;
  activeDestIndex.value =
    (activeDestIndex.value + step + filteredDestinations.value.length) %
    filteredDestinations.value.length;
}
function chooseDest(i) {
  if (i < 0 || i >= filteredDestinations.value.length) return;
  selectDest(filteredDestinations.value[i]);
}

/** Mount */
onMounted(async () => {
  await loadCountries();
  await loadTariff();
  // Note: HS codes are now loaded via search on user input
  // Editing: HS input remains disabled via `!isCreate`
});
</script>
