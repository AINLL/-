<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '@/api'
import type {
  AdminDashboardDto,
  PendingAuthorDto,
  PendingChapterDto,
  PendingNovelDto,
  SiteBannerDto,
} from '@/api/types'

const dash = ref<AdminDashboardDto | null>(null)
const err = ref('')
const tab = ref<'dash' | 'novels' | 'chapters' | 'authors' | 'banners'>('dash')
const novels = ref<PendingNovelDto[]>([])
const chapters = ref<PendingChapterDto[]>([])
const authors = ref<PendingAuthorDto[]>([])
const banners = ref<SiteBannerDto[]>([])
const msg = ref('')

async function loadDash() {
  dash.value = await api.adminDashboard()
}

async function loadAll() {
  err.value = ''
  try {
    await loadDash()
    novels.value = await api.adminPendingNovels()
    chapters.value = await api.adminPendingChapters()
    authors.value = await api.adminPendingAuthors()
    banners.value = await api.adminBanners()
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败（需管理员）'
  }
}

onMounted(loadAll)

async function approveNovel(id: number) {
  await api.adminApproveNovel(id)
  msg.value = '作品已通过'
  await loadAll()
}

async function rejectNovel(id: number) {
  await api.adminRejectNovel(id)
  msg.value = '已拒绝'
  await loadAll()
}

async function approveChapter(id: number) {
  await api.adminApproveChapter(id)
  msg.value = '章节已通过'
  await loadAll()
}

async function rejectChapter(id: number) {
  await api.adminRejectChapter(id)
  msg.value = '已拒绝'
  await loadAll()
}

async function approveAuthor(id: number) {
  await api.adminApproveAuthor(id)
  msg.value = '作家已通过'
  await loadAll()
}

async function rejectAuthor(id: number) {
  await api.adminRejectAuthor(id)
  msg.value = '已拒绝'
  await loadAll()
}

async function refreshBanners() {
  banners.value = await api.adminBanners()
}

const adminTabs = ['dash', 'novels', 'chapters', 'authors', 'banners'] as const
const tabLabels: Record<(typeof adminTabs)[number], string> = {
  dash: '数据概览',
  novels: '作品审核',
  chapters: '章节审核',
  authors: '作家审核',
  banners: '轮播运营',
}
</script>

<template>
  <div>
    <header class="page-hero">
      <h1 class="page-hero__title">平台后台</h1>
      <p class="page-hero__desc">内容审核与运营配置。监控与日志可对接基础设施。</p>
    </header>

    <div v-if="msg" class="alert alert--success" style="margin-bottom: 16px">{{ msg }}</div>
    <div v-if="err" class="alert alert--error" style="margin-bottom: 16px">{{ err }}</div>

    <div v-else class="admin-shell">
      <aside class="admin-rail" aria-label="后台模块">
        <button
          v-for="k in adminTabs"
          :key="k"
          type="button"
          class="admin-rail__btn"
          :class="{ 'admin-rail__btn--active': tab === k }"
          @click="tab = k"
        >
          {{ tabLabels[k] }}
        </button>
      </aside>

      <div class="admin-body">
        <div v-if="tab === 'dash' && dash" class="stat-grid">
          <div class="stat-card">
            <div class="stat-card__label">注册用户</div>
            <div class="stat-card__value">{{ dash.userCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-card__label">小说作品</div>
            <div class="stat-card__value">{{ dash.novelCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-card__label">章节稿件</div>
            <div class="stat-card__value">{{ dash.chapterCount }}</div>
          </div>
          <div class="stat-card">
            <div class="stat-card__label">资讯条目</div>
            <div class="stat-card__value">{{ dash.newsCount }}</div>
          </div>
        </div>

        <div v-else-if="tab === 'novels'" class="card card--elevated">
          <h2 class="section-title" style="margin-top: 0">待审作品</h2>
          <p v-if="!novels.length" class="muted">暂无待审作品</p>
          <div v-for="n in novels" :key="n.id" class="admin-pending-row">
            <div class="admin-pending-row__meta">
              <strong>{{ n.title }}</strong>
              <span class="muted"> · {{ n.authorName }} · {{ n.createdAt }}</span>
            </div>
            <div class="admin-pending-row__actions">
              <button type="button" class="btn btn-primary btn-sm" @click="approveNovel(n.id)">通过</button>
              <button type="button" class="btn btn-sm" @click="rejectNovel(n.id)">拒绝</button>
            </div>
          </div>
        </div>

        <div v-else-if="tab === 'chapters'" class="card card--elevated">
          <h2 class="section-title" style="margin-top: 0">待审章节</h2>
          <p v-if="!chapters.length" class="muted">暂无待审章节</p>
          <div v-for="c in chapters" :key="c.id" class="admin-pending-row">
            <div class="admin-pending-row__meta">
              《{{ c.novelTitle }}》{{ c.chapterIndex }}. {{ c.title }}
            </div>
            <div class="admin-pending-row__actions">
              <button type="button" class="btn btn-primary btn-sm" @click="approveChapter(c.id)">通过</button>
              <button type="button" class="btn btn-sm" @click="rejectChapter(c.id)">拒绝</button>
            </div>
          </div>
        </div>

        <div v-else-if="tab === 'authors'" class="card card--elevated">
          <h2 class="section-title" style="margin-top: 0">待审作家</h2>
          <p v-if="!authors.length" class="muted">暂无待审作家</p>
          <div v-for="a in authors" :key="a.profileId" class="admin-pending-row">
            <div class="admin-pending-row__meta">
              {{ a.username }} · 笔名 {{ a.penName }} · {{ a.createdAt }}
            </div>
            <div class="admin-pending-row__actions">
              <button type="button" class="btn btn-primary btn-sm" @click="approveAuthor(a.profileId)">通过</button>
              <button type="button" class="btn btn-sm" @click="rejectAuthor(a.profileId)">拒绝</button>
            </div>
          </div>
        </div>

        <div v-else-if="tab === 'banners'" class="card card--elevated">
          <h2 class="section-title" style="margin-top: 0">轮播图</h2>
          <p class="muted" style="margin-bottom: 16px">
            当前列表可通过 <code>POST /api/admin/banners</code> 维护；下方为只读快照。
          </p>
          <button type="button" class="btn" style="margin-bottom: 16px" @click="refreshBanners">刷新列表</button>
          <ul class="plist-plain">
            <li v-for="b in banners" :key="b.id">
              <span v-if="b.title"><strong>{{ b.title }}</strong> · </span>
              <span class="muted">{{ b.imageUrl }}</span>
              · sort={{ b.sortOrder }} · {{ b.enabled ? '启用' : '停用' }}
            </li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.admin-body {
  min-width: 0;
}

.plist-plain {
  list-style: none;
  margin: 0;
  padding: 0;
  font-size: 14px;
  line-height: 1.55;
}

.plist-plain li {
  padding: 12px 0;
  border-bottom: 1px solid var(--border);
}

.plist-plain li:last-child {
  border-bottom: none;
}
</style>
