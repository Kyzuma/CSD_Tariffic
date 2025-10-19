<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">HS Codes</h1>
        <p class="text-slate-500">
          Browse chapters, headings, and subheadings (lazy-loaded).
        </p>
      </div>

      <div class="flex items-center gap-2">
        <div class="relative">
          <input
            v-model.trim="search"
            type="text"
            placeholder="Search code or title…"
            class="w-64 rounded-xl border border-slate-300 px-9 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-brand-400"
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

    <!-- Error banner -->
    <div v-if="errorMsg" class="mb-4 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-rose-700">
      {{ errorMsg }}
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
            <tr class="border-t border-slate-100 hover:bg-slate-50/60">
              <td class="px-2 py-2 align-top">
                <button
                  class="h-7 w-7 grid place-items-center rounded-lg border border-slate-300 hover:bg-slate-100"
                  type="button"
                  @click="toggle('chapter', ch.code)"
                >
                  <span v-if="isOpen('chapter', ch.code)" class="text-xs">−</span>
                  <span v-else class="text-xs">+</span>
                </button>
              </td>
              <td class="px-4 py-3 font-medium text-slate-900 align-top">
                {{ ch.code }}
              </td>
              <td class="px-4 py-3 text-slate-800 align-top">
                {{ ch.title }}
              </td>
              <td class="px-4 py-3 align-top">
                <div class="flex justify-end">
                  <RouterLink
                    :to="toDetail('chapter', ch.code)"
                    class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                  >
                    View / Edit
                  </RouterLink>
                </div>
              </td>
            </tr>

            <!-- HEADINGS -->
            <tr v-if="isOpen('chapter', ch.code)">
              <td></td>
              <td colspan="3" class="px-2 pb-2">
                <table class="w-full text-sm">
                  <tbody>
                    <template v-for="hd in ch.headings" :key="`heading-${ch.code}-${hd.code}`">
                      <tr class="border-t border-slate-100 hover:bg-slate-50/40">
                        <td class="px-2 py-2 w-10">
                          <button
                            class="h-6 w-6 grid place-items-center rounded-lg border border-slate-300 hover:bg-slate-100"
                            type="button"
                            @click="toggle('heading', hdKey(ch.code, hd.code))"
                          >
                            <span v-if="isOpen('heading', hdKey(ch.code, hd.code))" class="text-[10px]">−</span>
                            <span v-else class="text-[10px]">+</span>
                          </button>
                        </td>
                        <td class="px-4 py-2 w-36 font-medium text-slate-900">
                          {{ hd.code }}
                        </td>
                        <td class="px-4 py-2 text-slate-800">
                          {{ hd.title }}
                        </td>
                        <td class="px-4 py-2">
                          <div class="flex justify-end">
                            <RouterLink
                              :to="toDetail('heading', hd.code)"
                              class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                            >
                              View / Edit
                            </RouterLink>
                          </div>
                        </td>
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
                                class="border-t border-slate-100 hover:bg-slate-50/30"
                              >
                                <td class="px-4 py-2 w-36 font-medium text-slate-900">
                                  {{ sh.code }}
                                </td>
                                <td class="px-4 py-2 text-slate-800">
                                  {{ sh.title }}
                                </td>
                                <td class="px-4 py-2">
                                  <div class="flex justify-end">
                                    <RouterLink
                                      :to="toDetail('subheading', sh.code)"
                                      class="rounded-lg border border-slate-300 px-2 py-1 text-xs hover:bg-slate-50"
                                    >
                                      View / Edit
                                    </RouterLink>
                                  </div>
                                </td>
                              </tr>

                              <!-- Loading skeleton under a heading when more data coming -->
                              <tr v-for="n in (loading ? 2 : 0)" :key="`sk-${hd.code}-${n}`" class="border-t border-slate-100">
                                <td class="px-4 py-2">
                                  <div class="h-4 w-24 animate-pulse rounded bg-slate-200"></div>
                                </td>
                                <td class="px-4 py-2">
                                  <div class="h-4 w-64 animate-pulse rounded bg-slate-200"></div>
                                </td>
                                <td class="px-4 py-2">
                                  <div class="h-4 ml-auto w-20 animate-pulse rounded bg-slate-200"></div>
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

          <tr v-if="!filteredChapters.length && !loading && loadedCount === 0">
            <td colspan="4" class="px-4 py-10 text-center text-slate-500">
              No HS codes found for this search.
            </td>
          </tr>
        </tbody>
      </table>

      <!-- Footer: Load more / End of list -->
      <div class="p-4 flex items-center justify-between">
        <button
          v-if="next && !loading"
          @click="loadMore()"
          class="rounded-lg border border-slate-300 px-3 py-1.5 text-sm hover:bg-slate-50"
        >
          Load more
        </button>
        <span v-else-if="!next && loadedCount > 0" class="text-xs text-slate-500">
          End of list
        </span>
        <span class="text-xs text-slate-500">Loaded: {{ loadedCount }}</span>
      </div>

      <!-- Infinite scroll sentinel -->
      <div ref="sentinel" class="h-1"></div>
    </div>
  </section>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { RouterLink } from "vue-router";
import { http, parseHttpError } from "@/lib/http";

/** ----------------- Remote state (cursor) ----------------- **/
const rows = ref([]);     // stream of item rows from backend (hs_code_flat view)
const next = ref(null);   // next cursor (full_code) from backend
const loading = ref(false);
const errorMsg = ref("");

const size = ref(80);     // window size per request

async function fetchWindow(after = null, limit = 80) {
  const params = new URLSearchParams();
  if (after) params.set("after", after);
  if (limit) params.set("size", String(limit));

  try {
    const { data } = await http.get(`/hscodesflat/public/cursor?${params.toString()}`);
    return data; // { items: [...], next: "..." | null }
  } catch (err) {
    errorMsg.value = parseHttpError(err).message;
    throw err;
  }
}

async function loadMore() {
  if (loading.value || (next.value === null && rows.value.length > 0)) return;
  loading.value = true;
  try {
    const data = await fetchWindow(next.value, size.value);
    rows.value = rows.value.concat(data.items || []);
    next.value = data.next ?? null;
  } finally {
    loading.value = false;
  }
}

/** Initial load + infinite scroll */
onMounted(() => {
  loadMore();
  setupObserver();
});
onBeforeUnmount(() => teardownObserver());

/** ----------------- Infinite scroll ----------------- **/
const sentinel = ref(null);
let observer;
function setupObserver() {
  if (!("IntersectionObserver" in window)) return;
  observer = new IntersectionObserver((entries) => {
    for (const e of entries) {
      if (e.isIntersecting && next.value && !loading.value) {
        loadMore();
      }
    }
  }, { root: null, rootMargin: "400px", threshold: 0 });
  if (sentinel.value) observer.observe(sentinel.value);
}
function teardownObserver() {
  if (observer && sentinel.value) observer.unobserve(sentinel.value);
  observer = undefined;
}

/** ----------------- Filtering (client-side over loaded data) ----------------- **/
const search = ref("");

/** Build a filtered list of rows first (code/desc/chapter/heading) */
const filteredRows = computed(() => {
  const q = search.value.trim().toLowerCase();
  if (!q) return rows.value;
  return rows.value.filter((r) => {
    const code = String(r.displayCode || r.fullCode || "").toLowerCase();
    const desc = String(r.itemDesc || r.combinedDesc || "").toLowerCase();
    const ch   = String(r.chapterCode || "").toLowerCase();
    const hd   = String(r.headingCode || "").toLowerCase();
    return code.includes(q) || desc.includes(q) || ch.includes(q) || (ch + hd).includes(q);
  });
});

/** Group filtered rows into Chapter -> Heading -> Subheading (item) */
const chapters = computed(() => {
  // Map structure: chapter_code -> { code, title, headings: Map }
  const chMap = new Map();
  for (const r of filteredRows.value) {
    const chapterCode = r.chapterCode;                // e.g., "01"
    const chapterTitle = r.chapterDesc;               // e.g., "Live animals"
    const headingDisplay = String(r.chapterCode ?? "") + String(r.headingCode ?? ""); // e.g., "0101"
    const headingTitle = r.headingDesc;
    const subCode = r.displayCode || r.fullCode;      // e.g., "0101.90"
    const subTitle = r.itemDesc || r.combinedDesc;

    if (!chMap.has(chapterCode)) {
      chMap.set(chapterCode, { code: chapterCode, title: chapterTitle, headings: new Map() });
    }
    const chNode = chMap.get(chapterCode);

    if (!chNode.headings.has(headingDisplay)) {
      chNode.headings.set(headingDisplay, { code: headingDisplay, title: headingTitle, subheadings: [] });
    }
    const hdNode = chNode.headings.get(headingDisplay);

    hdNode.subheadings.push({ code: subCode, title: subTitle });
  }

  // Convert Maps -> arrays & sort codes ascending
  const out = [];
  for (const ch of Array.from(chMap.values()).sort((a, b) => a.code.localeCompare(b.code))) {
    const hdArray = Array.from(ch.headings.values()).sort((a, b) => a.code.localeCompare(b.code));
    for (const hd of hdArray) {
      hd.subheadings.sort((a, b) => a.code.localeCompare(b.code));
    }
    out.push({ code: ch.code, title: ch.title, headings: hdArray });
  }
  return out;
});

/** Keep your original computed for the template */
const filteredChapters = chapters;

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

/** ----------------- Misc ----------------- **/
const loadedCount = computed(() => rows.value.length);

/** Path-based detail links (same as before) */
const toDetail = (level, code) => {
  const c = encodeURIComponent(String(code));
  if (level === "chapter") return `/hs/chapter/${c}`;
  if (level === "heading") return `/hs/heading/${c}`;
  return `/hs/subheading/${c}`;
};
</script>
