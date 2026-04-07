<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { api } from '@/api'
import type { NewsDetailDto } from '@/api/types'

const route = useRoute()
const news = ref<NewsDetailDto | null>(null)
const err = ref('')

onMounted(async () => {
  try {
    news.value = await api.newsDetail(Number(route.params.id))
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
})
</script>

<template>
  <div class="reader-shell" style="max-width: 780px">
    <RouterLink to="/news" class="link-back muted">← 返回资讯列表</RouterLink>
    <div v-if="err" class="alert alert--error" style="margin-top: 14px">{{ err }}</div>
    <article v-else-if="news" class="card card--elevated" style="margin-top: 14px">
      <h1 class="page-title">{{ news.title }}</h1>
      <p class="muted" style="margin: 0 0 20px">{{ news.publishedAt }}</p>
      <p class="muted" style="margin: 0 0 18px; font-size: 16px; line-height: 1.6">{{ news.summary }}</p>
      <div class="html" v-html="news.content || ''" />
    </article>
  </div>
</template>

<style scoped>
.link-back {
  font-size: 14px;
  font-weight: 600;
}

.html :deep(p) {
  margin: 0.75em 0;
  line-height: 1.85;
  font-size: 16px;
  color: #334155;
}

.html :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: var(--radius);
}
</style>
