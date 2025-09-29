<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          {{ isCreate ? 'Create Tariff' : 'Tariff Details' }}
        </h1>
        <p class="text-slate-500">
          {{ isCreate ? 'Add a new tariff record.' : 'View or update this tariff.' }}
        </p>
      </div>

      <div class="flex items-center gap-2">
        <button
          class="rounded-xl border border-slate-300 px-4 py-2 text-sm hover:bg-slate-50 disabled:opacity-50"
          type="button"
          :disabled="saving || loading"
          @click="goBack"
        >
          Back
        </button>
      </div>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">
      <!-- Main form -->
      <div class="space-y-6 lg:col-span-2">
        <div class="rounded-2xl border border-slate-200 bg-white p-4">
          <h2 class="mb-4 text-sm font-semibold text-slate-700">Tariff Information</h2>

          <div class="grid grid-cols-1 gap-4 md:grid-cols-2">
            <!-- Rate -->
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
                placeholder="e.g. 5.00"
              />
              <p v-if="errors.rate" class="mt-1 text-xs text-warning">{{ errors.rate }}</p>
            </div>

            <!-- Dates -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Start Date</label>
              <input
                v-model="form.startDate"
                type="date"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('startDate')"
              />
              <p v-if="errors.startDate" class="mt-1 text-xs text-warning">{{ errors.startDate }}</p>
            </div>
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">End Date</label>
              <input
                v-model="form.endDate"
                type="date"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
              />
            </div>

            <!-- HS Code -->
            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600">HS Code</label>
              <select
                v-model="form.hsCode"
                :disabled="loading || !isCreate"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('hsCode')"
              >
                <option disabled :value="null">Select HS Code</option>
                <option v-for="h in hsCodes" :key="h.hscode" :value="h">
                  {{ h.hscode }} — {{ h.description }}
                </option>
              </select>
              <p v-if="errors.hsCode" class="mt-1 text-xs text-warning">{{ errors.hsCode }}</p>
            </div>

            <!-- Origin -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Origin Country (optional)</label>
              <select
                v-model="form.originCountry"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
              >
                <option :value="null">None</option>
                <option v-for="c in countries" :key="c.isocode" :value="c">
                  {{ c.name }} ({{ c.isocode }})
                </option>
              </select>
            </div>

            <!-- Destination -->
            <div>
              <label class="mb-1 block text-xs font-semibold text-slate-600">Destination Country</label>
              <select
                v-model="form.destinationCountry"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('destinationCountry')"
              >
                <option disabled :value="null">Select Country</option>
                <option v-for="c in countries" :key="c.isocode" :value="c">
                  {{ c.name }} ({{ c.isocode }})
                </option>
              </select>
              <p v-if="errors.destinationCountry" class="mt-1 text-xs text-warning">{{ errors.destinationCountry }}</p>
            </div>

            <!-- Description -->
            <div class="md:col-span-2">
              <label class="mb-1 block text-xs font-semibold text-slate-600">Description</label>
              <textarea
                v-model="form.description"
                rows="3"
                :disabled="loading"
                class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
                :class="fieldClass('description')"
                placeholder="Describe the tariff…"
              />
              <p v-if="errors.description" class="mt-1 text-xs text-warning">{{ errors.description }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Side info -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-white p-4 text-sm">
            <div class="font-semibold text-slate-900 mb-1">
              {{ isCreate ? 'New Tariff' : 'Tariff #' + id }}
            </div>
            <div class="text-xs text-slate-500">
              {{ form.hsCode?.hscode ? `HS ${form.hsCode.hscode}` : 'No HS code selected' }}
            </div>
            <div class="mt-2 text-slate-600">
              Rate: <span class="font-medium">{{ form.rate ?? '—' }}%</span>
            </div>
            <div class="text-slate-600">
              Origin: <span class="font-medium">{{ form.originCountry?.name || '—' }}</span>
            </div>
            <div class="text-slate-600">
              Destination: <span class="font-medium">{{ form.destinationCountry?.name || '—' }}</span>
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
              {{ isCreate ? 'Create' : 'Save' }}
            </button>
          </div>
        </div>
      </aside>
    </div>
  </section>
</template>

<script setup>
import { reactive, ref, computed, onMounted, watch, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { http, parseHttpError } from '@/lib/http'
import { useAppUtils } from '@/composables/useAppUtils'

const { safeBack } = useAppUtils()
const showMessage = inject('showMessage')

const route = useRoute()
const router = useRouter()

/** Route mode */
const id = computed(() => route.params.id ?? null)
const isCreate = computed(() => route.path.includes('/Tariffs/add'))

/** HS Codes */
const hsCodes = ref([])

async function loadHsCode() {
  try {
    const { data } = await http.get('/hscodes')
    // handle both list or single object
    hsCodes.value = Array.isArray(data) ? data : [data]
  } catch (err) {
    hsCodes.value = [
      { hscode: '010121', description: 'Live horses, pure-bred breeding animals', heading: 'Live horses, asses, mules and hinnies', category: 'Live animals' },
      { hscode: '010190', description: 'Other', heading: 'Live horses, asses, mules and hinnies', category: 'Live animals' },
      { hscode: '020130', description: 'Bovine cuts, boneless, fresh/chilled', heading: 'Meat of bovine animals', category: 'Meat' },
      { hscode: '22030011', description: 'Beer made from malt, ale', heading: 'Beer made from malt', category: 'Beverages' },
    ]
    showMessage('warning', 'Failed to load HS Codes, using fallback.')
  }
}

/** Countries */
const countries = ref([])

/** Form */
const form = reactive({
  rate: null,
  description: '',
  startDate: '',
  endDate: '',
  hsCode: null,
  originCountry: null,
  destinationCountry: null,
})

/** UI state */
const loading = ref(false)
const saving = ref(false)

/** Validation */
const errors = reactive({ rate: '', description: '', startDate: '', hsCode: '', destinationCountry: '' })
function validate() {
  errors.rate = form.rate == null || Number.isNaN(Number(form.rate)) ? 'Rate is required.' : ''
  errors.description = form.description?.trim() ? '' : 'Description is required.'
  errors.startDate = form.startDate ? '' : 'Start date is required.'
  errors.hsCode = form.hsCode?.hscode ? '' : 'HS Code is required.'
  errors.destinationCountry = form.destinationCountry?.isocode ? '' : 'Destination country is required.'
  return !Object.values(errors).some(Boolean)
}
const fieldClass = (key) => (errors[key] ? 'border-warning' : 'border-slate-300')

function toIsoOrNull(s) {
  return s ? new Date(s).toISOString() : null
}

/** Data loading */
async function loadCountries() {
  try {
    const { data } = await http.get('/country')
    countries.value = data || []
  } catch (err) {
    countries.value = [
      { id: 13, name: 'China', isocode: 'CN' },
      { id: 24, name: 'Hungary', isocode: 'HU' },
      { id: 1, name: 'Singapore', isocode: 'SG' },
    ]
    showMessage('warning', 'Failed to load countries, using fallback.')
  }
}

async function loadTariff() {
  if (!id.value || isCreate.value) return
  loading.value = true
  try {
    const { data } = await http.get(`/tariffs/${id.value}`)
    form.rate = data.rate ?? null
    form.description = data.description ?? ''
    form.startDate = data.startDate?.slice(0, 10) || ''
    form.endDate = data.endDate?.slice(0, 10) || ''
    const foundHs = data.hsCode ? hsCodes.value.find(h => h.hscode === data.hsCode.hscode) : null
    form.hsCode = foundHs || data.hsCode || null
    const byIso = (iso) => countries.value.find(c => c.isocode === iso)
    form.originCountry = data.originCountry ? (byIso(data.originCountry.isocode) || data.originCountry) : null
    form.destinationCountry = data.destinationCountry ? (byIso(data.destinationCountry.isocode) || data.destinationCountry) : null
  } catch (err) {
    showMessage('danger', parseHttpError(err).message)
  } finally {
    loading.value = false
  }
}

/** Save */
async function save() {
  if (!validate()) return
  saving.value = true
  try {
    const payload = {
      rate: form.rate == null ? null : Number(form.rate),
      description: form.description || '',
      startDate: toIsoOrNull(form.startDate),
      endDate: toIsoOrNull(form.endDate),
      hsCode: form.hsCode ? {
        hscode: form.hsCode.hscode,
        description: form.hsCode.description,
        heading: form.hsCode.heading,
        category: form.hsCode.category
      } : null,
      originCountry: form.originCountry ? {
        id: form.originCountry.id,
        name: form.originCountry.name,
        isocode: form.originCountry.isocode
      } : null,
      destinationCountry: form.destinationCountry ? {
        id: form.destinationCountry.id,
        name: form.destinationCountry.name,
        isocode: form.destinationCountry.isocode
      } : null
    }

    if (isCreate.value) {
      await http.post('/tariffs', payload)
      showMessage('success', 'Tariff created')
    } else {
      await http.put(`/tariffs/${id.value}`, payload)
      showMessage('success', 'Tariff updated')
    }
    router.replace('/Tariffs')
  } catch (err) {
    showMessage('danger', parseHttpError(err).message)
  } finally {
    saving.value = false
  }
}

/** Nav */
function goBack() {
  safeBack('/Tariffs')
}

/** Load order */
onMounted(async () => {
  await loadCountries()
  await loadHsCode()
  await loadTariff()
})

watch(countries, () => {
  if (!isCreate.value && form.destinationCountry?.isocode) {
    const match = countries.value.find(c => c.isocode === form.destinationCountry.isocode)
    if (match) form.destinationCountry = match
  }
  if (!isCreate.value && form.originCountry?.isocode) {
    const match = countries.value.find(c => c.isocode === form.originCountry.isocode)
    if (match) form.originCountry = match
  }
})
</script>
