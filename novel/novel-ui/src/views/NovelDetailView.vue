<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { api } from '@/api'
import type { CommentThreadDto, NovelDetailDto } from '@/api/types'
import CommentThread from '@/components/CommentThread.vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const auth = useAuthStore()
const novel = ref<NovelDetailDto | null>(null)
const comments = ref<CommentThreadDto[]>([])
const err = ref('')
const content = ref('')
const posting = ref(false)
const tipAmount = ref('10')
const tipMsg = ref('')
const shelfMsg = ref('')

const id = computed(() => Number(route.params.id))

onMounted(async () => {
  await reload()
})

async function reload() {
  err.value = ''
  try {
    novel.value = await api.novelDetail(id.value)
    comments.value = await api.comments(id.value)
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败'
  }
}

async function submitComment() {
  if (!content.value.trim()) return
  posting.value = true
  try {
    await api.commentPost(id.value, { content: content.value.trim() })
    content.value = ''
    comments.value = await api.comments(id.value)
  } catch (e) {
    alert(e instanceof Error ? e.message : '发表评论失败，请先登录')
  } finally {
    posting.value = false
  }
}

async function addShelf() {
  shelfMsg.value = ''
  try {
    await api.bookshelfAdd(id.value)
    shelfMsg.value = '已加入书架'
  } catch (e) {
    shelfMsg.value = e instanceof Error ? e.message : '请先登录'
  }
}

async function sendTip() {
  shelfMsg.value = ''
  try {
    await api.novelTip(id.value, { amountCoins: tipAmount.value, message: tipMsg.value || undefined })
    shelfMsg.value = '投喂成功，感谢支持'
    await auth.refreshProfile()
  } catch (e) {
    alert(e instanceof Error ? e.message : '投喂失败')
  }
}
</script>

<template>
  <div>
    <div v-if="err" class="alert alert--error">{{ err }}</div>
    <div v-else-if="novel" class="stack-gap">
      <section class="card hero-book card--elevated">
        <div class="hero-book__grid">
          <img class="hero-book__cover book-cover" :src="novel.coverUrl || undefined" :alt="novel.title" />
          <div class="hero-book__main">
            <p class="muted" style="margin: 0 0 8px; font-size: 13px">
              <RouterLink class="link-pill" :to="`/search?keyword=${encodeURIComponent(novel.authorName)}`">
                {{ novel.authorName }}
              </RouterLink>
              <span style="margin: 0 8px; opacity: 0.5">·</span>
              {{ novel.categoryName }}
              <span style="margin: 0 8px; opacity: 0.5">·</span>
              {{ novel.status === 'FINISHED' ? '已完结' : '连载中' }}
            </p>
            <h1 class="page-title">{{ novel.title }}</h1>
            <div v-if="novel.tagNames?.length" class="hero-book__tags">
              <span v-for="t in novel.tagNames" :key="t" class="tag">{{ t }}</span>
            </div>
            <p class="hero-book__intro">{{ novel.intro }}</p>
            <div class="hero-book__stats">
              <span class="tag tag--muted">{{ novel.visitCount }} 访问</span>
              <span class="tag tag--muted">推荐 {{ novel.recommendScore }}</span>
            </div>
            <div class="hero-book__actions">
              <button v-if="auth.isLoggedIn" type="button" class="btn btn-primary" @click="addShelf">加入书架</button>
              <RouterLink
                v-if="novel.chapters.length"
                class="btn"
                :to="`/read/${novel.id}/${novel.chapters[0].id}`"
              >
                开始阅读
              </RouterLink>
              <span v-else class="btn" style="opacity: 0.55; cursor: not-allowed; pointer-events: none">暂无章节</span>
              <template v-if="auth.isLoggedIn">
                <div class="tip-bar">
                  <input v-model="tipAmount" class="input input--sm tip-bar__input" type="text" placeholder="书币" />
                  <input v-model="tipMsg" class="input tip-bar__msg" type="text" placeholder="留言（可选）" />
                  <button type="button" class="btn" @click="sendTip">投喂作者</button>
                </div>
              </template>
            </div>
            <p v-if="shelfMsg" class="alert alert--success" style="margin-top: 14px; padding: 10px 14px">
              {{ shelfMsg }}
            </p>
          </div>
        </div>
      </section>

      <section>
        <div class="section-head">
          <h2 class="section-title">目录</h2>
          <span class="muted" style="font-size: 13px">{{ novel.chapters.length }} 章</span>
        </div>
        <div class="card" style="padding: 0">
          <ul class="chapter-list">
            <li v-for="ch in novel.chapters" :key="ch.id">
              <RouterLink :to="`/read/${novel.id}/${ch.id}`">
                <span>{{ ch.chapterIndex }}. {{ ch.title }}</span>
                <span v-if="ch.vip" class="tag tag--vip">VIP</span>
              </RouterLink>
            </li>
          </ul>
        </div>
      </section>

      <section>
        <div class="section-head">
          <h2 class="section-title">评论区</h2>
          <span class="muted" style="font-size: 13px">{{ comments.length }} 条主评</span>
        </div>
        <div class="card">
          <textarea v-model="content" rows="3" class="ta" placeholder="分享你的读后感（登录后可用）" />
          <button
            type="button"
            class="btn btn-primary"
            style="margin-top: 12px"
            :disabled="posting"
            @click="submitComment"
          >
            {{ posting ? '发送中…' : '发布评论' }}
          </button>
        </div>
        <div class="stack-gap" style="gap: 12px; margin-top: 14px">
          <div v-for="c in comments" :key="c.id" class="card card--flat">
            <CommentThread :node="c" :depth="0" />
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.hero-book__grid {
  display: grid;
  grid-template-columns: 168px 1fr;
  gap: 28px;
  align-items: start;
}

@media (max-width: 640px) {
  .hero-book__grid {
    grid-template-columns: 1fr;
    justify-items: center;
    text-align: center;
  }

  .hero-book__main {
    width: 100%;
  }

  .hero-book__tags,
  .hero-book__stats,
  .hero-book__actions {
    justify-content: center;
  }

  .tip-bar {
    width: 100%;
    justify-content: center;
  }
}

.hero-book__cover {
  max-width: 168px;
  width: 100%;
}

.hero-book__tags,
.hero-book__stats {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.hero-book__intro {
  margin: 0 0 14px;
  white-space: pre-wrap;
  line-height: 1.65;
  color: #334155;
  font-size: 15px;
}

.hero-book__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
}

.tip-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

.tip-bar__input {
  width: 88px;
  min-width: 0;
}

.tip-bar__msg {
  flex: 1 1 160px;
  min-width: 140px;
  max-width: 260px;
}
</style>
