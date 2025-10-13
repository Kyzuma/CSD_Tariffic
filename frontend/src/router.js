import { createRouter, createWebHistory } from "vue-router";
import { http } from '@/lib/http'

/** ----------------- Routes ----------------- **/
const routes = [
  {
    path: "/",
    name: "Dashboard",
    component: () => import("@/components/Home.vue"),
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/components/Login.vue"),
    meta: { public: true, inmenu: false, layout: "auth" },
  },
  {
    path: "/TariffsCalculation",
    name: "Tariffs Calculation",
    component: () => import("@/components/TariffsCalculation.vue"),
  },
  {
    path: "/Tariffs",
    name: "Tariffs",
    component: () => import("@/components/Tariffs.vue"),
  },
  {
    path: "/Tariffs/:id",
    name: "Tariffs Details",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { inmenu: false },
  },
  {
    path: "/Tariffs/add",
    name: "Create Tariffs",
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
    meta: { inmenu: false },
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

  // Public HS routes
  {
    path: "/hs",
    name: "HS Codes",
    component: () => import("@/components/HSCodes.vue"),
    meta: { public: true },
  },
  {
    path: "/hs/chapter/:code",
    name: "hs-chapter",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/hs/heading/:code",
    name: "hs-heading",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/hs/subheading/:code",
    name: "hs-subheading",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false, public: true },
  },

  { path: "/:pathMatch(.*)*", redirect: "/", meta: { inmenu: false } },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

/** ----------------- Auth helpers ----------------- **/

// GET /auth/me — returns JWT claims when authenticated
async function fetchMe() {
  const { data } = await http.get("/auth/me"); // cookies sent automatically
  sessionStorage.setItem("me", JSON.stringify(data));
  return data; // claims object
}

// Try /auth/me; if 401, try /auth/refresh once, then re-check /auth/me.
async function ensureAuth() {
  try {
    return await fetchMe();
  } catch (err) {
    if (err && err.response && err.response.status === 401) {
      try {
        await http.post("/auth/refresh", {}); // silent refresh via cookie
        return await fetchMe();
      } catch (e) {
        return null;
      }
    }
    return null;
  }
}

// Role check using Cognito groups (e.g., meta.requiredRole: 'admin')
function hasRequiredRole(claims, to) {
  const needed = to.meta && to.meta.requiredRole;
  if (!needed) return true;
  const groups = (claims && claims["cognito:groups"]) || [];
  return groups.map((g) => (g || "").toLowerCase()).includes(needed.toLowerCase());
}

/** ----------------- Global guard ----------------- **/
router.beforeEach(async (to) => {
  if (to.meta && to.meta.public) return true;

  const claims = await ensureAuth();
  if (!claims) {
    return { path: "/login", query: { redirect: to.fullPath } };
  }

  if (!hasRequiredRole(claims, to)) {
    return { path: "/", query: { denied: "1" } };
  }

  return true;
});

export default router;
