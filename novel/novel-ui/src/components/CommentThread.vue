<script setup lang="ts">
import { computed } from 'vue'
import type { CommentThreadDto } from '@/api/types'

defineOptions({ name: 'CommentThread' })

const props = defineProps<{ node: CommentThreadDto; depth?: number }>()

const depth = computed(() => props.depth ?? 0)
const letter = computed(() => {
  const n = (props.node.userNickname || '?').trim()
  return n.slice(0, 1).toUpperCase()
})
</script>

<template>
  <div class="cmt-node" :class="{ 'cmt-node--nested': depth > 0 }">
    <div class="cmt-head">
      <span class="cmt-avatar" aria-hidden="true">{{ letter }}</span>
      <div style="min-width: 0">
        <div style="font-weight: 700">{{ node.userNickname }}</div>
        <div class="cmt-meta">{{ node.createdAt }}</div>
      </div>
    </div>
    <p class="cmt-body">{{ node.content }}</p>
    <div v-if="node.replies?.length" class="cmt-replies">
      <CommentThread v-for="r in node.replies" :key="r.id" :node="r" :depth="depth + 1" />
    </div>
  </div>
</template>

<style scoped>
.cmt-body {
  white-space: pre-wrap;
  margin: 12px 0 0;
  line-height: 1.65;
  color: #334155;
  font-size: 15px;
}

.cmt-replies {
  margin-top: 12px;
}
</style>
