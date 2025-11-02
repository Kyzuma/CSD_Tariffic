<template>
  <section class="p-6">
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{ isCreate ? "Create Destination Charge" : "Destination Charge Details" }}
        </h1>
        <p class="text-slate-500">
          {{ isCreate ? "Add a new destination charge rule." : "View or update this destination charge." }}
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
          <h2 class="mb-4 text-sm font-semibold text-slate-700">Destination Charge Information</h2>
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Charge Type</label>
              <input
                v-model="form.taxType"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('taxType')"
                placeholder="e.g. VAT, GST"
              />
              <p v-if="errors.taxType" class="mt-1 text-xs text-warning">{{ errors.taxType }}</p>
            </div>

            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Rate (%)</label>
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
              <p v-if="errors.rate" class="mt-1 text-xs text-warning">{{ errors.rate }}</p>
            </div>

            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600">Country</label>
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
                  <div v-if="!filteredCountries.length" class="px-3 py-2 text-xs text-slate-500">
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
                      {{ country.name }} <span class="text-slate-400">({{ country.isocode }})</span>
                    </li>
                  </ul>
                </div>
              </div>
              <p v-if="errors.country" class="mt-1 text-xs text-warning">{{ errors.country }}</p>
            </div>

            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600">Product</label>
              <div class="relative">
                <input
                  v-model="productQuery"
                  type="text"
                  :disabled="loading"
                  class="w-full rounded-xl border px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                  placeholder="Search product..."
                  @focus="openProductDropdown"
                  @input="onProductInput"
                  @keydown.down.prevent="moveProduct(1)"
                  @keydown.up.prevent="moveProduct(-1)"
                  @keydown.enter.prevent="chooseProduct(activeProductIndex)"
                  @keydown.esc="productOpen = false"
                  @blur="productOpen = false"
                />
                <button
                  v-if="form.product || productQuery"
                  class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                  type="button"
                  aria-label="Clear product"
                  @mousedown.prevent
                  @click="clearProduct"
                >
                  &times;
                </button>
                <div
                  v-if="productOpen"
                  class="absolute z-30 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                  @mousedown.prevent
                >
                  <div v-if="!filteredProducts.length" class="px-3 py-2 text-xs text-slate-500">
                    No matches found
                  </div>
                  <ul v-else>
                    <li
                      v-for="(product, index) in filteredProducts"
                      :key="product.id"
                      class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                      :class="index === activeProductIndex ? 'bg-slate-50' : ''"
                      @mouseenter="activeProductIndex = index"
                      @click="selectProduct(product)"
                    >
                      {{ product.name }}
                      <span v-if="product.category" class="text-slate-400 text-xs">
                        ({{ formatProductCategory(product.category) }})
                      </span>
                    </li>
                  </ul>
                </div>
              </div>
              <p v-if="errors.product" class="mt-1 text-xs text-warning">{{ errors.product }}</p>
            </div>

            <div class="md:col-span-2">
              <label class="mb-2 block text-xs font-semibold text-slate-600">HS Codes Scope</label>
              <label class="inline-flex items-center gap-2 text-sm text-slate-600">
                <input v-model="form.appliesToAllHsCodes" type="checkbox" :disabled="loading" />
                Applies to all HS codes
              </label>

              <div
                v-if="!form.appliesToAllHsCodes"
                class="relative mt-3 rounded-xl border border-dashed border-slate-300 p-3"
              >
                <div class="flex flex-wrap gap-2">
                  <span
                    v-for="code in form.hsCodes"
                    :key="code.hscode"
                    class="inline-flex items-center gap-1 rounded-full bg-slate-100 px-3 py-1 text-xs text-slate-700"
                  >
                    {{ code.hscode }}
                    <button
                      class="text-slate-400 hover:text-rose-500"
                      type="button"
                      aria-label="Remove HS code"
                      @click="removeHs(code.hscode)"
                    >
                      &times;
                    </button>
                  </span>
                </div>
                <div class="mt-3">
                  <label class="mb-1 block text-xs font-semibold text-slate-600">Add HS codes</label>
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
                    <div v-if="searchLoading" class="px-3 py-2 text-xs text-slate-500">
                      Searching...
                    </div>
                    <div v-else-if="!hsSearchResults.length" class="px-3 py-2 text-xs text-slate-500">
                      No matches found
                    </div>
                    <ul v-else>
                      <li
                        v-for="(result, index) in hsSearchResults"
                        :key="result.hscode"
                        class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                        :class="index === activeHsIndex ? 'bg-slate-50' : ''"
                        @mouseenter="activeHsIndex = index"
                        @click="selectHs(result)"
                      >
                        {{ result.hscode }} - {{ result.description }}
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
              <p v-if="errors.hsCodes" class="mt-1 text-xs text-warning">{{ errors.hsCodes }}</p>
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
          <div class="text-xs text-slate-500">{{ form.taxType || "Untitled" }}</div>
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
              {{ form.country ? `${form.country.name} (${form.country.isocode})` : "-" }}
            </span>
          </div>
          <div class="text-slate-600">
            Product:
            <span class="font-medium">
              {{ form.product ? form.product.name : "-" }}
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
import {
  computed,
  inject,
  onMounted,
  reactive,
  ref,
  watch,
} from "vue";
import { useRoute, useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";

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
  product: null,
  appliesToAllHsCodes: true,
  hsCodes: [],
});

const errors = reactive({
  taxType: "",
  rate: "",
  country: "",
  product: "",
  hsCodes: "",
});

const countries = ref([]);
const products = ref([]);

const countryQuery = ref("");
const countryOpen = ref(false);
const activeCountryIndex = ref(-1);

const productQuery = ref("");
const productOpen = ref(false);
const activeProductIndex = ref(-1);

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

const filteredProducts = computed(() => {
  const term = productQuery.value.trim().toLowerCase();
  if (!term) return products.value;
  return products.value.filter(
    (product) =>
      product.name.toLowerCase().includes(term) ||
      product.category?.toLowerCase().includes(term),
  );
});

const hsScopeSummary = computed(() => {
  if (!form.hsCodes.length) return "-";
  const list = form.hsCodes.map((code) => code.hscode).slice(0, 3).join(", ");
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

function openProductDropdown() {
  productOpen.value = true;
}

function onProductInput() {
  productOpen.value = true;
  activeProductIndex.value = -1;
}

function moveProduct(step) {
  if (!filteredProducts.value.length) return;
  activeProductIndex.value =
    (activeProductIndex.value + step + filteredProducts.value.length) %
    filteredProducts.value.length;
}

function chooseProduct(index) {
  if (index < 0 || index >= filteredProducts.value.length) return;
  selectProduct(filteredProducts.value[index]);
}

function selectProduct(product) {
  form.product = product;
  productQuery.value = product.name;
  productOpen.value = false;
  errors.product = "";
}

function clearProduct() {
  form.product = null;
  productQuery.value = "";
  productOpen.value = false;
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
    const { data } = await http.get("/hscodes/public/search", {
      params: { query: query.trim(), limit: 10 },
    });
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

function normalizeHsCode(code) {
  if (!code) return null;
  const hscode = (code.hscode || code.hsCode || "").trim();
  if (!hscode) return null;
  return { hscode, description: code.description || "" };
}

function selectHs(code) {
  const normalized = normalizeHsCode(code);
  if (!normalized) return;
  if (!form.hsCodes.some((entry) => entry.hscode === normalized.hscode)) {
    form.hsCodes.push(normalized);
  }
  hsQuery.value = "";
  hsOpen.value = false;
  hsSearchResults.value = [];
  errors.hsCodes = "";
}

function removeHs(hscode) {
  const index = form.hsCodes.findIndex((entry) => entry.hscode === hscode);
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
  () => form.appliesToAllHsCodes,
  (value) => {
    if (value) {
      clearHs();
    }
    errors.hsCodes = "";
  },
);

function validate() {
  errors.taxType = form.taxType?.trim() ? "" : "Charge type is required.";
  errors.rate =
    form.rate == null || Number.isNaN(Number(form.rate))
      ? "Rate is required."
      : "";
  errors.country = form.country?.id ? "" : "Country is required.";
  errors.product = form.product?.id ? "" : "Product is required.";
  errors.hsCodes =
    form.appliesToAllHsCodes || form.hsCodes.length
      ? ""
      : "Select at least one HS code.";

  return !Object.values(errors).some(Boolean);
}

async function loadCountries() {
  try {
    const { data } = await http.get("/country/public");
    countries.value = Array.isArray(data) ? data : [];
  } catch (err) {
    countries.value = [];
    showMessage && showMessage("warning", parseHttpError(err).message);
  }
}

async function loadProducts() {
  try {
    const { data } = await http.get("/products");
    products.value = Array.isArray(data) ? data : [];
  } catch (err) {
    products.value = [];
    showMessage && showMessage("warning", parseHttpError(err).message);
  }
}

async function loadCharge() {
  if (isCreate.value || !id.value) return;
  loading.value = true;
  try {
    const { data } = await http.get(`/destination-charges/${id.value}`);
    form.taxType = data.taxType ?? "";
    form.rate = data.rate ?? null;
    form.appliesToAllHsCodes = data.appliesToAllHsCodes ?? true;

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

    if (data.product) {
      form.product = data.product;
      productQuery.value = data.product.name;
    }
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    loading.value = false;
  }
}

function mapHsCodesForPayload() {
  if (form.appliesToAllHsCodes) return [];
  return form.hsCodes.map((code) => ({ hscode: code.hscode }));
}

function buildPayload() {
  return {
    taxType: form.taxType?.trim() || null,
    rate: form.rate == null ? null : Number(form.rate),
    appliesToAllHsCodes: form.appliesToAllHsCodes,
    hsCodes: mapHsCodesForPayload(),
    country: form.country
      ? {
          id: form.country.id,
          name: form.country.name,
          isocode: form.country.isocode,
        }
      : null,
    product: form.product
      ? {
          id: form.product.id,
          name: form.product.name,
          category: form.product.category,
        }
      : null,
  };
}

async function save() {
  if (!validate()) return;
  saving.value = true;
  try {
    const payload = buildPayload();
    if (isCreate.value) {
      await http.post("/destination-charges", payload);
      showMessage && showMessage("success", "Destination charge created.");
    } else {
      await http.put(`/destination-charges/${id.value}`, payload);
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

function formatProductCategory(category) {
  if (!category) return "";
  return category.replace(/_/g, " ").toLowerCase().replace(/(^|\s)\S/g, (c) => c.toUpperCase());
}

onMounted(async () => {
  await Promise.all([loadCountries(), loadProducts()]);
  await loadCharge();
});
</script>
