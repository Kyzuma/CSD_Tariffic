import { createRouter, createWebHistory } from "vue-router";
import {
  fetchMe as apiFetchMe,
  ensureAuth as apiEnsureAuth,
} from "@/lib/authApi";
import { useAuthStore } from "@/stores/auth";
import { h } from "vue";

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
    path: "/TariffsCalculation",
    name: "Tariffs Calculation",
    component: () => import("@/components/TariffsCalculation.vue"),
    meta: {
      public: true,
      pageTitle: "Tariff Calculator",
      sidebar: { title: "Tariff Calculator", icon: "calculator", order: 2 },
    },
  },
  {
    path: "/TariffsComparison",
    name: "Tariffs Comparison",
    component: () => import("@/components/TariffsComparison.vue"),
    meta: {
      public: true,
      pageTitle: "Agreement Comparison",
      sidebar: { title: "Agreement Comparison", icon: "scale", order: 3 },
    },
  },
  {
    path: "/Tariffs",
    name: "Tariffs",
    component: () => import("@/components/Tariffs.vue"),
    meta: {
      public: true,
      pageTitle: "Tariff Library",
      sidebar: { title: "Tariff Library", icon: "book-open", order: 4 },
    },
  },
  {
    path: "/Tariffs/:id",
    name: "Tariffs Details",
    component: () => import("@/components/TariffsDetails.vue"),
    meta: { inmenu: false, public: true },
  },
  {
    path: "/Tariffs/add",
    name: "Create Tariffs",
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
      sidebar: { title: "Destination Charges", icon: "coins", order: 6 },
    },
  },
  {
    path: "/DestinationCharges/:id",
    name: "Destination Charge Details",
    component: () => import("@/components/DestinationChargesDetails.vue"),
    meta: { requiredRole: "admin",inmenu: false, public: true },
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
      sidebar: { title: "All Users", icon: "users", order: 14 },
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
    path: "/admin/types",
    name: "Type Management",
    component: () => import("@/components/Admin/AdminTypeManagement.vue"),
    meta: {
      requiredRole: "admin",
      pageTitle: "Type Management",
      sidebar: { title: "Type Management", icon: "cog", order: 15 },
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
      sidebar: { title: "HS Directory", icon: "folder-open", order: 5 },
    },
  },
  {
    path: "/about",
    name: "About",
    component: () => import("@/components/About.vue"),
    meta: {
      public: true,
      pageTitle: "About TARIFF",
      sidebar: { title: "About TARIFF", icon: "information-circle", order: 90 },
    },
  },
  {
    path: "/contact",
    name: "Contact",
    component: () => import("@/components/Contact.vue"),
    meta: {
      public: true,
      pageTitle: "Contact",
      sidebar: { title: "Contact", icon: "mail", order: 91 },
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
  "chart-bar": () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M3 13.125C3 12.504 3.504 12 4.125 12h2.25c.621 0 1.125.504 1.125 1.125v6.75C7.5 20.496 6.996 21 6.375 21h-2.25A1.125 1.125 0 0 1 3 19.875v-6.75ZM9.75 8.625c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125v11.25c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 0 1-1.125-1.125V8.625ZM16.5 4.125c0-.621.504-1.125 1.125-1.125h2.25C20.496 3 21 3.504 21 4.125v15.75c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 0 1-1.125-1.125V4.125Z",
        }),
      ]
    ),
  calculator: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M15.75 15.75V18m-7.5-6.75h.008v.008H8.25v-.008Zm0 2.25h.008v.008H8.25V13.5Zm0 2.25h.008v.008H8.25v-.008Zm0 2.25h.008v.008H8.25V18Zm2.498-6.75h.007v.008h-.007v-.008Zm0 2.25h.007v.008h-.007V13.5Zm0 2.25h.007v.008h-.007v-.008Zm0 2.25h.007v.008h-.007V18Zm2.504-6.75h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V13.5Zm0 2.25h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V18Zm2.498-6.75h.008v.008h-.008v-.008Zm0 2.25h.008v.008h-.008V13.5ZM8.25 6h7.5v2.25h-7.5V6ZM12 2.25c-5.385 0-9.75 4.365-9.75 9.75s4.365 9.75 9.75 9.75 9.75-4.365 9.75-9.75S17.385 2.25 12 2.25ZM12 8.25a.75.75 0 0 1 .75.75v3.75a.75.75 0 0 1-1.5 0V9a.75.75 0 0 1 .75-.75Z",
        }),
      ]
    ),
  scale: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M12 3v17.25m0 0c-1.472 0-2.882.265-4.185.75M12 20.25c1.472 0 2.882.265 4.185.75M18.75 4.97A48.416 48.416 0 0 0 12 4.5c-2.291 0-4.545.16-6.75.47m13.5 0c1.01.143 2.01.317 3 .52m-3-.52l2.62 10.726c.122.499-.106 1.028-.589 1.202a5.988 5.988 0 0 1-2.031.352 5.988 5.988 0 0 1-2.031-.352c-.483-.174-.711-.703-.589-1.202L18.75 4.971Zm-16.5.52c.99-.203 1.99-.377 3-.52m0 0l2.62 10.726c.122.499-.106 1.028-.589 1.202a5.989 5.989 0 0 1-2.031.352 5.989 5.989 0 0 1-2.031-.352c-.483-.174-.711-.703-.589-1.202L5.25 4.971Z",
        }),
      ]
    ),
  "book-open": () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M12 6.042A8.967 8.967 0 0 0 6 3.75c-1.052 0-2.062.18-3 .512v14.25A8.987 8.987 0 0 1 6 18c2.305 0 4.408.867 6 2.292m0-14.25a8.966 8.966 0 0 1 6-2.292c1.052 0 2.062.18 3 .512v14.25A8.987 8.987 0 0 0 18 18a8.967 8.967 0 0 0-6 2.292m0-14.25v14.25",
        }),
      ]
    ),
  cog: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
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
      ]
    ),
  "folder-open": () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M3.75 9.776c.112-.017.227-.026.344-.026h15.812c.117 0 .232.009.344.026m-16.5 0a2.25 2.25 0 0 0-1.883 2.542l.857 6a2.25 2.25 0 0 0 2.227 1.932H19.05a2.25 2.25 0 0 0 2.227-1.932l.857-6a2.25 2.25 0 0 0-1.883-2.542m-16.5 0V6A2.25 2.25 0 0 1 6 3.75h3.879a1.5 1.5 0 0 1 1.06.44l2.122 2.12a1.5 1.5 0 0 0 1.06.44H18A2.25 2.25 0 0 1 20.25 9v.776",
        }),
      ]
    ),
  "information-circle": () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "m11.25 11.25.041-.02a.75.75 0 0 1 1.063.852l-.708 2.836a.75.75 0 0 0 1.063.853l.041-.021M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0Zm-9-3.75h.008v.008H12V8.25Z",
        }),
      ]
    ),
  mail: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M21.75 6.75v10.5a2.25 2.25 0 0 1-2.25 2.25h-15a2.25 2.25 0 0 1-2.25-2.25V6.75m19.5 0A2.25 2.25 0 0 0 19.5 4.5h-15a2.25 2.25 0 0 0-2.25 2.25m19.5 0v.243a2.25 2.25 0 0 1-1.07 1.916l-7.5 4.615a2.25 2.25 0 0 1-2.36 0L3.32 8.91a2.25 2.25 0 0 1-1.07-1.916V6.75",
        }),
      ]
    ),
  users: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M15 19.1276C15.8329 19.37 16.7138 19.5 17.625 19.5C19.1037 19.5 20.5025 19.1576 21.7464 18.5478C21.7488 18.4905 21.75 18.4329 21.75 18.375C21.75 16.0968 19.9031 14.25 17.625 14.25C16.2069 14.25 14.956 14.9655 14.2136 16.0552M15 19.1276V19.125C15 18.0121 14.7148 16.9658 14.2136 16.0552M15 19.1276C15 19.1632 14.9997 19.1988 14.9991 19.2343C13.1374 20.3552 10.9565 21 8.625 21C6.29353 21 4.11264 20.3552 2.25092 19.2343C2.25031 19.198 2.25 19.1615 2.25 19.125C2.25 15.6042 5.10418 12.75 8.625 12.75C11.0329 12.75 13.129 14.085 14.2136 16.0552M12 6.375C12 8.23896 10.489 9.75 8.625 9.75C6.76104 9.75 5.25 8.23896 5.25 6.375C5.25 4.51104 6.76104 3 8.625 3C10.489 3 12 4.51104 12 6.375ZM20.25 8.625C20.25 10.0747 19.0747 11.25 17.625 11.25C16.1753 11.25 15 10.0747 15 8.625C15 7.17525 16.1753 6 17.625 6C19.0747 6 20.25 7.17525 20.25 8.625Z",
        }),
      ]
    ),
  coins: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M7.5 6.75a4.5 4.5 0 0 1 9 0 4.5 4.5 0 0 1-9 0z",
        }),
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M5.25 11.25a4.5 4.5 0 0 1 9 0 4.5 4.5 0 0 1-9 0z",
        }),
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M12 11.25V6.75",
        }),
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M9.75 13.5a4.5 4.5 0 0 1 9 0 4.5 4.5 0 0 1-9 0z",
        }),
      ]
    ),
  bullet: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("circle", {
          cx: "12",
          cy: "12",
          r: "1.8",
          fill: "currentColor",
        }),
      ]
    ),
  default: () =>
    h(
      "svg",
      {
        xmlns: "http://www.w3.org/2000/svg",
        fill: "none",
        viewBox: "0 0 24 24",
        "stroke-width": "2",
        stroke: "currentColor",
      },
      [
        h("path", {
          "stroke-linecap": "round",
          "stroke-linejoin": "round",
          d: "M5 6h14M5 12h14M5 18h14",
        }),
      ]
    ),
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
