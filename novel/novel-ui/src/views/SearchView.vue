<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { api } from '@/api'
import type { CategoryDto, NovelSummaryDto, TagDto } from '@/api/types'
import BookCard from '@/components/BookCard.vue'

const categories = ref<CategoryDto[]>([])
const tags = ref<TagDto[]>([])
const keyword = ref('')
const categoryId = ref<number | undefined>(undefined)
const tagId = ref<number | undefined>(undefined)
const novelStatus = ref<string | undefined>(undefined)
const minWord = ref<number | undefined>(undefined)
const maxWord = ref<number | undefined>(undefined)
const items = ref<NovelSummaryDto[]>([])
const err = ref('')
const route = useRoute()

async function run() {
  err.value = ''
  try {
    const data = await api.novelsSearch({
      keyword: keyword.value || undefined,
      categoryId: categoryId.value,
      tagId: tagId.value,
      novelStatus: novelStatus.value,
      minWordCount: minWord.value,
      maxWordCount: maxWord.value,
      page: 0,
      size: 24,
    })
    items.value = data.content
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
}

onMounted(async () => {
  const qk = route.query.keyword
  if (typeof qk === 'string' && qk.trim()) {
    keyword.value = qk.trim()
  }
  try {
    const [c, t] = await Promise.all([api.categories(), api.tags()])
    categories.value = c
    tags.value = t
  } catch {
    /* ignore */
  }
  await run()
})

watch([categoryId, tagId, novelStatus], () => {
  void run()
})
</script>

<template>
  <div>
    <header class="page-hero">
      <h1 class="page-hero__title">多维找书</h1>
      <p class="page-hero__desc">用分类、标签、连载状态与字数区间快速缩小范围，结果实时更新。</p>
    </header>

    <div class="card card--elevated">
      <div class="filter-panel">
        <div class="form-field form-field--grow">
          <span class="form-label">关键词</span>
          <input v-model="keyword" class="input" placeholder="书名 / 作者昵称" @keyup.enter="run" />
        </div>
        <div class="form-field">
          <span class="form-label">分类</span>
          <select v-model="categoryId" class="input">
            <option :value="undefined">全部</option>
            <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>
        <div class="form-field">
          <span class="form-label">标签</span>
          <select v-model="tagId" class="input">
            <option :value="undefined">全部</option>
            <option v-for="t in tags" :key="t.id" :value="t.id">{{ t.name }}</option>
          </select>
        </div>
        <div class="form-field">
          <span class="form-label">连载状态</span>
          <select v-model="novelStatus" class="input">
            <option :value="undefined">全部</option>
            <option value="SERIALIZING">连载中</option>
            <option value="FINISHED">已完结</option>
          </select>
        </div>
        <div class="form-field">
          <span class="form-label">最少字数</span>
          <input v-model.number="minWord" class="input input--sm" type="number" min="0" />
        </div>
        <div class="form-field">
          <span class="form-label">最多字数</span>
          <input v-model.number="maxWord" class="input input--sm" type="number" min="0" />
        </div>
        <button type="button" class="btn btn-primary" @click="run">搜索</button>
      </div>
    </div>

    <p v-if="!err" class="muted" style="margin: 18px 0 14px">
      共 <strong style="color: #0f172a">{{ items.length }}</strong> 本符合条件（本页最多 24 条）
    </p>

    <div v-if="err" class="alert alert--error">{{ err }}</div>
    <div v-else class="grid-books">
      <BookCard v-for="b in items" :key="b.id" :book="b" />
    </div>
  </div>
</template>
