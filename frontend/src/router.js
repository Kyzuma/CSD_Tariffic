import { createRouter, createWebHistory } from "vue-router";
// import Home from "@/views/Home.vue";
// import Logout from "@/views/Logout.vue";

// Root Admin imports
// import ViewAllAdmins from './views/AdminR_ViewAllAdmins.vue';
// import ViewAdminProfile from './views/AdminR_ViewAdminProfile.vue';

// Common imports (header bar)
// import Settings from './views/Settings.vue';
// import Login from "@/views/Login.vue";
// import ResetPassword from './views/ResetPassword.vue';

const routes = [
  // {
  //   path: "/home",
  //   name: "home",
  //   component: Home,
  // },
  // {
  //   path: "/logout",
  // name: "logout",
  // component: Logout,
  // meta: {
  //   layout: 'none',
  //   public: true,
  //   noAuth: true, // 👈 this is the flag your layout and interceptors will check
  // }
  // },
  // {
  //   path: "/",
  //   redirect: "/home", 
  // },
  // { path: "/:pathMatch(.*)*", redirect: "/" },

  // { path: "/:pathMatch(.*)*", redirect: "/" },

  // // Root Admin paths
  // { 
  //   path: '/view-all-admins', 
  //   component: () => import('./views/AdminR_ViewAllAdmins.vue'), 
  //   meta: { requiredRole: 'root' } 
  // },
  // { 
  //   path: '/view-admin-profile/:uuid', 
  //   component: () => import('./views/AdminR_ViewAdminProfile.vue'), 
  //   meta: { requiredRole: 'root' } 
  // },
  // {
  //   path: '/root-login',
  //   component: () => import('./views/AdminR_Login.vue'),
  //   meta: {
  //     requiredRole: 'root',
  //     noAuth: true
  //   }
  // },

  // // Admin paths
  // { 
  //   path: '/view-all-agents', 
  //   component: () => import('./views/Admin_ViewAllAgents.vue'), 
  //   meta: { requiredRole: ['admin', 'root'] } 
  // },
  // { 
  //   path: '/view-agent-profile/:uuid', 
  //   component: () => import('./views/Admin_ViewAgentProfile.vue'), 
  //   meta: { requiredRole: ['admin', 'root'] } 
  // },
  // { 
  //   path: '/create-admin-agent', 
  //   component: () => import('./views/Admin_CreateAdminAgent.vue'), 
  //   meta: { requiredRole: ['admin', 'root'] } 
  // },
  // { 
  //   path: '/admin-dashboard', 
  //   component: () => import('./views/Admin_Dashboard.vue'), 
  //   meta: { requiredRole: ['admin', 'root'] } 
  // },

  // // Agent paths
  // { 
  //   path: '/agent-dashboard', 
  //   component: () => import('./views/Agent_Dashboard.vue'), 
  //   meta: { requiredRole: 'agent' } 
  // },
  // { 
  //   path: '/create-client-profile', 
  //   component: () => import('./views/Agent_CreateClientProfile.vue'), 
  //   meta: { requiredRole: 'agent' } 
  // },
  // { 
  //   path: '/create-client-account/:uuid?', 
  //   component: () => import('./views/Agent_CreateClientAccount.vue'),
  //   name: 'CreateClientAccount', 
  //   meta: { requiredRole: 'agent' } 
  // },

  // // Common paths
  // { path: '/view-all-clients', component: ViewAllClients },
  // { path: '/view-client-profile/:uuid', name: 'ViewClientProfile', component: ViewClientProfile },
  // { path: '/view-account-details/:uuid', component: ViewAccountDetails },
  // { path: '/view-all-accounts', component: ViewAllAccounts },
  // { path: '/view-all-transactions', component: ViewAllTransactions },
  // { path: '/view-all-logs', component: ViewAllLogs },

  // // Common paths (header bar)
  // { path: '/settings', component: Settings },
  // { path: "/login", component: Login },
  // { path: '/reset-password', component: ResetPassword },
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
// router.beforeEach(async (to, from, next) => {
//   // Retrieve user role from localStorage
//   const userRole = localStorage.getItem('user_role');

//   // Define public routes that do not require authentication or role checking.
//   const publicRoutes = ["/login", "/reset-password", "/home", "/","/logout"];

//   // If navigating to a public route, allow navigation.
//   if (publicRoutes.includes(to.path)) {
//     return next();
//   }
  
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
  
//   // If there is no role restriction, or the user has the proper role, allow navigation.
//   return next();
// });

export default router;
