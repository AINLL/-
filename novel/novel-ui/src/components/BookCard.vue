<script setup lang="ts">
import { RouterLink } from 'vue-router'
import type { NovelSummaryDto } from '@/api/types'

defineProps<{ book: NovelSummaryDto }>()
</script>

<template>
  <RouterLink :to="`/novel/${book.id}`" class="book-card">
    <div class="book-card__cover-wrap">
      <img class="book-cover" :src="book.coverUrl || undefined" :alt="book.title" loading="lazy" />
      <span class="book-card__status" :class="book.status === 'FINISHED' ? 'is-done' : 'is-serial'">
        {{ book.status === 'FINISHED' ? '完结' : '连载' }}
      </span>
    </div>
    <div class="book-card__body">
      <h3 class="book-card__title">{{ book.title }}</h3>
      <p class="book-card__author muted">{{ book.authorName }} · {{ book.categoryName || '未分类' }}</p>
      <div v-if="book.tagNames?.length" class="book-card__tags">
        <span v-for="t in book.tagNames.slice(0, 3)" :key="t" class="tag tag--muted">{{ t }}</span>
      </div>
      <p class="book-card__stats muted">
        {{ book.wordCount }} 字 · {{ book.visitCount }} 人气
      </p>
    </div>
  </RouterLink>
</template>

<style scoped>
.book-card {
  display: flex;
  flex-direction: column;
  text-decoration: none;
  color: inherit;
  background: var(--surface);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 14px;
  box-shadow: var(--shadow-sm);
  transition:
    transform 0.18s ease,
    box-shadow 0.18s ease,
    border-color 0.18s ease;
  height: 100%;
}

.book-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
  border-color: rgba(91, 77, 255, 0.25);
}

.book-card:hover .book-card__title {
  color: var(--primary);
}

.book-card__cover-wrap {
  position: relative;
}

.book-card__status {
  position: absolute;
  right: 8px;
  top: 8px;
  padding: 4px 9px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 700;
  backdrop-filter: blur(8px);
}

.book-card__status.is-serial {
  background: rgba(91, 77, 255, 0.92);
  color: #fff;
}

.book-card__status.is-done {
  background: rgba(15, 23, 42, 0.75);
  color: #f8fafc;
}

.book-card__body {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-height: 0;
}

.book-card__title {
  margin: 0;
  font-size: 15px;
  font-weight: 700;
  line-height: 1.35;
  letter-spacing: -0.02em;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-card__author {
  margin: 0;
  font-size: 13px;
}

.book-card__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.book-card__stats {
  margin: 4px 0 0;
  font-size: 12px;
}
</style>
