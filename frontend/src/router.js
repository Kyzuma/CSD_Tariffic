import { createRouter, createWebHistory } from "vue-router";

const routes = [
  {
    path: "/",
    name: "Dashboard",
    component: () => import("@/components/Home.vue"),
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
    meta: { menu: "none", inmenu: false },
  },
  {
    path: "/Profile",
    name: "Profile",
    component: () => import("@/components/Profile.vue"),
    meta: { inmenu: false },
  },
  {
    path: "/AskJamie",
    name: "Ask Jamie",
    component: () => import("@/components/AskJamie.vue"),
    props: true,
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
    props: true, // pass :uuid as a prop
    meta: { requiredRole: "admin", inmenu: false },
  },
  {
    path: "/admin/users/add",
    name: "Create User",
    component: () => import("@/components/Admin/AdminUserDetail.vue"),
    meta: { requiredRole: "admin", inmenu: false },
  },
  { path: "/:pathMatch(.*)*", redirect: "/", meta: { inmenu: false } },

  {
    path: "/hs",
    name: "HS Codes",
    component: () => import("@/components/HSCodes.vue"),
    meta: { public: true }, // public
  },
  {
    path: "/hs/chapter/:code",
    name: "hs-chapter",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false },
  },
  {
    path: "/hs/heading/:code",
    name: "hs-heading",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false },
  },
  {
    path: "/hs/subheading/:code",
    name: "hs-subheading",
    component: () => import("@/components/HsDetail.vue"),
    meta: { inmenu: false },
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

/**
 * Global navigation guard:
 * 1. Fetch the user's role from localStorage.
 * 2. Allow access to public routes such as login, reset-password, or home.
 * 3. If the route has a meta.requiredRole, check if the user role is allowed.
 * 4. Redirect unauthorized users to their respective dashboard.
 */
router.beforeEach(async (to, from, next) => {
  //   // Retrieve user role from localStorage
  //   const userRole = localStorage.getItem('user_role');

  // Define public routes that do not require authentication or role checking.
  if (to.meta.public) return next();

  //   // If no userRole is found, redirect to login.
  //   if (!userRole) {
  //     //return next("/login");
  //   }

  //   // If the route defines a requiredRole in its meta, perform the check.
  //   if (to.meta.requiredRole) {
  //     // Normalize to array for easier checking.
  //     const requiredRoles = Array.isArray(to.meta.requiredRole)
  //       ? to.meta.requiredRole
  //       : [to.meta.requiredRole];

  //     if (!requiredRoles.includes(userRole)) {
  //       // Redirect unauthorized access to the appropriate dashboard.
  //       const dashboardRoute = userRole === 'agent' ? '/agent-dashboard' : '/admin-dashboard';
  //       return next(dashboardRoute);
  //     }
  //   }
  // If there is no role restriction, or the user has the proper role, allow navigation.
  return next();
});

export default router;
