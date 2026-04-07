<script setup lang="ts">
import { RouterLink, RouterView } from 'vue-router'
import { computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'

const YEAR = new Date().getFullYear()
const auth = useAuthStore()

onMounted(() => {
  if (auth.isLoggedIn && !auth.profile) {
    void auth.refreshProfile()
  }
})

const greeting = computed(() => auth.profile?.nickname || auth.profile?.username || '游客')
const avatarLetter = computed(() => {
  const s = (auth.profile?.nickname || auth.profile?.username || '游').trim()
  return s.slice(0, 1).toUpperCase()
})

const roleLabel = computed(() => {
  const r = auth.profile?.role
  if (r === 'ADMIN') return '管理员'
  if (r === 'AUTHOR') return '作家'
  if (r === 'READER') return '读者'
  return ''
})
</script>

<template>
  <div class="site-root">
    <header class="site-header">
      <div class="container site-header__inner">
        <RouterLink to="/" class="brand" aria-label="返回首页">
          <span class="brand__mark">N</span>
          <span class="brand__text">Novel</span>
        </RouterLink>

        <nav class="site-nav" aria-label="主导航">
          <div class="site-nav__cluster">
            <RouterLink class="site-nav__link" to="/">首页</RouterLink>
            <RouterLink class="site-nav__link" to="/rank">排行榜</RouterLink>
            <RouterLink class="site-nav__link" to="/search">找书</RouterLink>
            <RouterLink class="site-nav__link" to="/news">资讯</RouterLink>
          </div>
          <div v-if="auth.isLoggedIn" class="site-nav__divider" aria-hidden="true" />
          <div v-if="auth.isLoggedIn" class="site-nav__cluster">
            <RouterLink class="site-nav__link" to="/member">会员中心</RouterLink>
            <RouterLink class="site-nav__link" to="/author">作家专区</RouterLink>
            <RouterLink v-if="auth.profile?.role === 'ADMIN'" class="site-nav__link site-nav__link--accent" to="/admin">
              后台
            </RouterLink>
          </div>
        </nav>

        <div class="site-header__user">
          <template v-if="!auth.isLoggedIn">
            <RouterLink class="btn btn-ghost btn-sm" to="/login">登录</RouterLink>
            <RouterLink class="btn btn-primary btn-sm" to="/register">注册</RouterLink>
          </template>
          <template v-else>
            <div class="user-chip" :title="roleLabel || undefined">
              <span class="user-chip__avatar" aria-hidden="true">{{ avatarLetter }}</span>
              <span class="user-chip__text">
                <span class="user-chip__name">{{ greeting }}</span>
                <span v-if="roleLabel" class="user-chip__role">{{ roleLabel }}</span>
              </span>
              <button type="button" class="btn btn-ghost btn-sm user-chip__out" @click="auth.logout()">退出</button>
            </div>
          </template>
        </div>
      </div>
    </header>

    <main class="container main-pad">
      <RouterView />
    </main>

    <footer class="site-footer">
      <div class="container site-footer__inner">
        <div class="site-footer__brand">
          <span class="brand__mark brand__mark--sm">N</span>
          <span>Novel 阅读 · 作家 · 运营一站演示</span>
        </div>
        <div class="site-footer__meta muted">
          © {{ YEAR }} · Spring Boot + Vue 3 · 开发环境 <code>/api</code> 代理至 8080
        </div>
      </div>
    </footer>
  </div>
</template>

<style scoped>
.site-root {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.site-header {
  position: sticky;
  top: 0;
  z-index: 50;
  backdrop-filter: saturate(1.2) blur(16px);
  background: rgba(255, 255, 255, 0.82);
  border-bottom: 1px solid var(--border);
  box-shadow: 0 4px 24px rgba(15, 23, 42, 0.04);
}

.site-header__inner {
  display: flex;
  align-items: center;
  gap: 16px 20px;
  padding: 14px 0;
  flex-wrap: wrap;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-weight: 800;
  letter-spacing: -0.04em;
  font-size: 1.25rem;
  color: #0f172a;
  flex-shrink: 0;
}

.brand:hover {
  color: #0f172a;
}

.brand__mark {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #fff;
  background: linear-gradient(135deg, #5b4dff, #c026d3);
  box-shadow: 0 6px 18px rgba(91, 77, 255, 0.35);
}

.brand__mark--sm {
  width: 28px;
  height: 28px;
  font-size: 13px;
  margin-right: 8px;
  vertical-align: middle;
}

.brand__text {
  background: linear-gradient(120deg, #5b4dff, #9333ea, #db2777);
  -webkit-background-clip: text;
  color: transparent;
}

.site-nav {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px 12px;
  flex: 1;
  justify-content: center;
  min-width: 0;
}

@media (max-width: 960px) {
  .site-nav {
    order: 3;
    width: 100%;
    justify-content: flex-start;
  }

  .site-header__user {
    margin-left: auto;
  }
}

.site-nav__cluster {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.site-nav__divider {
  width: 1px;
  height: 22px;
  background: var(--border-strong);
  flex-shrink: 0;
}

.site-nav__link {
  padding: 8px 14px;
  border-radius: 999px;
  font-weight: 600;
  font-size: 14px;
  color: #475569;
  transition:
    background 0.15s ease,
    color 0.15s ease;
}

.site-nav__link:hover {
  background: var(--surface-2);
  color: var(--primary);
}

.site-nav__link.router-link-active {
  background: var(--primary-soft);
  color: var(--primary);
}

.site-nav__link--accent.router-link-active {
  background: rgba(225, 29, 116, 0.12);
  color: #be185d;
}

.site-header__user {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.user-chip {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 4px 6px 4px 4px;
  border-radius: 999px;
  border: 1px solid var(--border);
  background: rgba(255, 255, 255, 0.9);
  max-width: min(100vw - 32px, 340px);
}

.user-chip__avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(145deg, var(--primary-soft), #fce7f3);
  color: var(--primary);
  font-weight: 700;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.user-chip__text {
  display: flex;
  flex-direction: column;
  gap: 1px;
  min-width: 0;
  line-height: 1.2;
}

.user-chip__name {
  font-size: 13px;
  font-weight: 700;
  color: #0f172a;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 140px;
}

.user-chip__role {
  font-size: 11px;
  font-weight: 600;
  color: var(--muted);
}

.user-chip__out {
  margin-left: 2px;
  flex-shrink: 0;
}

.site-footer {
  margin-top: auto;
  padding: 28px 0 36px;
  background: rgba(255, 255, 255, 0.65);
  border-top: 1px solid var(--border);
}

.site-footer__inner {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  font-size: 13px;
}

.site-footer__brand {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #334155;
}

.site-footer__meta {
  text-align: right;
}

@media (max-width: 640px) {
  .site-footer__meta {
    text-align: left;
  }

  .user-chip__name {
    max-width: 100px;
  }
}
</style>
