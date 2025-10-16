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
import { reactive, computed, onMounted, onBeforeUnmount, ref, nextTick, watch } from 'vue'
import { API_CONFIG } from '@/config/api.js'
import { http, parseHttpError,httpPublic } from '@/lib/http'
import { renderGlobeLib } from '@/lib/globeRenderer';
import { exportTariffExcel } from '@/lib/excelExport'
import { isoToIdMappingData } from '@/lib/isoToIdMapping.js'

const emit = defineEmits(["save"]);

/* ---------- State ---------- */
const form = reactive({
  chapter: "",
  heading: "",
  subheading: "",
  tabulationSide: "CIF",
  from: "",
  to: "",
  userPrice: null,
});

const internalDisplayedProductPrice = ref();
const displayedProductPriceInput = ref();
const importPriceInput = ref();
const search = reactive({ chapter: "", heading: "", subheading: "" });
const open = reactive({ chapter: false, heading: false, subheading: false });

// Locations data fetched from API
const locations = ref([]);
const sourceLocations = ref([]);
const destinationLocations = ref([]);

// HS Code data
const chapters = ref([]);
const headings = ref([]);
const subheadings = ref([]);

// Globe related
const globeSvg = ref(null)
const worldData = ref(null)
const isoToIdMapping = ref(isoToIdMappingData)
let globeCleanup = null;

/* ---------- Save Modal State ---------- */
const showSaveModal = ref(false);
const saveName = ref("");

/* ---------- Comparison State ---------- */
const comparison = ref([
  {
    name: "",
    source: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    from: "",
    to: "",
    rate: "",
  },
  {
    name: "",
    source: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    from: "",
    to: "",
    rate: "",
  },
  {
    name: "",
    source: "",
    productPrice: "",
    importPrice: "",
    hsCode: "",
    from: "",
    to: "",
    rate: "",
  },
]);

/* ---------- Filtering ---------- */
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

/* ---------- Keyboard navigation for dropdowns ---------- */
const hi = reactive({ chapter: -1, heading: -1, subheading: -1 }); // highlighted index
const itemRefs = { chapter: [], heading: [], subheading: [] }; // <li> refs
const setItemRef = (key, i) => (el) => {
  itemRefs[key][i] = el;
};

const listFor = {
  chapter: () => filtered.chapters,
  heading: () => filtered.headings,
  subheading: () => filtered.subheadings,
};

const moveHighlight = async (key, delta) => {
  const list = listFor[key]();
  if (!list.length) {
    hi[key] = -1;
    return;
  }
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

// reset highlight when typing
watch(
  () => search.chapter,
  () => {
    hi.chapter = -1;
  },
);
watch(
  () => search.heading,
  () => {
    hi.heading = -1;
  },
);
watch(
  () => search.subheading,
  () => {
    hi.subheading = -1;
  },
);

/* ---------- HS Code Change Handler ---------- */
const allLocations = ref([]);
const availableTariffs = ref([]);
const selectedTariff = ref(null);

const onHsCodeChange = async (chapter, heading, subheading) => {
  if (chapter === "" || heading === "" || subheading === "") {
    availableTariffs.value = [];
    selectedTariff.value = null;
    return;
  }
  const hscode =
    chapter.substring(0, 2) +
    heading.substring(0, 2) +
    subheading.substring(0, 2);
  console.log("HS Code:", hscode);
  try {
    const { data: tariffs } = await http.get(
      `${API_CONFIG.ENDPOINTS.TARIFFS}/public/active/hs/${hscode}`,
    );
    console.log("Tariffs response:", tariffs);
    availableTariffs.value = tariffs ?? [];

    const validSourceCodes = new Set();
    const validDestinationCodes = new Set();
    (tariffs ?? []).forEach((tariff) => {
      if (tariff.originCountry?.isocode)
        validSourceCodes.add(tariff.originCountry.isocode);
      if (tariff.destinationCountry?.isocode)
        validDestinationCodes.add(tariff.destinationCountry.isocode);
    });

    sourceLocations.value = validSourceCodes.size
      ? allLocations.value.filter((location) =>
          validSourceCodes.has(location.split(" ")[0]),
        )
      : allLocations.value;

    destinationLocations.value = validDestinationCodes.size
      ? allLocations.value.filter((location) =>
          validDestinationCodes.has(location.split(" ")[0]),
        )
      : allLocations.value;
  } catch (err) {
    console.error("Failed to get tariffs:", parseHttpError(err));
    sourceLocations.value = allLocations.value;
    destinationLocations.value = allLocations.value;
    availableTariffs.value = [];
  }
};

// Filter destination based on selected source
const filterDestinationsBySource = (sourceIsocode) => {
  if (!sourceIsocode || availableTariffs.value.length === 0) return;

  const validDestinations = new Set();
  availableTariffs.value.forEach((tariff) => {
    if (
      tariff.originCountry?.isocode === sourceIsocode &&
      tariff.destinationCountry?.isocode
    ) {
      validDestinations.add(tariff.destinationCountry.isocode);
    }
  });

  destinationLocations.value = allLocations.value.filter((location) => {
    const isocode = location.split(" ")[0];
    return validDestinations.has(isocode);
  });
};

// Filter source based on selected destination
const filterSourcesByDestination = (destIsocode) => {
  if (!destIsocode || availableTariffs.value.length === 0) return;

  const validSources = new Set();
  availableTariffs.value.forEach((tariff) => {
    if (
      tariff.destinationCountry?.isocode === destIsocode &&
      tariff.originCountry?.isocode
    ) {
      validSources.add(tariff.originCountry.isocode);
    }
  });

  sourceLocations.value = allLocations.value.filter((location) => {
    const isocode = location.split(" ")[0];
    return validSources.has(isocode);
  });
};

// Find and set the tariff rate based on selected countries
const updateTariffRate = (sourceIsocode, destIsocode) => {
  if (!sourceIsocode || !destIsocode || availableTariffs.value.length === 0) {
    selectedTariff.value = null;
    return;
  }

  const tariff = availableTariffs.value.find(
    (t) =>
      t.originCountry?.isocode === sourceIsocode &&
      t.destinationCountry?.isocode === destIsocode,
  );

  selectedTariff.value = tariff || null;
  console.log("Selected tariff:", selectedTariff.value);
};

// Watch for changes in HS code selections
watch(
  [() => form.chapter, () => form.heading, () => form.subheading],
  ([chapter, heading, subheading]) => {
    onHsCodeChange(chapter, heading, subheading);
  },
);

// Watch for changes in source country
watch(
  () => form.from,
  (newFrom) => {
    if (newFrom) {
      const sourceIsocode = newFrom.split(" ")[0];
      filterDestinationsBySource(sourceIsocode);
      const destIsocode = form.to ? form.to.split(" ")[0] : null;
      if (destIsocode) {
        updateTariffRate(sourceIsocode, destIsocode);
      }
    }
  },
);

// Watch for changes in destination country
watch(
  () => form.to,
  (newTo) => {
    if (newTo) {
      const destIsocode = newTo.split(" ")[0];
      filterSourcesByDestination(destIsocode);
      const sourceIsocode = form.from ? form.from.split(" ")[0] : null;
      if (sourceIsocode) {
        updateTariffRate(sourceIsocode, destIsocode);
      }
    }
  },
);

/* ---------- Select helpers ---------- */
const selectChapter = async (v) => {
  form.chapter = v;
  search.chapter = "";
  open.chapter = false;

  form.heading = "";
  form.subheading = "";
  search.heading = "";
  search.subheading = "";

  const hscat = v.match(/^(\d{2})/);
  if (hscat) {
    try {
      const { data: headingsResp } = await http.get(
        `${API_CONFIG.ENDPOINTS.HSHEADINGS}/public/${hscat[1]}`,
      );
      const headingsList = (headingsResp ?? []).map(
        (x) => `${x.hsHeadCode} ${x.description}`,
      );
      headings.value = headingsList;
    } catch (err) {
      console.error("Failed to get headings:", parseHttpError(err));
      headings.value = [];
    }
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

  if (chapterCode && headingCode) {
    try {
      const { data: subheadingsResp } = await http.get(
        `${API_CONFIG.ENDPOINTS.HSCODES}/public/${chapterCode[1]}/${headingCode[1]}`,
      );
      const subheadingsList = (subheadingsResp ?? []).map(
        (x) => `${x.hscode.substring(4)} ${x.description}`,
      );
      subheadings.value = subheadingsList;
    } catch (err) {
      console.error("Failed to get subheadings:", parseHttpError(err));
      subheadings.value = [];
    }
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
};
const clearHeading = () => {
  form.heading = "";
  search.heading = "";
};
const clearSubheading = () => {
  form.subheading = "";
  search.subheading = "";
};
const clearCountries = () => {
  form.from = "";
  form.to = "";
  selectedTariff.value = null;
  // Reset location lists based on available tariffs
  if (availableTariffs.value.length > 0) {
    const validSourceCodes = new Set();
    const validDestinationCodes = new Set();
    availableTariffs.value.forEach((tariff) => {
      if (tariff.originCountry?.isocode)
        validSourceCodes.add(tariff.originCountry.isocode);
      if (tariff.destinationCountry?.isocode)
        validDestinationCodes.add(tariff.destinationCountry.isocode);
    });
    sourceLocations.value = allLocations.value.filter((location) => {
      const isocode = location.split(" ")[0];
      return validSourceCodes.has(isocode);
    });
    destinationLocations.value = allLocations.value.filter((location) => {
      const isocode = location.split(" ")[0];
      return validDestinationCodes.has(isocode);
    });
  }
};

/* ---------- Close only on outside click ---------- */
const chapterRef = ref(null);
const headingRef = ref(null);
const subheadingRef = ref(null);
const onDocClick = (e) => {
  const t = e.target;
  if (!chapterRef.value?.contains(t)) open.chapter = false;
  if (!headingRef.value?.contains(t)) open.heading = false;
  if (!subheadingRef.value?.contains(t)) open.subheading = false;
};
onMounted(() => document.addEventListener("click", onDocClick));
onBeforeUnmount(() => document.removeEventListener("click", onDocClick));

/* ---------- Derived values ---------- */
const displayRate = computed(() => {
  if (selectedTariff.value?.rate != null) {
    return Number(selectedTariff.value.rate) * 100;
  }
  return 0;
});

const productPrice = computed(() => {
  if (displayedProductPriceInput.value) {
    return (
      parseFloat(displayedProductPriceInput.value.replace(/[^0-9.]/g, "")) || 0
    );
  }
  return Number(internalDisplayedProductPrice.value || 0);
});

const importPrice = computed(() => {
  return parseFloat(importPriceInput?.value?.replace(/[^0-9.]/g, "")) || 0;
});

const beforeTariff = computed(() => {
  // Sum of product price and import price
  return importPrice.value + productPrice.value;
});
const tariffAmount = computed(
  () => +(beforeTariff.value * (displayRate.value / 100.0)).toFixed(2),
);
const total = computed(
  () => +(beforeTariff.value + tariffAmount.value).toFixed(2),
);

/* ---------- Utils ---------- */
const currency = (n) =>
  new Intl.NumberFormat(undefined, {
    style: "currency",
    currency: "USD",
    maximumFractionDigits: 2,
  }).format(Number(n || 0));

/* ---------- Price Formatting ---------- */
const formatDisplayedProductPrice = () => {
  const numericValue =
    parseFloat(displayedProductPriceInput.value.replace(/[^0-9.]/g, "")) || 0;
  internalDisplayedProductPrice.value = numericValue;
  displayedProductPriceInput.value = currency(numericValue);
};

const formatImportPrice = () => {
  const numericValue =
    parseFloat(importPriceInput.value.replace(/[^0-9.]/g, "")) || 0;
  form.userPrice = numericValue;
  importPriceInput.value = currency(numericValue);
};

/* ---------- Emit save ---------- */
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

/*  fetch country data*/
onMounted(async () => {
  try {
    const { data: countries } = await http.get(
      `${API_CONFIG.ENDPOINTS.COUNTRY}/public`,
    );
    const locationList = (countries ?? []).map(
      (country) => `${country.isocode} ${country.name}`,
    );
    allLocations.value = locationList;
    locations.value = locationList;
    sourceLocations.value = locationList;
    destinationLocations.value = locationList;
  } catch (err) {
    console.error("Failed to get countries:", parseHttpError(err));
  }
});

// Fetch hs chapter
onMounted(async () => {
  try {
    const { data: chaptersResp } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSCHAPTER}/public`,
    );
    const chaptersList = (chaptersResp ?? []).map(
      (x) => `${x.catCode} ${x.description}`,
    );
    chapters.value = chaptersList;
  } catch (err) {
    console.error("Failed to get HS chapters:", parseHttpError(err));
  }
});

// Fetch world data for globe
onMounted(async () => {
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

// Globe rendering function
const renderGlobe = () => {
  // Use SAME variable names you already have:
  // globeSvg, worldData, isoToIdMapping, form
  if (!globeSvg.value || !worldData.value) return;

  // Destroy previous instance (if any) to avoid stacking listeners
  if (globeCleanup) {
    globeCleanup.destroy();
    globeCleanup = null;
  }   

  globeCleanup = renderGlobeLib({
    globeSvg,           // ref to <svg>
    worldData,          // ref to TopoJSON
    isoToIdMapping,     // ref to { ISO2 -> topo id }
    form,               // ref to { from, to, ... }
    width: 400,
    height: 400,
    sensitivity: 5,
  });
};

onBeforeUnmount(() => {
  if (globeCleanup) globeCleanup.destroy();
});

// Watch for country selection changes to update globe
watch([() => form.from, () => form.to], () => {
  renderGlobe();
});

/* ---------- Download Excel Function ---------- */
const downloadExcel = () => {
  const data = [
    ['TARIFF CALCULATION REPORT'],
    ['Generated:', new Date().toLocaleString()],
    ['HS CODE INFORMATION'],
    ['Chapter:', form.chapter],
    ['Heading:', form.heading],
    ['Subheading:', form.subheading],
    ['TRADE ROUTE'],
    ['Origin:', form.from],
    ['Destination:', form.to],
    ['PRICING DETAILS'],
    ['Product Price:', productPrice.value],
    ['Import Price:', importPrice.value],
    ['Subtotal (Before Tariff):', beforeTariff.value],
    ['TARIFF CALCULATION'],
    ['Tariff Rate:', `${displayRate.value}%`],
    ['Tariff Amount:', tariffAmount.value],
    ['Total (Including Tariff):', total.value],
  ];
  exportTariffExcel(data);
};

/* ---------- Save Tariff Function ---------- */
const saveTariff = () => {
  if (!saveName.value.trim()) return;

  // TODO: Implement database save functionality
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

  // Close modal and reset
  showSaveModal.value = false;
  saveName.value = "";

  // Show success message (you can add a toast notification here)
  alert("Tariff saved successfully!");
};

/* ---------- Comparison Functions ---------- */
const formatComparisonPrice = (index, field) => {
  const value = comparison.value[index][field];
  const numericValue = parseFloat(String(value).replace(/[^0-9.]/g, "")) || 0;
  comparison.value[index][field] = currency(numericValue);
};

const comparisonSubtotal = (index) => {
  const item = comparison.value[index];
  const product =
    parseFloat(String(item.productPrice).replace(/[^0-9.]/g, "")) || 0;
  const importVal =
    parseFloat(String(item.importPrice).replace(/[^0-9.]/g, "")) || 0;
  return product + importVal;
};

const comparisonTariff = (index) => {
  const item = comparison.value[index];
  const subtotal = comparisonSubtotal(index);
  const rate = parseFloat(item.rate) || 0;
  return (subtotal * rate) / 100;
};

const comparisonTotal = (index) => {
  const subtotal = comparisonSubtotal(index);
  const tariff = comparisonTariff(index);
  return subtotal + tariff;
};

const loadComparison = (index) => {
  const source = comparison.value[index].source;

  if (source === "manual") {
    // Clear fields for manual entry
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
    // TODO: Load from saved tariffs database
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
</script>
