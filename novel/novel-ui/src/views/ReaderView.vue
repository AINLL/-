<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { useRoute, RouterLink } from 'vue-router'
import { api } from '@/api'
import type { ChapterReadDto } from '@/api/types'

const route = useRoute()
const data = ref<ChapterReadDto | null>(null)
const err = ref('')

const novelId = computed(() => Number(route.params.novelId))
const chapterId = computed(() => Number(route.params.chapterId))

async function loadChapter() {
  err.value = ''
  data.value = null
  if (!Number.isFinite(novelId.value) || !Number.isFinite(chapterId.value)) {
    err.value = '无效的阅读地址'
    return
  }
  try {
    data.value = await api.chapterRead(novelId.value, chapterId.value)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
}

watch(
  [novelId, chapterId],
  () => {
    void loadChapter()
  },
  { immediate: true },
)
</script>

<template>
  <div class="reader-shell">
    <div v-if="err" class="alert alert--error">{{ err }}</div>
    <article v-else-if="data" class="card reader-article">
      <header>
        <RouterLink class="link-back muted" :to="`/novel/${data.novelId}`">← {{ data.novelTitle }}</RouterLink>
        <h1 class="reader-title">{{ data.chapterIndex }}. {{ data.chapterTitle }}</h1>
        <div v-if="data.vip" style="margin-top: 10px">
          <span class="tag tag--vip">VIP · 演示环境直接可读</span>
        </div>
      </header>
      <div class="reader-prose">
        {{ data.content }}
      </div>
      <footer class="reader-toolbar">
        <RouterLink
          v-if="data.prevChapterId"
          class="btn"
          :to="`/read/${data.novelId}/${data.prevChapterId}`"
        >
          ← 上一章
        </RouterLink>
        <span v-else />
        <RouterLink
          v-if="data.nextChapterId"
          class="btn btn-primary"
          :to="`/read/${data.novelId}/${data.nextChapterId}`"
        >
          下一章 →
        </RouterLink>
      </footer>
    </article>
  </div>
</template>

<style scoped>
.link-back {
  font-size: 14px;
  font-weight: 600;
  display: inline-block;
  margin-bottom: 8px;
}

.reader-title {
  margin: 0;
  font-size: clamp(1.35rem, 2.8vw, 1.6rem);
  font-weight: 700;
  letter-spacing: -0.02em;
  line-height: 1.3;
}
</style>
