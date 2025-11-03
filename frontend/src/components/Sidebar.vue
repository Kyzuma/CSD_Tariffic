<template>
  <aside
    class="fixed top-0 left-0 z-50 bg-white border-r border-slate-200 transition-transform duration-300 ease-out flex flex-col h-screen overflow-hidden lg:sticky"
    :class="[
      isExpanded ? 'w-64' : 'w-20',
      isMobileOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0',
    ]"
    @mouseenter="!isMobile && setIsHovered(true)"
    @mouseleave="!isMobile && setIsHovered(false)"
  >
    <!-- Header -->
    <div
      class="flex items-center justify-between gap-2 p-4 border-b border-slate-100 shrink-0"
    >
      <div class="flex items-center gap-2 font-semibold">
        <div class="grid place-items-center w-10 h-10 rounded-xl bg-brand-500 text-white shrink-0">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
            <path stroke-linecap="round" stroke-linejoin="round" d="M13 10V3L4 14h7v7l9-11h-7z" />
          </svg>
        </div>
        <span
          class="truncate transition-opacity duration-200"
          :class="
            isExpanded
              ? 'opacity-100'
              : 'opacity-0 pointer-events-none select-none'
          "
        >
          Tariff Tubbies
        </span>
      </div>

      <!-- Mobile close -->
      <button
        class="lg:hidden z-50 p-2 rounded-lg hover:bg-brand-50 text-slate-600 hover:text-brand-700 transition-colors"
        @click="closeMobile"
      >
        <span class="sr-only">Close</span>
        <svg
          xmlns="http://www.w3.org/2000/svg"
          class="h-5 w-5"
          fill="none"
          viewBox="0 0 24 24"
          stroke="currentColor"
          stroke-width="2"
        >
          <path
            stroke-linecap="round"
            stroke-linejoin="round"
            d="M6 18L18 6M6 6l12 12"
          />
        </svg>
      </button>
    </div>

    <!-- Menu -->
    <nav class="flex-1 overflow-y-auto py-2">
      <ul class="space-y-1 px-2">
        <li v-for="item in menuItems" :key="item.title">
          <!-- Top-level: simple link -->
          <RouterLink
            v-if="!hasChildren(item)"
            :to="item.to"
            class="group relative flex items-center gap-3 rounded-xl px-3 py-2 transition-colors"
            :class="
              linkActive(item)
                ? 'bg-brand-100 text-brand-800'
                : 'text-slate-700 hover:bg-brand-50 hover:text-brand-700'
            "
            @click="handleLinkClick(item)"
          >
            <!-- Active accent -->
            <span
              v-if="linkActive(item)"
              class="absolute left-0 top-1/2 -translate-y-1/2 h-6 w-1 rounded-r bg-brand-600"
            />
            <!-- Icon chip -->
            <span
              class="grid place-items-center w-8 h-8 rounded-lg transition-colors shrink-0 bg-brand-50 group-hover:bg-brand-100"
              :class="linkActive(item) ? 'bg-brand-200' : ''"
            >
              <svg
                class="h-5 w-5 text-inherit"
                viewBox="0 0 24 24"
                fill="none"
                aria-hidden="true"
              >
                <template
                  v-for="(segment, idx) in iconSegments(item.icon)"
                  :key="`link-icon-${item.title}-${idx}`"
                >
                  <path
                    v-if="segment.type === 'path'"
                    :d="segment.d"
                    :stroke-width="segment.strokeWidth ?? 1.5"
                    :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                    :fill="segment.fill ?? 'none'"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <circle
                    v-else-if="segment.type === 'circle'"
                    :cx="segment.cx"
                    :cy="segment.cy"
                    :r="segment.r"
                    :stroke-width="segment.strokeWidth ?? 1.5"
                    :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                    :fill="segment.fill ?? 'none'"
                  />
                </template>
              </svg>
            </span>

            <span
              class="truncate transition-opacity duration-200"
              :class="
                isExpanded
                  ? 'opacity-100'
                  : 'opacity-0 pointer-events-none select-none'
              "
            >
              {{ item.title }}
            </span>
          </RouterLink>

          <!-- Top-level: collapsible parent -->
          <button
            v-else
            class="relative w-full group flex items-center gap-3 rounded-xl px-3 py-2 transition-colors"
            :class="
              openSubmenu === item.title
                ? 'bg-brand-100 text-brand-800'
                : 'text-slate-700 hover:bg-brand-50 hover:text-brand-700'
            "
            @click="toggleSubmenu(item.title)"
          >
            <span
              v-if="openSubmenu === item.title"
              class="absolute left-0 top-1/2 -translate-y-1/2 h-6 w-1 rounded-r bg-brand-600"
            />
            <span
              class="grid place-items-center w-8 h-8 rounded-lg transition-colors shrink-0 bg-brand-50 group-hover:bg-brand-100"
              :class="openSubmenu === item.title ? 'bg-brand-200' : ''"
            >
              <svg
                class="h-5 w-5 text-inherit"
                viewBox="0 0 24 24"
                fill="none"
                aria-hidden="true"
              >
                <template
                  v-for="(segment, idx) in iconSegments(item.icon)"
                  :key="`group-icon-${item.title}-${idx}`"
                >
                  <path
                    v-if="segment.type === 'path'"
                    :d="segment.d"
                    :stroke-width="segment.strokeWidth ?? 1.5"
                    :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                    :fill="segment.fill ?? 'none'"
                    stroke-linecap="round"
                    stroke-linejoin="round"
                  />
                  <circle
                    v-else-if="segment.type === 'circle'"
                    :cx="segment.cx"
                    :cy="segment.cy"
                    :r="segment.r"
                    :stroke-width="segment.strokeWidth ?? 1.5"
                    :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                    :fill="segment.fill ?? 'none'"
                  />
                </template>
              </svg>
              <component :is="getIcon(item.icon)" class="w-5 h-5" />
            </span>

            <span
              class="flex-1 text-left truncate transition-opacity duration-200"
              :class="
                isExpanded
                  ? 'opacity-100'
                  : 'opacity-0 pointer-events-none select-none'
              "
            >
              {{ item.title }}
            </span>

            <span
              v-show="isExpanded"
              class="transition-transform text-slate-400 group-hover:text-brand-700"
              :class="openSubmenu === item.title ? 'rotate-90' : ''"
            >
              <svg
                class="h-4 w-4 text-inherit"
                viewBox="0 0 20 20"
                fill="none"
                aria-hidden="true"
              >
                <path
                  d="M7.5 5.5l5 4.5-5 4.5"
                  stroke="currentColor"
                  stroke-width="1.5"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                />
              </svg>
            </span>
          </button>

          <!-- Children -->
          <transition name="fade" mode="out-in">
            <ul
              v-if="hasChildren(item)"
              v-show="isExpanded && openSubmenu === item.title"
              class="mt-1 ml-2 space-y-1"
            >
              <li v-for="(c, i) in item.children" :key="c.title + i">
                <RouterLink
                  :to="c.to"
                  class="group relative flex items-center gap-3 rounded-lg px-3 py-2 text-sm transition-colors"
                  :class="
                    linkActive(c)
                      ? 'bg-brand-100 text-brand-800'
                      : 'text-slate-600 hover:bg-brand-50 hover:text-brand-700'
                  "
                  @click="handleLinkClick(c)"
                >
                  <span
                    class="grid place-items-center w-6 h-6 rounded transition-colors bg-brand-50 group-hover:bg-brand-100"
                    :class="linkActive(c) ? 'bg-brand-200' : ''"
                  >
                    <svg
                      class="h-3.5 w-3.5 text-inherit"
                      viewBox="0 0 24 24"
                      fill="none"
                      aria-hidden="true"
                    >
                      <template
                        v-for="(segment, idx) in iconSegments('bullet')"
                        :key="`child-icon-${c.title}-${idx}`"
                      >
                        <path
                          v-if="segment.type === 'path'"
                          :d="segment.d"
                          :stroke-width="segment.strokeWidth ?? 1.5"
                          :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                          :fill="segment.fill ?? 'none'"
                          stroke-linecap="round"
                          stroke-linejoin="round"
                        />
                        <circle
                          v-else-if="segment.type === 'circle'"
                          :cx="segment.cx"
                          :cy="segment.cy"
                          :r="segment.r"
                          :stroke-width="segment.strokeWidth ?? 1.5"
                          :stroke="segment.stroke ?? (segment.fill ? 'none' : 'currentColor')"
                          :fill="segment.fill ?? 'none'"
                        />
                      </template>
                    </svg>
                  </span>
                  <span class="truncate">{{ c.title }}</span>

                  <span
                    v-if="linkActive(c)"
                    class="absolute left-0 top-1/2 -translate-y-1/2 h-4 w-1 rounded-r bg-brand-600"
                  />
                </RouterLink>
              </li>
            </ul>
          </transition>
        </li>
      </ul>
    </nav>

    <!-- Footer -->
    <!-- isaac removed this footer -->
    <!-- <div class="p-3 border-t border-slate-100">
    <div class="p-3 border-t border-slate-100 shrink-0">
      <div
        class="text-xs text-slate-400 truncate transition-opacity"
        :class="isExpanded ? 'opacity-100' : 'opacity-0 pointer-events-none select-none'"
      >
        v1.0.0
      </div>
    </div> -->
  </aside>
</template>

<script setup>
import {
  ref,
  computed,
  onMounted,
  onUnmounted,
  provide,
  inject,
  watch,
  h,
} from "vue";
import { useRoute, RouterLink } from "vue-router";
import router, { SIDEBAR_ICONS } from "@/router";
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();

// Icon components map
const icons = {
  "chart-bar": () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M3 13.125C3 12.504 3.504 12 4.125 12h2.25c.621 0 1.125.504 1.125 1.125v6.75C7.5 20.496 6.996 21 6.375 21h-2.25A1.125 1.125 0 0 1 3 19.875v-6.75ZM9.75 8.625c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125v11.25c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 0 1-1.125-1.125V8.625ZM16.5 4.125c0-.621.504-1.125 1.125-1.125h2.25C20.496 3 21 3.504 21 4.125v15.75c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 0 1-1.125-1.125V4.125Z",
      }),
    ]),
  calculator: () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M15.75 15.75V18m-7.5-6.75h.008v.008H8.25v-.008Zm0 2.25h.008v.008H8.25V13.5Zm0 2.25h.008v.008H8.25v-.008Zm0 2.25h.008v.008H8.25V18Zm2.498-6.75h.007v.008h-.007v-.008Zm0 2.25h.007v.008h-.007V13.5Zm0 2.25h.007v.008h-.007v-.008Zm0 2.25h.007v.008h-.007V18Zm2.504-6.75h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V13.5Zm0 2.25h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V18Zm2.498-6.75h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V13.5ZM8.25 6h7.5v2.25h-7.5V6ZM12 2.25c-5.385 0-9.75 4.365-9.75 9.75s4.365 9.75 9.75 9.75 9.75-4.365 9.75-9.75S17.385 2.25 12 2.25ZM12 8.25a.75.75 0 0 1 .75.75v3.75a.75.75 0 0 1-1.5 0V9a.75.75 0 0 1 .75-.75Z",
      }),
    ]),
  scale: () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M12 3v17.25m0 0c-1.472 0-2.882.265-4.185.75M12 20.25c1.472 0 2.882.265 4.185.75M18.75 4.97A48.416 48.416 0 0 0 12 4.5c-2.291 0-4.545.16-6.75.47m13.5 0c1.01.143 2.01.317 3 .52m-3-.52l2.62 10.726c.122.499-.106 1.028-.589 1.202a5.988 5.988 0 0 1-2.031.352 5.988 5.988 0 0 1-2.031-.352c-.483-.174-.711-.703-.589-1.202L18.75 4.971Zm-16.5.52c.99-.203 1.99-.377 3-.52m0 0l2.62 10.726c.122.499-.106 1.028-.589 1.202a5.989 5.989 0 0 1-2.031.352 5.989 5.989 0 0 1-2.031-.352c-.483-.174-.711-.703-.589-1.202L5.25 4.971Z",
      }),
    ]),
  "book-open": () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M12 6.042A8.967 8.967 0 0 0 6 3.75c-1.052 0-2.062.18-3 .512v14.25A8.987 8.987 0 0 1 6 18c2.305 0 4.408.867 6 2.292m0-14.25a8.966 8.966 0 0 1 6-2.292c1.052 0 2.062.18 3 .512v14.25A8.987 8.987 0 0 0 18 18a8.967 8.967 0 0 0-6 2.292m0-14.25v14.25",
      }),
    ]),
  cog: () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M9.594 3.94c.09-.542.56-.94 1.11-.94h2.593c.55 0 1.02.398 1.11.94l.213 1.281c.063.374.313.686.645.87.074.04.147.083.22.127.325.196.72.257 1.075.124l1.217-.456a1.125 1.125 0 0 1 1.37.49l1.296 2.247a1.125 1.125 0 0 1-.26 1.431l-1.003.827c-.293.241-.438.613-.43.992a7.723 7.723 0 0 1 0 .255c-.008.378.137.75.43.991l1.004.827c.424.35.534.955.26 1.43l-1.298 2.247a1.125 1.125 0 0 1-1.369.491l-1.217-.456c-.355-.133-.75-.072-1.076.124a6.47 6.47 0 0 1-.22.128c-.331.183-.581.495-.644.869l-.213 1.281c-.09.543-.56.94-1.11.94h-2.594c-.55 0-1.019-.398-1.11-.94l-.213-1.281c-.062-.374-.312-.686-.644-.87a6.52 6.52 0 0 1-.22-.127c-.325-.196-.72-.257-1.076-.124l-1.217.456a1.125 1.125 0 0 1-1.369-.49l-1.297-2.247a1.125 1.125 0 0 1 .26-1.431l1.004-.827c.292-.24.437-.613.43-.991a6.932 6.932 0 0 1 0-.255c.007-.38-.138-.751-.43-.992l-1.004-.827a1.125 1.125 0 0 1-.26-1.43l1.297-2.247a1.125 1.125 0 0 1 1.37-.491l1.216.456c.356.133.751.072 1.076-.124.072-.044.146-.086.22-.128.332-.183.582-.495.644-.869l.214-1.28Z",
      }),
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0Z",
      }),
    ]),
  "folder-open": () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M3.75 9.776c.112-.017.227-.026.344-.026h15.812c.117 0 .232.009.344.026m-16.5 0a2.25 2.25 0 0 0-1.883 2.542l.857 6a2.25 2.25 0 0 0 2.227 1.932H19.05a2.25 2.25 0 0 0 2.227-1.932l.857-6a2.25 2.25 0 0 0-1.883-2.542m-16.5 0V6A2.25 2.25 0 0 1 6 3.75h3.879a1.5 1.5 0 0 1 1.06.44l2.122 2.12a1.5 1.5 0 0 0 1.06.44H18A2.25 2.25 0 0 1 20.25 9v.776",
      }),
    ]),
  "information-circle": () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "m11.25 11.25.041-.02a.75.75 0 0 1 1.063.852l-.708 2.836a.75.75 0 0 0 1.063.853l.041-.021M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Zm-9-3.75h.008v.008H12V8.25Z",
      }),
    ]),
  mail: () =>
    h("svg", {
      xmlns: "http://www.w3.org/2000/svg",
      fill: "none",
      viewBox: "0 0 24 24",
      "stroke-width": "2",
      stroke: "currentColor",
    }, [
      h("path", {
        "stroke-linecap": "round",
        "stroke-linejoin": "round",
        d: "M21.75 6.75v10.5a2.25 2.25 0 0 1-2.25 2.25h-15a2.25 2.25 0 0 1-2.25-2.25V6.75m19.5 0A2.25 2.25 0 0 0 19.5 4.5h-15a2.25 2.25 0 0 0-2.25 2.25m19.5 0v.243a2.25 2.25 0 0 1-1.07 1.916l-7.5 4.615a2.25 2.25 0 0 1-2.36 0L3.32 8.91a2.25 2.25 0 0 1-1.07-1.916V6.75",
      }),
    ]),
};

// Function to get icon component
const getIcon = (iconName) => {
  return icons[iconName] || icons["chart-bar"]; // fallback to chart-bar
};

const emit = defineEmits(["close-mobile"]);

/* ========= Composable ========= */
const SidebarSymbol = Symbol("SidebarContext");

const iconSegments = (name) => SIDEBAR_ICONS[name] ?? SIDEBAR_ICONS.default;

function toMenu(node) {
  const meta = node.meta || {};
  const s = meta.sidebar || {};

  if (
    meta.inmenu === false ||
    s.hidden === true ||
    node.redirect ||
    node.path.includes(":") ||
    node.path.includes("*")
  ) {
    return null;
  }

  const title = s.title || node.name || node.path;
  const to = node.name ? { name: String(node.name) } : { path: node.path };

  return {
    title: String(title),
    icon: s.icon,
    order: s.order ?? 100,
    to,
  };
}

function buildMenuFromRoutes() {
  const all = router.getRoutes();
  const me = auth.me;
  const groups = Array.isArray(me?.["cognito:groups"])
    ? me["cognito:groups"]
    : [];

  const hasAccess = (meta) => {
    const required = meta?.requiredRole;
    if (!required || (Array.isArray(required) && required.length === 0))
      return true;
    const needed = Array.isArray(required) ? required : [required];
    return needed.some((r) => groups.includes(r));
  };

  const items = all
    .filter((r) => hasAccess(r.meta))
    .map((r) => toMenu(r))
    .filter(Boolean)
    .sort((a, b) => (a.order ?? 100) - (b.order ?? 100));

  return items;
}

function useSidebarProvider() {
  const isExpandedRaw = ref(true);
  const isMobileOpen = ref(false);
  const isMobile = ref(false);
  const isHovered = ref(false);
  const activeItem = ref(null);
  const openSubmenu = ref(null);

  const route = useRoute();

  const handleResize = () => {
    const w = typeof window !== "undefined" ? window.innerWidth : 1024;
    const mobile = w < 1024;
    isMobile.value = mobile;
    if (!mobile) isMobileOpen.value = false;
  };

  onMounted(() => {
    handleResize();
    window.addEventListener("resize", handleResize);
    activeItem.value = route.name || route.path;
    const parent = menuItems.value.find((p) =>
      (p.children || []).some(
        (c) => c.to?.name === route.name || c.to?.path === route.path,
      ),
    );
    if (parent) openSubmenu.value = parent.title;

    // nothing else to do on mount; menuItems depends on auth.me reactively
  });

  onUnmounted(() => {
    window.removeEventListener("resize", handleResize);
  });

  const toggleSidebar = () => {
    if (isMobile.value) {
      isMobileOpen.value = !isMobileOpen.value;
    } else {
      isExpandedRaw.value = !isExpandedRaw.value;
    }
  };

  const toggleMobileSidebar = () => {
    isMobileOpen.value = !isMobileOpen.value;
  };

  const setIsHovered = (v) => {
    isHovered.value = v;
  };

  const setActiveItem = (item) => {
    activeItem.value = item;
  };

  const toggleSubmenu = (title) => {
    openSubmenu.value = openSubmenu.value === title ? null : title;
  };

  const isExpanded = computed(() =>
    isMobile.value ? true : isExpandedRaw.value,
  );
  const menuItems = computed(() => {
    // depend on reactive auth.me so it recomputes when auth changes
    const currentMe = auth.me;
    return buildMenuFromRoutes();
  });

  const context = {
    isExpanded,
    isMobileOpen,
    isMobile,
    isHovered,
    activeItem,
    openSubmenu,
    menuItems,
    toggleSidebar,
    toggleMobileSidebar,
    setIsHovered,
    setActiveItem,
    toggleSubmenu,
  };

  provide(SidebarSymbol, context);
  return context;
}

function useSidebar() {
  const ctx = inject(SidebarSymbol, null);
  if (!ctx) throw new Error("No Sidebar provider found");
  return ctx;
}

/* ========= Component logic ========= */
let api = inject(SidebarSymbol, null);
if (!api) api = useSidebarProvider();

const {
  isExpanded,
  isMobileOpen,
  isMobile,
  toggleSidebar,
  toggleMobileSidebar,
  setIsHovered,
  openSubmenu,
  toggleSubmenu,
  activeItem,
  setActiveItem,
  menuItems,
} = api;

const route = useRoute();

const hasChildren = (item) =>
  Array.isArray(item?.children) && item.children.length > 0;
const getName = (item) => item?.to?.name ?? item?.to?.path ?? item.title;
const linkActive = (item) => {
  const name = getName(item);
  return route.name === name || activeItem.value === name;
};

const handleLinkClick = (item) => {
  setActiveItem(getName(item));
  // Close mobile menu when link is clicked
  if (isMobile.value) {
    closeMobile();
  }
};

const closeMobile = () => {
  if (isMobile.value && isMobileOpen.value) {
    toggleMobileSidebar();
    emit("close-mobile");
  }
};

onMounted(() => {
  const open = menuItems.value.find(
    (p) => hasChildren(p) && p.children.some((c) => c?.to?.name === route.name),
  );
  if (open) toggleSubmenu(open.title);
});

defineExpose({
  toggleSidebar,
  toggleMobileSidebar,
  isExpanded,
});
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>




