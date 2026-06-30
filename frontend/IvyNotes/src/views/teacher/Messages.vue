<template>
  <div class="page teacher-theme">
    <div class="bar">
      <h1>💬 消息中心</h1><span class="badge">{{ unreadCount }} 未读</span>
    </div>
    <div class="tabs">
      <button v-for="t in tabs" :key="t.value" :class="{ active: curTab === t.value }" @click="curTab = t.value">{{ t.label
        }}</button>
    </div>
    <div class="list">
      <div v-for="m in filteredMsgs" :key="m.id" class="card" :class="{ unread: m.status === 0 }" @click="goToMsg(m)">
        <div class="av" :style="{ background: getColor(m.id) }">{{ m.senderName?.charAt(0) || '系' }}</div>
        <div class="bd">
          <div class="hdr"><span class="user">{{ m.senderName || '系统' }}</span><span class="time">{{
            formatTime(m.createTime) }}</span></div>
          <div class="txt">{{ m.content }}</div>
          <div class="src" v-if="m.noteId">相关笔记 #{{ m.noteId }}</div>
        </div>
      </div>
      <el-empty v-if="filteredMsgs.length === 0 && !loading" description="暂无消息" />
      <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
    </div>
    <BottomNavT active="messages" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { messageApi } from '@/api/message'
import { useMessageStore } from '@/stores/message'
import BottomNavT from '@/components/BottomNavT.vue'

const router = useRouter()
const messageStore = useMessageStore()
const curTab = ref('all')
const loading = ref(false)
const messages = ref([])
const unreadCount = ref(0)

const tabs = [
  { label: '全部消息', value: 'all' },
  { label: '系统通知', value: 'system' },
  { label: '互动消息', value: 'interact' }
]

const filteredMsgs = computed(() => {
  if (curTab.value === 'all') return messages.value
  if (curTab.value === 'system') return messages.value.filter((m) => m.type === 'SYSTEM')
  return messages.value.filter((m) => m.type !== 'SYSTEM')
})

const colors = ['var(--primary)', '#52C4A0', 'var(--accent)', '#F0A050', '#3A8F8F']
function getColor(id) { return colors[id % colors.length] }

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const mins = Math.floor(diff / 60000)
  if (mins < 1) return '刚刚'
  if (mins < 60) return mins + '分钟前'
  const hours = Math.floor(mins / 60)
  if (hours < 24) return hours + '小时前'
  return d.toLocaleDateString()
}

async function goToMsg(m) {
  if (m.status === 0) {
    try { await messageApi.markRead(m.id) } catch { }
  }
  if (m.noteId) router.push('/detail/' + m.noteId)
}

onMounted(async () => {
  loading.value = true
  try {
    const [msgRes, countRes] = await Promise.all([
      messageApi.list(1, 50),
      messageApi.unreadCount()
    ])
    messages.value = msgRes || []
    unreadCount.value = countRes?.count || countRes || 0
    messageStore.setUnreadCount(unreadCount.value)
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
})
</script>

<style scoped>
.page {
  padding-bottom: 80px;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 15px 20px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  position: sticky;
  top: 0;
  z-index: 10
}

.bar h1 {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary);
  flex: 1
}

.badge {
  font-size: 11px;
  background: var(--accent-deep);
  color: #fff;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600
}

.tabs {
  display: flex;
  gap: 24px;
  padding: 0 20px;
  margin: 14px 0 16px;
  border-bottom: 1px solid rgba(0, 0, 0, .06)
}

.tabs button {
  font-size: 14px;
  color: var(--sub);
  padding-bottom: 10px;
  cursor: pointer;
  border: none;
  background: none
}

.tabs button.active {
  color: var(--primary);
  font-weight: 600;
  position: relative
}

.tabs button.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 3px;
  background: var(--primary);
  border-radius: 2px
}

.list {
  padding: 0 16px;
  display: flex;
  flex-direction: column;
  gap: 10px
}

.card {
  background: var(--card);
  border-radius: 16px;
  padding: 16px;
  box-shadow: var(--shadow);
  display: flex;
  gap: 12px;
  cursor: pointer;
  border-left: 3px solid transparent
}

.card.unread {
  border-left-color: var(--accent-deep);
  background: rgba(240, 160, 80, .03)
}

.av {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 15px;
  flex-shrink: 0
}

.bd {
  flex: 1;
  min-width: 0
}

.hdr {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px
}

.user {
  font-size: 14px;
  font-weight: 600;
  color: var(--primary)
}

.time {
  font-size: 11px;
  color: var(--sub)
}

.txt {
  font-size: 13px
}

.src {
  margin-top: 8px;
  padding: 8px 12px;
  background: rgba(58, 143, 143, .05);
  border-radius: 10px;
  font-size: 11px;
  color: var(--sub)
}
</style>