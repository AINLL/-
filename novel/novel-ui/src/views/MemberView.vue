<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { api } from '@/api'
import type { BookshelfItemDto, RechargeRecordDto } from '@/api/types'

const auth = useAuthStore()
const amount = ref('100')
const msg = ref('')
const penName = ref('')
const nick = ref('')
const email = ref('')
const photoUrl = ref('')
const orders = ref<RechargeRecordDto[]>([])
const shelf = ref<BookshelfItemDto[]>([])

onMounted(async () => {
  if (!auth.isLoggedIn) return
  try {
    orders.value = await api.rechargeHistory()
  } catch {
    /* ignore */
  }
  try {
    shelf.value = await api.bookshelfList()
  } catch {
    /* ignore */
  }
  if (auth.profile) {
    nick.value = auth.profile.nickname || ''
    email.value = auth.profile.email || ''
    photoUrl.value = auth.profile.photoUrl || ''
  }
})

async function recharge() {
  msg.value = ''
  try {
    const profile = await api.recharge(amount.value)
    auth.profile = profile
    orders.value = await api.rechargeHistory()
    msg.value = '充值成功（模拟支付）'
  } catch (e) {
    msg.value = e instanceof Error ? e.message : '失败'
  }
}

async function applyAuthor() {
  msg.value = ''
  if (!penName.value.trim()) {
    msg.value = '请填写笔名'
    return
  }
  try {
    const profile = await api.applyAuthor(penName.value.trim())
    auth.profile = profile
    msg.value = '申请已提交，待管理员审核通过后将开通作家权限'
    penName.value = ''
  } catch (e) {
    msg.value = e instanceof Error ? e.message : '失败'
  }
}

async function saveProfile() {
  msg.value = ''
  try {
    const profile = await api.updateProfile({
      nickname: nick.value || undefined,
      email: email.value || undefined,
      photoUrl: photoUrl.value || undefined,
    })
    auth.profile = profile
    msg.value = '资料已更新'
  } catch (e) {
    msg.value = e instanceof Error ? e.message : '失败'
  }
}
</script>

<template>
  <div class="stack-gap" style="gap: 20px">
    <div class="card card--elevated">
      <div class="member-hero">
        <div>
          <h1 class="page-title" style="margin-bottom: 6px">会员中心</h1>
          <p v-if="auth.profile" class="muted" style="margin: 0; max-width: 48ch">
            {{ auth.profile.nickname }}（{{ auth.profile.username }}）· {{ auth.profile.role }}
            <span v-if="auth.profile.authorProfileStatus"> · 作家申请：{{ auth.profile.authorProfileStatus }}</span>
            <span v-if="auth.profile.penName"> · 笔名 {{ auth.profile.penName }}</span>
          </p>
        </div>
        <div v-if="auth.profile" class="member-coins-wrap">
          <div class="muted" style="font-size: 12px; font-weight: 600">书币余额</div>
          <div class="member-coins">{{ auth.profile.coinBalance }}</div>
        </div>
      </div>
      <div
        v-if="msg"
        class="alert"
        :class="msg.includes('失败') || msg.includes('请填写') ? 'alert--error' : 'alert--success'"
        style="margin-top: 16px"
      >
        {{ msg }}
      </div>
    </div>

    <section class="card">
      <h2 class="section-title">个人资料</h2>
      <p class="muted" style="margin: 8px 0 16px">昵称、邮箱与头像链接；其他字段可后续扩展。</p>
      <div class="form-row" style="align-items: flex-end">
        <div class="form-field" style="flex: 1 1 140px">
          <span class="form-label">昵称</span>
          <input v-model="nick" class="input" placeholder="昵称" />
        </div>
        <div class="form-field" style="flex: 1 1 180px">
          <span class="form-label">邮箱</span>
          <input v-model="email" class="input" placeholder="邮箱" />
        </div>
        <div class="form-field form-field--grow">
          <span class="form-label">头像 URL</span>
          <input v-model="photoUrl" class="input" placeholder="https://…" />
        </div>
        <button type="button" class="btn btn-primary" @click="saveProfile">保存</button>
      </div>
    </section>

    <section class="card">
      <h2 class="section-title">我的书架</h2>
      <p v-if="!shelf.length" class="muted" style="margin: 8px 0 0">暂无记录，从作品详情页可加入书架并自动记录进度。</p>
      <ul v-else class="slist">
        <li v-for="s in shelf" :key="s.id">
          <RouterLink class="slist__title" :to="`/novel/${s.novelId}`">{{ s.novelTitle }}</RouterLink>
          <span class="muted slist__meta"
            >读到 {{ s.lastChapterTitle || '未开始' }} · {{ s.lastReadAt }}</span
          >
        </li>
      </ul>
    </section>

    <div class="two-col" style="gap: 20px">
      <section class="card">
        <h2 class="section-title">充值记录</h2>
        <p v-if="!orders.length" class="muted" style="margin: 8px 0 0">暂无记录。</p>
        <ul v-else class="slist slist--compact">
          <li v-for="o in orders" :key="o.id" class="muted">
            {{ o.createdAt }} · {{ o.amountCoins }} 书币 · {{ o.status }}
            <span v-if="o.remark">{{ o.remark }}</span>
          </li>
        </ul>
      </section>
      <section class="card">
        <h2 class="section-title">充值演示</h2>
        <p class="muted" style="margin: 8px 0 16px">模拟到账，用于演示投喂与付费章节闭环。</p>
        <div class="form-row">
          <div class="form-field">
            <span class="form-label">金额（书币）</span>
            <input v-model="amount" class="input" style="max-width: 160px" />
          </div>
          <button type="button" class="btn btn-primary" @click="recharge">充值</button>
        </div>
      </section>
    </div>

    <section v-if="auth.profile?.role === 'READER'" class="card card--warn">
      <h2 class="section-title">作家入驻</h2>
      <p class="muted" style="margin: 8px 0 16px">提交笔名后进入审核队列，管理员在后台通过后即可使用「作家专区」。</p>
      <div class="form-row">
        <div class="form-field form-field--grow">
          <span class="form-label">笔名</span>
          <input v-model="penName" class="input" placeholder="对外显示的笔名" />
        </div>
        <button type="button" class="btn" @click="applyAuthor">提交申请</button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.member-coins-wrap {
  text-align: right;
}

.slist {
  list-style: none;
  margin: 12px 0 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.slist li {
  display: flex;
  flex-wrap: wrap;
  align-items: baseline;
  gap: 8px 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--border);
}

.slist li:last-child {
  border-bottom: none;
}

.slist__title {
  font-weight: 700;
  color: #0f172a;
}

.slist__title:hover {
  color: var(--primary);
}

.slist--compact li {
  padding: 8px 0;
  font-size: 13px;
}

@media (max-width: 960px) {
  .member-hero {
    flex-direction: column;
    align-items: flex-start;
  }

  .member-coins-wrap {
    text-align: left;
  }
}
</style>
