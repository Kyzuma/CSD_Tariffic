<template>
  <section class="p-6">
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Destination Charges</h1>
        <p class="text-slate-500">
          Manage destination charge rules such as VAT, GST, and local fees.
        </p>
      </div>
      <button
        class="rounded-xl bg-primary px-4 py-2 text-sm font-medium text-white shadow hover:bg-brand-600 disabled:opacity-50"
        type="button"
        :disabled="loading"
        @click="goToCreate"
      >
        + New Destination Charge
      </button>
    </div>

    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <div class="mb-4 flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
        <div class="flex items-center gap-2 text-xs text-slate-600">
          <span>Showing</span>
          <span class="font-semibold text-slate-900">{{ filteredCharges.length }}</span>
          <span>destination charges</span>
        </div>
        <div class="flex flex-col gap-2 sm:flex-row sm:items-center">
          <div class="relative">
            <input
              v-model="search"
              type="text"
              placeholder="Search by type, country or product..."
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
      </div>

      <div v-if="error" class="mb-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
        {{ error }}
      </div>

      <div class="overflow-hidden rounded-xl border border-slate-200">
        <div v-if="loading" class="flex items-center justify-center py-12 text-slate-500">
          Loading destination charges...
        </div>
        <div v-else-if="!filteredCharges.length" class="flex flex-col items-center justify-center gap-2 py-12 text-slate-500">
          <span>No destination charges found.</span>
          <button class="text-sm font-medium text-brand-600 hover:underline" type="button" @click="goToCreate">
            Add your first destination charge
          </button>
        </div>
        <table v-else class="min-w-full table-fixed text-sm">
          <thead class="bg-slate-50 text-slate-600">
            <tr>
              <th class="w-[16%] px-4 py-3 text-left font-semibold">Type</th>
              <th class="w-[10%] px-4 py-3 text-left font-semibold">Rate</th>
              <th class="w-[14%] px-4 py-3 text-left font-semibold">Country</th>
              <th class="w-[16%] px-4 py-3 text-left font-semibold">Product</th>
              <th class="w-[14%] px-4 py-3 text-left font-semibold">HS Scope</th>
              <th class="w-[16%] px-4 py-3 text-left font-semibold">Updated</th>
              <th class="w-[14%] px-4 py-3 text-right font-semibold">Actions</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100">
            <tr
              v-for="charge in filteredCharges"
              :key="charge.id"
              class="hover:bg-slate-50"
            >
              <td class="px-4 py-3 text-slate-700 font-medium">
                {{ charge.taxType || "—" }}
              </td>
              <td class="px-4 py-3 text-slate-700">{{ formatRate(charge.rate) }}</td>
              <td class="px-4 py-3 text-slate-700">
                <span v-if="charge.country">
                  {{ charge.country.name }} ({{ charge.country.isocode }})
                </span>
                <span v-else>—</span>
              </td>
              <td class="px-4 py-3 text-slate-700">
                <span v-if="charge.product">
                  {{ charge.product.name }}
                  <span v-if="charge.product.category" class="text-xs text-slate-400">
                    ({{ formatProductCategory(charge.product.category) }})
                  </span>
                </span>
                <span v-else>—</span>
              </td>
              <td class="px-4 py-3 text-slate-700">
                <span v-if="charge.appliesToAllHsCodes" class="inline-flex items-center rounded-full bg-emerald-50 px-2 py-0.5 text-xs text-emerald-700">
                  All HS codes
                </span>
                <span v-else class="block truncate text-sm text-slate-600">
                  {{ formatHsList(charge.hsCodes) }}
                </span>
              </td>
              <td class="px-4 py-3 text-slate-600 text-sm">
                {{ prettyDate(charge.updatedAt || charge.createdAt) || "—" }}
              </td>
              <td class="px-4 py-3 text-right">
                <div class="flex justify-end gap-2">
                  <button
                    class="inline-flex items-center rounded-lg border border-slate-300 px-3 py-1.5 text-xs font-medium text-slate-600 hover:border-brand-400 hover:text-brand-700"
                    type="button"
                    @click="goToDetail(charge.id)"
                  >
                    View / Edit
                  </button>
                  <button
                    class="inline-flex items-center rounded-lg border border-rose-300 px-3 py-1.5 text-xs font-medium text-rose-600 hover:border-rose-400 hover:text-rose-700"
                    type="button"
                    @click="confirmDelete(charge)"
                  >
                    Delete
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, inject, onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { http, parseHttpError } from "@/lib/http";

const router = useRouter();
const showMessage = inject("showMessage", () => {});

const charges = ref([]);
const loading = ref(false);
const error = ref("");
const search = ref("");

function formatRate(value) {
  const numeric = Number(value);
  if (!Number.isFinite(numeric)) return "-";
  return `${numeric.toFixed(2)}%`;
}

function formatHsList(list) {
  if (!Array.isArray(list) || !list.length) return "Specific HS codes";
  return list.map((code) => code?.hsCode || code?.hscode || code).filter(Boolean).slice(0, 3).join(", ") +
    (list.length > 3 ? ` +${list.length - 3}` : "");
}

function formatProductCategory(category) {
  if (!category) return "";
  return category.replace(/_/g, " ").toLowerCase().replace(/(^|\s)\S/g, (c) => c.toUpperCase());
}

function prettyDate(iso) {
  if (!iso) return "";
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return String(iso).slice(0, 10);
  return d.toLocaleDateString(undefined, {
    year: "numeric",
    month: "short",
    day: "numeric",
  });
}

const filteredCharges = computed(() => {
  if (!search.value.trim()) {
    return charges.value;
  }
  const term = search.value.trim().toLowerCase();
  return charges.value.filter((charge) => {
    const haystack = [
      charge.taxType,
      charge.country?.name,
      charge.country?.isocode,
      charge.product?.name,
      ...(Array.isArray(charge.hsCodes)
        ? charge.hsCodes.map((code) => code?.hsCode || code?.hscode || "")
        : []),
    ]
      .filter(Boolean)
      .join(" ")
      .toLowerCase();
    return haystack.includes(term);
  });
});

async function loadCharges() {
  loading.value = true;
  error.value = "";
  try {
    const { data } = await http.get("/destination-charges");
    charges.value = Array.isArray(data) ? data : [];
  } catch (err) {
    error.value = parseHttpError(err).message;
    charges.value = [];
  } finally {
    loading.value = false;
  }
}

function goToCreate() {
  router.push("/DestinationCharges/add");
}

function goToDetail(id) {
  if (!id) return;
  router.push(`/DestinationCharges/${id}`);
}

async function confirmDelete(charge) {
  if (!charge?.id) return;
  const confirmed = window.confirm(
    `Delete destination charge "${charge.taxType || charge.id}"? This action cannot be undone.`,
  );
  if (!confirmed) return;

  try {
    await http.delete(`/destination-charges/${charge.id}`);
    showMessage && showMessage("success", "Destination charge deleted.");
    await loadCharges();
  } catch (err) {
    showMessage && showMessage("danger", parseHttpError(err).message);
  }
}

onMounted(() => {
  loadCharges();
});
</script>
