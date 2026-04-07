<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { api } from '@/api'
import type { AuthorStatsDto, CategoryDto, NovelSummaryDto, TagDto } from '@/api/types'
import BookCard from '@/components/BookCard.vue'

const auth = useAuthStore()
const novels = ref<NovelSummaryDto[]>([])
const categories = ref<CategoryDto[]>([])
const tags = ref<TagDto[]>([])
const stats = ref<AuthorStatsDto[]>([])
const err = ref('')
const msg = ref('')

const newTitle = ref('')
const newCat = ref<number | null>(null)
const newIntro = ref('')
const selectedTagIds = ref<number[]>([])

const chapNovelId = ref<number | null>(null)
const chapTitle = ref('')
const chapIndex = ref(1)
const chapBody = ref('')
const chapVip = ref(false)
const chapPrice = ref(0)

const docExtracting = ref(false)
const docFileInput = ref<HTMLInputElement | null>(null)

const chapterNote = ref('')
const chapterNoteErr = ref(false)

const coverNovelId = ref<number | null>(null)
const coverUrlInput = ref('')
const coverMsg = ref('')
const coverMsgErr = ref(false)

function syncCoverFields() {
  if (!novels.value.length) {
    coverNovelId.value = null
    coverUrlInput.value = ''
    return
  }
  const cur = coverNovelId.value
  const curNum = cur == null || cur === '' ? NaN : Number(cur)
  const exists = novels.value.some((b) => b.id === curNum || String(b.id) === String(cur))
  if (!exists) {
    coverNovelId.value = novels.value[0].id
  }
  const id = coverNovelId.value
  const b = novels.value.find((x) => x.id === Number(id) || String(x.id) === String(id))
  coverUrlInput.value = b?.coverUrl ?? ''
}

watch([novels, coverNovelId], syncCoverFields, { immediate: true })

watch(
  novels,
  (list) => {
    if (!list.length) {
      chapNovelId.value = null
      return
    }
    const cur = chapNovelId.value
    const curNum = cur == null || cur === '' ? NaN : Number(cur)
    const exists = list.some((b) => b.id === curNum || String(b.id) === String(cur))
    if (!exists) {
      chapNovelId.value = list[0].id
    }
  },
  { immediate: true },
)

function toggleTag(id: number) {
  const i = selectedTagIds.value.indexOf(id)
  if (i >= 0) selectedTagIds.value.splice(i, 1)
  else selectedTagIds.value.push(id)
}

async function load() {
  err.value = ''
  try {
    const [list, c, t, st] = await Promise.all([
      api.authorNovels(0, 50),
      api.categories(),
      api.tags(),
      api.authorStats(),
    ])
    novels.value = list.content
    categories.value = c
    tags.value = t
    stats.value = st
  } catch (e) {
    err.value = e instanceof Error ? e.message : '加载失败（需要作家或管理员登录）'
  }
}

onMounted(load)

async function createNovel() {
  msg.value = ''
  if (!newTitle.value || newCat.value == null) {
    msg.value = '请填写书名并选择分类'
    return
  }
  try {
    await api.authorCreateNovel({
      title: newTitle.value,
      categoryId: newCat.value,
      intro: newIntro.value || undefined,
      tagIds: selectedTagIds.value.length ? selectedTagIds.value : undefined,
    })
    newTitle.value = ''
    newIntro.value = ''
    selectedTagIds.value = []
    msg.value = '已创建作品（待审核上架）'
    await load()
  } catch (e) {
    msg.value = e instanceof Error ? e.message : '失败'
  }
}

function chapterTitleFromFileName(name: string) {
  return name.replace(/\.(txt|docx)$/i, '').trim() || name
}

function triggerPickDocument() {
  docFileInput.value?.click()
}

async function onDocumentFileChange(ev: Event) {
  const input = ev.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) return
  const lower = file.name.toLowerCase()
  if (!lower.endsWith('.txt') && !lower.endsWith('.docx')) {
    chapterNoteErr.value = true
    chapterNote.value = '仅支持 UTF-8 的 .txt 或 .docx（Word 请另存为 .docx）'
    return
  }
  docExtracting.value = true
  chapterNote.value = ''
  try {
    const dto = await api.authorExtractChapterDocument(file)
    chapBody.value = dto.content
    if (!chapTitle.value.trim()) {
      chapTitle.value = chapterTitleFromFileName(dto.fileName || file.name)
    }
    chapterNoteErr.value = false
    chapterNote.value = '已从文档载入正文，可修改后提交审核'
  } catch (e) {
    chapterNoteErr.value = true
    chapterNote.value = e instanceof Error ? e.message : '文档解析失败'
  } finally {
    docExtracting.value = false
  }
}

function hideBrokenCoverPreview(ev: Event) {
  const el = ev.target as HTMLImageElement
  el.style.display = 'none'
}

async function saveCover() {
  coverMsg.value = ''
  if (!novels.value.length) {
    coverMsgErr.value = true
    coverMsg.value = '暂无作品'
    return
  }
  const nid = coverNovelId.value == null || coverNovelId.value === '' ? NaN : Number(coverNovelId.value)
  if (!Number.isFinite(nid)) {
    coverMsgErr.value = true
    coverMsg.value = '请选择作品'
    return
  }
  try {
    await api.authorUpdateNovelCover(nid, { coverUrl: coverUrlInput.value.trim() })
    coverMsgErr.value = false
    coverMsg.value = '封面已更新'
    await load()
  } catch (e) {
    coverMsgErr.value = true
    coverMsg.value = e instanceof Error ? e.message : '保存失败'
  }
}

async function addChapter() {
  chapterNote.value = ''
  if (!novels.value.length) {
    chapterNoteErr.value = true
    chapterNote.value = '暂无作品，请先在上方「新建作品」'
    return
  }
  const novelIdNum = chapNovelId.value == null || chapNovelId.value === '' ? NaN : Number(chapNovelId.value)
  if (!Number.isFinite(novelIdNum)) {
    chapterNoteErr.value = true
    chapterNote.value = '请选择作品'
    return
  }
  const title = chapTitle.value.trim()
  if (!title) {
    chapterNoteErr.value = true
    chapterNote.value = '请填写章节标题'
    return
  }
  const idx = Number(chapIndex.value)
  if (!Number.isFinite(idx) || idx < 1) {
    chapterNoteErr.value = true
    chapterNote.value = '请填写有效的章节序号（≥1 的整数）'
    return
  }
  try {
    await api.authorAddChapter(novelIdNum, {
      title,
      chapterIndex: idx,
      content: chapBody.value,
      vip: chapVip.value,
      coinPrice: Number(chapPrice.value) || 0,
    })
    chapTitle.value = ''
    chapBody.value = ''
    chapterNoteErr.value = false
    chapterNote.value = '章节已提交审核，请等待管理员处理'
  } catch (e) {
    chapterNoteErr.value = true
    chapterNote.value = e instanceof Error ? e.message : '提交失败'
  }
}
</script>

<template>
  <div class="stack-gap" style="gap: 22px">
    <header class="page-hero">
      <h1 class="page-hero__title">作家专区</h1>
      <p class="page-hero__desc">
        创建作品、上传章节与查看互动数据。提交后进入审核队列，通过后对读者可见。
      </p>
    </header>

    <div v-if="auth.profile?.role === 'READER'" class="alert alert--info">
      当前为读者账号或作家未过审。请先在「会员中心」提交作家申请，由管理员在后台通过。
    </div>

    <div v-else class="stack-gap" style="gap: 22px">
      <div v-if="err" class="alert alert--error">{{ err }}</div>
      <div
        v-if="msg"
        class="alert"
        :class="msg.includes('失败') || msg.includes('请填写') ? 'alert--error' : 'alert--success'"
      >
        {{ msg }}
      </div>

      <section v-if="stats.length" class="card card--elevated">
        <div class="section-head">
          <h2 class="section-title" style="margin: 0">收益与互动</h2>
        </div>
        <p class="muted" style="margin: 4px 0 16px">投喂次数、书币累计与书架人数（示例指标）。</p>
        <table class="tbl-modern">
          <thead>
            <tr>
              <th>作品</th>
              <th>投喂次数</th>
              <th>投喂书币</th>
              <th>书架人数</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in stats" :key="s.novelId">
              <td>
                <RouterLink :to="`/novel/${s.novelId}`" style="font-weight: 600">{{ s.novelTitle }}</RouterLink>
              </td>
              <td>{{ s.tipCount }}</td>
              <td>{{ s.tipTotalCoins }}</td>
              <td>{{ s.bookshelfCount }}</td>
            </tr>
          </tbody>
        </table>
      </section>

      <section class="card">
        <h2 class="section-title" style="margin-top: 0">我的作品</h2>
        <p class="muted" style="margin: 6px 0 18px">卡片含审核状态；完整目录可通过作家接口拉取。</p>
        <div class="grid-books">
          <BookCard v-for="b in novels" :key="b.id" :book="b" />
        </div>
      </section>

      <section class="card">
        <h2 class="section-title" style="margin-top: 0">作品封面</h2>
        <p class="muted" style="margin: 6px 0 14px">
          填写可公开访问的图片地址（https）。保存后主站与书单卡片会显示新封面；留空并保存可清除封面。
        </p>
        <div class="form-row">
          <div class="form-field form-field--grow">
            <span class="form-label">作品</span>
            <select v-model="coverNovelId" class="input">
              <option v-if="!novels.length" disabled :value="null">暂无作品</option>
              <option v-for="b in novels" :key="b.id" :value="b.id">{{ b.title }} ({{ b.auditStatus }})</option>
            </select>
          </div>
          <div class="form-field form-field--grow">
            <span class="form-label">封面 URL</span>
            <input v-model="coverUrlInput" class="input" placeholder="https://…" type="url" autocomplete="off" />
          </div>
          <button type="button" class="btn btn-primary" style="align-self: flex-end" @click="saveCover">保存封面</button>
        </div>
        <div v-if="coverUrlInput.trim()" class="cover-preview-wrap">
          <span class="muted" style="font-size: 13px">预览</span>
          <img
            :key="coverUrlInput.trim()"
            class="cover-preview"
            :src="coverUrlInput.trim()"
            alt="封面预览"
            @error="hideBrokenCoverPreview"
          />
        </div>
        <p
          v-if="coverMsg"
          class="chapter-feedback"
          style="margin-top: 12px"
          :class="{ 'chapter-feedback--err': coverMsgErr }"
        >
          {{ coverMsg }}
        </p>
      </section>

      <section class="card">
        <h2 class="section-title" style="margin-top: 0">新建作品</h2>
        <div class="form-row" style="margin-top: 12px">
          <div class="form-field form-field--grow">
            <span class="form-label">书名</span>
            <input v-model="newTitle" class="input" placeholder="书名" />
          </div>
          <div class="form-field">
            <span class="form-label">分类</span>
            <select v-model="newCat" class="input">
              <option :value="null">选择分类</option>
              <option v-for="c in categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
        </div>
        <p class="form-label" style="margin: 18px 0 8px">标签（可选，利于读者检索）</p>
        <div class="tag-picker">
          <button
            v-for="t in tags"
            :key="t.id"
            type="button"
            class="btn btn-sm"
            :class="{ 'btn-primary': selectedTagIds.includes(t.id) }"
            @click="toggleTag(t.id)"
          >
            {{ t.name }}
          </button>
        </div>
        <div class="form-field" style="margin-top: 14px">
          <span class="form-label">简介</span>
          <textarea v-model="newIntro" rows="3" class="ta" placeholder="作品简介" />
        </div>
        <button type="button" class="btn btn-primary" style="margin-top: 14px" @click="createNovel">创建并提交审核</button>
      </section>

      <section class="card card--elevated">
        <h2 class="section-title" style="margin-top: 0">发布章节</h2>
        <p class="muted" style="margin: 6px 0 16px">填写元数据与正文；支持从 .txt / .docx 导入后再编辑。</p>
        <div class="form-row">
          <div class="form-field form-field--grow">
            <span class="form-label">作品</span>
            <select v-model="chapNovelId" class="input">
              <option v-if="!novels.length" disabled :value="null">暂无作品，请先创建</option>
              <option v-for="b in novels" :key="b.id" :value="b.id">{{ b.title }} ({{ b.auditStatus }})</option>
            </select>
          </div>
          <div class="form-field form-field--grow">
            <span class="form-label">章节标题</span>
            <input v-model="chapTitle" class="input" placeholder="章节标题" />
          </div>
          <div class="form-field">
            <span class="form-label">序号</span>
            <input v-model.number="chapIndex" class="input input--sm" type="number" min="1" placeholder="≥1" />
          </div>
        </div>
        <div class="form-row" style="margin-top: 12px">
          <label class="check-label">
            <input v-model="chapVip" type="checkbox" />
            VIP 章节
          </label>
          <div class="form-field">
            <span class="form-label">书币价</span>
            <input v-model.number="chapPrice" class="input input--sm" type="number" min="0" placeholder="0" />
          </div>
        </div>
        <p class="muted" style="margin: 16px 0 8px">正文（或直接上传文档导入）</p>
        <input
          ref="docFileInput"
          type="file"
          accept=".txt,.docx,application/vnd.openxmlformats-officedocument.wordprocessingml.document,text/plain"
          class="sr-only"
          @change="onDocumentFileChange"
        />
        <div class="form-row" style="margin-bottom: 10px">
          <button type="button" class="btn" :disabled="docExtracting" @click="triggerPickDocument">
            {{ docExtracting ? '解析中…' : '选择文档导入正文' }}
          </button>
          <span class="muted" style="font-size: 13px">支持 UTF-8 文本与 Word .docx</span>
        </div>
        <textarea v-model="chapBody" rows="10" class="ta" placeholder="正文" />
        <div
          v-if="chapterNote"
          class="chapter-feedback"
          :class="{ 'chapter-feedback--err': chapterNoteErr }"
        >
          {{ chapterNote }}
        </div>
        <button type="button" class="btn btn-primary" style="margin-top: 14px" @click="addChapter">
          提交章节审核
        </button>
      </section>
    </div>
  </div>
</template>

<style scoped>
.tag-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.check-label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  cursor: pointer;
}

.chapter-feedback {
  margin-top: 12px;
  font-size: 14px;
  color: var(--success);
  font-weight: 500;
}

.chapter-feedback--err {
  color: var(--danger);
}

.cover-preview-wrap {
  margin-top: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.cover-preview {
  max-width: 200px;
  max-height: 280px;
  object-fit: cover;
  border-radius: var(--radius);
  border: 1px solid var(--border);
}
</style>
