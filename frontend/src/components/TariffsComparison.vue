<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Tariff Comparison</h1>
        <p class="text-slate-500">Compare tariff calculations side by side.</p>
      </div>
    </div>
    <!-- Comparison Section -->
    <div class="mt-2 pt-8">
      <div class="mb-8 text-center">
        <h2 class="text-3xl font-bold text-slate-900 mb-2">
          Compare tariff calculations
        </h2>
        <p class="text-slate-500">See the differences at a glance</p>
      </div>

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
              <h3 class="text-sm font-semibold text-slate-900">Import Price</h3>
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
              <h3 class="text-sm font-semibold text-slate-900">Tariff Rate</h3>
            </div>

            <!-- Divider -->
            <div class="h-px bg-slate-200 my-6"></div>

            <div class="py-3 px-4 h-16 flex items-center">
              <h3 class="text-sm font-medium text-slate-600">Subtotal</h3>
            </div>
            <div class="py-3 px-4 h-16 flex items-center">
              <h3 class="text-sm font-medium text-slate-600">Tariff Amount</h3>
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

// Tariffs data fetched from API
const tariffs = ref([]);

// Load tariffs from your backend API
const loadTariffs = async () => {
  try {
    // const response = await fetch('/api/tariffs')
    // tariffs.value = await response.json()

    // Use mock data for now (remove when database is done)
    tariffs.value = [
      {
        id: 1,
        name: "tarriff 1",
        product_price: 100,
        import_price: 90,
        hs_chapter: "01",
        hs_heading: "0101",
        hs_subheading: "0101.21",
        from_location: "USA",
        to_location: "China",
        tariff_rate: "5%",
        tariff_description: "Basic agricultural products",
      },
      {
        id: 2,
        name: "tarriff 2",
        product_price: 250,
        import_price: 200,
        hs_chapter: "27",
        hs_heading: "2709",
        hs_subheading: "2709.00",
        from_location: "Germany",
        to_location: "Japan",
        tariff_rate: "10%",
        tariff_description: "Crude petroleum oils",
      },
      {
        id: 3,
        name: "tarriff 3",
        product_price: 50,
        import_price: 45,
        hs_chapter: "85",
        hs_heading: "8528",
        hs_subheading: "8528.72",
        from_location: "UK",
        to_location: "India",
        tariff_rate: "7%",
        tariff_description: "Television receivers",
      },
    ];
  } catch (error) {
    console.error("Failed to load tariffs:", error);
  }
};

onMounted(loadTariffs);

/* ---------- Comparison State ---------- */
const comparison = ref([
  {
    name: "",
    product_price: "",
    import_price: "",
    hs_chapter: "",
    hs_heading: "",
    hs_subheading: "",
    from_location: "",
    to_location: "",
    tariff_rate: "",
  },
  {
    name: "",
    product_price: "",
    import_price: "",
    hs_chapter: "",
    hs_heading: "",
    hs_subheading: "",
    from_location: "",
    to_location: "",
    tariff_rate: "",
  },
]);

/* ---------- Comparison Functions ---------- */

const loadComparison = (index, tariffId) => {
  // Load from selected tariff
  const selectedTariff = tariffs.value.find((tariff) => tariff.id == tariffId);
  if (selectedTariff) {
    comparison.value[index] = {
      name: selectedTariff.name,
      product_price: selectedTariff.product_price,
      import_price: selectedTariff.import_price,
      hs_chapter: selectedTariff.hs_chapter,
      hs_heading: selectedTariff.hs_heading,
      hs_subheading: selectedTariff.hs_subheading,
      from_location: selectedTariff.from_location,
      to_location: selectedTariff.to_location,
      tariff_rate: selectedTariff.tariff_rate,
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
    name: "",
    product_price: "",
    import_price: "",
    hs_chapter: "",
    hs_heading: "",
    hs_subheading: "",
    from_location: "",
    to_location: "",
    tariff_rate: "",
  });
};

const clearComparison = (index) => {
  comparison.value[index] = {
    name: "",
    product_price: "",
    import_price: "",
    hs_chapter: "",
    hs_heading: "",
    hs_subheading: "",
    from_location: "",
    to_location: "",
    tariff_rate: "",
  };
};

const removeComparison = (index) => {
  comparison.value.splice(index, 1);
};
</script>
