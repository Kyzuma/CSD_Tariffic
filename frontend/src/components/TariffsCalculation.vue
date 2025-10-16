<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">Tariff Calculator</h1>
        <p class="text-slate-500">
          Compute payable tariff using HS code and route.
        </p>
      </div>
      <button
        class="group flex items-center gap-2 rounded-xl bg-emerald-600 px-5 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:bg-emerald-700 hover:scale-105 focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:ring-offset-2"
        @click="downloadExcel"
      >
        <svg
          class="w-4 h-4 transition-transform group-hover:scale-110"
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            stroke-width="2"
            d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"
          />
        </svg>
        <span>Download Excel</span>
      </button>
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-[0.7fr_1.6fr_0.7fr]">
      <!-- Left: Globe -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <!-- Globe Visualization -->
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <h3 class="text-sm font-semibold text-slate-700 mb-3">
              Trade Route
            </h3>
            <svg
              ref="globeSvg"
              class="w-full h-auto"
              viewBox="0 0 400 400"
            ></svg>
            <div class="mt-4 space-y-2 text-xs">
              <div class="flex items-center gap-2">
                <div class="w-4 h-4 rounded bg-emerald-500"></div>
                <span class="text-slate-600">Origin Country</span>
              </div>
              <div class="flex items-center gap-2">
                <div class="w-4 h-4 rounded bg-blue-500"></div>
                <span class="text-slate-600">Destination Country</span>
              </div>
              <div class="flex items-center gap-2">
                <div
                  class="w-8 h-0.5 border-t-2 border-dashed border-amber-500"
                ></div>
                <span class="text-slate-600">Trade Route</span>
              </div>
            </div>
            <p class="mt-3 text-xs text-slate-500 italic">
              Drag to rotate the globe
            </p>
          </div>
        </div>
      </aside>

      <!-- Middle: form -->
      <div class="lg:col-span-1">
        <div class="rounded-2xl border border-slate-200 bg-white">
          <!-- Product & Import Prices -->
          <div class="p-4">
            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Product Price</label
                >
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
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Import Price</label
                >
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

          <div class="border-t border-slate-200"></div>

          <!-- HS section -->
          <div class="p-4">
            <div class="grid grid-cols-3 gap-4">
              <!-- Chapter -->
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >HS Chapter</label
                >
                <div ref="chapterRef" class="relative" @click.stop>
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
                      :class="
                        i === hi.chapter ? 'bg-slate-100' : 'hover:bg-slate-50'
                      "
                      @mouseenter="hi.chapter = i"
                      @mouseleave="hi.chapter = -1"
                      @click="selectChapter(ch)"
                    >
                      {{ ch }}
                    </li>
                  </ul>
                  <p v-if="form.chapter" class="mt-2 text-xs text-slate-500">
                    Selected:
                    <span class="font-medium">{{ form.chapter }}</span>
                    <button
                      class="ml-2 text-slate-400 hover:text-slate-600"
                      @click="clearChapter"
                    >
                      Clear
                    </button>
                  </p>
                </div>
              </div>

              <!-- Heading -->
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >HS Heading</label
                >
                <div ref="headingRef" class="relative" @click.stop>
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
                    v-if="
                      open.heading && filtered.headings.length && form.chapter
                    "
                    class="absolute z-10 mt-1 max-h-80 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow-lg"
                    @mousedown.prevent
                  >
                    <li
                      v-for="(hd, i) in filtered.headings"
                      :key="hd"
                      :ref="setItemRef('heading', i)"
                      class="cursor-pointer px-3 py-2 text-sm"
                      :class="
                        i === hi.heading ? 'bg-slate-100' : 'hover:bg-slate-50'
                      "
                      @mouseenter="hi.heading = i"
                      @mouseleave="hi.heading = -1"
                      @click="selectHeading(hd)"
                    >
                      {{ hd }}
                    </li>
                  </ul>
                  <p v-if="form.heading" class="mt-2 text-xs text-slate-500">
                    Selected:
                    <span class="font-medium">{{ form.heading }}</span>
                    <button
                      class="ml-2 text-slate-400 hover:text-slate-600"
                      @click="clearHeading"
                    >
                      Clear
                    </button>
                  </p>
                </div>
              </div>

              <!-- Subheading -->
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >HS Subheading</label
                >
                <div ref="subheadingRef" class="relative" @click.stop>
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
                    v-if="
                      open.subheading &&
                      filtered.subheadings.length &&
                      form.heading
                    "
                    class="absolute z-10 mt-1 max-h-80 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow-lg"
                    @mousedown.prevent
                  >
                    <li
                      v-for="(sh, i) in filtered.subheadings"
                      :key="sh"
                      :ref="setItemRef('subheading', i)"
                      class="cursor-pointer px-3 py-2 text-sm"
                      :class="
                        i === hi.subheading
                          ? 'bg-slate-100'
                          : 'hover:bg-slate-50'
                      "
                      @mouseenter="hi.subheading = i"
                      @mouseleave="hi.subheading = -1"
                      @click="selectSubheading(sh)"
                    >
                      {{ sh }}
                    </li>
                  </ul>
                  <p v-if="form.subheading" class="mt-2 text-xs text-slate-500">
                    Selected:
                    <span class="font-medium">{{ form.subheading }}</span>
                    <button
                      class="ml-2 text-slate-400 hover:text-slate-600"
                      @click="clearSubheading"
                    >
                      Clear
                    </button>
                  </p>
                </div>
              </div>
            </div>
          </div>

          <div class="border-t border-slate-200"></div>

          <!-- Route + Rate & Notes -->
          <div class="p-4">
            <div class="space-y-4">
              <div>
                <label class="mb-2 block text-xs font-semibold text-slate-600"
                  >From location → To location</label
                >
                <div class="flex gap-2">
                  <select
                    v-model="form.from"
                    class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                  >
                    <option
                      v-for="loc in sourceLocations"
                      :key="loc"
                      :value="loc"
                    >
                      {{ loc }}
                    </option>
                  </select>
                  <div class="grid place-items-center text-slate-500">→</div>
                  <select
                    v-model="form.to"
                    class="flex-1 rounded-xl border border-slate-300 px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                  >
                    <option
                      v-for="loc in destinationLocations"
                      :key="loc"
                      :value="loc"
                    >
                      {{ loc }}
                    </option>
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
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Tariff Rate</label
                >
                <input
                  :value="displayRate + '%'"
                  disabled
                  class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
                />
              </div>
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Tariff Description</label
                >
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
      </div>

      <!-- Right: totals -->
      <aside class="lg:col-span-1">
        <div class="sticky top-6 space-y-4">
          <!-- Totals Card -->
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="flex items-center justify-between">
              <span class="text-sm text-slate-600">Product Price</span>
              <span class="font-semibold">{{ currency(productPrice) }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600">Import Price</span>
              <span class="font-semibold">{{ currency(importPrice) }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600"
                >Tariff @ {{ displayRate }}%</span
              >
              <span class="font-semibold">{{ currency(tariffAmount) }}</span>
            </div>
            <div
              class="mt-3 border-t border-slate-200 pt-3 flex items-center justify-between"
            >
              <span class="text-sm font-semibold text-slate-800">Total</span>
              <span class="text-lg font-bold text-slate-900">{{
                currency(total)
              }}</span>
            </div>
            <button
              class="mt-4 w-full rounded-xl bg-slate-700 px-4 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:bg-slate-800 hover:scale-105 focus:outline-none focus:ring-2 focus:ring-slate-400 focus:ring-offset-2"
              @click="showSaveModal = true"
            >
              Save Tariff
            </button>
          </div>
        </div>
      </aside>
    </div>

    <!-- Comparison Section -->
    <div class="mt-12 pt-8 border-t-2 border-slate-200">
      <div class="mb-8 text-center">
        <h2 class="text-3xl font-bold text-slate-900 mb-2">
          Compare tariff calculations.
        </h2>
        <p class="text-slate-500">See the differences at a glance.</p>
      </div>

      <div class="max-w-7xl mx-auto">
        <!-- Comparison Header -->
        <div class="grid grid-cols-4 gap-4 mb-6">
          <div class="col-span-1"></div>
          <div v-for="i in 3" :key="i" class="col-span-1">
            <div
              class="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm"
            >
              <input
                v-model="comparison[i - 1].name"
                type="text"
                :placeholder="`Tariff ${i}`"
                class="w-full text-center text-lg font-bold text-slate-900 mb-3 border-0 border-b-2 border-transparent hover:border-slate-300 focus:border-slate-400 focus:outline-none transition-colors placeholder:text-slate-400"
              />
              <select
                v-model="comparison[i - 1].source"
                class="w-full rounded-xl border border-slate-300 px-4 py-2 text-sm text-slate-700 focus:ring-2 focus:ring-slate-400 focus:border-transparent transition-all"
                @change="loadComparison(i - 1)"
              >
                <option value="">Load saved or enter manually</option>
                <option value="manual">Enter Manually</option>
              </select>
              <button
                v-if="
                  comparison[i - 1].source ||
                  comparison[i - 1].productPrice ||
                  comparison[i - 1].importPrice
                "
                class="mt-3 w-full text-xs text-slate-500 hover:text-slate-700 transition-colors"
                @click="clearComparison(i - 1)"
              >
                Clear all
              </button>
            </div>
          </div>
        </div>

        <!-- Comparison Rows -->
        <div class="space-y-1">
          <!-- Product Price -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">
                Product Price
              </h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].productPrice"
                type="text"
                placeholder="$0.00"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- Import Price -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Import Price</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].importPrice"
                type="text"
                placeholder="$0.00"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- HS Code -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">HS Code</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].hsCode"
                type="text"
                placeholder="e.g., 010121"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- Origin -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Origin</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].from"
                type="text"
                placeholder="From country"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- Destination -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Destination</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].to"
                type="text"
                placeholder="To country"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- Tariff Rate -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Tariff Rate</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].rate"
                type="text"
                placeholder="0%"
                disabled
                class="w-full text-center rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700 cursor-not-allowed"
              />
            </div>
          </div>

          <!-- Destination -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Destination</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].to"
                type="text"
                placeholder="To country"
                class="w-full text-center rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400 focus:border-transparent"
              />
            </div>
          </div>

          <!-- Tariff Rate -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-4 hover:bg-slate-50 rounded-lg transition-colors"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-semibold text-slate-900">Tariff Rate</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4">
              <input
                v-model="comparison[i - 1].rate"
                type="text"
                placeholder="0%"
                class="w-full text-center rounded-lg border border-slate-200 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400 focus:border-transparent"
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
              <p class="text-base font-semibold text-slate-900">
                {{ currency(comparisonSubtotal(i - 1)) }}
              </p>
            </div>
          </div>

          <!-- Tariff Amount -->
          <div class="grid grid-cols-4 gap-4 items-center py-3">
            <div class="col-span-1 px-4">
              <h3 class="text-sm font-medium text-slate-600">Tariff Amount</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4 text-center">
              <p class="text-base font-semibold text-slate-900">
                {{ currency(comparisonTariff(i - 1)) }}
              </p>
            </div>
          </div>

          <!-- Total -->
          <div
            class="grid grid-cols-4 gap-4 items-center py-6 bg-slate-50 rounded-2xl mt-4"
          >
            <div class="col-span-1 px-4">
              <h3 class="text-base font-bold text-slate-900">Total</h3>
            </div>
            <div v-for="i in 3" :key="i" class="col-span-1 px-4 text-center">
              <p class="text-2xl font-bold text-slate-900">
                {{ currency(comparisonTotal(i - 1)) }}
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Save Modal -->
    <div
      v-if="showSaveModal"
      class="fixed inset-0 z-50 flex items-center justify-center"
      @click.self="showSaveModal = false"
    >
      <!-- Backdrop -->
      <div class="absolute inset-0 bg-slate-900/50 backdrop-blur-sm"></div>

      <!-- Modal -->
      <div
        class="relative bg-white rounded-2xl shadow-2xl w-full max-w-md mx-4 p-6"
      >
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-bold text-slate-900">
            Save Tariff Calculation
          </h3>
          <button
            class="text-slate-400 hover:text-slate-600 transition-colors"
            @click="showSaveModal = false"
          >
            <svg
              class="w-5 h-5"
              fill="none"
              stroke="currentColor"
              viewBox="0 0 24 24"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M6 18L18 6M6 6l12 12"
              />
            </svg>
          </button>
        </div>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-semibold text-slate-700 mb-2"
              >Tariff Name</label
            >
            <input
              v-model="saveName"
              type="text"
              placeholder="e.g., China to US Electronics"
              class="w-full rounded-xl border border-slate-300 px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
              @keyup.enter="saveTariff"
            />
          </div>

          <div class="rounded-lg bg-slate-50 p-4 space-y-2 text-sm">
            <div class="flex justify-between">
              <span class="text-slate-600">Product Price:</span>
              <span class="font-medium">{{ currency(productPrice) }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-slate-600">Import Price:</span>
              <span class="font-medium">{{ currency(importPrice) }}</span>
            </div>
            <div class="flex justify-between">
              <span class="text-slate-600">Tariff Rate:</span>
              <span class="font-medium">{{ displayRate }}%</span>
            </div>
            <div class="flex justify-between pt-2 border-t border-slate-200">
              <span class="text-slate-700 font-semibold">Total:</span>
              <span class="font-bold">{{ currency(total) }}</span>
            </div>
          </div>

          <div class="flex gap-3 pt-2">
            <button
              class="flex-1 rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-semibold text-slate-700 hover:bg-slate-50 transition-colors"
              @click="showSaveModal = false"
            >
              Cancel
            </button>
            <button
              :disabled="!saveName.trim()"
              class="flex-1 rounded-xl bg-slate-700 px-4 py-2.5 text-sm font-semibold text-white hover:bg-slate-800 transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
              @click="saveTariff"
            >
              Save
            </button>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup>
// ===============================
//  Tariffic — Calculator Module
//  Refactored & Regioned (Vue 3)
// ===============================

// #region Imports
import {
  reactive,
  computed,
  onMounted,
  onBeforeUnmount,
  ref,
  nextTick,
  watch,
} from "vue";
import { API_CONFIG } from "@/config/api.js";
import { http, parseHttpError, httpPublic } from "@/lib/http";
import { renderGlobeLib } from "@/lib/globeRenderer";
import { exportTariffExcel } from "@/lib/excelExport";
import { isoToIdMappingData } from "@/lib/isoToIdMapping.js";
// #endregion

// #region Emits 
const emit = defineEmits(["save"]);
// #endregion 

// #region Constants & Utils 
const CURRENCY = "USD";

const toCurrency = (n) =>
  new Intl.NumberFormat(undefined, {
    style: "currency",
    currency: CURRENCY,
    maximumFractionDigits: 2,
  }).format(Number(n || 0));

const parseMoney = (s) =>
  parseFloat(String(s ?? "").replace(/[^0-9.]/g, "")) || 0;

const getIso = (location) => (location ? location.split(" ")[0] : null);

const buildHsCode = (chapter, heading, subheading) =>
  (chapter?.substring(0, 2) || "") +
  (heading?.substring(0, 2) || "") +
  (subheading?.substring(0, 2) || "");

const filterLocationsByIso = (all, isoSet) =>
  all.filter((loc) => isoSet.has(getIso(loc)));
// #endregion 

// #region Core State 
const form = reactive({
  chapter: "",
  heading: "",
  subheading: "",
  tabulationSide: "CIF",
  from: "",
  to: "",
  userPrice: null,
});

const search = reactive({ chapter: "", heading: "", subheading: "" });
const open = reactive({ chapter: false, heading: false, subheading: false });

const internalDisplayedProductPrice = ref(); // numeric
const displayedProductPriceInput = ref(); // masked string
const importPriceInput = ref(); // masked string

// Country/Location
const allLocations = ref([]);
const locations = ref([]); // full list for UI
const sourceLocations = ref([]);
const destinationLocations = ref([]);

// HS data
const chapters = ref([]);
const headings = ref([]);
const subheadings = ref([]);

// Tariff selection
const availableTariffs = ref([]);
const selectedTariff = ref(null);

// Globe
const globeSvg = ref(null);
const worldData = ref(null);
const isoToIdMapping = ref(isoToIdMappingData);
let globeCleanup = null;

// Save modal
const showSaveModal = ref(false);
const saveName = ref("");

// Comparison
const comparison = ref(
  Array.from({ length: 3 }, () => ({
    name: "",
    source: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    from: "",
    to: "",
    rate: "",
  })),
);
// #endregion 

// #region Filtering + Keyboard Navigation 
const filtered = {
  get chapters() {
    const q = search.chapter.trim().toLowerCase();
    return q
      ? chapters.value.filter((x) => x.toLowerCase().includes(q))
      : chapters.value;
  },
  get headings() {
    const q = search.heading.trim().toLowerCase();
    return q
      ? headings.value.filter((x) => x.toLowerCase().includes(q))
      : headings.value;
  },
  get subheadings() {
    const q = search.subheading.trim().toLowerCase();
    return q
      ? subheadings.value.filter((x) => x.toLowerCase().includes(q))
      : subheadings.value;
  },
};

const hi = reactive({ chapter: -1, heading: -1, subheading: -1 });
const itemRefs = { chapter: [], heading: [], subheading: [] };
const setItemRef = (key, i) => (el) => (itemRefs[key][i] = el);

const listFor = {
  chapter: () => filtered.chapters,
  heading: () => filtered.headings,
  subheading: () => filtered.subheadings,
};

const moveHighlight = async (key, delta) => {
  const list = listFor[key]();
  if (!list.length) return (hi[key] = -1);
  const len = list.length;
  const next = ((((hi[key] ?? -1) + delta) % len) + len) % len;
  hi[key] = next;
  await nextTick();
  itemRefs[key][next]?.scrollIntoView({ block: "nearest" });
};

const selectHighlighted = (key, selectFn) => {
  const list = listFor[key]();
  if (!list.length) return;
  const idx = hi[key] >= 0 ? hi[key] : 0;
  selectFn(list[idx]);
  open[key] = false;
  hi[key] = -1;
};

const onKey = (key, e, selectFn) => {
  switch (e.key) {
    case "ArrowDown":
      e.preventDefault();
      open[key] = true;
      moveHighlight(key, +1);
      break;
    case "ArrowUp":
      e.preventDefault();
      open[key] = true;
      moveHighlight(key, -1);
      break;
    case "Home":
      e.preventDefault();
      if (listFor[key]().length) {
        hi[key] = 0;
        nextTick(() => itemRefs[key][0]?.scrollIntoView({ block: "nearest" }));
      }
      break;
    case "End":
      e.preventDefault();
      if (listFor[key]().length) {
        const last = listFor[key]().length - 1;
        hi[key] = last;
        nextTick(() =>
          itemRefs[key][last]?.scrollIntoView({ block: "nearest" }),
        );
      }
      break;
    case "Enter":
      e.preventDefault();
      if (open[key]) selectHighlighted(key, selectFn);
      break;
    case "Escape":
      e.preventDefault();
      open[key] = false;
      hi[key] = -1;
      break;
  }
};

// reset highlight when typing — consolidated
watch(
  () => ({ ...search }),
  () => {
    hi.chapter = -1;
    hi.heading = -1;
    hi.subheading = -1;
  },
  { deep: true },
);
// #endregion 

// #region Computed: Pricing & Tariff 
const displayRate = computed(() =>
  selectedTariff.value?.rate != null
    ? Number(selectedTariff.value.rate) * 100
    : 0,
);

const productPrice = computed(() => {
  if (displayedProductPriceInput.value != null) {
    return parseMoney(displayedProductPriceInput.value);
  }
  return Number(internalDisplayedProductPrice.value || 0);
});

const importPrice = computed(() => parseMoney(importPriceInput?.value));

const beforeTariff = computed(() => importPrice.value + productPrice.value);

const tariffAmount = computed(
  () => +(beforeTariff.value * (displayRate.value / 100)).toFixed(2),
);

const total = computed(
  () => +(beforeTariff.value + tariffAmount.value).toFixed(2),
);
// #endregion 

// #region HS Code & Tariff Logic 
const setAvailableLocationsFromTariffs = (tariffs) => {
  const validSource = new Set();
  const validDest = new Set();
  (tariffs ?? []).forEach((t) => {
    if (t.originCountry?.isocode) validSource.add(t.originCountry.isocode);
    if (t.destinationCountry?.isocode)
      validDest.add(t.destinationCountry.isocode);
  });

  sourceLocations.value =
    validSource.size > 0
      ? filterLocationsByIso(allLocations.value, validSource)
      : allLocations.value;

  destinationLocations.value =
    validDest.size > 0
      ? filterLocationsByIso(allLocations.value, validDest)
      : allLocations.value;
};

const onHsCodeChange = async (chapter, heading, subheading) => {
  if (!chapter || !heading || !subheading) {
    availableTariffs.value = [];
    selectedTariff.value = null;
    sourceLocations.value = allLocations.value;
    destinationLocations.value = allLocations.value;
    return;
  }

  const hscode = buildHsCode(chapter, heading, subheading);
  try {
    const { data: tariffs } = await http.get(
      `${API_CONFIG.ENDPOINTS.TARIFFS}/public/active/hs/${hscode}`,
    );
    availableTariffs.value = tariffs ?? [];
    setAvailableLocationsFromTariffs(availableTariffs.value);
  } catch (err) {
    console.error("Failed to get tariffs:", parseHttpError(err));
    availableTariffs.value = [];
    sourceLocations.value = allLocations.value;
    destinationLocations.value = allLocations.value;
  }
};

const filterDestinationsBySource = (sourceIso) => {
  if (!sourceIso || availableTariffs.value.length === 0) return;
  const valid = new Set();
  availableTariffs.value.forEach((t) => {
    if (
      t.originCountry?.isocode === sourceIso &&
      t.destinationCountry?.isocode
    ) {
      valid.add(t.destinationCountry.isocode);
    }
  });
  destinationLocations.value = filterLocationsByIso(allLocations.value, valid);
};

const filterSourcesByDestination = (destIso) => {
  if (!destIso || availableTariffs.value.length === 0) return;
  const valid = new Set();
  availableTariffs.value.forEach((t) => {
    if (t.destinationCountry?.isocode === destIso && t.originCountry?.isocode) {
      valid.add(t.originCountry.isocode);
    }
  });
  sourceLocations.value = filterLocationsByIso(allLocations.value, valid);
};

const updateTariffRate = (sourceIso, destIso) => {
  if (!sourceIso || !destIso || availableTariffs.value.length === 0) {
    selectedTariff.value = null;
    return;
  }
  selectedTariff.value =
    availableTariffs.value.find(
      (t) =>
        t.originCountry?.isocode === sourceIso &&
        t.destinationCountry?.isocode === destIso,
    ) || null;
};
// #endregion 

// #region Select Helpers 
const selectChapter = async (v) => {
  form.chapter = v;
  search.chapter = "";
  open.chapter = false;

  // reset deeper levels
  form.heading = "";
  form.subheading = "";
  search.heading = "";
  search.subheading = "";

  const hscat = v.match(/^(\d{2})/);
  if (!hscat) return;

  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSHEADINGS}/public/${hscat[1]}`,
    );
    headings.value = (data ?? []).map(
      (x) => `${x.hsHeadCode} ${x.description}`,
    );
  } catch (err) {
    console.error("Failed to get headings:", parseHttpError(err));
    headings.value = [];
  }
};

const selectHeading = async (v) => {
  form.heading = v;
  search.heading = "";
  open.heading = false;

  form.subheading = "";
  search.subheading = "";

  const chapterCode = form.chapter.match(/^(\d{2})/);
  const headingCode = v.match(/^(\d{2})/);
  if (!chapterCode || !headingCode) return;

  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSCODES}/public/${chapterCode[1]}/${headingCode[1]}`,
    );
    subheadings.value = (data ?? []).map(
      (x) => `${x.hscode.substring(4)} ${x.description}`,
    );
  } catch (err) {
    console.error("Failed to get subheadings:", parseHttpError(err));
    subheadings.value = [];
  }
};

const selectSubheading = (v) => {
  form.subheading = v;
  search.subheading = "";
  open.subheading = false;
};

const clearChapter = () => {
  form.chapter = "";
  search.chapter = "";
  headings.value = [];
  subheadings.value = [];
};
const clearHeading = () => {
  form.heading = "";
  search.heading = "";
  subheadings.value = [];
};
const clearSubheading = () => {
  form.subheading = "";
  search.subheading = "";
};

const clearCountries = () => {
  form.from = "";
  form.to = "";
  selectedTariff.value = null;

  if (availableTariffs.value.length > 0) {
    setAvailableLocationsFromTariffs(availableTariffs.value);
  } else {
    sourceLocations.value = allLocations.value;
    destinationLocations.value = allLocations.value;
  }
};
// #endregion 

// #region Outside Click Close 
const chapterRef = ref(null);
const headingRef = ref(null);
const subheadingRef = ref(null);

const onDocClick = (e) => {
  const t = e.target;
  if (!chapterRef.value?.contains(t)) open.chapter = false;
  if (!headingRef.value?.contains(t)) open.heading = false;
  if (!subheadingRef.value?.contains(t)) open.subheading = false;
};
// #endregion 

// #region Price Formatting 
const formatDisplayedProductPrice = () => {
  const numeric = parseMoney(displayedProductPriceInput.value);
  internalDisplayedProductPrice.value = numeric;
  displayedProductPriceInput.value = toCurrency(numeric);
};

const formatImportPrice = () => {
  const numeric = parseMoney(importPriceInput.value);
  form.userPrice = numeric;
  importPriceInput.value = toCurrency(numeric);
};
// #endregion 

// #region Emit & Actions 
const emitSave = () => {
  emit("save", {
    hs: {
      chapter: form.chapter,
      heading: form.heading,
      subheading: form.subheading,
    },
    tabulationSide: form.tabulationSide,
    route: { from: form.from, to: form.to },
    rate: displayRate.value / 100.0,
    displayedProductPrice: internalDisplayedProductPrice.value,
    userPrice: beforeTariff.value,
    tariffAmount: tariffAmount.value,
    total: total.value,
  });
};

const downloadExcel = () => {
  const data = [
    ["TARIFF CALCULATION REPORT"],
    ["Generated:", new Date().toLocaleString()],
    ["HS CODE INFORMATION"],
    ["Chapter:", form.chapter],
    ["Heading:", form.heading],
    ["Subheading:", form.subheading],
    ["TRADE ROUTE"],
    ["Origin:", form.from],
    ["Destination:", form.to],
    ["PRICING DETAILS"],
    ["Product Price:", productPrice.value],
    ["Import Price:", importPrice.value],
    ["Subtotal (Before Tariff):", beforeTariff.value],
    ["TARIFF CALCULATION"],
    ["Tariff Rate:", `${displayRate.value}%`],
    ["Tariff Amount:", tariffAmount.value],
    ["Total (Including Tariff):", total.value],
  ];
  exportTariffExcel(data);
};

const saveTariff = () => {
  if (!saveName.value.trim()) return;

  // TODO: Replace with real persistence
  console.log("Saving tariff with name:", saveName.value);
  console.log("Tariff data:", {
    name: saveName.value,
    chapter: form.chapter,
    heading: form.heading,
    subheading: form.subheading,
    from: form.from,
    to: form.to,
    productPrice: productPrice.value,
    importPrice: importPrice.value,
    rate: displayRate.value,
    tariffAmount: tariffAmount.value,
    total: total.value,
  });

  showSaveModal.value = false;
  saveName.value = "";
  alert("Tariff saved successfully!");
};
// #endregion 

// #region Comparison Helpers 
const formatComparisonPrice = (index, field) => {
  const numeric = parseMoney(comparison.value[index][field]);
  comparison.value[index][field] = toCurrency(numeric);
};

const comparisonSubtotal = (index) => {
  const item = comparison.value[index];
  return parseMoney(item.productPrice) + parseMoney(item.importPrice);
};

const comparisonTariff = (index) => {
  const rate = parseFloat(comparison.value[index].rate) || 0;
  return (comparisonSubtotal(index) * rate) / 100;
};

const comparisonTotal = (index) =>
  comparisonSubtotal(index) + comparisonTariff(index);

const loadComparison = (index) => {
  const source = comparison.value[index].source;
  if (source === "manual") {
    comparison.value[index] = {
      source: "manual",
      productPrice: "",
      importPrice: "",
      hsCode: "",
      from: "",
      to: "",
      rate: "",
    };
  } else if (source) {
    // TODO: load from saved tariffs
    console.log("Loading saved tariff:", source);
  }
};

const clearComparison = (index) => {
  comparison.value[index] = {
    name: "",
    source: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    from: "",
    to: "",
    rate: "",
  };
};
// #endregion 

// #region Globe Rendering 
const renderGlobe = () => {
  if (!globeSvg.value || !worldData.value) return;

  // Destroy previous instance (if any) to avoid stacking listeners
  if (globeCleanup) {
    globeCleanup.destroy();
    globeCleanup = null;
  }

  globeCleanup = renderGlobeLib({
    globeSvg, // ref to <svg>
    worldData, // ref to TopoJSON
    isoToIdMapping, // ref to { ISO2 -> topo id }
    form, // ref to { from, to, ... }
    width: 400,
    height: 400,
    sensitivity: 5,
  });
};
// #endregion 

// #region Watchers 
watch(
  [() => form.chapter, () => form.heading, () => form.subheading],
  ([chapter, heading, subheading]) =>
    onHsCodeChange(chapter, heading, subheading),
);

watch(
  () => form.from,
  (newFrom) => {
    if (!newFrom) return;
    const sourceIso = getIso(newFrom);
    filterDestinationsBySource(sourceIso);
    const destIso = getIso(form.to);
    if (destIso) updateTariffRate(sourceIso, destIso);
  },
);

watch(
  () => form.to,
  (newTo) => {
    if (!newTo) return;
    const destIso = getIso(newTo);
    filterSourcesByDestination(destIso);
    const sourceIso = getIso(form.from);
    if (sourceIso) updateTariffRate(sourceIso, destIso);
  },
);

watch([() => form.from, () => form.to], () => renderGlobe());
// #endregion 

// #region Lifecycle 
const onDocClickBound = (e) => onDocClick(e);

onMounted(async () => {
  document.addEventListener("click", onDocClickBound);

  // Fetch countries, HS chapters, and world data
  try {
    const [{ data: countries }, { data: chaptersResp }] = await Promise.all([
      http.get(`${API_CONFIG.ENDPOINTS.COUNTRY}/public`),
      http.get(`${API_CONFIG.ENDPOINTS.HSCHAPTER}/public`),
    ]);

    const locationList = (countries ?? []).map((c) => `${c.isocode} ${c.name}`);

    allLocations.value = locationList;
    locations.value = locationList;
    sourceLocations.value = locationList;
    destinationLocations.value = locationList;

    chapters.value = (chaptersResp ?? []).map(
      (x) => `${x.catCode} ${x.description}`,
    );
  } catch (err) {
    console.error("Init fetch failed:", parseHttpError(err));
  }

  try {
    const { data } = await httpPublic.get(
      "https://cdn.jsdelivr.net/npm/world-atlas@2/countries-110m.json",
    );
    worldData.value = data;
    renderGlobe();
  } catch (err) {
    console.error("Failed to get world data:", parseHttpError(err));
  }
});

onBeforeUnmount(() => {
  document.removeEventListener("click", onDocClickBound);
  if (globeCleanup) globeCleanup.destroy();
});
// #endregion 
</script>