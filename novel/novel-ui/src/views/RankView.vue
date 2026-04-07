<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '@/api'
import type { NovelSummaryDto } from '@/api/types'
import BookCard from '@/components/BookCard.vue'

const items = ref<NovelSummaryDto[]>([])
const page = ref(0)
const totalPages = ref(1)
const err = ref('')

async function load(p = 0) {
  err.value = ''
  try {
    const data = await api.novelsRank(p, 12)
    items.value = data.content
    page.value = data.page
    totalPages.value = data.totalPages
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
}

onMounted(() => load(0))
</script>

<template>
  <div>
    <header class="page-hero">
      <h1 class="page-hero__title">小说排行榜</h1>
      <p class="page-hero__desc">按访问量排序，一览当前最受关注作品。支持分页浏览。</p>
    </header>

    <div v-if="err" class="alert alert--error">{{ err }}</div>
    <template v-else>
      <div class="grid-books">
        <BookCard v-for="b in items" :key="b.id" :book="b" />
      </div>
      <div v-if="totalPages > 1" class="pager">
        <button class="btn" type="button" :disabled="page <= 0" @click="load(page - 1)">上一页</button>
        <span class="pager__info muted">第 {{ page + 1 }} / {{ totalPages }} 页</span>
        <button class="btn btn-primary" type="button" :disabled="page >= totalPages - 1" @click="load(page + 1)">
          下一页
        </button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.pager {
  margin-top: 32px;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.pager__info {
  font-size: 14px;
  font-weight: 500;
}
</style>
