<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { api } from '@/api'
import type { NewsSummaryDto } from '@/api/types'

const items = ref<NewsSummaryDto[]>([])
const err = ref('')

onMounted(async () => {
  try {
    const p = await api.newsList(0, 20)
    items.value = p.content
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
})
</script>

<template>
  <div>
    <header class="page-hero">
      <h1 class="page-hero__title">平台资讯</h1>
      <p class="page-hero__desc">活动、改版与作者服务相关公告。</p>
    </header>
    <div v-if="err" class="alert alert--error">{{ err }}</div>
    <div v-else class="stack-gap" style="gap: 14px">
      <RouterLink v-for="n in items" :key="n.id" :to="`/news/${n.id}`" class="card news-row">
        <h2 class="news-row__title">{{ n.title }}</h2>
        <p class="muted" style="margin: 0; line-height: 1.55">{{ n.summary }}</p>
        <div class="news-row__date">{{ n.publishedAt }}</div>
      </RouterLink>
    </div>
  </div>
</template>
