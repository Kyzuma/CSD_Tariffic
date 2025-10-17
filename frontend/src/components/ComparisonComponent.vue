<template>
  <div class="flex-1 space-y-1">
    <!-- Header Card -->
    <div
      class="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm relative"
    >
      <!-- Remove button - only for 3rd comparison -->
      <button
        v-if="index === 2"
        @click="handleRemove"
        class="absolute top-2 right-2 w-6 h-6 flex items-center justify-center text-slate-400 hover:text-red-500 hover:bg-red-50 rounded-full transition-colors"
      >
        ×
      </button>

      <div class="w-full text-center text-lg font-bold text-slate-500 mb-3">
        {{ comparisonData.name || `Tariff ${index + 1}` }}
      </div>
      <select
        v-model="selectedTariffId"
        class="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm text-slate-700 focus:ring-2 focus:ring-slate-400 focus:border-transparent transition-all"
        @change="handleTariffChange"
      >
        <option value="" key="none">Load Saved Tariff</option>
        <option v-for="tariff in tariffs" :key="tariff.id" :value="tariff.id">
          {{ tariff.name }}
        </option>
      </select>
    </div>

    <!-- Display Fields -->
    <div class="space-y-1">
      <!-- Product Price -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{
            comparisonData.product_price
              ? currency(comparisonData.product_price)
              : "$0.00"
          }}
        </div>
      </div>

      <!-- Import Price -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{
            comparisonData.import_price
              ? currency(comparisonData.import_price)
              : "$0.00"
          }}
        </div>
      </div>

      <!-- HS Code -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{ hsCodeDisplay || "Select HS Code" }}
        </div>
      </div>

      <!-- Origin -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{ comparisonData.from_location || "Select Origin" }}
        </div>
      </div>

      <!-- Destination -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{ comparisonData.to_location || "Select Destination" }}
        </div>
      </div>

      <!-- Tariff Rate -->
      <div class="py-4 hover:bg-slate-50 rounded-lg transition-colors h-16">
        <div
          class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
        >
          {{ comparisonData.tariff_rate || "0%" }}
        </div>
      </div>

      <!-- Divider -->
      <div class="h-px bg-slate-200 my-6"></div>

      <!-- Subtotal -->
      <div class="py-3 text-center h-16 flex items-center justify-center">
        <p class="text-base font-semibold text-slate-900">
          {{ currency(subtotal) }}
        </p>
      </div>

      <!-- Tariff Amount -->
      <div class="py-3 text-center h-16 flex items-center justify-center">
        <p class="text-base font-semibold text-slate-900">
          {{ currency(tariffAmount) }}
        </p>
      </div>

      <!-- Total -->
      <div
        class="py-6 bg-slate-50 rounded-2xl mt-4 text-center h-20 flex items-center justify-center"
      >
        <p class="text-2xl font-bold text-slate-900">{{ currency(total) }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from "vue";

// Props
const props = defineProps({
  comparisonData: {
    type: Object,
    required: true,
  },
  tariffs: {
    type: Array,
    default: () => [],
  },
  index: {
    type: Number,
    required: true,
  },
});

// Emits
const emit = defineEmits([
  "loadComparison",
  "clearComparison",
  "removeComparison",
]);

// Local state for selected tariff
const selectedTariffId = ref("");

// Computed properties for calculations
const currency = (n) =>
  new Intl.NumberFormat(undefined, {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 2,
  }).format(Number(n || 0));

const hsCodeDisplay = computed({
  get() {
    if (props.comparisonData.hs_subheading) {
      return props.comparisonData.hs_subheading;
    } else if (props.comparisonData.hs_heading) {
      return props.comparisonData.hs_heading;
    } else if (props.comparisonData.hs_chapter) {
      return props.comparisonData.hs_chapter;
    }
    return "";
  },
  set(value) {
    // For manual entry, we'll store it in hs_subheading
    props.comparisonData.hs_subheading = value;
  },
});

const subtotal = computed(() => {
  const product =
    parseFloat(
      String(props.comparisonData.product_price).replace(/[^0-9.]/g, ""),
    ) || 0;
  const importVal =
    parseFloat(
      String(props.comparisonData.import_price).replace(/[^0-9.]/g, ""),
    ) || 0;
  return product + importVal;
});

const tariffAmount = computed(() => {
  const rateStr = String(props.comparisonData.tariff_rate).replace(
    /[^0-9.]/g,
    "",
  );
  const rate = parseFloat(rateStr) || 0;
  return (subtotal.value * rate) / 100;
});

const total = computed(() => {
  return subtotal.value + tariffAmount.value;
});

// Methods
const handleTariffChange = () => {
  // Check if selectedTariffId is not empty
  if (selectedTariffId.value) {
    emit("loadComparison", props.index, selectedTariffId.value);
  } else {
    emit("clearComparison", props.index);
  }
};

const handleRemove = () => {
  emit("removeComparison", props.index);
};
</script>
