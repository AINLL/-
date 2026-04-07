import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: () => import('@/layouts/MainLayout.vue'),
      children: [
        { path: '', name: 'home', component: () => import('@/views/HomeView.vue') },
        { path: 'rank', name: 'rank', component: () => import('@/views/RankView.vue') },
        { path: 'search', name: 'search', component: () => import('@/views/SearchView.vue') },
        { path: 'novel/:id', name: 'novel', component: () => import('@/views/NovelDetailView.vue') },
        {
          path: 'read/:novelId/:chapterId',
          name: 'read',
          component: () => import('@/views/ReaderView.vue'),
        },
        { path: 'news', name: 'news', component: () => import('@/views/NewsListView.vue') },
        { path: 'news/:id', name: 'newsDetail', component: () => import('@/views/NewsDetailView.vue') },
        { path: 'login', name: 'login', component: () => import('@/views/LoginView.vue') },
        { path: 'register', name: 'register', component: () => import('@/views/RegisterView.vue') },
        { path: 'member', name: 'member', component: () => import('@/views/MemberView.vue') },
        { path: 'author', name: 'author', component: () => import('@/views/AuthorStudioView.vue') },
        { path: 'admin', name: 'admin', component: () => import('@/views/AdminView.vue') },
      ],
    },
  ],
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  const needAuth = ['member', 'author', 'admin'].includes(String(to.name))
  if (needAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (auth.isLoggedIn && !auth.profile) {
    try {
      await auth.refreshProfile()
    } catch {
      auth.logout()
      if (needAuth) return { name: 'login', query: { redirect: to.fullPath } }
    }
  }
  if (to.name === 'admin' && auth.profile && auth.profile.role !== 'ADMIN') {
    return { name: 'home' }
  }
})

export default router
