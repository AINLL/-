<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { api } from '@/api'
import type { NovelSummaryDto, SiteBannerDto } from '@/api/types'
import BookCard from '@/components/BookCard.vue'

const recommend = ref<NovelSummaryDto[]>([])
const rank = ref<NovelSummaryDto[]>([])
const banners = ref<SiteBannerDto[]>([])
const err = ref('')

onMounted(async () => {
  try {
    const [r1, r2, b] = await Promise.all([api.novelsRecommend(0, 8), api.novelsRank(0, 8), api.banners()])
    recommend.value = r1.content
    rank.value = r2.content
    banners.value = b
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败（请先启动后端 8080）'
  }
})
</script>

<template>
  <div>
    <header class="page-hero">
      <h1 class="page-hero__title">发现好故事</h1>
      <p class="page-hero__desc">
        编辑推荐与热播榜单，一站完成找书、阅读与互动。登录后可书架同步、投喂支持作者。
      </p>
    </header>

    <div v-if="err" class="alert alert--error" role="alert">{{ err }}</div>

    <template v-else>
      <section v-if="banners.length" class="stack-gap" style="margin-bottom: 32px">
        <div class="section-head">
          <h2 class="section-title">运营推荐</h2>
          <RouterLink class="link-pill" to="/news">看资讯</RouterLink>
        </div>
        <div class="banner-strip">
          <RouterLink
            v-for="b in banners"
            :key="b.id"
            class="card banner-card"
            :to="b.linkUrl || '/'"
          >
            <img :src="b.imageUrl" :alt="b.title || '轮播'" />
            <div v-if="b.title" class="banner-card__cap">{{ b.title }}</div>
          </RouterLink>
        </div>
      </section>

      <div class="two-col">
        <section>
          <div class="section-head">
            <h2 class="section-title">为你推荐</h2>
            <RouterLink class="link-pill" to="/search">高级检索</RouterLink>
          </div>
          <div class="grid-books">
            <BookCard v-for="b in recommend" :key="b.id" :book="b" />
          </div>
        </section>
        <section>
          <div class="section-head">
            <h2 class="section-title">热播榜</h2>
            <RouterLink class="link-pill" to="/rank">完整榜单</RouterLink>
          </div>
          <div class="grid-books">
            <BookCard v-for="b in rank" :key="b.id" :book="b" />
          </div>
        </section>
      </div>
    </template>
  </div>
</template>
