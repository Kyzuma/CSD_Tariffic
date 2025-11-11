<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">HS Codes</h1>
        <p class="text-slate-500">Browse chapters, headings, and subheadings</p>
      </div>

      <div class="flex items-center gap-2">
        <div class="relative">
          <input
            v-model.trim="search"
            type="text"
            placeholder="Search code or title…"
            class="w-64 rounded-xl border border-slate-300 pl-9 pr-10 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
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
          <button
            v-if="search"
            type="button"
            @click="search = ''"
            class="absolute right-2 top-1/2 -translate-y-1/2 h-6 w-6 grid place-items-center rounded text-slate-400 hover:bg-slate-100"
            aria-label="Clear search"
          >
            <svg
              class="h-3 w-3"
              xmlns="http://www.w3.org/2000/svg"
              viewBox="0 0 20 20"
              fill="currentColor"
            >
              <path
                fill-rule="evenodd"
                d="M4.22 4.22a.75.75 0 011.06 0L10 8.94l4.72-4.72a.75.75 0 111.06 1.06L11.06 10l4.72 4.72a.75.75 0 11-1.06 1.06L10 11.06l-4.72 4.72a.75.75 0 11-1.06-1.06L8.94 10 4.22 5.28a.75.75 0 010-1.06z"
                clip-rule="evenodd"
              />
            </svg>
          </button>
        </div>
      </div>
    </div>

    <!-- Tree table -->
    <div class="overflow-x-auto rounded-2xl border border-slate-200 bg-white">
      <table class="min-w-full text-sm">
        <thead class="bg-slate-50 text-slate-600">
          <tr>
            <th class="px-4 py-3 text-left font-semibold w-12"></th>
            <th class="px-4 py-3 text-left font-semibold w-36">Code</th>
            <th class="px-4 py-3 text-left font-semibold">Title</th>
            <th class="px-4 py-3 text-right font-semibold w-40">Action</th>
          </tr>
        </thead>

        <tbody>
          <!-- CHAPTERS -->
          <template v-for="ch in filteredChapters" :key="`chapter-${ch.code}`">
            <tr
              :class="[
                'border-t border-slate-100 hover:bg-slate-50/60',
                ch.highlight ? 'bg-yellow-100' : '',
              ]"
            >
              <td class="px-2 py-2 align-top">
                <button
                  class="h-7 w-7 grid place-items-center rounded-lg border border-slate-300 hover:bg-slate-100"
                  type="button"
                  @click="toggle('chapter', ch.code)"
                >
                  <span v-if="isOpen('chapter', ch.code)" class="text-xs"
                    >−</span
                  >
                  <span v-else class="text-xs">+</span>
                </button>
              </td>
              <td class="px-4 py-3 font-medium text-slate-900 align-top">
                {{ ch.code }}
              </td>
              <td class="px-4 py-3 text-slate-800 align-top">
                {{ ch.title }}
              </td>
              <td class="px-4 py-3 align-top"></td>
            </tr>

            <!-- HEADINGS -->
            <tr v-if="isOpen('chapter', ch.code)">
              <td></td>
              <td colspan="3" class="px-2 pb-2">
                <table class="w-full text-sm">
                  <tbody>
                    <template
                      v-for="hd in ch.headings"
                      :key="`heading-${ch.code}-${hd.code}`"
                    >
                      <tr
                        :class="[
                          'border-t border-slate-100 hover:bg-slate-50/40',
                          hd.highlight ? 'bg-yellow-100' : '',
                        ]"
                      >
                        <td class="px-2 py-2 w-10">
                          <button
                            class="h-6 w-6 grid place-items-center rounded-lg border border-slate-300 hover:bg-slate-100"
                            type="button"
                            @click="toggle('heading', hdKey(ch.code, hd.code))"
                          >
                            <span
                              v-if="isOpen('heading', hdKey(ch.code, hd.code))"
                              class="text-[10px]"
                              >−</span
                            >
                            <span v-else class="text-[10px]">+</span>
                          </button>
                        </td>
                        <td class="px-4 py-2 w-36 font-medium text-slate-900">
                          {{ hd.code }}
                        </td>
                        <td class="px-4 py-2 text-slate-800">
                          {{ hd.title }}
                        </td>
                        <td class="px-4 py-2"></td>
                      </tr>

                      <!-- SUBHEADINGS (items) -->
                      <tr v-if="isOpen('heading', hdKey(ch.code, hd.code))">
                        <td></td>
                        <td colspan="3" class="px-2 pb-2">
                          <table class="w-full text-sm">
                            <tbody>
                              <tr
                                v-for="sh in hd.subheadings"
                                :key="`subheading-${ch.code}-${hd.code}-${sh.code}`"
                                :class="[
                                  'border-t border-slate-100 hover:bg-slate-50/30',
                                  sh.highlight ? 'bg-yellow-100' : '',
                                ]"
                              >
                                <td
                                  class="px-4 py-2 w-36 font-medium text-slate-900"
                                >
                                  {{ sh.code }}
                                </td>
                                <td class="px-4 py-2 text-slate-800">
                                  {{ sh.title }}
                                </td>
                                <td class="px-4 py-2"></td>
                              </tr>

                              <!-- Loading skeleton under a heading when more data coming.
                                   Show only when the heading currently has no subitems to
                                   avoid duplicated skeletons under every heading during
                                   a global lazy-load. Also match the nested column
                                   widths to prevent padding/shift layout jumps. -->
                              <tr
                                v-if="
                                  loading &&
                                  (!hd.subheadings ||
                                    hd.subheadings.length === 0)
                                "
                                class="border-t border-slate-100"
                                :key="`sk-${hd.code}`"
                              >
                                <td class="px-4 py-2 w-36">
                                  <div
                                    class="h-4 w-24 animate-pulse rounded bg-slate-200"
                                  ></div>
                                </td>
                                <td class="px-4 py-2">
                                  <div
                                    class="h-4 w-64 animate-pulse rounded bg-slate-200"
                                  ></div>
                                </td>
                                <td class="px-4 py-2 w-20">
                                  <div
                                    class="h-4 ml-auto w-20 animate-pulse rounded bg-slate-200"
                                  ></div>
                                </td>
                              </tr>
                            </tbody>
                          </table>
                        </td>
                      </tr>
                    </template>
                  </tbody>
                </table>
              </td>
            </tr>
          </template>
        </tbody>
      </table>

      <!-- Footer: auto-load status (no button) -->
      <div
        class="p-4 flex items-center justify-between border-t border-slate-100"
      >
        <div class="flex items-center gap-2">
          <span class="text-xs text-slate-500">
            <template v-if="loading">
              <span class="inline-flex items-center gap-2">
                <svg
                  class="animate-spin h-4 w-4 text-brand-600"
                  xmlns="http://www.w3.org/2000/svg"
                  fill="none"
                  viewBox="0 0 24 24"
                >
                  <circle
                    class="opacity-25"
                    cx="12"
                    cy="12"
                    r="10"
                    stroke="currentColor"
                    stroke-width="4"
                  ></circle>
                  <path
                    class="opacity-75"
                    fill="currentColor"
                    d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                  ></path>
                </svg>
                Loading more HS codes...
              </span>
            </template>
            <template v-else-if="!next">
              <span class="text-green-600 font-medium">✓ All codes loaded</span>
            </template>
            <template v-else-if="next">
              <span class="text-brand-600">loading...</span>
            </template>
          </span>
        </div>
      </div>
    </div>

    <!-- Infinite scroll sentinel - moved outside table wrapper -->
    <div ref="sentinel" class="h-1"></div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from "vue";
import { http, parseHttpError } from "@/lib/http";
import { API_CONFIG } from "@/config/api";

/** ----------------- Remote state (cursor) ----------------- **/
const rows = ref([]); // stream of item rows from backend (hs_code_flat view)
const next = ref(null); // next cursor (full_code) from backend
const loading = ref(false);
const errorMsg = ref("");
const hasFatalError = ref(false); // flag to stop loading on server errors

const size = ref(200); // window size per request (smaller batches for smoother scrolling)

async function fetchWindow(after = null, limit = 200) {
  try {
    const { data } = await http.get(
      `${API_CONFIG.ENDPOINTS.HSCODES_FLAT}/public/cursor`,
      {
        params: {
          after: after ?? undefined,
          size: limit ?? undefined,
        },
      },
    );
    return data;
  } catch (err) {
    if (err.response && err.response.status === 404) {
      // No more data
      return { items: [], next: null };
    }
    throw err;
  }
}

async function loadMore() {
  if (
    loading.value ||
    hasFatalError.value ||
    (next.value === null && rows.value.length > 0)
  ) {
    return;
  }
  loading.value = true;
  try {
    const data = await fetchWindow(next.value, size.value);
    const items = data.items || [];
    // update cursor first
    next.value = data.next ?? null;
    // if backend returned no items, treat as end-of-data (no-op)
    if (items.length === 0) {
      return;
    }
    rows.value = rows.value.concat(items);
  } catch (err) {
    // Only show error message for actual errors, not "no more data"
    if (err.response && err.response.status >= 500) {
      hasFatalError.value = true;
      next.value = null;
      errorMsg.value = parseHttpError(err).message;
    } else if (err.response && err.response.status !== 404) {
      errorMsg.value = parseHttpError(err).message;
    }
  } finally {
    loading.value = false;
  }
}

/** Initial load + infinite scroll */
onMounted(() => {
  loadMore();
  setupObserver();
  // Auto-load until we have enough content to scroll
  setupInitialLoader();
});
onBeforeUnmount(() => teardownObserver());

/** ----------------- Infinite scroll ----------------- **/
const sentinel = ref(null);
let observer;

function setupObserver() {
  if (!("IntersectionObserver" in window)) {
    setupScrollFallback();
    return;
  }
  observer = new IntersectionObserver(
    (entries) => {
      for (const e of entries) {
        if (e.isIntersecting && next.value && !loading.value) {
          loadMore();
        }
      }
    },
    { root: null, rootMargin: "800px", threshold: 0 },
  );
  if (sentinel.value) {
    observer.observe(sentinel.value);
  }
}

function teardownObserver() {
  if (observer && sentinel.value) observer.unobserve(sentinel.value);
  observer = undefined;
  teardownScrollFallback();
}

// --- Fallback for very old browsers without IntersectionObserver ---
let onScroll;
function setupScrollFallback() {
  onScroll = () => {
    if (loading.value || !next.value) return;
    const nearBottom =
      window.innerHeight + window.scrollY >= document.body.offsetHeight - 1000; // ~1000px from bottom for earlier trigger
    if (nearBottom) loadMore();
  };
  window.addEventListener("scroll", onScroll, { passive: true });
}
function teardownScrollFallback() {
  if (onScroll) window.removeEventListener("scroll", onScroll);
  onScroll = undefined;
}

/** ----------------- Initial auto-loader ----------------- **/
// Auto-load all available data on initial page load
let initialLoaderTimer;
function setupInitialLoader() {
  const checkAndLoad = async () => {
    // Stop if no more data, already loading, or fatal error occurred
    if (!next.value || loading.value || hasFatalError.value) {
      return;
    }

    await loadMore();
    // Check again after a short delay to allow DOM update
    initialLoaderTimer = setTimeout(checkAndLoad, 100);
  };

  // Start checking after first load completes
  initialLoaderTimer = setTimeout(checkAndLoad, 500);
}

onBeforeUnmount(() => {
  if (initialLoaderTimer) clearTimeout(initialLoaderTimer);
});

/** ----------------- Filtering (client-side over loaded data) ----------------- **/
const search = ref("");

/** Group ALL rows into Chapter -> Heading -> Subheading hierarchy and apply search filtering */
const chaptersTree = computed(() => {
  const q = search.value.trim().toLowerCase();
  const chMap = new Map();
  const autoOpenKeys = new Set();

  // Build the full hierarchy from all rows
  for (const r of rows.value) {
    const chapterCode = r.chapterCode;
    const chapterTitle = r.chapterDesc;
    const headingDisplay =
      String(r.chapterCode ?? "") + String(r.headingCode ?? "");
    const headingTitle = r.headingDesc;
    const subCode = r.displayCode || r.fullCode;
    const subTitle = r.itemDesc || r.combinedDesc;

    // Check if this row matches the search at any level
    const chapterMatch =
      !q ||
      String(chapterCode).toLowerCase().includes(q) ||
      String(chapterTitle).toLowerCase().includes(q);
    const headingMatch =
      !q ||
      String(headingDisplay).toLowerCase().includes(q) ||
      String(headingTitle).toLowerCase().includes(q);
    const subMatch =
      !q ||
      String(subCode).toLowerCase().includes(q) ||
      String(subTitle).toLowerCase().includes(q);

    // If searching and nothing matches, skip this row
    if (q && !chapterMatch && !headingMatch && !subMatch) {
      continue;
    }

    // Create or get chapter
    if (!chMap.has(chapterCode)) {
      chMap.set(chapterCode, {
        code: chapterCode,
        title: chapterTitle,
        headings: new Map(),
        highlight: chapterMatch && q,
      });
    }
    const chNode = chMap.get(chapterCode);

    // Create or get heading
    if (!chNode.headings.has(headingDisplay)) {
      chNode.headings.set(headingDisplay, {
        code: headingDisplay,
        title: headingTitle,
        subheadings: [],
        highlight: headingMatch && q,
      });
    }
    const hdNode = chNode.headings.get(headingDisplay);

    // Add subheading
    hdNode.subheadings.push({
      code: subCode,
      title: subTitle,
      highlight: subMatch && q,
    });

    // Auto-expand parents if any level matches and we're searching
    if (q && (chapterMatch || headingMatch || subMatch)) {
      autoOpenKeys.add(keyFor("chapter", chapterCode));
      autoOpenKeys.add(keyFor("heading", `${chapterCode}|${headingDisplay}`));
    }
  }

  // Convert to sorted array
  const out = [];
  for (const ch of Array.from(chMap.values()).sort((a, b) =>
    a.code.localeCompare(b.code),
  )) {
    const hdArray = Array.from(ch.headings.values()).sort((a, b) =>
      a.code.localeCompare(b.code),
    );
    for (const hd of hdArray) {
      hd.subheadings.sort((a, b) => a.code.localeCompare(b.code));
    }
    out.push({
      code: ch.code,
      title: ch.title,
      headings: hdArray,
      highlight: ch.highlight,
    });
  }
  return {
    list: out,
    autoOpen: q ? Array.from(autoOpenKeys) : [],
  };
});

/** Keep your original computed for the template */
const filteredChapters = computed(() => chaptersTree.value.list);

/** ----------------- Expand / collapse ----------------- **/
const openSet = ref(new Set());
const keyFor = (level, id) => `${level}:${id}`;
const isOpen = (level, id) => openSet.value.has(keyFor(level, id));
const toggle = (level, id) => {
  const k = keyFor(level, id);
  const s = new Set(openSet.value);
  s.has(k) ? s.delete(k) : s.add(k);
  openSet.value = s;
};
const hdKey = (chCode, hdCode) => `${chCode}|${hdCode}`;

watch(
  () => chaptersTree.value.autoOpen,
  (autoOpen) => {
    // Only auto-open when a search is active. Avoid resetting openSet on
    // background updates (e.g. lazy load) which would close user-opened rows.
    if (search.value && autoOpen.length) {
      openSet.value = new Set(autoOpen);
    }
  },
  { immediate: true },
);

// When the search is cleared by the user, reset the open set so the UI
// returns to the collapsed default. This is an explicit reaction to user
// intent and won't run during lazy-load updates.
watch(search, (q) => {
  if (!q) openSet.value = new Set();
});

/** ----------------- Misc ----------------- **/

/** Path-based detail links */
</script>
