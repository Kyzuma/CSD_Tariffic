<template>
	<section class="p-6">
		<!-- Header -->
		<div class="mb-6 flex items-end justify-between gap-4">
			<div>
				<h1 class="text-2xl font-bold text-slate-900">Tariff #{{ id }}</h1>
				<p class="text-slate-500">View or edit tariff details.</p>
			</div>
			<div class="flex items-center gap-2">
				<RouterLink
					to="/Tariffs"
					class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
					role="button"
				>← Back</RouterLink>
			</div>
		</div>

		<!-- Loading / Error -->
		<div v-if="loading" class="rounded-2xl border border-slate-200 bg-white p-6 text-slate-600">Loading…</div>
		<div v-else-if="error" class="rounded-2xl border border-red-200 bg-red-50 p-6 text-red-700">{{ error }}</div>

		<!-- Content -->
		<div v-else class="overflow-hidden rounded-2xl border border-slate-200 bg-white">
			<!-- Summary -->
			<div class="grid gap-4 border-b border-slate-100 bg-slate-50 p-4 md:grid-cols-4">
				<div>
					<div class="text-xs font-semibold text-slate-600">Rate</div>
					<div class="text-lg font-semibold text-slate-900">{{ formatRate(model.rate) }}</div>
				</div>
				<div>
					<div class="text-xs font-semibold text-slate-600">HS Code</div>
					<div class="text-slate-900">
						<RouterLink
							v-if="model.hsCode"
							:to="`/hs/subheading/${model.hsCode}`"
							class="font-medium text-brand-800 hover:underline"
						>{{ model.hsCode }}</RouterLink>
						<span v-else class="text-slate-500">—</span>
					</div>
				</div>
				<div>
					<div class="text-xs font-semibold text-slate-600">Origin</div>
					<div class="text-slate-900">
						<span v-if="model.originCountry">{{ model.originCountry }} <span class="text-slate-500">— {{ resolveCountry(model.originCountry) }}</span></span>
						<span v-else class="text-slate-500">—</span>
					</div>
				</div>
				<div>
					<div class="text-xs font-semibold text-slate-600">Destination</div>
					<div class="text-slate-900">
						<span v-if="model.destinationCountry">{{ model.destinationCountry }} <span class="text-slate-500">— {{ resolveCountry(model.destinationCountry) }}</span></span>
						<span v-else class="text-slate-500">—</span>
					</div>
				</div>
			</div>

			<!-- Form -->
			<form class="grid gap-4 p-4 md:grid-cols-2" @submit.prevent="onSave">
				<div class="md:col-span-2">
					<label class="mb-1 block text-xs font-semibold text-slate-600">Description</label>
					<textarea v-model="model.description" rows="3"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
						placeholder="Describe the tariff…"></textarea>
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">Rate (%)</label>
					<input v-model.number="model.rate" type="number" step="0.0001" min="0"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
						placeholder="e.g. 10 for 10%" />
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">HS Code</label>
					<input v-model="model.hsCode" type="text"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
						placeholder="e.g. 22030011" />
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">Origin Country (ISO)</label>
					<input v-model="model.originCountry" type="text"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
						placeholder="e.g. CN" />
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">Destination Country (ISO)</label>
					<input v-model="model.destinationCountry" type="text"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400"
						placeholder="e.g. SG" />
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">Start Date</label>
					<input v-model="model.startDate" type="datetime-local"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400" />
				</div>

				<div>
					<label class="mb-1 block text-xs font-semibold text-slate-600">End Date</label>
					<input v-model="model.endDate" type="datetime-local"
						class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-brand-400" />
				</div>

				<div class="md:col-span-2 flex items-center justify-end gap-2 pt-2">
					<RouterLink
						to="/Tariffs"
						class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-100"
					>Cancel</RouterLink>
					<button
						type="submit"
						class="rounded-xl bg-primary px-4 py-2 text-white text-sm font-medium hover:bg-brand-600 focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-brand-400"
					>Save</button>
				</div>
			</form>

			<!-- Footer -->
			<div class="flex items-center justify-between border-t border-slate-100 bg-slate-50 p-4">
				<div class="text-xs text-slate-600">Tariff ID: {{ id }}</div>
				<div class="text-xs text-slate-500">Last updated when you hit Save</div>
			</div>
		</div>
	</section>
</template>

<script setup>
import { inject, onMounted, ref, computed } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'

const route = useRoute()
const router = useRouter()
const id = computed(() => route.params.id)

const showMessage = inject('showMessage')

const loading = ref(true)
const error = ref('')
const model = ref({
	rate: null,
	description: '',
	startDate: '',
	endDate: '',
	hsCode: '',
	originCountry: '',
	destinationCountry: ''
})

const COUNTRY_MAP = { SG:'Singapore', US:'United States', CN:'China', MY:'Malaysia', ID:'Indonesia', IN:'India', JP:'Japan', KR:'South Korea' }
const resolveCountry = (iso) => COUNTRY_MAP[iso] || 'Unknown Country'

const formatRate = (val) => (val == null ? '—' : `${(Number(val) <= 1 ? Number(val)*100 : Number(val)).toFixed(2)}%`)

async function fetchTariff() {
	loading.value = true
	error.value = ''
	try {
		const res = await fetch(`/tariffs/${id.value}`)
		if (!res.ok) {
			if (res.status === 404) throw new Error('Tariff not found')
			throw new Error(`Failed to load (HTTP ${res.status})`)
		}
		const data = await res.json()
		model.value = {
			rate: data.rate ?? null,
			description: data.description ?? '',
			startDate: toLocalInputValue(data.startDate),
			endDate: toLocalInputValue(data.endDate),
			hsCode: data.hsCode ?? '',
			originCountry: data.originCountry ?? '',
			destinationCountry: data.destinationCountry ?? ''
		}
	} catch (e) {
		error.value = e.message || 'Unable to load tariff'
		showMessage && showMessage('danger', error.value)
	} finally {
		loading.value = false
	}
}

function toLocalInputValue(iso) {
	if (!iso) return ''
	const d = new Date(iso)
	if (isNaN(d)) return ''
	const pad = (n) => String(n).padStart(2, '0')
	return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function onSave() {
	try {
		const payload = {
			rate: model.value.rate == null ? null : Number(model.value.rate),
			description: model.value.description,
			startDate: model.value.startDate ? new Date(model.value.startDate).toISOString() : null,
			endDate: model.value.endDate ? new Date(model.value.endDate).toISOString() : null,
			hsCode: model.value.hsCode || null,
			originCountry: model.value.originCountry || null,
			destinationCountry: model.value.destinationCountry || null
		}
		const res = await fetch(`/tariffs/${id.value}`, {
			method: 'PUT',
			headers: { 'Content-Type': 'application/json' },
			body: JSON.stringify(payload)
		})
		if (!res.ok) throw new Error(`Save failed (HTTP ${res.status})`)
		showMessage && showMessage('success', 'Tariff saved')
		await fetchTariff()
	} catch (e) {
		showMessage && showMessage('danger', e.message || 'Save failed')
	}
}

onMounted(fetchTariff)
</script>
