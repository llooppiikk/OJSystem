import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    redirect: '/problem/list'
  },
  // 公开路由
  {
    path: '/problem/list',
    name: 'ProblemList',
    component: () => import('../views/problem/ProblemList.vue')
  },
  {
    path: '/problem/:id',
    name: 'ProblemDetail',
    component: () => import('../views/problem/ProblemDetail.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/LoginPage.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/RegisterPage.vue'),
    meta: { guest: true }
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('../views/auth/ForgotPasswordPage.vue'),
    meta: { guest: true }
  },
  {
    path: '/contest/list',
    name: 'ContestList',
    component: () => import('../views/contest/ContestList.vue')
  },
  {
    path: '/contest/:id',
    name: 'ContestDetail',
    component: () => import('../views/contest/ContestDetail.vue')
  },
  {
    path: '/contest/:contestId/ranking',
    name: 'ContestRanking',
    component: () => import('../views/contest/ContestRanking.vue')
  },
  // 需要登录的路由
  {
    path: '/user/profile',
    name: 'UserProfile',
    component: () => import('../views/user/UserProfile.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/user/change-password',
    name: 'ChangePassword',
    component: () => import('../views/user/ChangePassword.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/submission/list',
    name: 'SubmissionList',
    component: () => import('../views/submission/SubmissionList.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/submission/:id',
    name: 'SubmissionDetail',
    component: () => import('../views/submission/SubmissionDetail.vue'),
    meta: { requiresAuth: true }
  },
  // 管理端路由
  {
    path: '/admin/problem/manage',
    name: 'AdminProblemManage',
    component: () => import('../views/admin/AdminProblemManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'problem:list' }
  },
  {
    path: '/admin/problem/add',
    name: 'AdminProblemAdd',
    component: () => import('../views/admin/AdminProblemEdit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'problem:add' }
  },
  {
    path: '/admin/problem/edit/:id',
    name: 'AdminProblemEdit',
    component: () => import('../views/admin/AdminProblemEdit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'problem:update' }
  },
  {
    path: '/admin/problem/:id/test-cases',
    name: 'AdminTestCase',
    component: () => import('../views/admin/AdminTestCase.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'problem:add-test-case' }
  },
  {
    path: '/admin/contest/manage',
    name: 'AdminContestManage',
    component: () => import('../views/admin/AdminContestManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'contest:list' }
  },
  {
    path: '/admin/contest/add',
    name: 'AdminContestAdd',
    component: () => import('../views/admin/AdminContestEdit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'contest:create' }
  },
  {
    path: '/admin/contest/edit/:id',
    name: 'AdminContestEdit',
    component: () => import('../views/admin/AdminContestEdit.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'contest:update' }
  },
  {
    path: '/admin/auth/roles',
    name: 'AdminRoleManage',
    component: () => import('../views/admin/AdminRoleManage.vue'),
    meta: { requiresAuth: true, requiresAdmin: true, permission: 'role:list' }
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: { template: '<div style="text-align:center;margin-top:100px"><h1>403</h1><p>无权限访问此页面</p></div>' }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: { template: '<div style="text-align:center;margin-top:100px"><h1>404</h1><p>页面不存在</p></div>' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 导航守卫
router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()

  // 已登录用户访问登录/注册页 → 重定向到首页
  if (to.meta.guest && authStore.isLoggedIn) {
    return next('/problem/list')
  }

  // 需要登录的路由
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    return next({ path: '/login', query: { redirect: to.fullPath } })
  }

  // 需要管理员权限的路由
  if (to.meta.requiresAdmin && !authStore.isAdmin) {
    return next('/403')
  }

  // 需要特定权限的路由
  if (to.meta.permission && !authStore.hasPermission(to.meta.permission)) {
    return next('/403')
  }

  next()
})

export default router
