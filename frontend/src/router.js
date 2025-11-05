import { createRouter, createWebHistory } from "vue-router";
import { fetchMe as apiFetchMe, ensureAuth as apiEnsureAuth } from "@/lib/authApi";
import { useAuthStore } from "@/stores/auth";

/** ----------------- Routes ----------------- **/
const routes = [
  {
    path: "/",
    name: "Dashboard",
    component: () => import("@/components/Home.vue"),
    meta: {
      public: true,
      pageTitle: "Overview",
      sidebar: { title: "Overview", icon: "chart-bar", order: 1 },
    },
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/components/Login.vue"),
    meta: { public: true, inmenu: false, layout: "auth" },
  },
  {
    path: "/trade-term-calculation",
    name: "Trade Term Calculator",
    component: () => import("@/components/TariffsCalculation.vue"),
    meta: {
      public: true,
      pageTitle: "Bilateral Trade Term Calculator",
      sidebar: { title: "Trade Term Calculator", icon: "calculator", order: 4 },
    },
  },
  {
    path: "/trade-term-comparison",
    name: "Trade Term Comparison",
    component: () => import("@/components/TariffsComparison.vue"),
    meta: {
      pageTitle: "Bilateral Trade Term Comparison",
      sidebar: { title: "Trade Term Comparison", icon: "scale", order: 5 },
    },
  },
  {
    path: "/trade-terms",
    name: "Trade Terms",
    component: () => import("@/components/Tariffs.vue"),
    meta: {
      public: true,
      pageTitle: "Bilateral Trade Terms",
      sidebar: { title: "Bilateral Trade Terms", icon: "book-open", order: 6 },
    },
  },
  {
    path: "/trade-terms/:id",
    name: "Trade Term Details",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/trade-terms/add",
    name: "Create Trade Term",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { requiredRole: "admin", inmenu: false },
  },
  {
    path: "/DestinationCharges",
    name: "Destination Charges",
    component: () => import("@/components/DestinationCharges.vue"),
    meta: {
      public: true,
      pageTitle: "Destination Charges",
      sidebar: { title: "Destination Charges", icon: "coins", order: 7 },
    },
  },
  {
    path: "/TariffsCalculation",
    redirect: "/trade-term-calculation",
    meta: { inmenu: false, public: true },
  },
  {
    path: "/TariffsComparison",
    redirect: "/trade-term-comparison",
    meta: { inmenu: false, public: true },
  },
  {
    path: "/Tariffs",
    redirect: "/trade-terms",
    meta: { inmenu: false, public: true },
  },
  {
    path: "/Tariffs/add",
    redirect: "/trade-terms/add",
    meta: { inmenu: false, public: true },
  },
  {
    path: "/Tariffs/:id",
    redirect: (to) => ({ path: `/trade-terms/${to.params.id}` }),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/DestinationCharges/:id",
    name: "Destination Charge Details",
    component: () => import("@/components/DestinationChargesDetails.vue"),
    meta: { requiredRole: "admin", inmenu: false, public: true },
  },
  {
    path: "/DestinationCharges/add",
    name: "Create Destination Charge",
    component: () => import("@/components/DestinationChargesDetails.vue"),
    meta: { requiredRole: "admin", inmenu: false, public: true },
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
    meta: {
      requiredRole: "admin",
      pageTitle: "All Users",
      sidebar: { title: "All Users", icon: "users", order: 101 },
    },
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
    path: "/admin/website-settings",
    name: "Website Settings",
    component: () => import("@/components/Admin/AdminTypeManagement.vue"),
    meta: {
      requiredRole: "admin",
      pageTitle: "Website Settings",
      sidebar: { title: "Type Management", icon: "cog", order: 102 },
    },
  },

  // Public HS routes
  {
    path: "/hs",
    name: "HS Codes",
    component: () => import("@/components/HSCodes.vue"),
    meta: {
      public: true,
      pageTitle: "HS Codes",
      sidebar: { title: "HS Codes", icon: "folder-open", order: 3 },
    },
  },
  {
    path: "/about",
    name: "About",
    component: () => import("@/components/About.vue"),
    meta: {
      public: true,
      pageTitle: "About",
      sidebar: { title: "About", icon: "information-circle", order: 2 },
    },
  },

  { path: "/:pathMatch(.*)*", redirect: "/", meta: { inmenu: false } },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

/** ----------------- Auth helpers ----------------- **/

// Use centralized authApi helpers
const fetchMe = apiFetchMe;
const ensureAuth = apiEnsureAuth;

const normalizeRole = (role) => String(role || "").toLowerCase();
const getUserRoles = (claims) =>
  Array.isArray(claims?.["cognito:groups"]) ? claims["cognito:groups"].map(normalizeRole) : [];
const isPublicRoute = (route) => route.meta?.public === true;
const resolveClaims = async () => {
  try {
    const authStore = useAuthStore();
    return await authStore.fetchAndSetMe();
  } catch (error) {
    return ensureAuth();
  }
};

// Role check using Cognito groups (e.g., meta.requiredRole: 'admin')
function hasRequiredRole(claims, to) {
  const required = to.meta?.requiredRole;
  if (!required) return true;

  const requiredRoles = Array.isArray(required) ? required : [required];
  const userRoles = getUserRoles(claims);

  return requiredRoles.map(normalizeRole).some((role) => userRoles.includes(role));
}

/** ----------------- Global guard ----------------- **/
router.beforeEach(async (to) => {
  // attempt a background fetch to keep sessionStorage in sync (non-blocking)
  fetchMe();

  // ✅ Allow all public routes to pass through without authentication
  if (isPublicRoute(to)) {
    return true;
  }

  // Try to use Pinia store if available. Pinia may not be initialized at import
  // time for some build setups, so we lazily attempt to get the store here.
  const claims = await resolveClaims();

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
