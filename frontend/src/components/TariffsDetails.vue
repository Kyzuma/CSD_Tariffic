<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{
            isCreate
              ? "Create Bilateral Trade Term"
              : "Bilateral Trade Term Details"
          }}
        </h1>
        <p class="text-slate-500">
          {{
            isCreate
              ? "Add a new bilateral trade term record."
              : "View or update this bilateral trade term."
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
            Bilateral Trade Term Information
          </h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <!-- Rate -->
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
                placeholder="e.g. 5.00"
              />
              <p v-if="errors.rate" class="mt-1 text-xs text-warning">
                {{ errors.rate }}
              </p>
            </div>

            <!-- Type -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Type</label
              >
              <div class="space-y-2">
                <div class="relative">
                  <input
                    v-model="typeQuery"
                    type="text"
                    :disabled="loading || typeLoading || !isCreate"
                    class="w-full rounded-xl border px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400 disabled:bg-slate-50 disabled:text-slate-500"
                    :class="fieldClass('type')"
                    placeholder="Select a type"
                    autocomplete="off"
                    @focus="openTypeDropdown"
                    @input="handleTypeInput"
                    @keydown.down.prevent="moveType(1)"
                    @keydown.up.prevent="moveType(-1)"
                    @keydown.enter.prevent="handleTypeEnter"
                    @keydown.esc="closeTypeDropdown"
                    @blur="onTypeBlur"
                  />
                  <button
                    v-if="isCreate && form.type"
                    type="button"
                    class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                    aria-label="Clear selected type"
                    @mousedown.prevent
                    @click="clearType"
                  >
                    &times;
                  </button>
                  <div
                    v-if="isCreate && typeOpen"
                    class="absolute z-30 mt-1 w-full rounded-md border border-slate-200 bg-white shadow"
                    @mousedown.prevent
                  >
                    <div
                      v-if="filteredTypeOptions.length === 0"
                      class="px-3 py-2 text-xs text-slate-500"
                    >
                      No matching types
                    </div>
                    <ul v-else class="max-h-52 overflow-auto">
                      <li
                        v-for="(option, index) in filteredTypeOptions"
                        :key="`type-option-${option}`"
                        class="cursor-pointer px-3 py-2 text-sm"
                        :class="
                          index === activeTypeIndex
                            ? 'bg-slate-100 text-slate-900'
                            : 'text-slate-700'
                        "
                        @mouseenter="activeTypeIndex = index"
                        @click="selectType(option)"
                      >
                        {{ option }}
                      </li>
                    </ul>
                  </div>
                </div>
              </div>
              <p v-if="typeLoading" class="mt-1 text-xs text-slate-400">
                Loading types...
              </p>
              <p v-if="!isCreate" class="mt-1 text-xs text-slate-500">
                Type cannot be changed after creation.
              </p>
              <p v-if="typeLoadError" class="mt-1 text-xs text-warning">
                {{ typeLoadError }}
              </p>
              <p v-if="errors.type" class="mt-1 text-xs text-warning">
                {{ errors.type }}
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

            <!-- HS Codes -->
            <div class="md:col-span-2">
              <div
                class="space-y-3 rounded-2xl border border-slate-200 bg-slate-50/70 p-4"
              >
                <div class="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <p
                      class="text-xs font-semibold uppercase tracking-wide text-slate-600"
                    >
                      HS Codes
                    </p>
                    <p class="text-xs text-slate-500">
                      Search and add HS codes to scope this trade term.
                    </p>
                  </div>
                  <label
                    class="inline-flex items-center gap-2 text-sm text-slate-700"
                  >
                    <input
                      type="checkbox"
                      class="h-4 w-4 rounded border-slate-300 text-brand-600 focus:ring-brand-500"
                      v-model="form.appliesToAllHsCodes"
                      :disabled="loading || saving"
                    />
                    <span>Applies to all HS codes</span>
                  </label>
                </div>

                <div class="relative">
                  <input
                    v-model="hsQuery"
                    type="text"
                    :disabled="
                      loading || searchLoading || form.appliesToAllHsCodes
                    "
                    class="w-full rounded-xl border border-slate-300 bg-white px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400 disabled:bg-slate-100 disabled:text-slate-400"
                    :class="fieldClass('hsCodes')"
                    placeholder="Search HS code (min 2 characters)"
                    @input="onHsQueryChange"
                    @focus="hsOpen = true"
                    @keydown.down.prevent="moveHs(1)"
                    @keydown.up.prevent="moveHs(-1)"
                    @keydown.enter.prevent="chooseHs(activeHsIndex)"
                    @keydown.esc="hsOpen = false"
                  />
                  <div
                    v-if="
                      hsOpen &&
                      hsQuery &&
                      hsQuery.trim().length >= 2 &&
                      !form.appliesToAllHsCodes
                    "
                    class="absolute z-20 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                    @mousedown.prevent
                  >
                    <div
                      v-if="searchLoading"
                      class="px-4 py-3 text-center text-sm text-slate-500"
                    >
                      Searching...
                    </div>
                    <div
                      v-else-if="!filteredHsCodes.length"
                      class="px-4 py-3 text-center text-sm text-slate-500"
                    >
                      No HS codes found for "{{ hsQuery }}"
                    </div>
                    <ul v-else class="divide-y divide-slate-100">
                      <li
                        v-for="(h, i) in filteredHsCodes"
                        :key="h.hscode"
                        class="cursor-pointer px-4 py-3 text-sm transition hover:bg-slate-50"
                        :class="i === activeHsIndex ? 'bg-slate-50' : ''"
                        @click="selectHs(h)"
                      >
                        <div class="flex flex-col gap-1">
                          <span class="text-sm font-semibold text-slate-900">{{
                            h.hscode
                          }}</span>
                          <span class="text-xs text-slate-600 line-clamp-2">
                            {{ h.description || "No description provided." }}
                          </span>
                          <span
                            v-if="hsMetaLabel(h)"
                            class="text-[11px] uppercase tracking-wide text-slate-400"
                          >
                            {{ hsMetaLabel(h) }}
                          </span>
                        </div>
                      </li>
                    </ul>
                  </div>
                </div>

                <div v-if="!form.appliesToAllHsCodes" class="space-y-3">
                  <p v-if="errors.hsCodes" class="text-xs text-warning">
                    {{ errors.hsCodes }}
                  </p>
                  <div v-if="form.hsCodes.length" class="space-y-2">
                    <div
                      v-for="code in form.hsCodes"
                      :key="code.hscode"
                      class="rounded-xl bg-white px-3 py-2 shadow-sm ring-1 ring-slate-200"
                    >
                      <div class="flex items-start justify-between gap-3">
                        <div class="space-y-1">
                          <p class="text-sm font-semibold text-slate-900">
                            {{ code.hscode }}
                          </p>
                          <p class="text-xs text-slate-600">
                            {{
                              code.description || "No description available."
                            }}
                          </p>
                          <p
                            v-if="hsMetaLabel(code)"
                            class="text-[11px] uppercase tracking-wide text-slate-400"
                          >
                            {{ hsMetaLabel(code) }}
                          </p>
                        </div>
                        <button
                          class="text-xs font-semibold text-brand-600 hover:text-brand-800"
                          type="button"
                          aria-label="Remove HS code"
                          @click="removeHs(code.hscode)"
                        >
                          Remove
                        </button>
                      </div>
                    </div>
                  </div>
                  <div
                    v-else
                    class="rounded-xl border border-dashed border-slate-300 bg-white px-3 py-4 text-xs text-slate-500"
                  >
                    No HS codes selected yet.
                  </div>
                  <button
                    v-if="form.hsCodes.length"
                    class="text-xs font-medium text-slate-600 hover:text-slate-800"
                    type="button"
                    @click="clearHs"
                  >
                    Clear all selected HS codes
                  </button>
                </div>
              </div>
            </div>

            <!-- Origin Country (searchable, optional) -->
            <div class="relative">
              <label class="mb-1 block text-xs font-semibold text-slate-600"
                >Origin Country</label
              >
              <input
                v-model="originQuery"
                type="text"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('originCountry')"
                placeholder="Search origin country..."
                @focus="openOriginDropdown"
                @keydown.down.prevent="moveOrigin(1)"
                @keydown.up.prevent="moveOrigin(-1)"
                @keydown.enter.prevent="chooseOrigin(activeOriginIndex)"
                @keydown.esc="originOpen = false"
                @blur="handleOriginBlur"
              />
              <button
                v-if="form.originCountry || originQuery"
                class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                type="button"
                aria-label="Clear Origin"
                @mousedown.prevent
                @click="clearOrigin"
              >
                &times;
              </button>
              <!-- Results -->
              <div
                v-if="originOpen"
                class="absolute z-20 mt-1 w-full rounded-md border border-slate-200 bg-white shadow"
                @mousedown.prevent
              >
                <div
                  v-if="!filteredOrigins.length"
                  class="px-3 py-2 text-xs text-slate-500"
                >
                  No matches found
                </div>
                <ul v-else class="max-h-56 overflow-auto">
                  <li
                    v-for="(c, i) in filteredOrigins"
                    :key="`org-${c.isocode}`"
                    class="cursor-pointer px-3 py-2 text-sm hover:bg-slate-100"
                    :class="i === activeOriginIndex ? 'bg-slate-50' : ''"
                    @mouseenter="activeOriginIndex = i"
                    @click="selectOrigin(c)"
                  >
                    {{ c.name }}
                    <span class="text-slate-400">({{ c.isocode }})</span>
                  </li>
                </ul>
              </div>
              <p v-if="errors.originCountry" class="mt-1 text-xs text-warning">
                {{ errors.originCountry }}
              </p>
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
                class="w-full rounded-xl border px-3 py-2 pr-10 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('destinationCountry')"
                placeholder="Search destination country..."
                @focus="openDestDropdown"
                @keydown.down.prevent="moveDest(1)"
                @keydown.up.prevent="moveDest(-1)"
                @keydown.enter.prevent="chooseDest(activeDestIndex)"
                @keydown.esc="destOpen = false"
                @blur="handleDestBlur"
              />
              <button
                v-if="form.destinationCountry || destQuery"
                class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                type="button"
                aria-label="Clear Destination"
                @mousedown.prevent
                @click="clearDest"
              >
                &times;
              </button>
              <!-- Results -->
              <div
                v-if="destOpen"
                class="absolute z-20 mt-1 w-full rounded-md border border-slate-200 bg-white shadow"
                @mousedown.prevent
              >
                <div
                  v-if="!filteredDestinations.length"
                  class="px-3 py-2 text-xs text-slate-500"
                >
                  No matches found
                </div>
                <ul v-else class="max-h-56 overflow-auto">
                  <li
                    v-for="(c, i) in filteredDestinations"
                    :key="`dest-${c.isocode}`"
                    class="cursor-pointer px-3 py-2 text-sm hover:bg-slate-100"
                    :class="i === activeDestIndex ? 'bg-slate-50' : ''"
                    @mouseenter="activeDestIndex = i"
                    @click="selectDest(c)"
                  >
                    {{ c.name }}
                    <span class="text-slate-400">({{ c.isocode }})</span>
                  </li>
                </ul>
              </div>
              <p
                v-if="errors.destinationCountry"
                class="mt-1 text-xs text-warning"
              >
                {{ errors.destinationCountry }}
              </p>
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
                placeholder="Describe the bilateral trade term..."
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
              {{
                isCreate
                  ? "New Bilateral Trade Term"
                  : "Bilateral Trade Term #" + id
              }}
            </div>
            <div class="text-xs text-slate-500">
              {{ hsSummaryLabel }}
            </div>
            <div class="mt-2 text-slate-600">
              Rate (%): <span class="font-medium">{{ form.rate ?? "-" }}</span>
            </div>
            <div class="text-slate-600">
              Type:
              <span class="font-medium">{{
                normalizeType(form.type) || "-"
              }}</span>
            </div>
            <div class="text-slate-600">
              Origin:
              <span class="font-medium">{{
                form.originCountry?.name || "-"
              }}</span>
            </div>
            <div class="text-slate-600">
              Destination:
              <span class="font-medium">
                {{ form.destinationCountry?.name || "-" }}
              </span>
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
      <div
        class="bg-white rounded-2xl shadow-lg p-6 w-[720px] max-h-[80vh] overflow-y-auto"
      >
        <h3 class="text-lg font-semibold mb-2">Conflict Detected</h3>
        <p class="text-sm text-slate-600 mb-4">{{ conflictMessage }}</p>

        <div class="rounded-2xl border border-slate-200">
          <div v-if="conflictOldTariffs.length" class="overflow-x-auto">
            <table class="min-w-full text-sm">
              <thead class="bg-slate-50 text-slate-600">
                <tr>
                  <th class="px-3 py-2 text-left font-semibold">HS Codes</th>
                  <th class="px-3 py-2 text-left font-semibold">Rate (%)</th>
                  <th class="px-3 py-2 text-left font-semibold">Type</th>
                  <th class="px-3 py-2 text-left font-semibold">Origin</th>
                  <th class="px-3 py-2 text-left font-semibold">Destination</th>
                  <th class="px-3 py-2 text-left font-semibold">Start</th>
                  <th class="px-3 py-2 text-left font-semibold">End</th>
                  <th class="px-3 py-2 text-left font-semibold">Description</th>
                </tr>
              </thead>
              <tbody>
                <tr
                  v-for="(tariff, index) in conflictOldTariffs"
                  :key="tariff.id ?? `conflict-${index}`"
                  class="border-t border-slate-100"
                >
                  <td class="px-3 py-2 text-slate-700">
                    {{ formatHsLabel(tariff) }}
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    {{ tariff.rate ?? "-" }}
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    {{ tariff.type || "-" }}
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    <div v-if="tariff.originCountry">
                      {{ tariff.originCountry.name }} ({{
                        tariff.originCountry.isocode || "-"
                      }})
                    </div>
                    <span v-else>-</span>
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    <div v-if="tariff.destinationCountry">
                      {{ tariff.destinationCountry.name }} ({{
                        tariff.destinationCountry.isocode || "-"
                      }})
                    </div>
                    <span v-else>-</span>
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    {{ prettyDate(tariff.startDate) || "-" }}
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    {{ prettyDate(tariff.endDate) || "-" }}
                  </td>
                  <td class="px-3 py-2 text-slate-700">
                    <span :title="tariff.description">{{
                      tariff.description || "-"
                    }}</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-else class="p-4 text-sm text-slate-500">
            No conflicting trade terms found.
          </div>
        </div>

        <div class="mt-5 flex justify-end gap-2">
          <button
            class="px-4 py-2 rounded-md border"
            @click="closeConflictModal"
          >
            Cancel
          </button>
          <button
            class="px-4 py-2 rounded-md bg-warning text-background"
            @click="confirmCreateDuplicate"
          >
            Create New Entry
          </button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, onMounted, inject, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";
import { useAppUtils } from "@/composables/useAppUtils";

/** Utils */
const { safeBack } = useAppUtils();
const showMessage = inject("showMessage");

/** Router */
const route = useRoute();
const router = useRouter();
const id = computed(() => route.params.id ?? null);
const isCreate = computed(() => route.name === "Create Trade Term");

/** Form state */
const form = reactive({
  rate: null,
  type: "",
  description: "",
  startDate: "",
  endDate: "",
  appliesToAllHsCodes: true,
  hsCodes: [], // array of { hscode, description, heading, category }
  originCountry: null, // { id, name, isocode }
  destinationCountry: null, // { id, name, isocode }
});

const tradeTermTypes = ref([]);
const typeLoading = ref(false);
const typeLoadError = ref("");

const typeQuery = ref("");
const typeOpen = ref(false);
const activeTypeIndex = ref(-1);

const filteredTypeOptions = computed(() => {
  const query = normalizeType(typeQuery.value).toLowerCase();
  if (!query) return tradeTermTypes.value;
  return tradeTermTypes.value.filter((type) =>
    type.toLowerCase().includes(query),
  );
});

const normalizeType = (value) => (value ?? "").toString().trim();

function ensureTypeOption(value) {
  const normalized = normalizeType(value);
  if (!normalized) return;
  if (!tradeTermTypes.value.includes(normalized)) {
    tradeTermTypes.value = [...tradeTermTypes.value, normalized].sort((a, b) =>
      a.localeCompare(b, undefined, { sensitivity: "base" }),
    );
  }
}

async function loadTradeTermTypes() {
  typeLoading.value = true;
  typeLoadError.value = "";
  try {
    const { data } = await http.get(API_CONFIG.ENDPOINTS.TRADE_TERM_TYPES);
    const extracted = Array.isArray(data)
      ? data
          .map((item) =>
            typeof item === "string" ? item : normalizeType(item?.type),
          )
          .map((value) => normalizeType(value))
          .filter(Boolean)
      : [];
    tradeTermTypes.value = [...new Set(extracted)].sort((a, b) =>
      a.localeCompare(b, undefined, { sensitivity: "base" }),
    );
    ensureTypeOption(form.type);
    typeQuery.value = normalizeType(form.type);
  } catch (_err) {
    typeLoadError.value = `Unable to load types: ${parseHttpError(_err).message}`;
  } finally {
    typeLoading.value = false;
  }
}

const openTypeDropdown = () => {
  if (!isCreate.value || typeLoading.value) return;
  typeOpen.value = true;
  activeTypeIndex.value = -1;
};

const closeTypeDropdown = () => {
  typeOpen.value = false;
  activeTypeIndex.value = -1;
};

const handleTypeInput = () => {
  if (!isCreate.value) return;
  typeOpen.value = true;
  activeTypeIndex.value = -1;
};

const moveType = (delta) => {
  if (!isCreate.value) return;
  if (!typeOpen.value) {
    typeOpen.value = true;
  }
  const options = filteredTypeOptions.value;
  if (!options.length) {
    activeTypeIndex.value = -1;
    return;
  }
  const next = activeTypeIndex.value + delta;
  activeTypeIndex.value = (next + options.length) % options.length;
};

const chooseType = (index) => {
  const options = filteredTypeOptions.value;
  if (index < 0 || index >= options.length) return;
  selectType(options[index]);
};

const selectType = (type) => {
  if (!isCreate.value) return;
  const normalized = normalizeType(type);
  if (!normalized) return;
  form.type = normalized;
  typeQuery.value = normalized;
  errors.type = "";
  closeTypeDropdown();
};

const finalizeTypeSelection = () => {
  if (!isCreate.value) return;
  const normalized = normalizeType(typeQuery.value);
  if (!normalized) {
    form.type = "";
    errors.type = "Type is required.";
    closeTypeDropdown();
    return;
  }
  const match = tradeTermTypes.value.find(
    (value) => value.toLowerCase() === normalized.toLowerCase(),
  );
  if (match) {
    form.type = match;
    typeQuery.value = match;
    errors.type = "";
  } else {
    form.type = "";
    typeQuery.value = "";
    errors.type = "Select a type from the list.";
  }
  closeTypeDropdown();
};

const handleTypeEnter = () => {
  if (!isCreate.value) return;
  if (activeTypeIndex.value >= 0) {
    chooseType(activeTypeIndex.value);
  } else {
    finalizeTypeSelection();
  }
};

const onTypeBlur = () => {
  if (!isCreate.value) return;
  window.setTimeout(() => {
    if (!typeOpen.value) {
      finalizeTypeSelection();
    }
  }, 120);
};

const clearType = () => {
  if (!isCreate.value) return;
  form.type = "";
  typeQuery.value = "";
  errors.type = "Type is required.";
  closeTypeDropdown();
};

/** UTC Date computed properties for date inputs */
const startDateUTC = computed({
  get() {
    if (!form.startDate) return "";
    // Convert UTC date to local date string for input
    const date = new Date(form.startDate + "T00:00:00.000Z");
    return date.toISOString().split("T")[0];
  },
  set(value) {
    if (!value) {
      form.startDate = "";
      return;
    }
    // Convert local date to UTC date string
    const date = new Date(value + "T00:00:00.000Z");
    form.startDate = date.toISOString().split("T")[0];
  },
});

const endDateUTC = computed({
  get() {
    if (!form.endDate) return "";
    // Convert UTC date to local date string for input
    const date = new Date(form.endDate + "T00:00:00.000Z");
    return date.toISOString().split("T")[0];
  },
  set(value) {
    if (!value) {
      form.endDate = "";
      return;
    }
    // Convert local date to UTC date string
    const date = new Date(value + "T00:00:00.000Z");
    form.endDate = date.toISOString().split("T")[0];
  },
});

/** Data lists */
const hsSearchResults = ref([]);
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
  return hsSearchResults.value;
});
const COUNTRY_SUGGESTION_LIMIT = 50;
const filteredOrigins = computed(() => {
  const q = originQuery.value.trim().toLowerCase();
  const source = countries.value;
  const matches = q
    ? source.filter((c) => `${c.name} ${c.isocode}`.toLowerCase().includes(q))
    : source;
  return matches.slice(0, COUNTRY_SUGGESTION_LIMIT);
});
const filteredDestinations = computed(() => {
  const q = destQuery.value.trim().toLowerCase();
  const source = countries.value;
  const matches = q
    ? source.filter((c) => `${c.name} ${c.isocode}`.toLowerCase().includes(q))
    : source;
  return matches.slice(0, COUNTRY_SUGGESTION_LIMIT);
});

const openOriginDropdown = () => {
  if (loading.value) return;
  originOpen.value = true;
  activeOriginIndex.value = -1;
};

const handleOriginBlur = () => {
  window.setTimeout(() => {
    originOpen.value = false;
  }, 120);
};

const openDestDropdown = () => {
  if (loading.value) return;
  destOpen.value = true;
  activeDestIndex.value = -1;
};

const handleDestBlur = () => {
  window.setTimeout(() => {
    destOpen.value = false;
  }, 120);
};

function normalizeHsCode(raw) {
  if (!raw) return null;
  const code = raw.hscode ?? raw.hsCode ?? "";
  if (!code) return null;
  return {
    hscode: code,
    description: raw.description ?? "",
    heading: raw.heading ?? "",
    category: raw.category ?? "",
  };
}

function hsMetaLabel(raw) {
  if (!raw) return "";
  const heading = raw.heading ? String(raw.heading).trim() : "";
  const category = raw.category ? String(raw.category).trim() : "";
  if (heading && category) return `${heading} • ${category}`;
  return heading || category || "";
}

const hsSummaryLabel = computed(() => {
  if (form.appliesToAllHsCodes) return "All HS codes";
  if (!form.hsCodes.length) return "No HS code selected";
  return form.hsCodes.map((c) => c.hscode).join(", ");
});

function formatHsLabel(data) {
  if (!data) return "-";
  if (data.appliesToAllHsCodes) return "All HS codes";
  const codes = Array.isArray(data.hsCodes) ? data.hsCodes : [];
  if (codes.length) {
    return codes
      .map((c) => c?.hscode ?? c?.hsCode)
      .filter(Boolean)
      .join(", ");
  }
  const single = data.hsCode?.hscode ?? data.hsCode?.hsCode;
  return single || "-";
}

/** Errors / validation */
const errors = reactive({
  rate: "",
  type: "",
  description: "",
  startDate: "",
  hsCodes: "",
  originCountry: "",
  destinationCountry: "",
});
const fieldClass = (k) => (errors[k] ? "border-warning" : "border-slate-300");
function validate() {
  errors.rate =
    form.rate == null || Number.isNaN(Number(form.rate))
      ? "Rate is required."
      : "";
  errors.type = form.type?.trim() ? "" : "Type is required.";
  errors.description = form.description?.trim()
    ? ""
    : "Description is required.";
  errors.startDate = form.startDate ? "" : "Start date is required.";
  errors.hsCodes =
    form.appliesToAllHsCodes || form.hsCodes.length
      ? ""
      : "Select at least one HS code.";
  // originCountry is required
  errors.originCountry = form.originCountry?.isocode
    ? ""
    : "Origin country is required.";
  errors.destinationCountry = form.destinationCountry?.isocode
    ? ""
    : "Destination country is required.";
  // origin and destination must not be the same
  if (
    form.originCountry?.isocode &&
    form.destinationCountry?.isocode &&
    form.originCountry.isocode.toLowerCase() ===
      form.destinationCountry.isocode.toLowerCase()
  ) {
    const msg = "Origin and destination cannot be the same country.";
    errors.originCountry = msg;
    errors.destinationCountry = msg;
  }
  return !Object.values(errors).some(Boolean);
}

watch(
  () => form.appliesToAllHsCodes,
  (applyAll) => {
    if (applyAll) {
      if (form.hsCodes.length) {
        form.hsCodes.splice(0, form.hsCodes.length);
      }
      hsOpen.value = false;
      hsQuery.value = "";
      hsSearchResults.value = [];
    }
    errors.hsCodes = "";
  },
);

watch(
  () => form.type,
  (value) => {
    ensureTypeOption(value);
    const normalized = normalizeType(value);
    if (!isCreate.value) {
      typeQuery.value = normalized;
    }
    if (errors.type) {
      errors.type = normalized ? "" : errors.type;
    }
  },
);

watch(
  () => isCreate.value,
  (create) => {
    if (!create) {
      typeQuery.value = normalizeType(form.type);
      closeTypeDropdown();
    }
  },
);

/** Loaders */
const loading = ref(false);
const searchLoading = ref(false);

async function searchHsCodes(query) {
  if (form.appliesToAllHsCodes) {
    hsSearchResults.value = [];
    searchLoading.value = false;
    return;
  }
  if (!query || query.trim().length < 2) {
    hsSearchResults.value = [];
    searchLoading.value = false;
    return;
  }

  searchLoading.value = true;
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSCODES}/public/search`,
      {
        params: {
          query: query.trim(),
          limit: 10, // Get top 10 matches for dropdown
        },
      },
    );
    hsSearchResults.value = Array.isArray(data) ? data : [];
  } catch (err) {
    hsSearchResults.value = [];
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
    const { data } = await http.get(`${API_CONFIG.ENDPOINTS.COUNTRY}/public`);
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
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.TARIFFS}/public/${id.value}`,
    );
    form.rate = data.rate ?? null;
    form.type = normalizeType(data.type) || "";
    ensureTypeOption(form.type);
    form.description = data.description ?? "";
    form.startDate = sliceDate(data.startDate);
    form.endDate = sliceDate(data.endDate);

    form.appliesToAllHsCodes = data.appliesToAllHsCodes ?? true;
    form.hsCodes.splice(0, form.hsCodes.length);
    if (!form.appliesToAllHsCodes) {
      const incoming = Array.isArray(data.hsCodes) ? data.hsCodes : [];
      incoming
        .map((code) => normalizeHsCode(code))
        .filter(Boolean)
        .forEach((code) => form.hsCodes.push(code));
      if (!form.hsCodes.length && data.hsCode) {
        const fallback = normalizeHsCode(data.hsCode);
        if (fallback) {
          form.hsCodes.push(fallback);
        }
      }
    }
    errors.hsCodes = "";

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
  const time = isEndDate ? "T23:59:59.999Z" : "T00:00:00.000Z";
  return d + time;
}

function mapHsCodesForPayload() {
  if (form.appliesToAllHsCodes) return [];
  return form.hsCodes.map((code) => normalizeHsCode(code)).filter(Boolean);
}

function buildTariffPayload() {
  const hsPayload = mapHsCodesForPayload();
  return {
    rate: form.rate == null ? null : Number(form.rate),
    type: normalizeType(form.type) || null,
    description: form.description || "",
    startDate: toIsoOrNull(form.startDate),
    endDate: toIsoOrNull(form.endDate),
    appliesToAllHsCodes: form.appliesToAllHsCodes,
    hsCodes: hsPayload,
    hsCode: form.appliesToAllHsCodes ? null : (hsPayload[0] ?? null),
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
}

async function save() {
  if (!validate()) return;
  saving.value = true;
  try {
    const payload = buildTariffPayload();

    if (isCreate.value) {
      await http.post(API_CONFIG.ENDPOINTS.TARIFFS, payload);
      showMessage && showMessage("success", "Bilateral trade term created");
    } else {
      await http.put(`${API_CONFIG.ENDPOINTS.TARIFFS}/${id.value}`, payload);
      showMessage && showMessage("success", "Bilateral trade term updated");
    }
    router.replace("/trade-terms");
  } catch (err) {
    if (err?.response?.status === 409 && err.response.data) {
      // { code, message, oldTariffs }
      const { message, oldTariffs } = err.response.data;
      conflictMessage.value =
        message || "A conflicting bilateral trade term already exists.";
      let list = [];
      if (Array.isArray(oldTariffs)) {
        list = oldTariffs;
      } else if (oldTariffs) {
        list = [oldTariffs];
      }
      conflictOldTariffs.value = list;
      showConflictModal.value = true;
    } else {
      showMessage && showMessage("danger", parseHttpError(err).message);
    }
  } finally {
    saving.value = false;
  }
}

/** Confirmed duplicate flow: POST /tariffs?confirm=true */
async function confirmCreateDuplicate() {
  try {
    const payload = buildTariffPayload();
    await http.post(`${API_CONFIG.ENDPOINTS.TARIFFS}?confirm=true`, payload);
    showMessage && showMessage("success", "Bilateral trade term created");
    router.replace("/trade-terms");
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  } finally {
    closeConflictModal();
  }
}

/** Modal / conflict state */
const showConflictModal = ref(false);
const conflictMessage = ref("");
const conflictOldTariffs = ref([]);

function closeConflictModal() {
  showConflictModal.value = false;
  conflictOldTariffs.value = [];
}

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
  safeBack("/trade-terms");
}

/** HS search handlers */
function onHsQueryChange() {
  if (form.appliesToAllHsCodes) {
    hsOpen.value = false;
    hsSearchResults.value = [];
    return;
  }
  if (hsQuery.value.trim().length >= 2) {
    hsOpen.value = true;
    activeHsIndex.value = -1;
    debouncedSearch(hsQuery.value);
  } else {
    hsOpen.value = false;
    hsSearchResults.value = [];
  }
}

function selectHs(h) {
  const normalized = normalizeHsCode(h);
  if (!normalized) return;
  if (!form.hsCodes.some((code) => code.hscode === normalized.hscode)) {
    form.hsCodes.push(normalized);
  }
  hsQuery.value = "";
  hsOpen.value = false;
  hsSearchResults.value = [];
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

function removeHs(code) {
  const idx = form.hsCodes.findIndex((c) => c.hscode === code);
  if (idx >= 0) {
    form.hsCodes.splice(idx, 1);
  }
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
  await loadTradeTermTypes();
  await loadTariff();
  // Note: HS codes are now loaded via search on user input
  // Editing: HS input remains disabled via `!isCreate`
});
</script>
