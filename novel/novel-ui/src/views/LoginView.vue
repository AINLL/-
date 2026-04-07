<script setup lang="ts">
import { ref } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const username = ref('')
const password = ref('')
const err = ref('')
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

async function submit() {
  err.value = ''
  try {
    await auth.login(username.value, password.value)
    const redirect = String(route.query.redirect || '/')
    await router.replace(redirect)
  } catch (e) {
    err.value = e instanceof Error ? e.message : '登录失败'
  }
}
</script>

<template>
  <div class="auth-shell">
    <div class="auth-grid">
      <aside class="auth-aside">
        <h2>欢迎回来</h2>
        <p>登录后可同步书架、发表评论、投喂作者；作家账号可管理作品与章节。</p>
        <p style="font-size: 13px; opacity: 0.88">
          演示：reader / reader123 · author / author123 · admin / admin123
        </p>
      </aside>
      <div class="auth-form-panel">
        <h1 class="page-title" style="margin-bottom: 6px">登录</h1>
        <p class="muted page-lead" style="margin-bottom: 22px">使用站内账号进入个人中心</p>
        <div v-if="err" class="alert alert--error" style="margin-bottom: 18px">{{ err }}</div>
        <div class="form-stack" style="gap: 16px">
          <div class="form-field">
            <span class="form-label">用户名</span>
            <input v-model="username" class="input" autocomplete="username" />
          </div>
          <div class="form-field">
            <span class="form-label">密码</span>
            <input v-model="password" class="input" type="password" autocomplete="current-password" />
          </div>
        </div>
        <button type="button" class="btn btn-primary" style="width: 100%; margin-top: 22px" @click="submit">
          进入站点
        </button>
        <p class="muted" style="margin-top: 18px; text-align: center">
          没有账号？
          <RouterLink to="/register" style="font-weight: 600">注册读者</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
