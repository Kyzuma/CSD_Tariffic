<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">
          Bilateral Trade Term Comparison
        </h1>
        <p class="text-slate-500">
          Compare bilateral trade term calculations side by side.
        </p>
      </div>
    </div>
    <!-- Comparison Section -->
    <div class="mt-2 pt-8">
      <div class="max-w-7xl mx-auto">
        <!-- Comparison Section -->
        <div class="flex gap-4">
          <!-- Row Headers -->
          <div class="w-1/4 space-y-1">
            <!-- Header Spacer - matches the exact structure of the header card -->
            <div
              class="bg-transparent rounded-2xl border border-transparent p-6 h-32"
            ></div>

            <!-- Row Labels -->
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">
                Product Price
              </h3>
            </div>
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">Import Fee</h3>
            </div>
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">HS Code</h3>
            </div>
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">Origin</h3>
            </div>
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">Destination</h3>
            </div>
            <div class="py-4 px-4 h-16 flex items-center">
              <h3 class="text-sm font-semibold text-slate-900">
                Trade Term Rate
              </h3>
            </div>

            <!-- Divider -->
            <div class="h-px bg-slate-200 my-6"></div>

            <div class="py-3 px-4 h-16 flex items-center">
              <h3 class="text-sm font-medium text-slate-600">Subtotal</h3>
            </div>
            <div class="py-3 px-4 h-16 flex items-center">
              <h3 class="text-sm font-medium text-slate-600">
                Trade Term Amount
              </h3>
            </div>
            <div
              class="py-6 px-4 bg-slate-50 rounded-2xl mt-4 h-20 flex items-center"
            >
              <h3 class="text-base font-bold text-slate-900">Total</h3>
            </div>
          </div>

          <!-- Comparison Components -->
          <div class="flex gap-4 flex-1">
            <ComparisonComponent
              v-for="i in comparison.length"
              :key="i"
              :comparison-data="comparison[i - 1]"
              :tariffs="tariffs"
              :index="i - 1"
              @load-comparison="loadComparison"
              @clear-comparison="clearComparison"
              @remove-comparison="removeComparison"
            />
            <!-- Create a add button for a 3rd comparison if needed -->
            <button
              v-if="comparison.length < 3"
              class="bg-gray-100 hover:bg-gray-200 border-2 border-dashed border-gray-300 text-black px-4 py-2 rounded-md text-sm font-medium"
              @click="addComparison"
            >
              Add +
            </button>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
import { ref, onMounted } from "vue";
import ComparisonComponent from "./ComparisonComponent.vue";
import { API_CONFIG } from "@/config/api";
import { http, parseHttpError } from "@/lib/http";
import { showMessage } from "@/lib/snackbar";

// Saved trade term data fetched from API
const tariffs = ref([]);

// Load saved trade terms from your backend API
const loadTariffs = async () => {
  try {
    // const response = await fetch('/api/tariffs')
    // tariffs.value = await response.json()

    // Get UUID of User
    const meRaw = sessionStorage.getItem("me");
    if (!meRaw) {
      tariffs.value = [];
      return;
    }
    const me = JSON.parse(meRaw);
    const uuid = me?.sub;
    if (!uuid) {
      tariffs.value = [];
      return;
    }

    // Retrieve data from backend API
    const response = await http.get(
      `${API_CONFIG.ENDPOINTS.USER_SAVED_TARIFFS}?uuid=${uuid}`,
    );
    tariffs.value = (response.data ?? []).map((item) => ({
      ...item,
      rate: Number(item.rate ?? item.tariffRate ?? 0),
    }));
  } catch (error) {
    const parsed = parseHttpError(error);
    showMessage &&
      showMessage(
        "danger",
        parsed.message || "Failed to load saved trade terms",
      );
  }
};

onMounted(loadTariffs);

/* ---------- Comparison State ---------- */
const comparison = ref([
  {
    tariffName: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    originCountry: "",
    originCountryIso: "",
    destinationCountry: "",
    destinationCountryIso: "",
    rate: "",
  },
  {
    tariffName: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    originCountry: "",
    originCountryIso: "",
    destinationCountry: "",
    destinationCountryIso: "",
    rate: "",
  },
]);

/* ---------- Comparison Functions ---------- */

const resolveHsLabel = (tariff) => {
  if (!tariff) return "";
  if (typeof tariff.hsCode === "string" && tariff.hsCode.length) {
    return tariff.hsCode.toUpperCase() === "ALL"
      ? "All HS codes"
      : tariff.hsCode;
  }
  if (typeof tariff.hsCodeLabel === "string" && tariff.hsCodeLabel.length) {
    return tariff.hsCodeLabel;
  }
  if (tariff.appliesToAllHsCodes) return "All HS codes";
  if (Array.isArray(tariff.hsCodes) && tariff.hsCodes.length) {
    return tariff.hsCodes
      .map((c) => c?.hscode ?? c?.hsCode)
      .filter(Boolean)
      .join(", ");
  }
  const single =
    tariff?.hsCode?.hscode ??
    tariff?.hsCode?.hsCode ??
    (typeof tariff?.hsCode === "string" ? tariff.hsCode : "");
  return single || "";
};

const formatCountryDisplay = (name, iso) => {
  if (name && iso) return `${name} (${iso})`;
  return name || iso || "";
};

const loadComparison = (index, tariffId) => {
  // Load from selected tariff
  const selectedTariff = tariffs.value.find((tariff) => tariff.id == tariffId);
  if (selectedTariff) {
    comparison.value[index] = {
      tariffName: selectedTariff.tariffName,
      productPrice: selectedTariff.productPrice,
      importPrice: selectedTariff.importPrice,
      hsCode: resolveHsLabel(selectedTariff),
      originCountry: formatCountryDisplay(
        selectedTariff.originCountry,
        selectedTariff.originCountryIso,
      ),
      originCountryIso: selectedTariff.originCountryIso ?? "",
      destinationCountry: formatCountryDisplay(
        selectedTariff.destinationCountry,
        selectedTariff.destinationCountryIso,
      ),
      destinationCountryIso: selectedTariff.destinationCountryIso ?? "",
      rate: Number(selectedTariff.rate ?? selectedTariff.tariffRate ?? 0),
    };
  }
};

const addComparison = () => {
  // Check to make sure not more than 3 comparisons
  if (comparison.value.length >= 3) {
    return;
  }

  // Add a new comparison
  comparison.value.push({
    tariffName: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    originCountry: "",
    originCountryIso: "",
    destinationCountry: "",
    destinationCountryIso: "",
    rate: "",
  });
};

const clearComparison = (index) => {
  comparison.value[index] = {
    tariffName: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    originCountry: "",
    originCountryIso: "",
    destinationCountry: "",
    destinationCountryIso: "",
    rate: "",
  };
};

const removeComparison = (index) => {
  comparison.value.splice(index, 1);
};
</script>
