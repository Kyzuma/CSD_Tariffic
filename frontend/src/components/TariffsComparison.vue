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
      <div class="mt-2 pt-8 ">
        <div class="mb-8 text-center">
          <h2 class="text-3xl font-bold text-slate-900 mb-2">Compare tariff calculations</h2>
          <p class="text-slate-500">See the differences at a glance</p>
        </div>
  
        <div class="max-w-7xl mx-auto">
          <!-- Comparison Header -->
          <div class="grid grid-cols-4 gap-4 mb-6">
            <div class="col-span-1"></div>
            <div v-for="i in 3" :key="i" class="col-span-1">
              <div class="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
                <input
                  v-model="comparison[i-1].name"
                  type="text"
                  :placeholder="`Tariff ${i}`"
                  class="w-full text-center text-lg font-bold text-slate-900 mb-3 border-0 border-b-2 border-transparent hover:border-slate-300 focus:border-slate-400 focus:outline-none transition-colors placeholder:text-slate-400"
                />
                <select
                  v-model="comparison[i-1].source"
                  class="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm text-slate-700 focus:ring-2 focus:ring-slate-400 focus:border-transparent transition-all"
                  @change="loadComparison(i-1)"
                >
                  <option value="">Load saved or enter manually</option>
                  <option v-for="tariff in tariffs" :key="tariff.id" :value="tariff.id">{{ tariff.name }}</option>
                </select>
                <button
                  v-if="comparison[i-1].source || comparison[i-1].productPrice || comparison[i-1].importPrice"
                  @click="clearComparison(i-1)"
                  class="mt-3 w-full text-xs text-slate-500 hover:text-slate-700 transition-colors"
                >
                  Clear all
                </button>
              </div>
            </div>
          </div>
  
          <!-- Comparison Rows -->
          <div class="space-y-1">
            <!-- Product Price -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">Product Price</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].productPrice"
                  type="text"
                  placeholder="$0.00"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- Import Price -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">Import Price</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].importPrice"
                  type="text"
                  placeholder="$0.00"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- HS Code -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">HS Code</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].hsCode"
                  type="text"
                  placeholder="e.g., 010121"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- Origin -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">Origin</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].from"
                  type="text"
                  placeholder="From country"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- Destination -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">Destination</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].to"
                  type="text"
                  placeholder="To country"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- Tariff Rate -->
            <div class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-semibold text-slate-900">Tariff Rate</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4">
                <input
                  v-model="comparison[i-1].rate"
                  type="text"
                  placeholder="0%"
                  :disabled="comparison[i-1].source !== 'manual'"
                  class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
                />
              </div>
            </div>
  
            <!-- Divider -->
            <div class="h-px bg-slate-200 my-6"></div>
  
            <!-- Subtotal -->
            <div class="grid grid-cols-4 gap-4 items-center py-3">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-medium text-slate-600">Subtotal</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4 text-center">
                <p class="text-base font-semibold text-slate-900">{{ currency(comparisonSubtotal(i-1)) }}</p>
              </div>
            </div>
  
            <!-- Tariff Amount -->
            <div class="grid grid-cols-4 gap-4 items-center py-3">
              <div class="col-span-1 px-4">
                <h3 class="text-sm font-medium text-slate-600">Tariff Amount</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4 text-center">
                <p class="text-base font-semibold text-slate-900">{{ currency(comparisonTariff(i-1)) }}</p>
              </div>
            </div>
  
            <!-- Total -->
            <div class="grid grid-cols-4 gap-4 items-center py-6 bg-slate-50 rounded-2xl mt-4">
              <div class="col-span-1 px-4">
                <h3 class="text-base font-bold text-slate-900">Total</h3>
              </div>
              <div v-for="i in 3" :key="i" class="col-span-1 px-4 text-center">
                <p class="text-2xl font-bold text-slate-900">{{ currency(comparisonTotal(i-1)) }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  
  // Tariffs data fetched from API
  const tariffs = ref([]);
  
  // Load tariffs from your backend API
  const loadTariffs = async () => {
    try {
      // const response = await fetch('/api/tariffs')
      // tariffs.value = await response.json()
  
      // Use mock data for now (remove when database is done)
      tariffs.value = [
        { id: 1, name: 'Tariff 1', description: 'Tariff 1 description', rate: 10 },
        { id: 2, name: 'Tariff 2', description: 'Tariff 2 description', rate: 20 },
        { id: 3, name: 'Tariff 3', description: 'Tariff 3 description', rate: 30 },
      ]
  
  
    } catch (error) {
      console.error('Failed to load tariffs:', error);
    }
  };
  
  onMounted(loadTariffs);
  
  /* ---------- Comparison State ---------- */
  const comparison = ref([
    { name: '', source: '', productPrice: '', importPrice: '', hsCode: '', from: '', to: '', rate: '' },
    { name: '', source: '', productPrice: '', importPrice: '', hsCode: '', from: '', to: '', rate: '' },
    { name: '', source: '', productPrice: '', importPrice: '', hsCode: '', from: '', to: '', rate: '' }
  ])
  
  /* ---------- Utils ---------- */
  const currency = (n) =>
    new Intl.NumberFormat(undefined, { style: 'currency', currency: 'USD', maximumFractionDigits: 2 })
      .format(Number(n || 0))
  
  /* ---------- Comparison Functions ---------- */
  const formatComparisonPrice = (index, field) => {
    const value = comparison.value[index][field];
    const numericValue = parseFloat(String(value).replace(/[^0-9.]/g, '')) || 0;
    comparison.value[index][field] = currency(numericValue);
  };
  
  const comparisonSubtotal = (index) => {
    const item = comparison.value[index];
    const product = parseFloat(String(item.productPrice).replace(/[^0-9.]/g, '')) || 0;
    const importVal = parseFloat(String(item.importPrice).replace(/[^0-9.]/g, '')) || 0;
    return product + importVal;
  };
  
  const comparisonTariff = (index) => {
    const item = comparison.value[index];
    const subtotal = comparisonSubtotal(index);
    const rate = parseFloat(item.rate) || 0;
    return (subtotal * rate / 100);
  };
  
  const comparisonTotal = (index) => {
    const subtotal = comparisonSubtotal(index);
    const tariff = comparisonTariff(index);
    return subtotal + tariff;
  };
  
  const loadComparison = (index) => {
    const source = comparison.value[index].source;
    
    if (source === 'manual') {
      // Clear fields for manual entry
      comparison.value[index] = {
        name: comparison.value[index].name,
        source: 'manual',
        productPrice: '',
        importPrice: '',
        hsCode: '',
        from: '',
        to: '',
        rate: ''
      };
    } else if (source) {
      // TODO: Load from saved tariffs database
      console.log('Loading saved tariff:', source);
    }
  };
  
  const clearComparison = (index) => {
    comparison.value[index] = {
      name: '',
      source: '',
      productPrice: '',
      importPrice: '',
      hsCode: '',
      from: '',
      to: '',
      rate: ''
    };
  };
  
  </script>
  
  