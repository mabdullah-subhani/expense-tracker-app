import { defineRouter } from '#q-app/wrappers'
import {
  createRouter,
  createMemoryHistory,
  createWebHistory,
  createWebHashHistory,
} from 'vue-router'
import routes from './routes'
import { useUserStore } from 'src/stores/user-store'
import { Dialog } from 'quasar'

export default defineRouter(() => {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : process.env.VUE_ROUTER_MODE === 'history'
      ? createWebHistory
      : createWebHashHistory

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,
    history: createHistory(process.env.VUE_ROUTER_BASE),
  })

  const userStore = useUserStore()
  userStore.loadFromStorage()

  Router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    const isLoggedIn = userStore.isLoggedIn
    const publicPages = ['/login', '/register']
    const authRequired = !publicPages.includes(to.path)

    // 🔒 Prevent unauthenticated access to protected pages
    if (authRequired && !isLoggedIn) {
      return next('/login')
    }

    // 🚫 Detect browser back or manual nav to login while logged in
    if (isLoggedIn && to.path === '/login' && from.path.startsWith('/app')) {
      Dialog.create({
        title: 'Confirm Logout',
        message: 'Are you sure you want to logout?',
        ok: { label: 'Yes, Logout', color: 'negative' },
        cancel: { label: 'Stay Logged In' },
        persistent: true,
      })
        .onOk(() => {
          userStore.logout()
          next('/login')
        })
        .onCancel(() => {
          next(false) // cancel navigation
        })
      return // prevent default navigation
    }

    next()
  })

  return Router
})
