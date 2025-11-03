// src/router/routes.js
export default [
  {
    path: '/',
    component: () => import('layouts/AuthLayout.vue'),
    children: [
      { path: '', redirect: '/login' },
      { path: 'login', component: () => import('pages/auth/LoginPage.vue') },
      { path: 'register', component: () => import('pages/auth/RegisterPage.vue') },
    ],
  },
  {
    path: '/app',
    component: () => import('layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: '', redirect: '/app/dashboard' },
      { path: 'dashboard', component: () => import('pages/DashboardPage.vue') },
      { path: 'expenses', component: () => import('pages/expenses/ExpenseListPage.vue') },
      { path: 'expenses/add', component: () => import('pages/expenses/AddExpensePage.vue') },
      { path: 'expenses/:id/edit', component: () => import('pages/expenses/EditExpensePage.vue') },
      { path: 'categories', component: () => import('pages/categories/CategoryListPage.vue') },
      { path: 'categories/add', component: () => import('pages/categories/CategoryFormPage.vue') },
      {
        path: 'categories/:id/edit',
        component: () => import('pages/categories/CategoryFormPage.vue'),
      },
      { path: 'profile', component: () => import('pages/ProfilePage.vue') },
    ],
  },
  { path: '/:catchAll(.*)*', component: () => import('pages/ErrorNotFound.vue') },
]
