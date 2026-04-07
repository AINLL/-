<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const username = ref('')
const password = ref('')
const nickname = ref('')
const err = ref('')
const router = useRouter()
const auth = useAuthStore()

async function submit() {
  err.value = ''
  try {
    await auth.register(username.value, password.value, undefined, nickname.value || undefined)
    await router.replace('/member')
  } catch (e) {
    err.value = e instanceof Error ? e.message : '注册失败'
  }
}
</script>

<template>
  <div class="auth-shell">
    <div class="auth-grid">
      <aside class="auth-aside">
        <h2>加入读者</h2>
        <p>注册后即可收藏作品、解锁完整互动能力。若需发文，可在会员中心一键申请作家入驻。</p>
      </aside>
      <div class="auth-form-panel">
        <h1 class="page-title" style="margin-bottom: 6px">注册</h1>
        <p class="muted page-lead" style="margin-bottom: 22px">仅需用户名与密码即可开始</p>
        <div v-if="err" class="alert alert--error" style="margin-bottom: 18px">{{ err }}</div>
        <div class="form-stack" style="gap: 16px">
          <div class="form-field">
            <span class="form-label">用户名</span>
            <input v-model="username" class="input" autocomplete="username" />
          </div>
          <div class="form-field">
            <span class="form-label">密码（≥6 位）</span>
            <input v-model="password" class="input" type="password" autocomplete="new-password" />
          </div>
          <div class="form-field">
            <span class="form-label">昵称（可选）</span>
            <input v-model="nickname" class="input" autocomplete="nickname" />
          </div>
        </div>
        <button type="button" class="btn btn-primary" style="width: 100%; margin-top: 22px" @click="submit">
          注册并登录
        </button>
        <p class="muted" style="margin-top: 18px; text-align: center">
          已有账号？
          <RouterLink to="/login" style="font-weight: 600">去登录</RouterLink>
        </p>
      </div>
    </div>
  </div>
</template>
