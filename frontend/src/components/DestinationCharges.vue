<template>
  <section class="p-6">
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Destination Charges</h1>
        <p class="text-slate-500">
          Manage destination charge rules such as VAT, GST, and local fees.
        </p>
      </div>
      <div>
        <button
          v-if="isAdmin"
          class="rounded-xl bg-primary px-4 py-2 text-sm font-medium text-white shadow hover:bg-brand-600 disabled:opacity-50"
          type="button"
          :disabled="loading"
          @click="goToCreate"
        >
          + New Destination Charge
        </button>

        <!-- <button
          v-else
          class="rounded-xl bg-slate-100 px-4 py-2 text-sm font-medium text-slate-400 shadow md:w-auto cursor-not-allowed"
          type="button"
          aria-disabled="true"
          disabled
          title="Admins only"
        >
          + New Destination Charge
        </button> -->
      </div>
    </div>

    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
      <div
        class="mb-4 flex flex-col gap-3 md:flex-row md:items-center md:justify-between"
      >
        <div class="flex items-center gap-2 text-xs text-slate-600">
          <span>Showing</span>
          <span class="font-semibold text-slate-900">{{
            filteredCharges.length
          }}</span>
          <span>destination charges</span>
        </div>
        <div class="flex flex-col gap-2 sm:flex-row sm:items-center">
          <div class="relative">
            <input
              v-model="search"
              type="text"
              placeholder="Search by type, country or HS code..."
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

      <div
        v-if="error"
        class="mb-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700"
      >
        {{ error }}
      </div>

      <div class="overflow-hidden rounded-xl border border-slate-200">
        <div
          v-if="loading"
          class="flex items-center justify-center py-12 text-slate-500"
        >
          Loading destination charges...
        </div>
        <div
          v-else-if="!filteredCharges.length"
          class="flex flex-col items-center justify-center gap-2 py-12 text-slate-500"
        >
          <span>No destination charges found.</span>
          <button
            v-if="isAdmin"
            class="text-sm font-medium text-brand-600 hover:underline"
            type="button"
            @click="goToCreate"
          >
            Add your first destination charge
          </button>
          <button
            v-else
            class="text-sm font-medium text-slate-400 cursor-not-allowed"
            type="button"
            aria-disabled="true"
            disabled
            title="Admins only"
          >
            Add your first destination charge
          </button>
        </div>
        <table v-else class="min-w-full table-fixed text-sm">
          <thead class="bg-slate-50 text-slate-600">
            <tr>
              <th class="w-[18%] px-4 py-3 text-left font-semibold">Type</th>
              <th class="w-[12%] px-4 py-3 text-left font-semibold">Rate</th>
              <th class="w-[18%] px-4 py-3 text-left font-semibold">Country</th>
              <th class="w-[20%] px-4 py-3 text-left font-semibold">
                HS Scope
              </th>
              <th class="w-[16%] px-4 py-3 text-right font-semibold">
                Actions
              </th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-100">
            <tr
              v-for="charge in filteredCharges"
              :key="charge.id"
              class="hover:bg-slate-50"
            >
              <td class="px-4 py-3 text-slate-700 font-medium">
                {{ charge.taxType || "-" }}
              </td>
              <td class="px-4 py-3 text-slate-700">
                {{ formatRate(charge.rate) }}
              </td>
              <td class="px-4 py-3 text-slate-700">
                <span v-if="charge.country">
                  {{ charge.country.name }} ({{ charge.country.isocode }})
                </span>
                <span v-else>-</span>
              </td>
              <td class="px-4 py-3 text-slate-700">
                <span
                  v-if="charge.appliesToAllHsCodes"
                  class="inline-flex items-center rounded-full bg-emerald-50 px-2 py-0.5 text-xs text-emerald-700"
                >
                  All HS codes
                </span>
                <span v-else class="block truncate text-sm text-slate-600">
                  {{ formatHsList(charge.hsCodes) }}
                </span>
              </td>
              <td class="px-4 py-3 text-right">
                <div class="flex justify-end gap-2">
                  <button
                    v-if="isAdmin"
                    class="inline-flex items-center justify-center rounded-lg border border-slate-300 p-2 transition-colors hover:border-brand-400 hover:bg-slate-50"
                    type="button"
                    :aria-label="`View or edit ${charge.taxType || 'destination charge'}`"
                    @click="goToDetail(charge.id)"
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
                  </button>
                  <button
                    v-else
                    class="inline-flex items-center justify-center rounded-lg border border-slate-200 p-2 text-slate-300 bg-slate-50 cursor-not-allowed"
                    type="button"
                    aria-disabled="true"
                    disabled
                    title="Admins only"
                  >
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      class="h-4 w-4 text-slate-300"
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
import { API_CONFIG } from "@/config/api";
import { useAuthStore } from "@/stores/auth";

const router = useRouter();
const showMessage = inject("showMessage", () => {});

const authStore = useAuthStore();

// Flexible admin detection to support different identity shapes
const isAdmin = computed(() => {
  const me = authStore.me || {};
  if (!me) return false;
  if (me.isAdmin === true || me.admin === true) return true;
  if (typeof me.role === "string" && me.role.toLowerCase() === "admin")
    return true;
  const roles = me.roles || me.role || "";
  if (Array.isArray(roles)) {
    if (
      roles.some(
        (r) =>
          String(r).toLowerCase() === "admin" ||
          String(r).toLowerCase() === "administrator",
      )
    )
      return true;
  } else if (typeof roles === "string") {
    const parts = roles
      .split(/[ ,;|]/)
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
    if (parts.includes("admin") || parts.includes("administrator")) return true;
  }
  if (
    Array.isArray(me.groups) &&
    me.groups.some((g) => String(g).toLowerCase().includes("admin"))
  )
    return true;
  // AWS Cognito often exposes groups under the `cognito:groups` claim/key
  const cognitoGroups = me["cognito:groups"];
  if (
    Array.isArray(cognitoGroups) &&
    cognitoGroups.some((g) => String(g).toLowerCase().includes("admin"))
  )
    return true;
  if (typeof cognitoGroups === "string") {
    const parts = cognitoGroups
      .split(/[ ,;|]/)
      .map((s) => s.trim().toLowerCase())
      .filter(Boolean);
    if (parts.includes("admin") || parts.includes("administrator")) return true;
  }
  return false;
});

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
  return (
    list
      .map((code) => code?.hsCode || code?.hscode || code)
      .filter(Boolean)
      .slice(0, 3)
      .join(", ") + (list.length > 3 ? ` +${list.length - 3}` : "")
  );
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
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.DESTINATION_CHARGES}/public`,
    );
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
    await http.delete(
      `${API_CONFIG.ENDPOINTS.DESTINATION_CHARGES}/${charge.id}`,
    );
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
