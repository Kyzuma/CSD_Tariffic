<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Tariff Calculator</h1>
        <p class="text-slate-500">Compute payable tariff using HS code and route.</p>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Left: form -->
      <div class="space-y-6 lg:col-span-2">
        <!-- Product & Import Prices -->
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Product Price</label>
              <input
                id="input-product-price"
                v-model="displayedProductPriceInput"
                type="text"
                placeholder="Enter displayed product price…"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
                @blur="formatDisplayedProductPrice"
              />
            </div>
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Import Price</label>
              <input
                id="input-import-price"
                v-model="importPriceInput"
                type="text"
                placeholder="Enter import price…"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
                @blur="formatImportPrice"
              />
            </div>
          </div>
        </div>

        <!-- HS section -->
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <div class="mb-2 grid grid-cols-4 gap-3 text-xs font-semibold text-slate-600">
            <div>HS Chapter</div>
            <div>HS Heading</div>
            <div>HS Subheading</div>
            <!-- <div>Tabulation Side</div> -->
          </div>

          <div class="grid grid-cols-4 gap-3">
            <!-- Chapter -->
            <div class="relative" ref="chapterRef" @click.stop>
              <input
                v-model="search.chapter"
                type="text"
                :placeholder="form.chapter || 'Search chapter…'"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
                @focus="open.chapter = true"
                @keydown="onKey('chapter', $event, selectChapter)"
                @input="open.chapter = true"
              />
              <ul
                v-if="open.chapter && filtered.chapters.length"
                class="absolute z-10 mt-1 max-h-80 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow-lg"
                @mousedown.prevent
              >
                <li
                  v-for="(ch, i) in filtered.chapters"
                  :key="ch"
                  :ref="setItemRef('chapter', i)"
                  class="cursor-pointer px-3 py-2 text-sm"
                  :class="i === hi.chapter ? 'bg-slate-100' : 'hover:bg-slate-50'"
                  @mouseenter="hi.chapter = i"
                  @mouseleave="hi.chapter = -1"
                  @click="selectChapter(ch)"
                >
                  {{ ch }}
                </li>
              </ul>
              <p class="mt-2 text-xs text-slate-500" v-if="form.chapter">
                Selected: <span class="font-medium">{{ form.chapter }}</span>
                <button class="ml-2 text-slate-400 hover:text-slate-600" @click="clearChapter">Clear</button>
              </p>
            </div>

            <!-- Heading -->
            <div class="relative" ref="headingRef" @click.stop>
              <input
                v-model="search.heading"
                type="text"
                :placeholder="form.heading || 'Search heading…'"
                :disabled="!form.chapter"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400 disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-slate-500"
                @focus="open.heading = true"
                @keydown="onKey('heading', $event, selectHeading)"
                @input="open.heading = true"
              />
              <ul
                v-if="open.heading && filtered.headings.length && form.chapter"
                class="absolute z-10 mt-1 max-h-80 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow-lg"
                @mousedown.prevent
              >
                <li
                  v-for="(hd, i) in filtered.headings"
                  :key="hd"
                  :ref="setItemRef('heading', i)"
                  class="cursor-pointer px-3 py-2 text-sm"
                  :class="i === hi.heading ? 'bg-slate-100' : 'hover:bg-slate-50'"
                  @mouseenter="hi.heading = i"
                  @mouseleave="hi.heading = -1"
                  @click="selectHeading(hd)"
                >
                  {{ hd }}
                </li>
              </ul>
              <p class="mt-2 text-xs text-slate-500" v-if="form.heading">
                Selected: <span class="font-medium">{{ form.heading }}</span>
                <button class="ml-2 text-slate-400 hover:text-slate-600" @click="clearHeading">Clear</button>
              </p>
            </div>

            <!-- Subheading -->
            <div class="relative" ref="subheadingRef" @click.stop>
              <input
                v-model="search.subheading"
                type="text"
                :placeholder="form.subheading || 'Search subheading…'"
                :disabled="!form.heading"
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400 disabled:cursor-not-allowed disabled:bg-slate-50 disabled:text-slate-500"
                @focus="open.subheading = true"
                @keydown="onKey('subheading', $event, selectSubheading)"
                @input="open.subheading = true"
              />
              <ul
                v-if="open.subheading && filtered.subheadings.length && form.heading"
                class="absolute z-10 mt-1 max-h-80 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow-lg"
                @mousedown.prevent
              >
                <li
                  v-for="(sh, i) in filtered.subheadings"
                  :key="sh"
                  :ref="setItemRef('subheading', i)"
                  class="cursor-pointer px-3 py-2 text-sm"
                  :class="i === hi.subheading ? 'bg-slate-100' : 'hover:bg-slate-50'"
                  @mouseenter="hi.subheading = i"
                  @mouseleave="hi.subheading = -1"
                  @click="selectSubheading(sh)"
                >
                  {{ sh }}
                </li>
              </ul>
              <p class="mt-2 text-xs text-slate-500" v-if="form.subheading">
                Selected: <span class="font-medium">{{ form.subheading }}</span>
                <button class="ml-2 text-slate-400 hover:text-slate-600" @click="clearSubheading">Clear</button>
              </p>
            </div>

            <!-- Tabulation Side -->
            <!-- <div> -->
            <!--   <select -->
            <!--     v-model="form.tabulationSide" -->
            <!--     class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400" -->
            <!--   > -->
            <!--     <option value="CIF">CIF</option> -->
            <!--     <option value="FOB">FOB</option> -->
            <!--     <option value="EXW">EXW</option> -->
            <!--   </select> -->
            <!-- </div> -->
          </div>
        </div>

        <!-- Route + Before tariff -->
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-2 block text-xs font-semibold text-slate-600">From location → To location</label>
              <div class="flex gap-2">
                <select
                  v-model="form.from"
                  class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                >
                  <option v-for="loc in sourceLocations" :key="loc" :value="loc">{{ loc }}</option>
                </select>
                <div class="grid place-items-center text-slate-500">→</div>
                <select
                  v-model="form.to"
                  class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                >
                  <option v-for="loc in destinationLocations" :key="loc" :value="loc">{{ loc }}</option>
                </select>
              </div>
              <button
                v-if="form.from || form.to"
                class="mt-2 text-xs text-slate-400 hover:text-slate-600"
                @click="clearCountries"
              >
                Clear selections
              </button>
            </div>

            <!-- <div> -->
            <!--   <label class="mb-2 block text-xs font-semibold text-slate-600">Before tariff</label> -->
            <!--   <div class="rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm"> -->
            <!--     {{ currency(beforeTariff) }} -->
            <!--   </div> -->
            <!--   <p class="mt-1 text-xs text-slate-500">Reflects your Import Price.</p> -->
            <!-- </div> -->
          </div>
        </div>

        <!-- Rate & Notes -->
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Tariff Rate</label>
              <input
                :value="displayRate + ' %'"
                disabled
                class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
              />
            </div>
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Tariff Description</label>
              <textarea
                :value="selectedTariff?.description"
                rows="2"
                placeholder="..."
                class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                disabled
              ></textarea>
            </div>
          </div>
        </div>
      </div>

      <!-- Right: totals -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="flex items-center justify-between">
              <span class="text-sm text-slate-600">Product Price</span>
              <span class="font-semibold">{{ currency(productPrice) }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600">Import Price</span>
              <span class="font-semibold">{{ currency(beforeTariff) }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600">Tariff @ {{ displayRate }}%</span>
              <span class="font-semibold">{{ currency(tariffAmount) }}</span>
            </div>
            <div class="mt-3 border-t border-slate-200 pt-3 flex items-center justify-between">
              <span class="text-sm font-semibold text-slate-800">Total</span>
              <span class="text-lg font-bold text-slate-900">{{ currency(total) }}</span>
            </div>
          </div>

          <!-- <button -->
          <!--   class="w-full rounded-xl bg-brand-900 px-4 py-2 font-medium text-white transition hover:bg-brand-700" -->
          <!--   @click="emitSave" -->
          <!-- > -->
          <!--   Save Calculation -->
          <!-- </button> -->
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { reactive, computed, onMounted, onBeforeUnmount, ref, nextTick, watch } from 'vue'
import { API_CONFIG } from '@/config/api.js'

/* ---------- Props from DB / parent ---------- */
const props = defineProps({
  rate: { type: Number, default: 0 }, // %
})
const emit = defineEmits(['save'])

/* ---------- State ---------- */
const form = reactive({
  chapter: '',
  heading: '',
  subheading: '',
  tabulationSide: 'CIF',
  from: '',
  to: '',
  userPrice: null,
})

const internalDisplayedProductPrice = ref()
const displayedProductPriceInput = ref()
const importPriceInput = ref()
const search = reactive({ chapter: '', heading: '', subheading: '' })
const open = reactive({ chapter: false, heading: false, subheading: false })

// Locations data fetched from API
const locations = ref([]);
const sourceLocations = ref([]);
const destinationLocations = ref([]);

// hehe hscode data
const chapters = ref([]);
const headings = ref([]);
const subheadings = ref([]);


/* ---------- Filtering ---------- */
const filtered = {
  get chapters() {
    const q = search.chapter.trim().toLowerCase()
    return q ? chapters.value.filter(x => x.toLowerCase().includes(q)) : chapters.value
  },
  get headings() {
    const q = search.heading.trim().toLowerCase()
    return q ? headings.value.filter(x => x.toLowerCase().includes(q)) : headings.value
  },
  get subheadings() {
    const q = search.subheading.trim().toLowerCase()
    return q ? subheadings.value.filter(x => x.toLowerCase().includes(q)) : subheadings.value
  },
}

/* ---------- Keyboard navigation for dropdowns ---------- */
const hi = reactive({ chapter: -1, heading: -1, subheading: -1 }) // highlighted index
const itemRefs = { chapter: [], heading: [], subheading: [] } // <li> refs
const setItemRef = (key, i) => (el) => { itemRefs[key][i] = el }

const listFor = {
  chapter: () => filtered.chapters,
  heading: () => filtered.headings,
  subheading: () => filtered.subheadings,
}

const moveHighlight = async (key, delta) => {
  const list = listFor[key]()
  if (!list.length) { hi[key] = -1; return }
  const len = list.length
  const next = (((hi[key] ?? -1) + delta) % len + len) % len
  hi[key] = next
  await nextTick()
  itemRefs[key][next]?.scrollIntoView({ block: 'nearest' })
}

const selectHighlighted = (key, selectFn) => {
  const list = listFor[key]()
  if (!list.length) return
  const idx = hi[key] >= 0 ? hi[key] : 0
  selectFn(list[idx])
  open[key] = false
  hi[key] = -1
}

const onKey = (key, e, selectFn) => {
  switch (e.key) {
    case 'ArrowDown': e.preventDefault(); open[key] = true; moveHighlight(key, +1); break
    case 'ArrowUp':   e.preventDefault(); open[key] = true; moveHighlight(key, -1); break
    case 'Home':      e.preventDefault(); if (listFor[key]().length) { hi[key] = 0; nextTick(() => itemRefs[key][0]?.scrollIntoView({block:'nearest'})) } break
    case 'End':       e.preventDefault(); if (listFor[key]().length) { const last = listFor[key]().length - 1; hi[key] = last; nextTick(() => itemRefs[key][last]?.scrollIntoView({block:'nearest'})) } break
    case 'Enter':     e.preventDefault(); if (open[key]) selectHighlighted(key, selectFn); break
    case 'Escape':    e.preventDefault(); open[key] = false; hi[key] = -1; break
  }
}

// reset highlight when typing
watch(() => search.chapter, () => { hi.chapter = -1 })
watch(() => search.heading, () => { hi.heading = -1 })
watch(() => search.subheading, () => { hi.subheading = -1 })

/* ---------- HS Code Change Handler ---------- */
const allLocations = ref([]);
const availableTariffs = ref([]);
const selectedTariff = ref(null);

const onHsCodeChange = async (chapter, heading, subheading) => {
  if (chapter==="" || heading==="" || subheading === "") {
    availableTariffs.value = [];
    selectedTariff.value = null;
    return;
  }
  const hscode = chapter.substring(0,2) + heading.substring(0,2) + subheading.substring(0,2);
  console.log('HS Code:', hscode);
  try {
    const response = await fetch(`${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.TARIFFS}/active/hs/${hscode}`);
    const tariffs = await response.json();
    console.log('Tariffs response:', tariffs);
    availableTariffs.value = tariffs;

    // Extract unique country codes from tariffs, separating source and destination
    const validSourceCodes = new Set();
    const validDestinationCodes = new Set();

    tariffs.forEach(tariff => {
      if (tariff.originCountry?.isocode) validSourceCodes.add(tariff.originCountry.isocode);
      if (tariff.destinationCountry?.isocode) validDestinationCodes.add(tariff.destinationCountry.isocode);
    });

    console.log('Valid source country codes:', Array.from(validSourceCodes));
    console.log('Valid destination country codes:', Array.from(validDestinationCodes));

    // Filter source and destination locations separately
    if (validSourceCodes.size > 0) {
      sourceLocations.value = allLocations.value.filter(location => {
        const isocode = location.split(' ')[0];
        return validSourceCodes.has(isocode);
      });
    } else {
      sourceLocations.value = allLocations.value;
    }

    if (validDestinationCodes.size > 0) {
      destinationLocations.value = allLocations.value.filter(location => {
        const isocode = location.split(' ')[0];
        return validDestinationCodes.has(isocode);
      });
    } else {
      destinationLocations.value = allLocations.value;
    }

    console.log('Filtered source locations:', sourceLocations.value);
    console.log('Filtered destination locations:', destinationLocations.value);
  } catch (error) {
    console.error('Failed to fetch tariffs:', error);
    sourceLocations.value = allLocations.value;
    destinationLocations.value = allLocations.value;
    availableTariffs.value = [];
  }
}

// Filter destination based on selected source
const filterDestinationsBySource = (sourceIsocode) => {
  if (!sourceIsocode || availableTariffs.value.length === 0) return;

  const validDestinations = new Set();
  availableTariffs.value.forEach(tariff => {
    if (tariff.originCountry?.isocode === sourceIsocode && tariff.destinationCountry?.isocode) {
      validDestinations.add(tariff.destinationCountry.isocode);
    }
  });

  destinationLocations.value = allLocations.value.filter(location => {
    const isocode = location.split(' ')[0];
    return validDestinations.has(isocode);
  });
}

// Filter source based on selected destination
const filterSourcesByDestination = (destIsocode) => {
  if (!destIsocode || availableTariffs.value.length === 0) return;

  const validSources = new Set();
  availableTariffs.value.forEach(tariff => {
    if (tariff.destinationCountry?.isocode === destIsocode && tariff.originCountry?.isocode) {
      validSources.add(tariff.originCountry.isocode);
    }
  });

  sourceLocations.value = allLocations.value.filter(location => {
    const isocode = location.split(' ')[0];
    return validSources.has(isocode);
  });
}

// Find and set the tariff rate based on selected countries
const updateTariffRate = (sourceIsocode, destIsocode) => {
  if (!sourceIsocode || !destIsocode || availableTariffs.value.length === 0) {
    selectedTariff.value = null;
    return;
  }

  const tariff = availableTariffs.value.find(t =>
    t.originCountry?.isocode === sourceIsocode &&
    t.destinationCountry?.isocode === destIsocode
  );

  selectedTariff.value = tariff || null;
  console.log('Selected tariff:', selectedTariff.value);
}

// Watch for changes in HS code selections
watch([() => form.chapter, () => form.heading, () => form.subheading], ([chapter, heading, subheading]) => {
  onHsCodeChange(chapter, heading, subheading);
})

// Watch for changes in source country
watch(() => form.from, (newFrom) => {
  if (newFrom) {
    const sourceIsocode = newFrom.split(' ')[0];
    filterDestinationsBySource(sourceIsocode);
    const destIsocode = form.to ? form.to.split(' ')[0] : null;
    if (destIsocode) {
      updateTariffRate(sourceIsocode, destIsocode);
    }
  }
})

// Watch for changes in destination country
watch(() => form.to, (newTo) => {
  if (newTo) {
    const destIsocode = newTo.split(' ')[0];
    filterSourcesByDestination(destIsocode);
    const sourceIsocode = form.from ? form.from.split(' ')[0] : null;
    if (sourceIsocode) {
      updateTariffRate(sourceIsocode, destIsocode);
    }
  }
})

/* ---------- Select helpers ---------- */
// BUG: Selected heading doesn't change if chapter is changed out of order
const selectChapter = async (v) => {
  form.chapter = v;
  search.chapter = '';
  open.chapter = false;

  // Clear dependent fields when chapter changes
  form.heading = '';
  form.subheading = '';
  search.heading = '';
  search.subheading = '';

  // Extract first two digits from chapter (e.g., "01 Live animals" -> "01")
  const hscat = v.match(/^(\d{2})/);
  if (hscat) {
    try {
      const response = await fetch(`${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.HSHEADINGS}/${hscat[1]}`);
      const headingsResp = await response.json();
      const headingsList = headingsResp.map(x => `${x.hsHeadCode} ${x.description}`);
      headings.value = headingsList;
    } catch (error) {
      console.error('Failed to fetch headings:', error);
      headings.value = [];
    }
  }
}
const selectHeading = async (v) => {
  form.heading = v;
  search.heading = '';
  open.heading = false;

  // Clear dependent fields when heading changes
  form.subheading = '';
  search.subheading = '';

  // Extract chapter code from form.chapter and heading code from selected heading
  const chapterCode = form.chapter.match(/^(\d{2})/);
  const headingCode = v.match(/^(\d{2})/);

  if (chapterCode && headingCode) {
    try {
      const response = await fetch(`${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.HSCODES}/${chapterCode[1]}/${headingCode[1]}`);
      const subheadingsResp = await response.json();
      const subheadingsList = subheadingsResp.map(x => `${x.hscode.substring(4)} ${x.description}`);
      subheadings.value = subheadingsList;
    } catch (error) {
      console.error('Failed to fetch subheadings:', error);
      subheadings.value = [];
    }
  }
}
const selectSubheading = (v) => { form.subheading = v; search.subheading = ''; open.subheading = false }
const clearChapter = () => { form.chapter = ''; search.chapter = '' }
const clearHeading = () => { form.heading = ''; search.heading = '' }
const clearSubheading = () => { form.subheading = ''; search.subheading = '' }
const clearCountries = () => {
  form.from = '';
  form.to = '';
  selectedTariff.value = null;
  // Reset location lists based on available tariffs
  if (availableTariffs.value.length > 0) {
    const validSourceCodes = new Set();
    const validDestinationCodes = new Set();
    availableTariffs.value.forEach(tariff => {
      if (tariff.originCountry?.isocode) validSourceCodes.add(tariff.originCountry.isocode);
      if (tariff.destinationCountry?.isocode) validDestinationCodes.add(tariff.destinationCountry.isocode);
    });
    sourceLocations.value = allLocations.value.filter(location => {
      const isocode = location.split(' ')[0];
      return validSourceCodes.has(isocode);
    });
    destinationLocations.value = allLocations.value.filter(location => {
      const isocode = location.split(' ')[0];
      return validDestinationCodes.has(isocode);
    });
  }
}

/* ---------- Close only on outside click ---------- */
const chapterRef = ref(null)
const headingRef = ref(null)
const subheadingRef = ref(null)
const onDocClick = (e) => {
  const t = e.target
  if (!chapterRef.value?.contains(t)) open.chapter = false
  if (!headingRef.value?.contains(t)) open.heading = false
  if (!subheadingRef.value?.contains(t)) open.subheading = false
}
onMounted(() => document.addEventListener('click', onDocClick))
onBeforeUnmount(() => document.removeEventListener('click', onDocClick))

/* ---------- Derived values ---------- */
const displayRate = computed(() => {
  if (selectedTariff.value?.rate != null) {
    return Number(selectedTariff.value.rate);
  }
  return Number(props.rate || 0);
})

const productPrice = computed(() => {
  if (displayedProductPriceInput.value) {
    return parseFloat(displayedProductPriceInput.value.replace(/[^0-9.]/g, '')) || 0;
  }
  return Number(internalDisplayedProductPrice.value || 0);
})

const beforeTariff = computed(() => {
  // If importPriceInput has a value, parse it; otherwise use form.userPrice
  if (importPriceInput.value) {
    return parseFloat(importPriceInput.value.replace(/[^0-9.]/g, '')) || 0;
  }
  return Number(form.userPrice || 0);
})
const tariffAmount = computed(() => +(beforeTariff.value * (displayRate.value / 100)).toFixed(2))
const total = computed(() => +(productPrice.value + beforeTariff.value + tariffAmount.value).toFixed(2))

/* ---------- Utils ---------- */
const currency = (n) =>
  new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD', maximumFractionDigits: 2 })
    .format(Number(n || 0))

/* ---------- Price Formatting ---------- */
const formatDisplayedProductPrice = () => {
  const numericValue = parseFloat(displayedProductPriceInput.value.replace(/[^0-9.]/g, '')) || 0
  internalDisplayedProductPrice.value = numericValue
  displayedProductPriceInput.value = currency(numericValue)
}

const formatImportPrice = () => {
  const numericValue = parseFloat(importPriceInput.value.replace(/[^0-9.]/g, '')) || 0
  form.userPrice = numericValue
  importPriceInput.value = currency(numericValue)
}

/* ---------- Emit save ---------- */
const emitSave = () => {
  emit('save', {
    hs: { chapter: form.chapter, heading: form.heading, subheading: form.subheading },
    tabulationSide: form.tabulationSide,
    route: { from: form.from, to: form.to },
    rate: displayRate.value,
    displayedProductPrice: internalDisplayedProductPrice.value,
    userPrice: beforeTariff.value,
    tariffAmount: tariffAmount.value,
    total: total.value,
  })
}


/*  fetch country data*/
onMounted(async () => {
  try {
    const response = await fetch(`${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.COUNTRY}`);
    const countries = await response.json();
    const locationList = countries.map(country => `${country.isocode} ${country.name}`);
    allLocations.value = locationList;
    locations.value = locationList;
    sourceLocations.value = locationList;
    destinationLocations.value = locationList;
  } catch (error) {
    console.error('Failed to fetch countries:', error);
  }
});

// Fetch hs chapter
onMounted(async () => {
  try {
    const response = await fetch(`${API_CONFIG.BASE_URL}${API_CONFIG.ENDPOINTS.HSCHAPTER}`);
    const chaptersResp = await response.json();
    const chaptersList = chaptersResp.map(x => `${x.catCode} ${x.description}`);
    chapters.value = chaptersList;
  } catch (error) {
    console.error('Failed to fetch chapters:', error);
  }
});

</script>
