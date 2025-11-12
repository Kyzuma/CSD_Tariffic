<template>
  <section class="p-4 sm:p-6">
    <!-- Header -->
    <div class="mb-6">
      <h1 class="text-2xl font-bold text-slate-900">
        Bilateral Trade Term Calculator
      </h1>
      <p class="text-slate-500">
        Model bilateral trade terms using HS codes and shipment routes.
      </p>
    </div>

    <nav
      class="mb-6 rounded-2xl border border-slate-200 bg-white/80 p-6 shadow-sm backdrop-blur-sm"
    >
      <!-- Step Labels -->
      <div class="mb-3 flex justify-between">
        <div
          v-for="step in visibleSteps"
          :key="step.id"
          class="text-center overflow-hidden"
          :class="[
            step.id === 'summary' && !showSummaryStep
              ? 'w-0 opacity-0 transition-none'
              : step.id === 'summary'
                ? 'flex-1 transition-all duration-500 ease-in-out'
                : 'flex-1',
          ]"
        >
          <p
            :class="[
              'text-xs font-semibold transition-colors whitespace-nowrap',
              stepCompleted[step.id]
                ? 'text-emerald-600'
                : activeStep === step.id
                  ? 'text-brand-600'
                  : 'text-slate-400',
            ]"
          >
            {{ step.label }}
          </p>
        </div>
      </div>

      <!-- Progress Bar -->
      <div
        class="relative h-2 w-full overflow-hidden rounded-full bg-slate-200"
      >
        <!-- Background segments -->
        <div class="absolute inset-0 flex">
          <div
            v-for="(step, index) in visibleSteps"
            :key="`bg-${step.id}`"
            class="relative overflow-hidden"
            :class="[
              step.id === 'summary' && !showSummaryStep
                ? 'w-0 transition-none'
                : step.id === 'summary'
                  ? 'flex-1 transition-all duration-500 ease-in-out'
                  : 'flex-1',
              {
                'border-r border-white':
                  index < visibleSteps.length - 1 &&
                  !(step.id === 'summary' && !showSummaryStep),
              },
            ]"
          >
            <!-- Individual segment fill -->
            <div
              class="absolute inset-y-0 left-0 bg-emerald-500 transition-all duration-300 ease-out"
              :style="{ width: stepCompleted[step.id] ? '100%' : '0%' }"
            ></div>
          </div>
        </div>
      </div>

      <!-- Step Descriptions -->
      <div class="mt-3 flex justify-between">
        <div
          v-for="step in visibleSteps"
          :key="`desc-${step.id}`"
          class="text-center overflow-hidden"
          :class="[
            step.id === 'summary' && !showSummaryStep
              ? 'w-0 opacity-0 transition-none'
              : step.id === 'summary'
                ? 'flex-1 transition-all duration-500 ease-in-out'
                : 'flex-1',
          ]"
        >
          <p class="text-xs text-slate-500 whitespace-nowrap">
            {{ step.description }}
          </p>
        </div>
      </div>
    </nav>

    <div class="grid grid-cols-1 gap-6 xl:grid-cols-[0.85fr_1.6fr_0.85fr]">
      <!-- Globe -->
      <aside class="order-2 xl:order-1 xl:col-span-1">
        <div class="space-y-4 xl:sticky xl:top-6">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <h3 class="mb-3 text-sm font-semibold text-slate-700">
              Trade Route
            </h3>
            <svg
              ref="globeSvg"
              class="h-auto w-full"
              viewBox="0 0 400 400"
            ></svg>
            <div class="mt-4 space-y-2 text-xs">
              <div class="flex items-center gap-2">
                <div class="h-4 w-4 rounded bg-emerald-500"></div>
                <span class="text-slate-600">Origin Country</span>
              </div>
              <div class="flex items-center gap-2">
                <div class="h-4 w-4 rounded bg-blue-500"></div>
                <span class="text-slate-600">Destination Country</span>
              </div>
              <div class="flex items-center gap-2">
                <div
                  class="h-0.5 w-8 border-t-2 border-dashed border-amber-500"
                ></div>
                <span class="text-slate-600">Trade Route</span>
              </div>
            </div>
            <p class="mt-3 text-xs italic text-slate-500">
              Drag to rotate the globe
            </p>
          </div>
        </div>
      </aside>

      <!-- Form -->
      <div class="order-1 xl:order-2 xl:col-span-1">
        <div class="rounded-2xl border border-slate-200 bg-white">
          <!-- Product & Import Fees -->
          <div class="p-4">
            <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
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
                  @focus="setActiveStep('pricing')"
                  @blur="formatDisplayedProductPrice"
                />
              </div>
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Import Fee</label
                >
                <input
                  id="input-import-price"
                  v-model="importPriceInput"
                  type="text"
                  placeholder="Enter Import Fee…"
                  class="w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
                  @focus="setActiveStep('pricing')"
                  @blur="formatImportPrice"
                />
              </div>
            </div>
          </div>

          <div class="border-t border-slate-200"></div>

          <!-- Product Name Input Section -->
          <div class="mb-2 2xl border border-slate-200 bg-white p-4">
            <div class="flex gap-4">
              <div class="flex-1">
                <label class="mb-2 block text-xs font-semibold text-slate-600">
                  Product Name
                </label>
                <input
                  v-model="productName"
                  type="text"
                  placeholder="Enter product name (e.g., 'Smartphone', 'Cotton T-shirt')…"
                  class="w-full rounded-xl border border-slate-300 px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-emerald-400"
                  @keydown.enter="generateHsCode"
                  @focus="
                    () => {
                      open.chapter = true;
                      setActiveStep('classification');
                    }
                  "
                />
              </div>
              <div class="flex items-end">
                <button
                  class="group flex items-center gap-2 rounded-xl bg-emerald-600 px-6 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:bg-emerald-700 hover:scale-105 focus:outline-none focus:ring-2 focus:ring-emerald-400 focus:ring-offset-2 disabled:opacity-50 disabled:cursor-not-allowed"
                  @click="generateHsCode"
                  :disabled="!productName || isGenerating"
                >
                  <svg
                    class="w-4 h-4 transition-transform"
                    :class="{ 'animate-spin': isGenerating }"
                    fill="none"
                    stroke="currentColor"
                    viewBox="0 0 24 24"
                  >
                    <path
                      v-if="!isGenerating"
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M13 10V3L4 14h7v7l9-11h-7z"
                    />
                    <path
                      v-else
                      stroke-linecap="round"
                      stroke-linejoin="round"
                      stroke-width="2"
                      d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m0 0a8.003 8.003 0 01-15.357-2m15.357 2H15"
                    />
                  </svg>
                  <span>{{ isGenerating ? "Thinking..." : "Generate" }}</span>
                </button>
              </div>
            </div>
            <p class="mt-2 text-xs text-slate-500">
              Enter a product name and we'll suggest the most relevant HS codes
              using AI.
            </p>

            <!-- Suggested HS codes (buttons) -->
            <div
              v-if="suggestedHsCodes.length"
              class="mt-4 flex flex-wrap gap-2"
            >
              <button
                v-for="(code, i) in suggestedHsCodes"
                :disabled="isGenerating"
                :key="code + i"
                @click="applyHsCode(code)"
                type="button"
                class="group relative z-[100] inline-flex items-center gap-3 rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-sm font-medium text-slate-700 shadow-sm transition transform hover:-translate-y-0.5 hover:shadow-md focus:outline-none focus:ring-2 focus:ring-emerald-300 active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed disabled:hover:translate-y-0 disabled:hover:shadow-sm"
              >
                <span class="truncate">{{ code }}</span>

                <!-- Tooltip: show description or loading / fallback -->
                <span
                  v-if="!isGenerating"
                  role="tooltip"
                  class="pointer-events-none absolute left-1/2 -translate-x-1/2 top-full mt-2 z-[2147483647] inline-block max-w-xs whitespace-normal rounded-md bg-slate-900 px-3 py-2 text-xs text-white opacity-0 scale-95 transition-all duration-150 transform origin-top group-hover:opacity-100 group-hover:scale-100"
                >
                  {{ getHsDescription(code) }}
                </span>
              </button>
            </div>
          </div>

          <!-- HS section -->
          <div class="p-4">
            <div class="grid grid-cols-1 gap-4 md:grid-cols-3">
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
                    @focus="
                      () => {
                        open.chapter = true;
                        setActiveStep('classification');
                      }
                    "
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
                    @focus="
                      () => {
                        open.heading = true;
                        setActiveStep('classification');
                      }
                    "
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
                    @focus="
                      () => {
                        open.subheading = true;
                        setActiveStep('classification');
                      }
                    "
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
                <div class="flex flex-col gap-2 sm:flex-row">
                  <div class="relative flex-1" ref="sourceRef" @click.stop>
                    <input
                      v-model="sourceQuery"
                      type="text"
                      :placeholder="(!sourceLocations || sourceLocations.length === 0) ? '⚠️ No bilateral trade terms found for selected HS code' : (form.from ? form.from.display : 'Select origin country')"
                      :disabled="!sourceLocations || sourceLocations.length === 0"
                      class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                      :class="[
                        !sourceLocations || sourceLocations.length === 0
                          ? 'border-amber-300 bg-amber-50 text-amber-600 cursor-not-allowed'
                          : 'border-slate-300',
                      ]"
                      @focus="() => { sourceOpen = true; setActiveStep('route'); }"
                      @input="() => { sourceOpen = true; activeSourceIndex = -1 }"
                      @keydown.down.prevent="moveSource(1)"
                      @keydown.up.prevent="moveSource(-1)"
                      @keydown.enter.prevent="chooseSource(activeSourceIndex)"
                      @keydown.esc="sourceOpen = false"
                      @blur="sourceOpen = false"
                    />
                    <button
                      v-if="form.from || sourceQuery"
                      class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                      type="button"
                      aria-label="Clear origin"
                      @mousedown.prevent
                      @click="clearSource"
                    >
                      &times;
                    </button>

                    <div
                      v-if="sourceOpen"
                      class="absolute z-30 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                      @mousedown.prevent
                    >
                      <div v-if="!filteredSourceLocations.length" class="px-3 py-2 text-xs text-slate-500">No matches found</div>
                      <ul v-else>
                        <li
                          v-for="(loc, index) in filteredSourceLocations"
                          :key="loc.id"
                          class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                          :class="index === activeSourceIndex ? 'bg-slate-50' : ''"
                          @mouseenter="activeSourceIndex = index"
                          @click="selectSource(loc)"
                        >
                          {{ loc.display }}
                          <span class="text-slate-400">({{ loc.isocode }})</span>
                        </li>
                      </ul>
                    </div>
                  </div>
                  <div class="grid place-items-center text-slate-500">→</div>
                  <div class="relative flex-1" ref="destinationRef" @click.stop>
                    <input
                      v-model="destQuery"
                      type="text"
                      :placeholder="(!destinationLocations || destinationLocations.length === 0) ? '⚠️ No bilateral trade terms found for selected HS code' : (form.to ? form.to.display : 'Select destination country')"
                      :disabled="!destinationLocations || destinationLocations.length === 0"
                      class="w-full rounded-xl border px-3 py-2 text-sm focus:ring-2 focus:ring-slate-400"
                      :class="[
                        !destinationLocations || destinationLocations.length === 0
                          ? 'border-amber-300 bg-amber-50 text-amber-600 cursor-not-allowed'
                          : 'border-slate-300',
                      ]"
                      @focus="() => { destOpen = true; setActiveStep('route'); }"
                      @input="() => { destOpen = true; activeDestIndex = -1 }"
                      @keydown.down.prevent="moveDest(1)"
                      @keydown.up.prevent="moveDest(-1)"
                      @keydown.enter.prevent="chooseDest(activeDestIndex)"
                      @keydown.esc="destOpen = false"
                      @blur="destOpen = false"
                    />
                    <button
                      v-if="form.to || destQuery"
                      class="absolute inset-y-0 right-2 flex items-center text-lg text-slate-400 hover:text-slate-600"
                      type="button"
                      aria-label="Clear destination"
                      @mousedown.prevent
                      @click="clearDest"
                    >
                      &times;
                    </button>

                    <div
                      v-if="destOpen"
                      class="absolute z-30 mt-1 max-h-56 w-full overflow-auto rounded-xl border border-slate-200 bg-white shadow"
                      @mousedown.prevent
                    >
                      <div v-if="!filteredDestinationLocations.length" class="px-3 py-2 text-xs text-slate-500">No matches found</div>
                      <ul v-else>
                        <li
                          v-for="(loc, index) in filteredDestinationLocations"
                          :key="loc.id"
                          class="cursor-pointer px-3 py-2 text-sm text-slate-700 hover:bg-slate-100"
                          :class="index === activeDestIndex ? 'bg-slate-50' : ''"
                          @mouseenter="activeDestIndex = index"
                          @click="selectDest(loc)"
                        >
                          {{ loc.display }}
                          <span class="text-slate-400">({{ loc.isocode }})</span>
                        </li>
                      </ul>
                    </div>
                  </div>
                </div>
                <p
                  v-if="
                    !sourceLocations ||
                    sourceLocations.length === 0 ||
                    !destinationLocations ||
                    destinationLocations.length === 0
                  "
                  class="mt-2 flex items-center gap-1 text-xs text-amber-600"
                >
                  <svg class="h-4 w-4" fill="currentColor" viewBox="0 0 20 20">
                    <path
                      fill-rule="evenodd"
                      d="M8.257 3.099c.765-1.36 2.722-1.36 3.486 0l5.58 9.92c.75 1.334-.213 2.98-1.742 2.98H4.42c-1.53 0-2.493-1.646-1.743-2.98l5.58-9.92zM11 13a1 1 0 11-2 0 1 1 0 012 0zm-1-8a1 1 0 00-1 1v3a1 1 0 002 0V6a1 1 0 00-1-1z"
                      clip-rule="evenodd"
                    />
                  </svg>
                  No active bilateral trade terms found for this HS code
                  combination. Please select a different HS code.
                </p>
                <!-- "Clear selections" removed: clearing handled by save and explicit clear buttons in inputs -->
              </div>
              <div>
                <label class="mb-1 block text-xs font-semibold text-slate-600"
                  >Combined additional charges (%)
                </label>
                <input
                  :value="combinedChargePercent + '%'"
                  disabled
                  class="w-full cursor-not-allowed rounded-xl border border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-700"
                />
              </div>
              <div>
                <div
                  v-if="selectedTariffHsLabel"
                  class="mt-1 text-xs text-slate-500"
                ></div>
                <div
                  class="mt-4 rounded-xl border border-slate-200 bg-slate-50 p-3"
                >
                  <div class="space-y-3">
                    <div
                      class="rounded-lg border border-slate-200 bg-white p-3"
                    >
                      <div class="flex items-center justify-between">
                        <span class="text-xs font-semibold text-slate-600"
                          >Bilateral charges</span
                        >
                        <div
                          class="flex items-center gap-2 text-xs font-medium"
                        >
                          <button
                            type="button"
                            class="text-emerald-600 transition hover:text-emerald-700 disabled:cursor-not-allowed disabled:opacity-40"
                            :disabled="!hasBilateralOptions"
                            @click="selectAllBilateral"
                          >
                            Select all
                          </button>
                          <span class="text-slate-300">|</span>
                          <button
                            type="button"
                            class="text-emerald-600 transition hover:text-emerald-700 disabled:cursor-not-allowed disabled:opacity-40"
                            :disabled="!hasBilateralOptions"
                            @click="clearAllBilateral"
                          >
                            Clear all
                          </button>
                        </div>
                      </div>
                      <div v-if="hasBilateralOptions" class="mt-3 space-y-2">
                        <label
                          v-for="option in bilateralOptions"
                          :key="option.key"
                          class="flex items-center justify-between gap-3 rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm"
                        >
                          <div class="flex items-center gap-2">
                            <input
                              type="checkbox"
                              class="h-4 w-4 rounded border-slate-300 text-emerald-600 focus:ring-emerald-500"
                              :checked="selectedBilateralTypes.has(option.key)"
                              @change="toggleBilateral(option.key)"
                            />
                            <span class="font-medium text-slate-700">
                              {{ option.label }}
                            </span>
                          </div>
                          <span class="text-xs text-slate-400">{{
                            option.key
                          }}</span>
                        </label>
                      </div>
                      <div v-else class="mt-3 text-xs text-slate-400">
                        No charges available.
                      </div>
                    </div>

                    <div
                      class="rounded-lg border border-slate-200 bg-white p-3"
                    >
                      <div class="flex items-center justify-between">
                        <span class="text-xs font-semibold text-slate-600"
                          >Destination charges</span
                        >
                        <div
                          class="flex items-center gap-2 text-xs font-medium"
                        >
                          <button
                            type="button"
                            class="text-emerald-600 transition hover:text-emerald-700 disabled:cursor-not-allowed disabled:opacity-40"
                            :disabled="!hasDestinationOptions"
                            @click="selectAllDestination"
                          >
                            Select all
                          </button>
                          <span class="text-slate-300">|</span>
                          <button
                            type="button"
                            class="text-emerald-600 transition hover:text-emerald-700 disabled:cursor-not-allowed disabled:opacity-40"
                            :disabled="!hasDestinationOptions"
                            @click="clearAllDestination"
                          >
                            Clear all
                          </button>
                        </div>
                      </div>
                      <div v-if="hasDestinationOptions" class="mt-3 space-y-2">
                        <label
                          v-for="option in destinationOptions"
                          :key="option.key"
                          class="flex items-center justify-between gap-3 rounded-lg border border-slate-200 bg-slate-50 px-3 py-2 text-sm"
                        >
                          <div class="flex items-center gap-2">
                            <input
                              type="checkbox"
                              class="h-4 w-4 rounded border-slate-300 text-emerald-600 focus:ring-emerald-500"
                              :checked="
                                selectedDestinationTypes.has(option.key)
                              "
                              @change="toggleDestination(option.key)"
                            />
                            <span class="font-medium text-slate-700">
                              {{ option.label }}
                            </span>
                          </div>
                          <span class="text-xs text-slate-400">{{
                            option.key
                          }}</span>
                        </label>
                      </div>
                      <div v-else class="mt-3 text-xs text-slate-400">
                        No charges available.
                      </div>
                    </div>

                    <div>
                      <div class="flex items-center justify-between">
                        <span class="text-xs font-semibold text-slate-600"
                          >Charge Breakdown</span
                        >
                        <span
                          v-if="chargeLines.length"
                          class="text-xs text-slate-500"
                        >
                          Total {{ combinedChargePercent }}%
                        </span>
                      </div>
                      <div
                        v-if="chargeLoading"
                        class="mt-2 text-xs text-slate-500"
                      >
                        Calculating charges...
                      </div>
                      <div
                        v-else-if="chargeError"
                        class="mt-2 text-xs text-warning"
                      >
                        {{ chargeError }}
                      </div>
                      <div
                        v-else-if="!chargeLines.length"
                        class="mt-2 text-xs text-slate-400"
                      >
                        No additional charges for this HS code and route.
                      </div>
                      <div v-else class="mt-2 space-y-2">
                        <div
                          v-for="line in tradeTermLines"
                          :key="line.key"
                          class="rounded-lg bg-white px-3 py-2 shadow-sm"
                        >
                          <button
                            type="button"
                            class="flex w-full items-start justify-between gap-3 text-left"
                            @click="toggleTradeTermDetails(line.key)"
                          >
                            <div>
                              <p class="text-sm font-medium text-slate-700">
                                {{ line.type || "Trade term" }} @
                                {{ line.ratePercent }}%
                              </p>
                            </div>
                            <div class="flex items-center gap-2">
                              <span
                                class="text-sm font-semibold text-slate-700"
                              >
                                {{ toCurrency(line.amount) }}
                              </span>
                              <svg
                                class="h-4 w-4 text-slate-400 transition-transform duration-200"
                                :class="{
                                  'rotate-180': isTradeTermExpanded(line.key),
                                }"
                                viewBox="0 0 20 20"
                                fill="none"
                                stroke="currentColor"
                                stroke-width="2"
                              >
                                <path
                                  d="M6 8l4 4 4-4"
                                  stroke-linecap="round"
                                  stroke-linejoin="round"
                                />
                              </svg>
                            </div>
                          </button>
                          <div
                            v-if="isTradeTermExpanded(line.key)"
                            class="mt-2 space-y-2 rounded-lg bg-slate-50 p-3 text-xs text-slate-600"
                          >
                            <div v-if="line.description">
                              <span class="font-semibold">Description:</span>
                              <span class="ml-1">{{ line.description }}</span>
                            </div>
                            <div>
                              <span class="font-semibold">HS Codes:</span>
                              <span class="ml-1">{{
                                formatTradeTermHsCodes(line)
                              }}</span>
                            </div>
                            <div v-if="line.startDate">
                              <span class="font-semibold">Start date:</span>
                              <span class="ml-1">{{
                                formatDate(line.startDate) || "Not specified"
                              }}</span>
                            </div>
                            <div v-if="line.endDate">
                              <span class="font-semibold">End date:</span>
                              <span class="ml-1">{{
                                formatDate(line.endDate) || "Not specified"
                              }}</span>
                            </div>
                            <div v-if="!line.startDate && !line.endDate">
                              <span class="font-semibold"
                                >Effective period:</span
                              >
                              <span class="ml-1">Not specified</span>
                            </div>
                          </div>
                        </div>
                        <div
                          v-for="line in destinationChargeLines"
                          :key="line.key"
                          class="flex items-start justify-between gap-3 rounded-lg bg-white px-3 py-2 shadow-sm"
                        >
                          <div>
                            <p class="text-sm font-medium text-slate-700">
                              {{ line.taxType || "Destination charge" }} @
                              {{ line.ratePercent }}%
                            </p>
                            <p
                              v-if="line.appliesToAllHsCodes"
                              class="text-xs text-slate-500"
                            >
                              Applies to all HS codes
                            </p>
                          </div>
                          <div class="text-sm font-semibold text-slate-700">
                            {{ toCurrency(line.amount) }}
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Totals -->
      <aside class="order-3 xl:order-3 xl:col-span-1">
        <div class="space-y-4 xl:sticky xl:top-6">
          <div class="rounded-2xl border border-slate-200 bg-white p-4">
            <div class="flex items-center justify-between">
              <span class="text-sm text-slate-600">Product Price</span>
              <span class="font-semibold">{{ toCurrency(productPrice) }}</span>
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600">Import Fee</span>
              <span class="font-semibold">{{ toCurrency(importPrice) }}</span>
            </div>
            <div
              class="mt-3 border-t border-slate-200 pt-3 flex items-center justify-between"
            >
              <span class="text-sm text-slate-600">Subtotal</span>
              <span class="font-semibold">{{ toCurrency(beforeTariff) }}</span>
            </div>
            <div class="mt-3 border-t border-slate-200 pt-3">
              <div class="flex items-center justify-between">
                <span class="text-xs font-semibold text-slate-600"
                  >Charge Breakdown</span
                >
                <span v-if="chargeLines.length" class="text-xs text-slate-500"
                  >Total {{ combinedChargePercent }}%</span
                >
              </div>
              <div v-if="chargeLoading" class="mt-2 text-xs text-slate-500">
                Calculating charges...
              </div>
              <template v-else>
                <div
                  v-for="line in chargeLines"
                  :key="line.key"
                  class="mt-2 flex items-center justify-between"
                >
                  <span
                    :class="[
                      'text-sm text-slate-600',
                      line.category === 'discount-detail'
                        ? 'pl-6 text-xs text-slate-500'
                        : '',
                    ]"
                  >
                    {{ line.label }}
                  </span>
                  <span
                    v-if="line.category !== 'discount-detail'"
                    class="font-semibold"
                    >{{ toCurrency(line.amount) }}</span
                  >
                </div>
                <div
                  v-if="!chargeLines.length && !chargeError"
                  class="mt-2 text-xs text-slate-400"
                >
                  No charge data loaded yet.
                </div>
                <div v-if="chargeError" class="mt-2 text-xs text-warning">
                  {{ chargeError }}
                </div>
              </template>
            </div>
            <div
              v-if="hasDiscountCap"
              class="mt-1 text-[11px] font-medium text-amber-600"
            >
              Discount capped at import fee plus eligible charges. Excess was
              ignored.
            </div>
            <div class="mt-2 flex items-center justify-between">
              <span class="text-sm text-slate-600">Total Charges</span>
              <span class="font-semibold">{{
                toCurrency(totalChargeAmount)
              }}</span>
            </div>
            <div
              class="mt-2 flex items-center justify-between border-t border-slate-200 pt-2"
            >
              <span class="text-sm text-slate-600">VAT</span>
              <span class="font-semibold">{{ toCurrency(vatTotal) }}</span>
            </div>
            <div
              class="mt-3 flex items-center justify-between border-t border-slate-200 pt-3"
            >
              <span class="text-sm font-semibold text-slate-800">Total</span>
              <span class="text-lg font-bold text-slate-900">{{
                toCurrency(total)
              }}</span>
            </div>
            <template v-if="isLoggedIn">
              <input
                v-model="saveName"
                type="text"
                placeholder="Enter calculation name…"
                class="mt-4 w-full rounded-xl border border-slate-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
                @focus="setActiveStep('summary')"
              />
              <button
                class="group mt-4 flex w-full items-center justify-center gap-2 rounded-xl bg-slate-700 px-4 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:scale-105 hover:bg-slate-800 focus:outline-none focus:ring-2 focus:ring-slate-400 focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                @focus="setActiveStep('summary')"
                @click="saveTariff"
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
                    d="M5 5a2 2 0 012-2h10a2 2 0 012 2v16l-7-3.5L5 21V5z"
                  />
                </svg>
                <span>Save Trade Term</span>
              </button>
            </template>
            <p v-else class="mt-4 text-xs text-slate-500">
              Log in to save this trade term to your profile.
            </p>
          </div>
        </div>
      </aside>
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
import { storeToRefs } from "pinia";
import { API_CONFIG } from "@/config/api.js";
import { http, httpPublic, buildHttpErrorMessage } from "@/lib/http";
import { renderGlobeLib } from "@/lib/globeRenderer";
import { isoToIdMappingData } from "@/lib/isoToIdMapping.js";
import { showMessage } from "@/lib/snackbar";
import { useAuthStore } from "@/stores/auth";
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

const formatDate = (value) => {
  if (!value) return null;
  const date = value instanceof Date ? value : new Date(value);
  if (Number.isNaN(date.getTime())) return null;
  return new Intl.DateTimeFormat(undefined, { dateStyle: "medium" }).format(
    date,
  );
};

const getIso = (location) => location?.isocode || null;

const buildHsCode = (chapter, heading, subheading) =>
  (chapter?.substring(0, 2) || "") +
  (heading?.substring(0, 2) || "") +
  (subheading?.substring(0, 2) || "");

const normaliseRate = (raw) => {
  if (raw == null) return 0;
  const numeric = Number(raw);
  if (!Number.isFinite(numeric)) return 0;
  const abs = Math.abs(numeric);
  return abs < 1 ? numeric : numeric / 100;
};

const prioritizeLocationsByIso = (locations, prioritySet) => {
  if (!Array.isArray(locations) || locations.length === 0) return [];
  if (!prioritySet || prioritySet.size === 0) return [...locations];
  const prioritized = [];
  const rest = [];
  locations.forEach((loc) => {
    if (prioritySet.has(loc.isocode)) {
      prioritized.push(loc);
    } else {
      rest.push(loc);
    }
  });
  return [...prioritized, ...rest];
};

const STORAGE_KEYS = {
  bilateral: "sel_bilat",
  destination: "sel_dest",
};

// #region Auth state
const authStore = useAuthStore();
const { me } = storeToRefs(authStore);
const isLoggedIn = computed(() => Boolean(me.value));
// #endregion

const toStringKey = (raw) => {
  if (raw === null || raw === undefined) return "";
  return String(raw);
};

const getBilateralKey = (term) =>
  toStringKey(term?.type ?? term?.typeCode ?? term?.id);

const getDestinationKey = (charge) =>
  toStringKey(charge?.taxType ?? charge?.typeCode ?? charge?.id);

const isVatCharge = (charge) => {
  const label = (charge?.taxType ?? charge?.typeCode ?? charge?.type ?? "")
    .toString()
    .toLowerCase();
  return label.includes("vat");
};

const handleHttpError = (err, type = "danger") => {
  const { parsed, message } = buildHttpErrorMessage(err);
  if (!err?.__notified) {
    showMessage && showMessage(type, message);
  }
  if (err && typeof err === "object") {
    err.__notified = true;
  }
  return parsed;
};

// Persist chosen charge types between sessions.
const loadSelection = (storageKey, touchedRef) => {
  if (typeof window === "undefined") return new Set();
  try {
    const raw = window.localStorage.getItem(storageKey);
    if (raw === null) return new Set();
    touchedRef.value = true;
    const parsed = JSON.parse(raw);
    if (!Array.isArray(parsed)) return new Set();
    return new Set(parsed.map((value) => toStringKey(value)));
  } catch {
    return new Set();
  }
};

const persistSelection = (storageKey, valueSet) => {
  if (typeof window === "undefined") return;
  try {
    window.localStorage.setItem(
      storageKey,
      JSON.stringify(Array.from(valueSet)),
    );
  } catch {
    // Ignore storage write errors (for example, quota exceeded).
  }
};
// #endregion

// #region Core State
const steps = [
  {
    id: "pricing",
    label: "1. Costs",
    description: "Enter product and Import Fees",
  },
  {
    id: "classification",
    label: "2. Classification",
    description: "Select HS chapter, heading and subheading",
  },
  {
    id: "route",
    label: "3. Route",
    description: "Choose origin and destination",
  },
  {
    id: "summary",
    label: "4. Summary",
    description: "Review totals and save",
  },
];
const activeStep = ref(steps[0].id);
const setActiveStep = (id) => {
  activeStep.value = id;
};

// Track step completion
const stepCompleted = computed(() => ({
  pricing: !!(productPrice.value && importPrice.value),
  classification: !!(form.chapter && form.heading && form.subheading),
  route: !!(form.from && form.to),
  summary: isLoggedIn.value && !!saveName.value,
}));

// Show summary step only when user starts typing in saveName
const showSummaryStep = computed(() => {
  return isLoggedIn.value && saveName.value && saveName.value.length > 0;
});

// Visible steps - always include all steps for smooth transition
const visibleSteps = computed(() => steps);

const form = reactive({
  chapter: "",
  heading: "",
  subheading: "",
  tabulationSide: "CIF",
  from: "",
  to: "",
});

const search = reactive({ chapter: "", heading: "", subheading: "" });
const open = reactive({ chapter: false, heading: false, subheading: false });

const displayedProductPriceInput = ref(toCurrency(0)); // masked string
const importPriceInput = ref(toCurrency(0)); // masked string

// Country/Location
const allLocations = ref([]);
const sourceLocations = ref([]);
const destinationLocations = ref([]);
const baseSourceHighlights = ref(new Set());
const baseDestinationHighlights = ref(new Set());
const activeSourceHighlights = ref(null);
const activeDestinationHighlights = ref(null);
const vatRate = ref(0); //numberic

const OPTION_HIGHLIGHT_STYLE = Object.freeze({
  backgroundColor: "#ecfdf5",
  color: "#065f46",
  fontWeight: 600,
});

const applySourceLocationOrder = () => {
  if (!Array.isArray(allLocations.value) || allLocations.value.length === 0) {
    sourceLocations.value = [];
    return;
  }
  // Only show source locations that have bilateral charges.
  // Use activeSourceHighlights (filtered by selected destination) when present,
  // otherwise fall back to the base set collected from available tariffs.
  const priority = activeSourceHighlights.value ?? baseSourceHighlights.value;
  if (!priority || !(priority instanceof Set) || priority.size === 0) {
    // No bilateral-charge sources available -> empty dropdown.
    sourceLocations.value = [];
    return;
  }

  // Filter all locations down to only those with bilateral charge isocodes,
  // then prioritise the resulting list so highlighted isocodes come first.
  const filtered = allLocations.value.filter((loc) =>
    Boolean(loc?.isocode) && priority.has(loc.isocode),
  );
  sourceLocations.value = prioritizeLocationsByIso(filtered, priority);
};

const applyDestinationLocationOrder = () => {
  if (!Array.isArray(allLocations.value) || allLocations.value.length === 0) {
    destinationLocations.value = [];
    return;
  }
  // Only show destination locations that have bilateral charges.
  const priority =
    activeDestinationHighlights.value ?? baseDestinationHighlights.value;
  if (!priority || !(priority instanceof Set) || priority.size === 0) {
    // No bilateral-charge destinations available -> empty dropdown.
    destinationLocations.value = [];
    return;
  }

  const filtered = allLocations.value.filter((loc) =>
    Boolean(loc?.isocode) && priority.has(loc.isocode),
  );
  destinationLocations.value = prioritizeLocationsByIso(filtered, priority);
};

// Searchable dropdown state for origin/destination (autocomplete behavior)
const sourceRef = ref(null);
const destinationRef = ref(null);
const sourceQuery = ref("");
const sourceOpen = ref(false);
const activeSourceIndex = ref(-1);

const destQuery = ref("");
const destOpen = ref(false);
const activeDestIndex = ref(-1);

const filteredSourceLocations = computed(() => {
  const q = String(sourceQuery.value || "").trim().toLowerCase();
  const list = Array.isArray(sourceLocations.value) ? sourceLocations.value : [];
  if (!q) return list;
  return list.filter(
    (l) =>
      (l.display || "").toLowerCase().includes(q) ||
      (l.name || "").toLowerCase().includes(q) ||
      (l.isocode || "").toLowerCase().includes(q),
  );
});

const filteredDestinationLocations = computed(() => {
  const q = String(destQuery.value || "").trim().toLowerCase();
  const list = Array.isArray(destinationLocations.value) ? destinationLocations.value : [];
  if (!q) return list;
  return list.filter(
    (l) =>
      (l.display || "").toLowerCase().includes(q) ||
      (l.name || "").toLowerCase().includes(q) ||
      (l.isocode || "").toLowerCase().includes(q),
  );
});

const moveSource = (step) => {
  const list = filteredSourceLocations.value;
  if (!list.length) return;
  activeSourceIndex.value = (
    (activeSourceIndex.value + step + list.length) % list.length
  );
};

const chooseSource = (index) => {
  if (index < 0 || index >= filteredSourceLocations.value.length) return;
  selectSource(filteredSourceLocations.value[index]);
};

const selectSource = (loc) => {
  if (!loc) return;
  form.from = loc;
  sourceQuery.value = loc.display || `${loc.isocode} ${loc.name}`;
  sourceOpen.value = false;
  activeSourceIndex.value = -1;
  // Update dependent lists/rates immediately
  try {
    filterDestinationsBySource(getIso(loc));
    updateTariffRate(getIso(loc), getIso(form.to));
  } catch (e) {
    // ignore
  }
};

const clearSource = () => {
  form.from = "";
  sourceQuery.value = "";
  sourceOpen.value = false;
  activeSourceIndex.value = -1;
};

const moveDest = (step) => {
  const list = filteredDestinationLocations.value;
  if (!list.length) return;
  activeDestIndex.value = (
    (activeDestIndex.value + step + list.length) % list.length
  );
};

const chooseDest = (index) => {
  if (index < 0 || index >= filteredDestinationLocations.value.length) return;
  selectDest(filteredDestinationLocations.value[index]);
};

const selectDest = (loc) => {
  if (!loc) return;
  form.to = loc;
  destQuery.value = loc.display || `${loc.isocode} ${loc.name}`;
  destOpen.value = false;
  activeDestIndex.value = -1;
  try {
    filterSourcesByDestination(getIso(loc));
    updateTariffRate(getIso(form.from), getIso(loc));
    fetchVatRateByDestination(getIso(loc));
  } catch (e) {
    // ignore
  }
};

const clearDest = () => {
  form.to = "";
  destQuery.value = "";
  destOpen.value = false;
  activeDestIndex.value = -1;
};

const hasOriginCharges = (iso) => {
  const priority = activeSourceHighlights.value ?? baseSourceHighlights.value;
  return Boolean(
    priority && typeof priority.has === "function" && priority.has(iso),
  );
};

const hasDestinationCharges = (iso) => {
  const priority =
    activeDestinationHighlights.value ?? baseDestinationHighlights.value;
  return Boolean(
    priority && typeof priority.has === "function" && priority.has(iso),
  );
};

const getOriginOptionStyle = (iso) =>
  hasOriginCharges(iso) ? OPTION_HIGHLIGHT_STYLE : null;
const getDestinationOptionStyle = (iso) =>
  hasDestinationCharges(iso) ? OPTION_HIGHLIGHT_STYLE : null;

watch(
  allLocations,
  () => {
    applySourceLocationOrder();
    applyDestinationLocationOrder();
  },
  { deep: false },
);

// HS data
const chapters = ref([]);
const headings = ref([]);
const subheadings = ref([]);

// Tariff selection
const availableTariffs = ref([]);
const selectedTariff = ref(null);
const chargeBreakdown = ref({
  tradeTerms: [],
  destinationCharges: [],
});
const chargeLoading = ref(false);
const chargeError = ref("");
let lastChargeRequestId = 0;
const bilateralTouched = ref(false);
const destinationTouched = ref(false);
const selectedTariffHsLabel = computed(() => {
  const tariff = selectedTariff.value;
  if (!tariff) return null;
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
  return single || null;
});

const selectedHsCode = computed(() => {
  if (!form.chapter || !form.heading || !form.subheading) return "";
  return buildHsCode(form.chapter, form.heading, form.subheading);
});

const chargeParams = computed(() => ({
  hsCode: selectedHsCode.value || null,
  originIso: getIso(form.from),
  destinationIso: getIso(form.to),
}));

// Globe
const globeSvg = ref(null);
const worldData = ref(null);
const isoToIdMapping = ref(isoToIdMappingData);
let globeCleanup = null;

// Save functionality
const saveName = ref("");

watch(isLoggedIn, (loggedIn) => {
  if (!loggedIn) {
    saveName.value = "";
  }
});

// AI Product Search
const productName = ref("");
const isGenerating = ref(false);

// Suggested HS codes returned from RAG (array)
const suggestedHsCodes = ref([]);

const hsCodeDescriptions = ref({});

const selectedBilateralTypes = ref(
  loadSelection(STORAGE_KEYS.bilateral, bilateralTouched),
);
const selectedDestinationTypes = ref(
  loadSelection(STORAGE_KEYS.destination, destinationTouched),
);
// #endregion

// #region Charge Selection
const bilateralOptions = computed(() => {
  const terms = chargeBreakdown.value.tradeTerms ?? [];
  const map = new Map();
  terms.forEach((term) => {
    const key = getBilateralKey(term);
    if (!key || map.has(key)) return;
    map.set(key, {
      key,
      label: term?.type ?? term?.typeCode ?? "Bilateral charge",
      description: term?.description ?? "",
    });
  });
  return Array.from(map.values());
});

const destinationOptions = computed(() => {
  const charges = chargeBreakdown.value.destinationCharges ?? [];
  const map = new Map();
  charges.forEach((charge) => {
    const key = getDestinationKey(charge);
    if (!key || map.has(key)) return;
    map.set(key, {
      key,
      label: charge?.taxType ?? charge?.typeCode ?? "Destination charge",
      isVat: isVatCharge(charge),
    });
  });
  return Array.from(map.values());
});

const hasBilateralOptions = computed(() => bilateralOptions.value.length > 0);
const hasDestinationOptions = computed(
  () => destinationOptions.value.length > 0,
);

const toggleBilateral = (key) => {
  if (!key) return;
  bilateralTouched.value = true;
  const next = new Set(selectedBilateralTypes.value);
  if (next.has(key)) {
    next.delete(key);
  } else {
    next.add(key);
  }
  selectedBilateralTypes.value = next;
};

const toggleDestination = (key) => {
  if (!key) return;
  destinationTouched.value = true;
  const next = new Set(selectedDestinationTypes.value);
  if (next.has(key)) {
    next.delete(key);
  } else {
    next.add(key);
  }
  selectedDestinationTypes.value = next;
};

const selectAllBilateral = () => {
  if (!bilateralOptions.value.length) return;
  bilateralTouched.value = true;
  selectedBilateralTypes.value = new Set(
    bilateralOptions.value.map((option) => option.key),
  );
};

const clearAllBilateral = () => {
  bilateralTouched.value = true;
  selectedBilateralTypes.value = new Set();
};

const selectAllDestination = () => {
  if (!destinationOptions.value.length) return;
  destinationTouched.value = true;
  selectedDestinationTypes.value = new Set(
    destinationOptions.value.map((option) => option.key),
  );
};

const clearAllDestination = () => {
  destinationTouched.value = true;
  selectedDestinationTypes.value = new Set();
};

const availableVatCharges = computed(() =>
  (chargeBreakdown.value.destinationCharges ?? []).filter(isVatCharge),
);

const selectedVatCharges = computed(() =>
  activeDestinationCharges.value.filter(isVatCharge),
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
const productPrice = computed(() =>
  parseMoney(displayedProductPriceInput.value),
);

const importPrice = computed(() => parseMoney(importPriceInput?.value));

const beforeTariff = computed(() => importPrice.value + productPrice.value);

const activeTradeTerms = computed(() => {
  const terms = chargeBreakdown.value.tradeTerms ?? [];
  if (!terms.length) return [];
  if (!hasBilateralOptions.value) return terms;
  const keys = selectedBilateralTypes.value;
  if (!keys.size) return [];
  return terms.filter((term) => keys.has(getBilateralKey(term)));
});

const tradeTermLines = computed(() => {
  const base = beforeTariff.value;
  const selectedId = selectedTariff.value?.id ?? null;
  return activeTradeTerms.value.map((term, index) => {
    const rate = normaliseRate(term?.rate);
    const hsCodes = Array.isArray(term?.hsCodes)
      ? term.hsCodes
          .map((code) => (typeof code === "string" ? code.trim() : ""))
          .filter((code) => code.length > 0)
      : [];
    const keySource = term?.id ?? term?.type ?? `trade-term-${index}`;
    return {
      key: `trade-${keySource}-${index}`,
      id: term?.id ?? null,
      type: term?.type || "Trade term",
      description: term?.description || "",
      appliesToAllHsCodes: !!term?.appliesToAllHsCodes,
      hsCodes,
      originIso: term?.originIso ?? null,
      destinationIso: term?.destinationIso ?? null,
      startDate: term?.startDate ?? null,
      endDate: term?.endDate ?? null,
      rate,
      ratePercent: +(rate * 100).toFixed(2),
      amount: +(base * rate).toFixed(2),
      isSelected: selectedId != null && term?.id === selectedId,
    };
  });
});

const selectedTradeTermLine = computed(
  () => tradeTermLines.value.find((line) => line.isSelected) || null,
);

const otherTradeTermLines = computed(() =>
  tradeTermLines.value.filter((line) => !line.isSelected && line.rate !== 0),
);

const expandedTradeTermIds = ref(new Set());

const toggleTradeTermDetails = (key) => {
  if (!key) return;
  const next = new Set(expandedTradeTermIds.value);
  if (next.has(key)) {
    next.delete(key);
  } else {
    next.add(key);
  }
  expandedTradeTermIds.value = next;
};

const isTradeTermExpanded = (key) =>
  key ? expandedTradeTermIds.value.has(key) : false;

const formatTradeTermHsCodes = (line) => {
  if (!line) return "Not specified";
  if (line.appliesToAllHsCodes) return "All HS codes";
  if (Array.isArray(line.hsCodes) && line.hsCodes.length) {
    return line.hsCodes.join(", ");
  }
  return "Not specified";
};

const activeDestinationCharges = computed(() => {
  const charges = chargeBreakdown.value.destinationCharges ?? [];
  if (!charges.length) return [];
  if (!hasDestinationOptions.value) return charges;
  const keys = selectedDestinationTypes.value;
  if (!keys.size) return [];
  return charges.filter((charge) => keys.has(getDestinationKey(charge)));
});

const nonVatDestinationCharges = computed(() =>
  activeDestinationCharges.value.filter((charge) => !isVatCharge(charge)),
);

const vatRateFromCharges = computed(() =>
  selectedVatCharges.value.reduce(
    (sum, charge) => sum + normaliseRate(charge?.rate),
    0,
  ),
);

const vatChargeAmount = computed(() => {
  if (!selectedVatCharges.value.length) return 0;
  const base = beforeTariff.value;
  const total = selectedVatCharges.value.reduce((sum, charge) => {
    const rate = normaliseRate(charge?.rate);
    return sum + base * rate;
  }, 0);
  return +total.toFixed(2);
});

const destinationChargeLines = computed(() => {
  const base = beforeTariff.value;
  return nonVatDestinationCharges.value
    .map((charge, index) => {
      const rate = normaliseRate(charge?.rate);
      return {
        key: `dest-${charge?.id ?? `charge-${index}`}-${index}`,
        id: charge?.id ?? null,
        taxType: charge?.taxType || "Destination charge",
        rate,
        ratePercent: +(rate * 100).toFixed(2),
        amount: +(base * rate).toFixed(2),
        appliesToAllHsCodes: !!charge?.appliesToAllHsCodes,
      };
    })
    .filter((line) => line.rate !== 0);
});

const selectedTariffRate = computed(() =>
  normaliseRate(selectedTariff.value?.rate),
);

const shouldIncludeBaseTariff = computed(
  () => !hasBilateralOptions.value && selectedTariffRate.value > 0,
);

const tariffAmount = computed(() => {
  if (selectedTradeTermLine.value) return selectedTradeTermLine.value.amount;
  if (tradeTermLines.value.length) return tradeTermLines.value[0].amount;
  if (shouldIncludeBaseTariff.value) {
    return +(beforeTariff.value * selectedTariffRate.value).toFixed(2);
  }
  return 0;
});

const otherTradeTermAmount = computed(() => {
  const total = otherTradeTermLines.value.reduce(
    (sum, line) => sum + line.amount,
    0,
  );
  return +total.toFixed(2);
});

const tradeTermTotalAmount = computed(
  () => +(tariffAmount.value + otherTradeTermAmount.value).toFixed(2),
);

const destinationChargeAmount = computed(() =>
  destinationChargeLines.value.reduce((sum, line) => sum + line.amount, 0),
);

const baseTariffCharge = computed(() => {
  if (!shouldIncludeBaseTariff.value) return 0;
  return +(beforeTariff.value * selectedTariffRate.value).toFixed(2);
});

const positiveTradeTermAmount = computed(() => {
  const lineTotal = tradeTermLines.value.reduce(
    (sum, line) => (line.amount > 0 ? sum + line.amount : sum),
    0,
  );
  return +(lineTotal + baseTariffCharge.value).toFixed(2);
});

const negativeTradeTermAmount = computed(() =>
  tradeTermLines.value.reduce(
    (sum, line) => (line.amount < 0 ? sum + line.amount : sum),
    0,
  ),
);

const positiveDestinationChargePortion = computed(() =>
  destinationChargeLines.value.reduce(
    (sum, line) => (line.amount > 0 ? sum + line.amount : sum),
    0,
  ),
);

const negativeDestinationChargePortion = computed(() =>
  destinationChargeLines.value.reduce(
    (sum, line) => (line.amount < 0 ? sum + line.amount : sum),
    0,
  ),
);

const requestedDiscountAmount = computed(() => {
  const totalNegative =
    Math.abs(negativeTradeTermAmount.value) +
    Math.abs(negativeDestinationChargePortion.value);
  return +totalNegative.toFixed(2);
});

const positiveNonVatCharges = computed(
  () =>
    +(
      positiveTradeTermAmount.value + positiveDestinationChargePortion.value
    ).toFixed(2),
);

const discountCapacity = computed(
  () => +(importPrice.value + positiveNonVatCharges.value).toFixed(2),
);

const appliedDiscountAmount = computed(() => {
  if (!requestedDiscountAmount.value) return 0;
  const applied = Math.min(
    requestedDiscountAmount.value,
    discountCapacity.value,
  );
  return +applied.toFixed(2);
});

const hasDiscountCap = computed(
  () => requestedDiscountAmount.value > appliedDiscountAmount.value,
);

const totalChargeAmount = computed(() => {
  const net = positiveNonVatCharges.value - appliedDiscountAmount.value;
  return +net.toFixed(2);
});

const vatTotal = computed(() => {
  if (selectedVatCharges.value.length) {
    return vatChargeAmount.value;
  }
  if (availableVatCharges.value.length) {
    return 0;
  }
  const vatBase = beforeTariff.value + positiveNonVatCharges.value;
  return +(vatBase * (vatRate.value / 100)).toFixed(2);
});

const total = computed(
  () =>
    +(beforeTariff.value + totalChargeAmount.value + vatTotal.value).toFixed(2),
);

const combinedTradeRate = computed(() => {
  if (tradeTermLines.value.length) {
    return tradeTermLines.value.reduce((sum, line) => sum + line.rate, 0);
  }
  return shouldIncludeBaseTariff.value ? selectedTariffRate.value : 0;
});

const combinedChargePercent = computed(() => {
  const tradeRate = combinedTradeRate.value;
  const destinationRate = destinationChargeLines.value.reduce(
    (sum, line) => sum + line.rate,
    0,
  );
  const vatRateComponent = vatRateFromCharges.value;
  const combinedRate = tradeRate + destinationRate + vatRateComponent;
  const safeRate = combinedRate < 0 ? 0 : combinedRate;
  return +(safeRate * 100).toFixed(2);
});

const chargeLines = computed(() => {
  const lines = [];
  if (shouldIncludeBaseTariff.value) {
    const percent = +(selectedTariffRate.value * 100).toFixed(2);
    lines.push({
      key: "trade-selected",
      label: `Tariff @ ${percent}%`,
      amount: baseTariffCharge.value,
      description: selectedTariff.value?.description ?? "",
      category: "trade-term",
    });
  }
  tradeTermLines.value.forEach((line, index) => {
    if (line.amount <= 0) return;
    lines.push({
      key: line.key ?? `trade-${index}`,
      label: `${line.type || "Trade term"} @ ${line.ratePercent}%`,
      amount: line.amount,
      description: line.description,
      category: "trade-term",
    });
  });
  destinationChargeLines.value.forEach((line, index) => {
    if (line.amount <= 0) return;
    lines.push({
      key: line.key ?? `dest-${index}`,
      label: `${line.taxType || "Destination charge"} @ ${line.ratePercent}%`,
      amount: line.amount,
      description: "",
      category: "destination-charge",
    });
  });
  if (selectedVatCharges.value.length) {
    selectedVatCharges.value.forEach((charge, index) => {
      const rate = normaliseRate(charge?.rate);
      lines.push({
        key: `vat-${getDestinationKey(charge)}-${index}`,
        label: `${charge?.taxType || charge?.typeCode || "VAT"} @ ${+(
          rate * 100
        ).toFixed(2)}%`,
        amount: +(beforeTariff.value * rate).toFixed(2),
        description: "",
        category: "vat",
      });
    });
  }
  if (appliedDiscountAmount.value > 0) {
    lines.push({
      key: "discount-summary",
      label: "Discount / Voided Charges",
      amount: -appliedDiscountAmount.value,
      description: hasDiscountCap.value
        ? "Limited to import fee plus eligible charges."
        : "",
      category: "discount",
    });
    tradeTermLines.value.forEach((line, index) => {
      if (line.amount >= 0) return;
      lines.push({
        key: `${line.key ?? `trade-${index}`}-discount`,
        label: `${line.type || "Trade term"} @ ${line.ratePercent}%`,
        amount: line.amount,
        description: line.description,
        category: "discount-detail",
      });
    });
    destinationChargeLines.value.forEach((line, index) => {
      if (line.amount >= 0) return;
      lines.push({
        key: `${line.key ?? `dest-${index}`}-discount`,
        label: `${line.taxType || "Destination charge"} @ ${line.ratePercent}%`,
        amount: line.amount,
        description: "",
        category: "discount-detail",
      });
    });
  }
  return lines;
});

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

  baseSourceHighlights.value = validSource;
  baseDestinationHighlights.value = validDest;
  if (!getIso(form.to)) {
    activeSourceHighlights.value = null;
  }
  if (!getIso(form.from)) {
    activeDestinationHighlights.value = null;
  }
  applySourceLocationOrder();
  applyDestinationLocationOrder();
  const currentSource = getIso(form.from);
  const currentDestination = getIso(form.to);
  if (currentSource) {
    filterDestinationsBySource(currentSource);
  }
  if (currentDestination) {
    filterSourcesByDestination(currentDestination);
  }
};

const resetRouteOptions = () => {
  if (availableTariffs.value.length > 0) {
    setAvailableLocationsFromTariffs(availableTariffs.value);
  } else {
    baseSourceHighlights.value = new Set();
    baseDestinationHighlights.value = new Set();
    activeSourceHighlights.value = null;
    activeDestinationHighlights.value = null;
    applySourceLocationOrder();
    applyDestinationLocationOrder();
  }
};

const onHsCodeChange = async (chapter, heading, subheading) => {
  if (!chapter || !heading || !subheading) {
    availableTariffs.value = [];
    selectedTariff.value = null;
    sourceLocations.value = [];
    destinationLocations.value = [];
    resetChargeBreakdown();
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
    const parsed = handleHttpError(err);
    availableTariffs.value = [];
    sourceLocations.value = [];
    destinationLocations.value = [];
  }
};

const filterDestinationsBySource = (sourceIso) => {
  if (!sourceIso || availableTariffs.value.length === 0) {
    activeDestinationHighlights.value = null;
    applyDestinationLocationOrder();
    return;
  }
  const valid = new Set();
  availableTariffs.value.forEach((t) => {
    if (
      t.originCountry?.isocode === sourceIso &&
      t.destinationCountry?.isocode
    ) {
      valid.add(t.destinationCountry.isocode);
    }
  });
  activeDestinationHighlights.value = valid;
  applyDestinationLocationOrder();
};

const filterSourcesByDestination = (destIso) => {
  if (!destIso || availableTariffs.value.length === 0) {
    activeSourceHighlights.value = null;
    applySourceLocationOrder();
    return;
  }
  const valid = new Set();
  availableTariffs.value.forEach((t) => {
    if (t.destinationCountry?.isocode === destIso && t.originCountry?.isocode) {
      valid.add(t.originCountry.isocode);
    }
  });
  activeSourceHighlights.value = valid;
  applySourceLocationOrder();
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

const fetchVatRateByDestination = async (destIso) => {
  if (!destIso) {
    vatRate.value = 0;
    return;
  }

  try {
    const response = await http.get(
      `${API_CONFIG.ENDPOINTS.COUNTRY}/public/isocode/${destIso}`,
    );
    const data = response.data;
    vatRate.value = data?.vatRate ?? data?.vat_rate ?? data?.vat ?? 0;
  } catch (err) {
    const parsed = handleHttpError(err, "warning");
    vatRate.value = 0;
  }
};

const resetChargeBreakdown = () => {
  lastChargeRequestId += 1;
  chargeBreakdown.value = {
    tradeTerms: [],
    destinationCharges: [],
  };
  chargeError.value = "";
  chargeLoading.value = false;
};

const fetchChargeBreakdown = async ({ hsCode, originIso, destinationIso }) => {
  if (!destinationIso) {
    resetChargeBreakdown();
    return;
  }

  const params = {
    destinationIso,
  };
  if (hsCode) params.hsCode = hsCode;
  if (originIso) params.originIso = originIso;

  const requestId = ++lastChargeRequestId;
  chargeLoading.value = true;
  chargeError.value = "";
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.CALCULATOR}/public/charges`,
      { params },
    );
    if (requestId !== lastChargeRequestId) return;
    chargeBreakdown.value = {
      tradeTerms: Array.isArray(data?.tradeTerms) ? data.tradeTerms : [],
      destinationCharges: Array.isArray(data?.destinationCharges)
        ? data.destinationCharges
        : [],
    };
  } catch (err) {
    if (requestId !== lastChargeRequestId) return;
    chargeBreakdown.value = {
      tradeTerms: [],
      destinationCharges: [],
    };
    const parsed = handleHttpError(err);
    chargeError.value = parsed.message;
  } finally {
    if (requestId === lastChargeRequestId) {
      chargeLoading.value = false;
    }
  }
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
    const parsed = handleHttpError(err);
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
    const parsed = handleHttpError(err);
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
  selectedTariff.value = null;
  availableTariffs.value = [];
  resetRouteOptions();
  resetChargeBreakdown();
};
const clearHeading = () => {
  form.heading = "";
  search.heading = "";
  subheadings.value = [];
  selectedTariff.value = null;
  availableTariffs.value = [];
  resetRouteOptions();
  resetChargeBreakdown();
};
const clearSubheading = () => {
  form.subheading = "";
  search.subheading = "";
  selectedTariff.value = null;
  resetChargeBreakdown();
};

const clearCountries = () => {
  // Clear selection objects and autocomplete UI state
  clearSource();
  clearDest();
  selectedTariff.value = null;
  vatRate.value = 0;
  resetChargeBreakdown();
  resetRouteOptions();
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
  if (!sourceRef.value?.contains(t)) sourceOpen.value = false;
  if (!destinationRef.value?.contains(t)) destOpen.value = false;
};
// #endregion

// #region Price Formatting
const formatDisplayedProductPrice = () => {
  const numeric = parseMoney(displayedProductPriceInput.value);
  displayedProductPriceInput.value = toCurrency(numeric);
};

const formatImportPrice = () => {
  const numeric = parseMoney(importPriceInput.value);
  importPriceInput.value = toCurrency(numeric);
};
// #endregion

// #region AI HS Code Generation
const generateHsCode = async () => {
  if (!productName.value.trim()) {
    showMessage && showMessage("warning", "Please enter a product name");
    return;
  }

  isGenerating.value = true;
  try {
    const { data } = await httpPublic.post(
      `${API_CONFIG.RAG_BASE_URL}${API_CONFIG.ENDPOINTS.RAG_PREDICT}`,
      {
        request: productName.value,
      },
    );

    suggestedHsCodes.value = JSON.parse(data.hscode.replace(/'/g, '"'));
  } catch (err) {
    const parsed = handleHttpError(err);
    if (!parsed?.message && showMessage) {
      showMessage("danger", "Failed to generate HS code suggestions");
    }
  } finally {
    isGenerating.value = false;
  }
};

// apply a 6-digit HS code by selecting matching chapter/heading/subheading
const applyHsCode = async (code) => {
  if (!code || code.length < 6) return;
  const chapter = code.substring(0, 2);
  const heading = code.substring(2, 4);
  const subheading = code.substring(4, 6);

  // find matching chapter item (e.g., "01 Some description")
  const matchingChapter = chapters.value.find((c) => c.startsWith(chapter));
  if (matchingChapter) {
    await selectChapter(matchingChapter);

    await nextTick();
    const matchingHeading = headings.value.find((h) => h.startsWith(heading));
    if (matchingHeading) {
      await selectHeading(matchingHeading);

      await nextTick();
      const matchingSubheading = subheadings.value.find((s) =>
        s.startsWith(subheading),
      );
      if (matchingSubheading) {
        selectSubheading(matchingSubheading);
      }
    }
  } else {
    showMessage && showMessage("warning", `Chapter ${chapter} not found`);
  }
};

// Get description from preloaded map (called in tooltip)
const getHsDescription = (code) => {
  return hsCodeDescriptions.value[code] || "Description not available";
};
// #endregion

const clearForm = () => {
  // Clear form data
  form.chapter = "";
  form.heading = "";
  form.subheading = "";
  form.from = "";
  form.to = "";

  // Clear search inputs
  search.chapter = "";
  search.heading = "";
  search.subheading = "";

  // Clear dropdown states
  open.chapter = false;
  open.heading = false;
  open.subheading = false;

  // Clear price inputs
  displayedProductPriceInput.value = toCurrency(0);
  importPriceInput.value = toCurrency(0);

  // Clear save name
  saveName.value = "";

  // Clear HS code data
  headings.value = [];
  subheadings.value = [];

  // Clear tariff data
  availableTariffs.value = [];
  selectedTariff.value = null;

  // Clear location data
  vatRate.value = 0;
  // Clear autocomplete queries / UI
  clearSource();
  clearDest();
  resetRouteOptions();
  resetChargeBreakdown();
  chargeLoading.value = false;
  chargeError.value = "";

  // Reset highlights
  hi.chapter = -1;
  hi.heading = -1;
  hi.subheading = -1;
};

const saveTariff = async () => {
  // Input validation
  if (!saveName.value) {
    showMessage && showMessage("warning", "Trade term name is required");
    return;
  }
  if (!productPrice.value) {
    showMessage && showMessage("warning", "Product price is required");
    return;
  }
  if (!importPrice.value) {
    showMessage && showMessage("warning", "Import Fee is required");
    return;
  }
  if (!selectedTariff.value) {
    showMessage && showMessage("warning", "Trade term selection is required");
    return;
  }

  const currentUser = me.value;
  if (!currentUser) {
    showMessage && showMessage("warning", "Please log in to save trade terms");
    return;
  }

  const uuid =
    currentUser.sub || currentUser.uuid || currentUser.userId || currentUser.id;
  if (!uuid) {
    showMessage &&
      showMessage(
        "warning",
        "Your account is missing an identifier to save trade terms",
      );
    return;
  }

  // Details to save into DB

  // Call backend API to save tariff
  try {
    const origin = selectedTariff.value?.originCountry ?? null;
    const destination = selectedTariff.value?.destinationCountry ?? null;
    const hsLabel = selectedHsCode.value || selectedTariffHsLabel.value;
    const totalRate =
      typeof combinedChargePercent.value === "number"
        ? Number((combinedChargePercent.value / 100).toFixed(6))
        : null;
    const payload = {
      tariffName: saveName.value,
      productPrice: productPrice.value,
      importPrice: importPrice.value,
      uuid: uuid,
      originCountryName: origin?.name ?? null,
      originCountryIso: origin?.isocode ?? null,
      destinationCountryName: destination?.name ?? null,
      destinationCountryIso: destination?.isocode ?? null,
      hsCodeLabel: hsLabel || null,
      tariffRate:
        totalRate != null ? totalRate : (selectedTariff.value?.rate ?? null),
    };

    await http.post(`${API_CONFIG.ENDPOINTS.USER_SAVED_TARIFFS}`, {
      ...payload,
    });

    // Clear all form variables after successful save
    clearForm();
    showMessage && showMessage("success", "Trade term saved");
  } catch (err) {
    const parsed = handleHttpError(err);
    if (!parsed?.message && showMessage) {
      showMessage("danger", "Failed to save trade term");
    }
  }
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
const syncSelectionWithOptions = (
  options,
  selectionRef,
  touchedRef,
  pickDefaultKeys = (opts) => opts.map((option) => option.key),
) => {
  if (!options.length) {
    if (selectionRef.value.size) {
      selectionRef.value = new Set();
    }
    return;
  }

  const optionKeys = options.map((option) => option.key);
  const optionKeySet = new Set(optionKeys);

  const filtered = new Set(
    [...selectionRef.value].filter((key) => optionKeySet.has(key)),
  );

  if (filtered.size !== selectionRef.value.size) {
    if (!filtered.size) {
      touchedRef.value = false;
    }
    selectionRef.value = filtered;
    return;
  }

  if (!filtered.size && !touchedRef.value) {
    const defaults = pickDefaultKeys(options);
    selectionRef.value = new Set(defaults.length ? defaults : optionKeys);
  }
};

watch(selectedBilateralTypes, (set) => {
  persistSelection(STORAGE_KEYS.bilateral, set);
});

watch(selectedDestinationTypes, (set) => {
  persistSelection(STORAGE_KEYS.destination, set);
});

watch(
  bilateralOptions,
  (options) => {
    syncSelectionWithOptions(options, selectedBilateralTypes, bilateralTouched);
  },
  { immediate: true },
);

watch(
  destinationOptions,
  (options) => {
    syncSelectionWithOptions(
      options,
      selectedDestinationTypes,
      destinationTouched,
      (opts) =>
        opts.filter((option) => !option.isVat).map((option) => option.key),
    );
  },
  { immediate: true },
);

watch(
  [() => form.chapter, () => form.heading, () => form.subheading],
  ([chapter, heading, subheading]) =>
    onHsCodeChange(chapter, heading, subheading),
);

watch(
  () => form.from,
  (newFrom) => {
    const sourceIso = getIso(newFrom);
    const destIso = getIso(form.to);
    if (!sourceIso) {
      updateTariffRate(null, destIso);
      if (destIso) {
        filterSourcesByDestination(destIso);
      } else {
        resetRouteOptions();
      }
      return;
    }
    filterDestinationsBySource(sourceIso);
    updateTariffRate(sourceIso, destIso);
  },
);

watch(
  () => form.to,
  (newTo, oldTo) => {
    const destIso = getIso(newTo);
    const prevDestIso = getIso(oldTo);
    const sourceIso = getIso(form.from);
    if (!destIso) {
      vatRate.value = 0;
      updateTariffRate(sourceIso, null);
      if (sourceIso) {
        filterDestinationsBySource(sourceIso);
      } else {
        resetRouteOptions();
      }
      return;
    }
    filterSourcesByDestination(destIso);
    updateTariffRate(sourceIso, destIso);
    if (destIso !== prevDestIso) {
      fetchVatRateByDestination(destIso);
    }
  },
);

watch([() => getIso(form.from), () => getIso(form.to)], () => renderGlobe());

watch(
  chargeParams,
  (params) => {
    if (!params.destinationIso) {
      resetChargeBreakdown();
      return;
    }
    void fetchChargeBreakdown(params);
  },
  { immediate: true },
);

watch(
  tradeTermLines,
  (lines) => {
    if (!expandedTradeTermIds.value.size) return;
    const validKeys = new Set(lines.map((line) => line.key));
    const next = new Set();
    expandedTradeTermIds.value.forEach((key) => {
      if (validKeys.has(key)) {
        next.add(key);
      }
    });
    if (next.size !== expandedTradeTermIds.value.size) {
      expandedTradeTermIds.value = next;
    }
  },
  { deep: false },
);
// #endregion

// #region Lifecycle
const onDocClickBound = (e) => onDocClick(e);

onMounted(async () => {
  document.addEventListener("click", onDocClickBound);

  // Fetch countries, HS chapters, and world data
  try {
    const [{ data: countries }, { data: chaptersResp }, { data: hsCodes }] =
      await Promise.all([
        http.get(`${API_CONFIG.ENDPOINTS.COUNTRY}/public`),
        http.get(`${API_CONFIG.ENDPOINTS.HSCHAPTER}/public`),
        http.get(`${API_CONFIG.ENDPOINTS.HSCODES}/public`),
      ]);

    const locationList = (countries ?? []).map((c) => ({
      id: c.id,
      isocode: c.isocode,
      name: c.name,
      display: `${c.isocode} ${c.name}`,
    }));

    allLocations.value = locationList;
    applySourceLocationOrder();
    applyDestinationLocationOrder();

    chapters.value = (chaptersResp ?? []).map(
      (x) => `${x.catCode} ${x.description}`,
    );

    // Build map: hscode -> description
    hsCodeDescriptions.value = (hsCodes ?? []).reduce((acc, item) => {
      if (item.hscode && item.description) {
        acc[item.hscode] = item.description;
      }
      return acc;
    }, {});
  } catch (err) {
    const parsed = handleHttpError(err);
    if (!parsed?.message && showMessage) {
      showMessage("danger", "Failed to load calculator data");
    }
  }

  try {
    const { data } = await httpPublic.get(
      "https://cdn.jsdelivr.net/npm/world-atlas@2/countries-50m.json",
    );
    worldData.value = data;
    renderGlobe();
  } catch (err) {
    const parsed = handleHttpError(err, "warning");
    if (!parsed?.message && showMessage) {
      showMessage("warning", "Failed to load globe data");
    }
  }
});

onBeforeUnmount(() => {
  document.removeEventListener("click", onDocClickBound);
  if (globeCleanup) globeCleanup.destroy();
});
// #endregion
</script>
