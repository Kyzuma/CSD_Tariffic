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
        <div class="h-8 w-8 rounded-xl bg-brand-600"></div>
        <span
          class="truncate transition-opacity duration-200"
          :class="
            isExpanded
              ? 'opacity-100'
              : 'opacity-0 pointer-events-none select-none'
          "
        >
          Tarriffic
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
} from "vue";
import { useRoute, RouterLink } from "vue-router";
import router, { SIDEBAR_ICONS } from "@/router";
import { useAuthStore } from "@/stores/auth";

const auth = useAuthStore();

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




