<template>
  <section class="p-6">
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{
            isCreate
              ? "Create Destination Charge"
              : "Destination Charge Details"
          }}
        </h1>
        <p class="text-slate-500">
          {{
            isCreate
              ? "Add a new destination charge rule."
              : "View or update this destination charge."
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
      <div class="space-y-6 lg:col-span-2">
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">
            Destination Charge Information
          </h2>
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Rate (%)</label
              >
              <input
                v-model.number="form.rate"
                type="number"
                step="0.01"
                min="0"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('rate')"
                placeholder="e.g. 7.00"
              />
              <p v-if="errors.rate" class="mt-1 text-xs text-warning">
                {{ errors.rate }}
              </p>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Charge Type</label
              >
              <div class="relative">
                <select
                  v-model="form.taxType"
                  :disabled="loading || typeLoading"
                  class="w-full appearance-none rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400 disabled:bg-slate-50 disabled:text-slate-500"
                  :class="fieldClass('taxType')"
                >
                  <option value="" disabled>Select a charge type</option>
                  <option
                    v-for="option in typeOptions"
                    :key="option"
                    :value="option"
                  >
                    {{ option }}
                  </option>
                </select>
                <svg
                  class="pointer-events-none absolute right-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400"
                  xmlns="http://www.w3.org/2000/svg"
                  viewBox="0 0 20 20"
                  fill="currentColor"
                >
                  <path
                    fill-rule="evenodd"
                    d="M5.23 7.21a.75.75 0 011.06.02L10 11.168l3.71-3.938a.75.75 0 111.08 1.04l-4.25 4.5a.75.75 0 01-1.08 0l-4.25-4.5a.75.75 0 01.02-1.06z"
                    clip-rule="evenodd"
                  />
                </svg>
              </div>
              <p v-if="typeLoading" class="mt-1 text-xs text-slate-400">
                Loading types...
              </p>
              <p v-if="typeLoadError" class="mt-1 text-xs text-warning">
                {{ typeLoadError }}
              </p>
              <p v-if="errors.taxType" class="mt-1 text-xs text-warning">
                {{ errors.taxType }}
              </p>
            </div>

            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Country</label
              >
              <div class="relative">
                <input
                  v-model="countryQuery"
                  type="text"
                  :disabled="loading"
                  class="w-full rounded-xl border px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                  placeholder="Search country..."
                  @focus="openCountryDropdown"
                  @input="onCountryInput"
                  @keydown.down.prevent="moveCountry(1)"
                  @keydown.up.prevent="moveCountry(-1)"
                  @keydown.enter.prevent="chooseCountry(activeCountryIndex)"
                  @keydown.esc="countryOpen = false"
                  @blur="countryOpen = false"
                />
                <button
                  v-if="form.country || countryQuery"
                  class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                  type="button"
                  aria-label="Clear country"
                  @mousedown.prevent
                  @click="clearCountry"
                >
                  &times;
                </button>
                <div
                  v-if="countryOpen"
                  class="absolute z-30 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                  @mousedown.prevent
                >
                  <div
                    v-if="!filteredCountries.length"
                    class="px-3 py-2 text-xs text-slate-500"
                  >
                    No matches found
                  </div>
                  <ul v-else>
                    <li
                      v-for="(country, index) in filteredCountries"
                      :key="country.id"
                      class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                      :class="index === activeCountryIndex ? 'bg-slate-50' : ''"
                      @mouseenter="activeCountryIndex = index"
                      @click="selectCountry(country)"
                    >
                      {{ country.name }}
                      <span class="text-slate-400"
                        >({{ country.isocode }})</span
                      >
                    </li>
                  </ul>
                </div>
              </div>
              <p v-if="errors.country" class="mt-1 text-xs text-warning">
                {{ errors.country }}
              </p>
            </div>

            <div class="md:col-span-2">
              <label class="mb-2 block text-xs font-semibold text-slate-600"
                >HS Codes Scope</label
              >
              <label
                class="inline-flex items-center gap-2 text-sm text-slate-600"
              >
                <input
                  v-model="form.appliesToAllHsCodes"
                  type="checkbox"
                  :disabled="loading"
                />
                Applies to all HS codes
              </label>

              <div
                v-if="!form.appliesToAllHsCodes"
                class="relative mt-3 rounded-xl border border-dashed border-slate-300 p-3"
              >
                <div class="flex flex-wrap gap-2">
                  <span
                    v-for="code in form.hsCodes"
                    :key="getHsCodeValue(code)"
                    class="inline-flex items-center gap-1 rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-700"
                  >
                    {{ getHsCodeValue(code) }}
                    <button
                      class="text-slate-400 hover:text-rose-500"
                      type="button"
                      aria-label="Remove HS code"
                      @click="removeHs(getHsCodeValue(code))"
                    >
                      &times;
                    </button>
                  </span>
                </div>
                <div class="mt-3">
                  <label class="mb-1 block text-xs font-semibold text-slate-600"
                    >Add HS codes</label
                  >
                  <input
                    v-model="hsQuery"
                    type="text"
                    :disabled="loading"
                    class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                    placeholder="Search HS code..."
                    @input="onHsQueryChange"
                    @keydown.down.prevent="moveHs(1)"
                    @keydown.up.prevent="moveHs(-1)"
                    @keydown.enter.prevent="chooseHs(activeHsIndex)"
                    @keydown.esc="hsOpen = false"
                    @blur="hsOpen = false"
                  />
                  <div
                    v-if="hsOpen"
                    class="absolute z-30 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                    @mousedown.prevent
                  >
                    <div
                      v-if="searchLoading"
                      class="px-3 py-2 text-xs text-slate-500"
                    >
                      Searching...
                    </div>
                    <div
                      v-else-if="!hsSearchResults.length"
                      class="px-3 py-2 text-xs text-slate-500"
                    >
                      No matches found
                    </div>
                    <ul v-else>
                      <li
                        v-for="(result, index) in hsSearchResults"
                        :key="getHsCodeValue(result)"
                        class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                        :class="index === activeHsIndex ? 'bg-slate-50' : ''"
                        @mouseenter="activeHsIndex = index"
                        @click="selectHs(result)"
                      >
                        {{ getHsCodeValue(result) }} - {{ result.description }}
                      </li>
                    </ul>
                  </div>
                </div>
                <button
                  v-if="form.hsCodes.length"
                  class="mt-3 inline-flex items-center gap-2 rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-600 hover:bg-slate-200"
                  type="button"
                  @click="clearHs"
                >
                  Clear all
                </button>
              </div>
              <p v-if="errors.hsCodes" class="mt-1 text-xs text-warning">
                {{ errors.hsCodes }}
              </p>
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
            class="w-full rounded-xl bg-primary px-4 py-2 text-sm font-medium text-white hover:bg-brand-600 disabled:opacity-50"
            type="button"
            :disabled="saving || loading"
            @click="save"
          >
            {{ isCreate ? "Create" : "Save" }}
          </button>
        </div>
      </div>

      <aside class="space-y-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-4 text-sm">
          <div class="font-semibold text-slate-900 mb-1">
            {{ isCreate ? "New Destination Charge" : "Charge #" + id }}
          </div>
          <div class="text-xs text-slate-500">
            {{ form.taxType || "Untitled" }}
          </div>
          <div class="mt-3 text-slate-600">
            Type:
            <span class="font-medium">{{ form.taxType || "-" }}</span>
          </div>
          <div class="text-slate-600">
            Rate:
            <span class="font-medium">{{ formatRate(form.rate) }}</span>
          </div>
          <div class="text-slate-600">
            Country:
            <span class="font-medium">
              {{
                form.country
                  ? `${form.country.name} (${form.country.isocode})`
                  : "-"
              }}
            </span>
          </div>
          <div class="text-slate-600">
            HS Scope:
            <span class="font-medium">
              {{ form.appliesToAllHsCodes ? "All HS codes" : hsScopeSummary }}
            </span>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { computed, inject, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";

const showMessage = inject("showMessage", () => {});
const route = useRoute();
const router = useRouter();

const id = computed(() => route.params.id ?? null);
const isCreate = computed(() => !id.value || route.path.endsWith("/add"));

const loading = ref(false);
const saving = ref(false);

const form = reactive({
  taxType: "",
  rate: null,
  country: null,
  appliesToAllHsCodes: true,
  hsCodes: [],
});

const errors = reactive({
  taxType: "",
  rate: "",
  country: "",
  hsCodes: "",
});

const countries = ref([]);
const chargeTypes = ref([]);
const typeOptions = computed(() => chargeTypes.value);
const typeLoading = ref(false);
const typeLoadError = ref("");
const countryQuery = ref("");
const countryOpen = ref(false);
const activeCountryIndex = ref(-1);

const hsQuery = ref("");
const hsOpen = ref(false);
const hsSearchResults = ref([]);
const activeHsIndex = ref(-1);
const searchLoading = ref(false);

function fieldClass(key) {
  return errors[key] ? "border-warning focus:ring-warning" : "border-slate-300";
}

function formatRate(value) {
  const numeric = Number(value);
  if (!Number.isFinite(numeric)) return "-";
  return `${numeric.toFixed(2)}%`;
}

const filteredCountries = computed(() => {
  const term = countryQuery.value.trim().toLowerCase();
  if (!term) return countries.value;
  return countries.value.filter(
    (country) =>
      country.name.toLowerCase().includes(term) ||
      country.isocode?.toLowerCase().includes(term),
  );
});

const hsScopeSummary = computed(() => {
  if (!form.hsCodes.length) return "-";
  const list = form.hsCodes
    .map((code) => getHsCodeValue(code))
    .filter(Boolean)
    .slice(0, 3)
    .join(", ");
  return form.hsCodes.length > 3 ? `${list} +${form.hsCodes.length - 3}` : list;
});

function openCountryDropdown() {
  countryOpen.value = true;
}

function onCountryInput() {
  countryOpen.value = true;
  activeCountryIndex.value = -1;
}

function moveCountry(step) {
  if (!filteredCountries.value.length) return;
  activeCountryIndex.value =
    (activeCountryIndex.value + step + filteredCountries.value.length) %
    filteredCountries.value.length;
}

function chooseCountry(index) {
  if (index < 0 || index >= filteredCountries.value.length) return;
  selectCountry(filteredCountries.value[index]);
}

function selectCountry(country) {
  form.country = country;
  countryQuery.value = `${country.name} (${country.isocode})`;
  countryOpen.value = false;
  errors.country = "";
}

function clearCountry() {
  form.country = null;
  countryQuery.value = "";
  countryOpen.value = false;
}

function onHsQueryChange() {
  if (form.appliesToAllHsCodes) {
    hsOpen.value = false;
    hsSearchResults.value = [];
    return;
  }
  const term = hsQuery.value.trim();
  if (term.length < 2) {
    hsOpen.value = false;
    hsSearchResults.value = [];
    return;
  }
  hsOpen.value = true;
  activeHsIndex.value = -1;
  searchHsCodes(term);
}

async function searchHsCodes(query) {
  searchLoading.value = true;
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSCODES}/public/search`,
      {
        params: { query: query.trim(), limit: 10 },
      },
    );
    hsSearchResults.value = Array.isArray(data) ? data : [];
  } catch (err) {
    hsSearchResults.value = [];
    showMessage && showMessage("warning", parseHttpError(err).message);
  } finally {
    searchLoading.value = false;
  }
}

function moveHs(step) {
  if (!hsSearchResults.value.length) return;
  activeHsIndex.value =
    (activeHsIndex.value + step + hsSearchResults.value.length) %
    hsSearchResults.value.length;
}

function chooseHs(index) {
  if (index < 0 || index >= hsSearchResults.value.length) return;
  selectHs(hsSearchResults.value[index]);
}

function getHsCodeValue(entry) {
  if (!entry) return "";
  if (typeof entry === "string") {
    return entry.trim();
  }
  const value = entry.hsCode ?? entry.hscode ?? entry.hs_code ?? "";
  return typeof value === "string" ? value.trim() : "";
}

function normalizeHsCode(code) {
  if (!code) return null;
  const hsCode = getHsCodeValue(code);
  if (!hsCode) return null;
  return {
    hsCode,
    description:
      typeof code === "object" && code !== null ? code.description || "" : "",
  };
}

function selectHs(code) {
  const normalized = normalizeHsCode(code);
  if (!normalized) return;
  if (
    !form.hsCodes.some((entry) => getHsCodeValue(entry) === normalized.hsCode)
  ) {
    form.hsCodes.push(normalized);
  }
  hsQuery.value = "";
  hsOpen.value = false;
  hsSearchResults.value = [];
  errors.hsCodes = "";
}

function removeHs(hsCode) {
  const index = form.hsCodes.findIndex(
    (entry) => getHsCodeValue(entry) === hsCode,
  );
  if (index >= 0) {
    form.hsCodes.splice(index, 1);
  }
}

function clearHs() {
  if (form.hsCodes.length) {
    form.hsCodes.splice(0, form.hsCodes.length);
  }
  hsQuery.value = "";
  hsOpen.value = false;
  hsSearchResults.value = [];
  errors.hsCodes = "";
}

watch(
  () => form.taxType,
  (value) => {
    if (typeof value === "string") {
      form.taxType = value.trim();
    }
  },
  { immediate: true },
);

watch(
  () => form.appliesToAllHsCodes,
  (value) => {
    if (value) {
      clearHs();
    }
    errors.hsCodes = "";
  },
);

function validate() {
  form.taxType = typeof form.taxType === "string" ? form.taxType.trim() : "";
  errors.taxType = form.taxType ? "" : "Charge type is required.";
  errors.rate =
    form.rate == null || Number.isNaN(Number(form.rate))
      ? "Rate is required."
      : "";
  errors.country = form.country?.id ? "" : "Country is required.";
  errors.hsCodes =
    form.appliesToAllHsCodes || form.hsCodes.length
      ? ""
      : "Select at least one HS code.";

  return !Object.values(errors).some(Boolean);
}

async function loadCountries() {
  try {
    const { data } = await http.get(`${API_CONFIG.ENDPOINTS.COUNTRY}/public`);
    countries.value = Array.isArray(data) ? data : [];
  } catch (err) {
    countries.value = [];
    showMessage && showMessage("warning", parseHttpError(err).message);
  }
}

async function loadChargeTypes() {
  typeLoading.value = true;
  typeLoadError.value = "";
  try {
    const { data } = await http.get(
      API_CONFIG.ENDPOINTS.DESTINATION_CHARGE_TYPES,
    );
    const extracted = Array.isArray(data)
      ? data
          .map((item) =>
            typeof item === "string" ? item.trim() : (item?.type || "").trim(),
          )
          .map((value) => value.trim())
          .filter(Boolean)
      : [];
    chargeTypes.value = [...new Set(extracted)].sort((a, b) =>
      a.localeCompare(b, undefined, { sensitivity: "base" }),
    );
    if (!chargeTypes.value.includes(form.taxType)) {
      form.taxType = chargeTypes.value[0] || "";
    }
  } catch (err) {
    typeLoadError.value = `Unable to load charge types: ${parseHttpError(err).message}`;
  } finally {
    typeLoading.value = false;
  }
}

async function loadCharge() {
  if (isCreate.value || !id.value) return;
  loading.value = true;
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.DESTINATION_CHARGES}/${id.value}`,
    );
    const normalizedType =
      typeof data.taxType === "string" ? data.taxType.trim() : "";
    form.taxType = normalizedType;
    form.rate = data.rate ?? null;
    form.appliesToAllHsCodes = data.appliesToAllHsCodes ?? true;
    errors.taxType = normalizedType ? "" : "Charge type is required.";

    form.hsCodes.splice(0, form.hsCodes.length);
    if (!form.appliesToAllHsCodes && Array.isArray(data.hsCodes)) {
      data.hsCodes
        .map((code) => normalizeHsCode(code))
        .filter(Boolean)
        .forEach((code) => form.hsCodes.push(code));
    }

    if (data.country) {
      form.country = data.country;
      countryQuery.value = `${data.country.name} (${data.country.isocode})`;
    }
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    loading.value = false;
  }
}

function mapHsCodesForPayload() {
  if (form.appliesToAllHsCodes) return [];
  return form.hsCodes.map((code) => getHsCodeValue(code)).filter(Boolean);
}

function buildPayload() {
  return {
    taxTypeId: form.taxType || null,
    rate: form.rate == null ? null : Number(form.rate),
    appliesToAllHsCodes: form.appliesToAllHsCodes,
    hsCodeIds: mapHsCodesForPayload(),
    countryId: form.country?.id ?? null,
  };
}

async function save() {
  if (!validate()) return;
  saving.value = true;
  try {
    form.taxType = typeof form.taxType === "string" ? form.taxType.trim() : "";
    const payload = buildPayload();
    if (isCreate.value) {
      await http.post(API_CONFIG.ENDPOINTS.DESTINATION_CHARGES, payload);
      showMessage && showMessage("success", "Destination charge created.");
    } else {
      await http.put(
        `${API_CONFIG.ENDPOINTS.DESTINATION_CHARGES}/${id.value}`,
        payload,
      );
      showMessage && showMessage("success", "Destination charge updated.");
    }
    router.replace("/DestinationCharges");
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    saving.value = false;
  }
}

function goBack() {
  router.replace("/DestinationCharges");
}

onMounted(async () => {
  await Promise.all([loadCountries(), loadChargeTypes()]);
  await loadCharge();
});
</script>
