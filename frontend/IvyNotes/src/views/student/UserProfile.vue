<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">←</button><span class="t">个人主页</span></div>
    <div class="header">
      <div class="av" :style="{ background: getColor(userInfo?.id || 0) }">{{ (userInfo?.realName || userInfo?.name ||
        '?').charAt(0) }}</div>
      <div class="name">{{ userInfo?.realName || userInfo?.name || '未知' }}</div>
      <div class="role">{{ userInfo?.department || userInfo?.className || '' }}</div>
      <div class="stats">
        <div class="stat"><span class="n">{{ userInfo?.noteCount || 0 }}</span><span class="l">笔记</span></div>
        <div class="stat"><span class="n">{{ userInfo?.starCount || 0 }}</span><span class="l">获赞</span></div>
        <div class="stat"><span class="n">12</span><span class="l">收藏</span></div>
      </div>
    </div>
    <div class="section" v-if="notes.length > 0">
      <div class="sh">📝 公开笔记</div>
      <div v-for="n in notes" :key="n.id" class="ncard" @click="$router.push('/detail/' + n.id)">
        <h4>{{ n.title }}</h4>
        <p class="d">{{ n.summary || n.content?.replace(/<[^>]+>/g, '').substring(0, 80) }}</p>
        <div class="f"><span>⭐ {{ n.starCount || 0 }}</span><span>💬 {{ n.commentCount || 0 }}</span><span>{{
          formatTime(n.createTime) }}</span></div>
      </div>
    </div>
    <el-empty v-if="!loading && notes.length === 0" description="暂无公开笔记" :image-size="80" />
    <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { userApi } from '@/api/user'
import { noteApi } from '@/api/note'

const route = useRoute()
const loading = ref(true)
const userInfo = ref(null)
const notes = ref([])

const colors = ['var(--primary)', 'var(--accent)', '#52C4A0', '#FFB7B2', '#3A8F8F']
function getColor(id) { return colors[id % colors.length] }

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const days = Math.floor(diff / 86400000)
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return days + '天前'
  return d.toLocaleDateString()
}

onMounted(async () => {
  const id = Number(route.params.id)
  if (!id) { loading.value = false; return }
  try {
    const user = await userApi.getUserProfile(id)
    userInfo.value = user
    // 同时获取该用户的公开笔记
    try {
      const noteRes = await noteApi.list({ page: 1, size: 20 })
      // 筛选该用户的笔记（后端可能直接支持，这里做前端过滤）
      notes.value = (noteRes?.records || []).filter((n) => n.userId === id)
    } catch { }
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: var(--bg);
  padding-bottom: 80px
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: var(--card);
  gap: 8px;
  position: sticky;
  top: 0;
  z-index: 10
}

.btn-back {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--primary);
  cursor: pointer
}

.t {
  font-size: 15px;
  font-weight: 600
}

.header {
  text-align: center;
  padding: 24px 0 16px;
  background: var(--card);
  margin-bottom: 10px
}

.av {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  margin: 0 auto 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 700;
  font-size: 24px
}

.name {
  font-size: 20px;
  font-weight: 700;
  margin-bottom: 2px
}

.role {
  font-size: 12px;
  color: var(--sub)
}

.stats {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 12px
}

.stat {
  text-align: center
}

.n {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary)
}

.l {
  font-size: 10px;
  color: var(--sub)
}

.section {
  padding: 0 14px
}

.sh {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 8px
}

.ncard {
  background: var(--card);
  border-radius: 12px;
  padding: 12px;
  box-shadow: var(--shadow);
  margin-bottom: 6px;
  cursor: pointer
}

.ncard h4 {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 3px
}

.d {
  font-size: 11px;
  color: var(--sub);
  margin-bottom: 4px
}

.f {
  font-size: 10px;
  color: var(--sub);
  display: flex;
  gap: 10px
}
</style>