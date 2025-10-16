<template>
  <section class="p-6">
    <!-- Header -->
    <div class="mb-6 flex items-end justify-between gap-4">
      <div>
        <h1 class="text-2xl font-bold text-slate-900">HS Codes</h1>
        <p class="text-slate-500">
          Browse chapters, headings, and subheadings.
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
                    <template
                      v-for="hd in ch.headings"
                      :key="`heading-${ch.code}-${hd.code}`"
                    >
                      <tr
                        class="border-t border-slate-100 hover:bg-slate-50/40"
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

                      <!-- SUBHEADINGS -->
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
                                <td
                                  class="px-4 py-2 w-36 font-medium text-slate-900"
                                >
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

          <tr v-if="!filteredChapters.length">
            <td colspan="4" class="px-4 py-10 text-center text-slate-500">
              No HS codes found for this search.
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { ref, computed } from "vue";
import { RouterLink } from "vue-router";

/** Replace with your backend data */
const chapters = ref([
  {
    code: "01",
    title: "Live animals",
    headings: [
      {
        code: "0101",
        title: "Horses, asses, mules and hinnies; live",
        subheadings: [
          { code: "0101.21", title: "Purebred breeding animals" },
          { code: "0101.29", title: "Other" },
        ],
      },
      {
        code: "0102",
        title: "Bovine animals; live",
        subheadings: [{ code: "0102.10", title: "Purebred breeding animals" }],
      },
    ],
  },
  {
    code: "02",
    title: "Meat and edible meat offal",
    headings: [
      {
        code: "0201",
        title: "Meat of bovine animals, fresh or chilled",
        subheadings: [{ code: "0201.30", title: "Boneless" }],
      },
    ],
  },
]);

/* Expand / collapse state */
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

/* Filtering */
const search = ref("");
const filteredChapters = computed(() => {
  const q = search.value.trim().toLowerCase();
  if (!q) return chapters.value;

  return chapters.value
    .map((ch) => {
      const chMatch = match(ch, q);
      const headings = (ch.headings || [])
        .map((hd) => {
          const hdMatch = match(hd, q);
          const subheadings = (hd.subheadings || []).filter((sh) =>
            match(sh, q),
          );
          if (hdMatch || subheadings.length) return { ...hd, subheadings };
          return null;
        })
        .filter(Boolean);
      if (chMatch || headings.length) return { ...ch, headings };
      return null;
    })
    .filter(Boolean);
});

function match(node, q) {
  return (
    String(node.code).toLowerCase().includes(q) ||
    String(node.title).toLowerCase().includes(q)
  );
}

/* Path-based detail links */
const toDetail = (level, code) => {
  const c = encodeURIComponent(String(code));
  if (level === "chapter") return `/hs/chapter/${c}`;
  if (level === "heading") return `/hs/heading/${c}`;
  return `/hs/subheading/${c}`;
};
</script>
