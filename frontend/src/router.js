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
      sidebar: { title: "Overview", icon: "📊", order: 1 },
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
      sidebar: { title: "Trade Term Calculator", icon: "calc", order: 2 },
    },
  },
  {
    path: "/TariffsComparison",
    name: "Bilateral Trade Term Comparison",
    component: () => import("@/components/TariffsComparison.vue"),
    meta: {
      public: true,
      pageTitle: "Agreement Comparison",
      sidebar: { title: "Agreement Comparison", icon: "chart", order: 3 },
    },
  },
  {
    path: "/Tariffs",
    name: "Bilateral Trade Terms",
    component: () => import("@/components/Tariffs.vue"),
    meta: {
      public: true,
      pageTitle: "Bilateral Trade Term Library",
      sidebar: { title: "Trade Term Library", icon: "library", order: 4 },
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
      sidebar: { title: "Type Management", icon: "⚙️", order: 15 },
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
      sidebar: { title: "HS Directory", icon: "🗂️", order: 5 },
    },
  },
  {
    path: "/about",
    name: "About",
    component: () => import("@/components/About.vue"),
    meta: {
      public: true,
      pageTitle: "About TARIFF",
      sidebar: { title: "About TARIFF", icon: "ℹ️", order: 90 },
    },
  },
  {
    path: "/contact",
    name: "Contact",
    component: () => import("@/components/Contact.vue"),
    meta: {
      public: true,
      pageTitle: "Contact",
      sidebar: { title: "Contact", icon: "✉️", order: 91 },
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
