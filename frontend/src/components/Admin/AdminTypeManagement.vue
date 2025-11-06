<template>
  <section class="space-y-10 p-6">
    <header class="space-y-1">
      <h1 class="text-2xl font-semibold text-slate-900">Type Management</h1>
      <p class="text-slate-500">
        Maintain the trade term and destination charge type catalogs used by
        bilateral trade term records.
      </p>
    </header>

    <div class="grid gap-8 lg:grid-cols-2">
      <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <h2 class="text-lg font-semibold text-slate-900">Trade Term Types</h2>
        <p class="text-sm text-slate-500">
          These values classify bilateral trade terms (e.g. preferential rates,
          surcharges).
        </p>

        <form class="mt-4 flex gap-2" @submit.prevent="createTradeType">
          <input
            v-model="newTradeType"
            type="text"
            placeholder="Add new type…"
            class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
          />
          <button
            type="submit"
            class="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white shadow hover:bg-brand-700 disabled:opacity-50"
            :disabled="saving.trade"
          >
            Add
          </button>
        </form>
        <p v-if="errors.trade" class="mt-2 text-sm text-warning">
          {{ errors.trade }}
        </p>

        <ul class="mt-6 divide-y divide-slate-100">
          <li v-for="type in sortedTradeTypes" :key="type" class="py-3">
            <div
              v-if="editingTrade !== type"
              class="flex items-center justify-between gap-3"
            >
              <span class="text-slate-800">{{ type }}</span>
              <button
                class="rounded-lg border border-slate-200 px-3 py-1 text-xs font-medium text-slate-600 hover:bg-slate-50"
                @click="startTradeEdit(type)"
              >
                Edit
              </button>
            </div>
            <div v-else class="flex flex-col gap-2 sm:flex-row sm:items-center">
              <input
                v-model="tradeEditValue"
                type="text"
                class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
              />
              <div class="flex gap-2">
                <button
                  class="rounded-xl bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700 disabled:opacity-50"
                  @click="saveTradeEdit"
                  :disabled="saving.trade"
                >
                  Save
                </button>
                <button
                  class="rounded-xl border border-slate-200 px-3 py-1.5 text-xs font-semibold text-slate-600 hover:bg-slate-50"
                  @click="cancelTradeEdit"
                >
                  Cancel
                </button>
              </div>
            </div>
          </li>
          <li v-if="!tradeTypes.length" class="py-6 text-sm text-slate-400">
            No types defined yet.
          </li>
        </ul>
      </div>

      <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <h2 class="text-lg font-semibold text-slate-900">
          Destination Charge Types
        </h2>
        <p class="text-sm text-slate-500">
          Used by destination charge records (e.g. VAT, local fees).
        </p>

        <form class="mt-4 flex gap-2" @submit.prevent="createChargeType">
          <input
            v-model="newChargeType"
            type="text"
            placeholder="Add new type…"
            class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
          />
          <button
            type="submit"
            class="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white shadow hover:bg-brand-700 disabled:opacity-50"
            :disabled="saving.charge"
          >
            Add
          </button>
        </form>
        <p v-if="errors.charge" class="mt-2 text-sm text-warning">
          {{ errors.charge }}
        </p>

        <ul class="mt-6 divide-y divide-slate-100">
          <li v-for="type in sortedChargeTypes" :key="type" class="py-3">
            <div
              v-if="editingCharge !== type"
              class="flex items-center justify-between gap-3"
            >
              <span class="text-slate-800">{{ type }}</span>
              <button
                class="rounded-lg border border-slate-200 px-3 py-1 text-xs font-medium text-slate-600 hover:bg-slate-50"
                @click="startChargeEdit(type)"
              >
                Edit
              </button>
            </div>
            <div v-else class="flex flex-col gap-2 sm:flex-row sm:items-center">
              <input
                v-model="chargeEditValue"
                type="text"
                class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
              />
              <div class="flex gap-2">
                <button
                  class="rounded-xl bg-brand-600 px-3 py-1.5 text-xs font-semibold text-white hover:bg-brand-700 disabled:opacity-50"
                  @click="saveChargeEdit"
                  :disabled="saving.charge"
                >
                  Save
                </button>
                <button
                  class="rounded-xl border border-slate-200 px-3 py-1.5 text-xs font-semibold text-slate-600 hover:bg-slate-50"
                  @click="cancelChargeEdit"
                >
                  Cancel
                </button>
              </div>
            </div>
          </li>
          <li v-if="!chargeTypes.length" class="py-6 text-sm text-slate-400">
            No types defined yet.
          </li>
        </ul>
      </div>

      <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        <h2 class="text-lg font-semibold text-slate-900">Notification Alert</h2>
        <p class="text-sm text-slate-500">
          The number of days in advance to alert users about upcoming trade term
          changes.
        </p>

        <form
          class="mt-4 flex gap-2"
          @submit.prevent="updateNotificationInterval"
        >
          <select
            v-model="notificationInterval"
            placeholder="Select days in advance…"
            class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
          >
            <option v-for="day in notificationDays" :key="day" :value="day">
              {{ day }} day(s)
            </option>
          </select>
          <button
            type="submit"
            class="rounded-xl bg-brand-600 px-4 py-2 text-sm font-semibold text-white shadow hover:bg-brand-700 disabled:opacity-50"
          >
            Update
          </button>
        </form>
        <p v-if="errors.notification" class="mt-2 text-sm text-warning">
          {{ errors.notification }}
        </p>
      </div>
    </div>
  </section>
</template>

<script setup>
import { computed, inject, onMounted, ref } from "vue";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api.js";

const showMessage = inject("showMessage", null);

const tradeTypes = ref([]);
const chargeTypes = ref([]);

const newTradeType = ref("");
const newChargeType = ref("");

const editingTrade = ref(null);
const editingCharge = ref(null);
const tradeEditValue = ref("");
const chargeEditValue = ref("");

const saving = ref({ trade: false, charge: false });
const errors = ref({ trade: "", charge: "" });

const sortedTradeTypes = computed(() => [...tradeTypes.value].sort());
const sortedChargeTypes = computed(() => [...chargeTypes.value].sort());

const notificationInterval = ref(3);
const notificationDays = ref([1, 2, 3, 4, 5, 7, 14, 30, 60, 90]);

const normalize = (value) => (value ?? "").trim();

const handleError = (err, fallback) => {
  const message = parseHttpError(err).message || fallback;
  showMessage?.("error", message);
  return message;
};

const fetchTypes = async () => {
  try {
    const [tradeRes, chargeRes, notificationRes] = await Promise.all([
      http.get(API_CONFIG.ENDPOINTS.TRADE_TERM_TYPES),
      http.get(API_CONFIG.ENDPOINTS.DESTINATION_CHARGE_TYPES),
      http.get(API_CONFIG.ENDPOINTS.NOTIFICATION_INTERVAL),
    ]);
    tradeTypes.value = Array.isArray(tradeRes.data) ? tradeRes.data : [];
    chargeTypes.value = Array.isArray(chargeRes.data) ? chargeRes.data : [];
    notificationInterval.value = parseInt(notificationRes.data);
  } catch (err) {
    handleError(err, "Failed to load type definitions");
  }
};

const createTradeType = async () => {
  errors.value.trade = "";
  const type = normalize(newTradeType.value);
  if (!type) {
    errors.value.trade = "Type name is required.";
    return;
  }
  saving.value = { ...saving.value, trade: true };
  try {
    const { data } = await http.post(API_CONFIG.ENDPOINTS.TRADE_TERM_TYPES, {
      type,
    });
    tradeTypes.value = [...tradeTypes.value, data];
    newTradeType.value = "";
    showMessage?.("success", "Trade term type added.");
  } catch (err) {
    errors.value.trade = handleError(err, "Unable to add trade term type.");
  } finally {
    saving.value = { ...saving.value, trade: false };
  }
};

const startTradeEdit = (type) => {
  editingTrade.value = type;
  tradeEditValue.value = type;
  errors.value.trade = "";
};

const cancelTradeEdit = () => {
  editingTrade.value = null;
  tradeEditValue.value = "";
};

const saveTradeEdit = async () => {
  if (!editingTrade.value) return;
  const next = normalize(tradeEditValue.value);
  if (!next) {
    errors.value.trade = "Type name is required.";
    return;
  }
  if (next === editingTrade.value) {
    cancelTradeEdit();
    return;
  }
  saving.value = { ...saving.value, trade: true };
  try {
    await http.put(
      `${API_CONFIG.ENDPOINTS.TRADE_TERM_TYPES}/${encodeURIComponent(editingTrade.value)}`,
      { type: next },
    );
    tradeTypes.value = tradeTypes.value
      .filter((t) => t !== editingTrade.value)
      .concat(next);
    showMessage?.("success", "Trade term type updated.");
    cancelTradeEdit();
  } catch (err) {
    errors.value.trade = handleError(err, "Unable to update trade term type.");
  } finally {
    saving.value = { ...saving.value, trade: false };
  }
};

const createChargeType = async () => {
  errors.value.charge = "";
  const type = normalize(newChargeType.value);
  if (!type) {
    errors.value.charge = "Type name is required.";
    return;
  }
  saving.value = { ...saving.value, charge: true };
  try {
    const { data } = await http.post(
      API_CONFIG.ENDPOINTS.DESTINATION_CHARGE_TYPES,
      { type },
    );
    chargeTypes.value = [...chargeTypes.value, data];
    newChargeType.value = "";
    showMessage?.("success", "Destination charge type added.");
  } catch (err) {
    errors.value.charge = handleError(
      err,
      "Unable to add destination charge type.",
    );
  } finally {
    saving.value = { ...saving.value, charge: false };
  }
};

const startChargeEdit = (type) => {
  editingCharge.value = type;
  chargeEditValue.value = type;
  errors.value.charge = "";
};

const cancelChargeEdit = () => {
  editingCharge.value = null;
  chargeEditValue.value = "";
};

const saveChargeEdit = async () => {
  if (!editingCharge.value) return;
  const next = normalize(chargeEditValue.value);
  if (!next) {
    errors.value.charge = "Type name is required.";
    return;
  }
  if (next === editingCharge.value) {
    cancelChargeEdit();
    return;
  }
  saving.value = { ...saving.value, charge: true };
  try {
    await http.put(
      `${API_CONFIG.ENDPOINTS.DESTINATION_CHARGE_TYPES}/${encodeURIComponent(editingCharge.value)}`,
      { type: next },
    );
    chargeTypes.value = chargeTypes.value
      .filter((t) => t !== editingCharge.value)
      .concat(next);
    showMessage?.("success", "Destination charge type updated.");
    cancelChargeEdit();
  } catch (err) {
    errors.value.charge = handleError(
      err,
      "Unable to update destination charge type.",
    );
  } finally {
    saving.value = { ...saving.value, charge: false };
  }
};

const updateNotificationInterval = async () => {
  try {
    await http.put(API_CONFIG.ENDPOINTS.NOTIFICATION_INTERVAL, {
      days: notificationInterval.value,
    });
    showMessage?.(
      "success",
      "Notification interval updated to " +
        notificationInterval.value +
        " day(s) in advance.",
    );
  } catch (err) {
    errors.value.notification = handleError(
      err,
      "Unable to update notification interval.",
    );
    showMessage?.("error", "Unable to update notification interval.");
  }
};
onMounted(fetchTypes);
</script>
