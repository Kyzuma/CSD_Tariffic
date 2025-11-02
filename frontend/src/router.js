import { createRouter, createWebHistory } from "vue-router";
import { http } from "@/lib/http";
import {
  fetchMe as apiFetchMe,
  ensureAuth as apiEnsureAuth,
} from "@/lib/authApi";
import { useAuthStore } from "@/stores/auth";
import { getCurrentInstance } from "vue";

/** ----------------- Routes ----------------- **/
const routes = [
  {
    path: "/",
    name: "Dashboard",
    component: () => import("@/components/Home.vue"),
    meta: {
      public: true,
      pageTitle: "Overview",
      sidebar: { title: "Overview", icon: "home", order: 1 },
    },
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/components/Login.vue"),
    meta: { public: true, inmenu: false, layout: "auth" },
  },
  {
    path: "/TariffsCalculation",
    name: "Bilateral Trade Term Calculation",
    component: () => import("@/components/TariffsCalculation.vue"),
    meta: {
      public: true,
      pageTitle: "Bilateral Trade Term Calculator",
      sidebar: { title: "Trade Term Calculator", icon: "calculator", order: 2 },
    },
  },
  {
    path: "/TariffsComparison",
    name: "Bilateral Trade Term Comparison",
    component: () => import("@/components/TariffsComparison.vue"),
    meta: {
      public: true,
      pageTitle: "Agreement Comparison",
      sidebar: { title: "Agreement Comparison", icon: "compare", order: 4 },
    },
  },
  {
    path: "/Tariffs",
    name: "Bilateral Trade Terms",
    component: () => import("@/components/Tariffs.vue"),
    meta: {
      public: true,
      pageTitle: "Bilateral Trade Term Library",
      sidebar: { title: "Trade Term Library", icon: "library", order: 3 },
    },
  },
  {
    path: "/Tariffs/:id",
    name: "Bilateral Trade Term Details",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/Tariffs/add",
    name: "Create Bilateral Trade Term",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { inmenu: false },
  },
  {
    path: "/DestinationCharges",
    name: "Destination Charges",
    component: () => import("@/components/DestinationCharges.vue"),
    meta: {
      public: true,
      pageTitle: "Destination Charges",
      sidebar: { title: "Destination Charges", icon: "coins", order: 6 },
    },
  },
  {
    path: "/DestinationCharges/:id",
    name: "Destination Charge Details",
    component: () => import("@/components/DestinationChargesDetails.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/DestinationCharges/add",
    name: "Create Destination Charge",
    component: () => import("@/components/DestinationChargesDetails.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/auth/callback",
    name: "auth-callback",
    component: () => import("@/components/AuthCallback.vue"),
    meta: { menu: "none", inmenu: false, public: true, layout: "auth" },
  },
  {
    path: "/Profile",
    name: "Profile",
    component: () => import("@/components/Profile.vue"),
    meta: { inmenu: false, pageTitle: "Profile" },
  },

  // Admin pages
  {
    path: "/admin/users",
    name: "All Users",
    component: () => import("@/components/Admin/AdminUsers.vue"),
    meta: { requiredRole: "admin" },
  },
  {
    path: "/admin/users/:uuid",
    name: "User Detail",
    component: () => import("@/components/Admin/AdminUserDetail.vue"),
    props: true,
    meta: { requiredRole: "admin", inmenu: false },
  },
  {
    path: "/admin/users/add",
    name: "Create User",
    component: () => import("@/components/Admin/AdminUserDetail.vue"),
    meta: { requiredRole: "admin", inmenu: false },
  },
  {
    path: "/admin/types",
    name: "Type Management",
    component: () => import("@/components/Admin/AdminTypeManagement.vue"),
    meta: {
      requiredRole: "admin",
      pageTitle: "Type Management",
      sidebar: { title: "Type Management", icon: "settings", order: 10 },
    },
  },

  // Public HS routes
  {
    path: "/hs",
    name: "HS Codes",
    component: () => import("@/components/HSCodes.vue"),
    meta: {
      public: true,
      pageTitle: "HS Directory",
      sidebar: { title: "HS Directory", icon: "globe", order: 5 },
    },
  },
  {
    path: "/about",
    name: "About",
    component: () => import("@/components/About.vue"),
    meta: {
      public: true,
      pageTitle: "About TARIFF",
      sidebar: { title: "About TARIFF", icon: "info", order: 90 },
    },
  },
  {
    path: "/contact",
    name: "Contact",
    component: () => import("@/components/Contact.vue"),
    meta: {
      public: true,
      pageTitle: "Contact",
      sidebar: { title: "Contact", icon: "chat", order: 91 },
    },
  },
  // {
  //   path: "/hs/chapter/:code",
  //   name: "hs-chapter",
  //   component: () => import("@/components/HsDetail.vue"),
  //   meta: { inmenu: false, public: true },
  // },
  // {
  //   path: "/hs/heading/:code",
  //   name: "hs-heading",
  //   component: () => import("@/components/HsDetail.vue"),
  //   meta: { inmenu: false, public: true },
  // },
  // {
  //   path: "/hs/subheading/:code",
  //   name: "hs-subheading",
  //   component: () => import("@/components/HsDetail.vue"),
  //   meta: { inmenu: false, public: true },
  // },

  { path: "/:pathMatch(.*)*", redirect: "/", meta: { inmenu: false } },
];

export const SIDEBAR_ICONS = Object.freeze({
  home: [
    { type: "path", d: "M2.25 12l9.154-8.7a.75.75 0 011.192 0L21.75 12", strokeWidth: 1.5 },
    {
      type: "path",
      d: "M4.5 9.75v10.5c0 .414.336.75.75.75H9.75v-5.25c0-.414.336-.75.75-.75h3c.414 0 .75.336.75.75v5.25h4.5c.414 0 .75-.336.75-.75V9.75",
      strokeWidth: 1.5,
    },
  ],
  calculator: [
    { type: "path", d: "M7.5 4.5h9a1.5 1.5 0 011.5 1.5v12a1.5 1.5 0 01-1.5 1.5h-9a1.5 1.5 0 01-1.5-1.5v-12A1.5 1.5 0 017.5 4.5z", strokeWidth: 1.5 },
    { type: "path", d: "M9.75 8.25h5.25", strokeWidth: 1.5 },
    { type: "path", d: "M9.75 12h5.25", strokeWidth: 1.5 },
    { type: "path", d: "M9.75 15.75h5.25", strokeWidth: 1.5 },
  ],
  library: [
    { type: "path", d: "M6.75 5.25h4.5A2.25 2.25 0 0113.5 7.5v12a2.25 2.25 0 00-2.25-2.25h-4.5A2.25 2.25 0 016 19.5V7.5a2.25 2.25 0 01.75-2.25z", strokeWidth: 1.5 },
    { type: "path", d: "M17.25 5.25h-4.5A2.25 2.25 0 0010.5 7.5v12a2.25 2.25 0 012.25-2.25h4.5A2.25 2.25 0 0019.5 19.5V7.5a2.25 2.25 0 00-2.25-2.25z", strokeWidth: 1.5 },
    { type: "path", d: "M10.5 9.75h-4.5", strokeWidth: 1.5 },
    { type: "path", d: "M19.5 9.75h-4.5", strokeWidth: 1.5 },
  ],
  compare: [
    { type: "path", d: "M6 5.25h12", strokeWidth: 1.5 },
    { type: "path", d: "M6 5.25v12.75", strokeWidth: 1.5 },
    { type: "path", d: "M5.25 19.5h13.5", strokeWidth: 1.5 },
    { type: "path", d: "M8.25 19.5v-6.75", strokeWidth: 1.5 },
    { type: "path", d: "M12 19.5V8.25", strokeWidth: 1.5 },
    { type: "path", d: "M15.75 19.5v-4.5", strokeWidth: 1.5 },
  ],
  settings: [
    { type: "path", d: "M5.25 7.5h13.5", strokeWidth: 1.5 },
    { type: "circle", cx: "9.75", cy: "7.5", r: "1.5", fill: "currentColor", strokeWidth: 0 },
    { type: "path", d: "M5.25 12h13.5", strokeWidth: 1.5 },
    { type: "circle", cx: "14.25", cy: "12", r: "1.5", fill: "currentColor", strokeWidth: 0 },
    { type: "path", d: "M5.25 16.5h13.5", strokeWidth: 1.5 },
    { type: "circle", cx: "10.5", cy: "16.5", r: "1.5", fill: "currentColor", strokeWidth: 0 },
  ],
  globe: [
    { type: "path", d: "M12 20.25c4.556 0 8.25-3.694 8.25-8.25s-3.694-8.25-8.25-8.25S3.75 7.444 3.75 12s3.694 8.25 8.25 8.25z", strokeWidth: 1.5 },
    { type: "path", d: "M12 20.25c2.485 0 4.5-3.694 4.5-8.25s-2.015-8.25-4.5-8.25-4.5 3.694-4.5 8.25 2.015 8.25 4.5 8.25z", strokeWidth: 1.5 },
    { type: "path", d: "M3.75 12h16.5", strokeWidth: 1.5 },
  ],
  info: [
    { type: "path", d: "M12 20.25c4.556 0 8.25-3.694 8.25-8.25s-3.694-8.25-8.25-8.25-8.25 3.694-8.25 8.25 3.694 8.25 8.25 8.25z", strokeWidth: 1.5 },
    { type: "path", d: "M12 10.5v6", strokeWidth: 1.5 },
    { type: "circle", cx: "12", cy: "7.5", r: "0.75", fill: "currentColor", strokeWidth: 0 },
  ],
  chat: [
    { type: "path", d: "M5.25 5.25A1.5 1.5 0 016.75 3.75h10.5a1.5 1.5 0 011.5 1.5v7.5a1.5 1.5 0 01-1.5 1.5H9l-3.75 3V5.25z", strokeWidth: 1.5 },
    { type: "path", d: "M8.25 8.25h7.5", strokeWidth: 1.5 },
    { type: "path", d: "M8.25 11.25h5.25", strokeWidth: 1.5 },
  ],
  coins: [
    { type: "path", d: "M7.5 6.75a4.5 4.5 0 019 0 4.5 4.5 0 01-9 0z", strokeWidth: 1.5 },
    { type: "path", d: "M5.25 11.25a4.5 4.5 0 019 0 4.5 4.5 0 01-9 0z", strokeWidth: 1.5 },
    { type: "path", d: "M12 11.25V6.75", strokeWidth: 1.5 },
    { type: "path", d: "M9.75 13.5a4.5 4.5 0 019 0 4.5 4.5 0 01-9 0z", strokeWidth: 1.5 },
  ],
  bullet: [{ type: "circle", cx: "12", cy: "12", r: "1.8", fill: "currentColor", strokeWidth: 0 }],
  default: [{ type: "path", d: "M5 6h14M5 12h14M5 18h14", strokeWidth: 1.5 }],
});

const router = createRouter({
  history: createWebHistory(),
  routes,
});

/** ----------------- Auth helpers ----------------- **/

// Use centralized authApi helpers
const fetchMe = apiFetchMe;
const ensureAuth = apiEnsureAuth;

// Role check using Cognito groups (e.g., meta.requiredRole: 'admin')
function hasRequiredRole(claims, to) {
  const needed = to.meta && to.meta.requiredRole;
  if (!needed) return true;
  const groups = (claims && claims["cognito:groups"]) || [];
  return groups
    .map((g) => (g || "").toLowerCase())
    .includes(needed.toLowerCase());
}

/** ----------------- Global guard ----------------- **/
router.beforeEach(async (to) => {
  // attempt a background fetch to keep sessionStorage in sync (non-blocking)
  fetchMe();

  // ✅ Allow all public routes to pass through without authentication
  if (to.meta?.public === true) {
    return true;
  }

  // Try to use Pinia store if available. Pinia may not be initialized at import
  // time for some build setups, so we lazily attempt to get the store here.
  let claims = null;
  try {
    // prefer the store's fetchAndSetMe so the store's sessionStorage sync runs
    const authStore = useAuthStore();
    claims = await authStore.fetchAndSetMe();
  } catch (e) {
    // If useAuthStore fails (Pinia not ready), fallback to the API helper
    claims = await apiEnsureAuth();
  }

  if (!claims) {
    // Not logged in → redirect to login page, preserve intended route
    return { path: "/login", query: { redirect: to.fullPath } };
  }

  // Check authorization (role)
  if (!hasRequiredRole(claims, to)) {
    // Logged in but missing permission → redirect to home
    return { path: "/", query: { denied: "1" } };
  }

  // Otherwise allow navigation
  return true;
});

export default router;
