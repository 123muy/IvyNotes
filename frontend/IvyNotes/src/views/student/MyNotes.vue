<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">←</button><span class="title">📝 我的笔记</span></div>
    <div class="list">
      <div v-for="n in notes" :key="n.id" class="card" @click="$router.push('/detail/' + n.id)">
        <h3>{{ n.title }}</h3>
        <p class="desc">{{ n.summary || n.content?.replace(/<[^>]+>/g, '').substring(0, 80) }}</p>
        <div class="meta">
          <span>⭐ {{ n.starCount || 0 }}</span><span>💬 {{ n.commentCount || 0 }}</span><span>{{
            formatTime(n.createTime) }}</span>
        </div>
        <div class="tags"><span v-for="(t, i) in parseTags(n.tags)" :key="t" class="tg"
            :class="i % 2 === 0 ? 'g' : 'o'">{{ t }}</span></div>
        <div class="act-btns">
          <button class="act-btn" @click.stop="$router.push('/editor?id=' + n.id)">编辑</button>
          <button class="act-btn danger" @click.stop="del(n.id)">删除</button>
        </div>
      </div>
      <el-empty v-if="notes.length === 0 && !loading" description="还没有笔记" :image-size="80" />
      <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
    </div>
    <BottomNav active="notes" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { noteApi } from '@/api/note'
import BottomNav from '@/components/BottomNav.vue'

const notes = ref([])
const loading = ref(false)

function parseTags(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) return tags
  if (typeof tags === 'string') {
    try { return JSON.parse(tags) } catch { return tags.split(',').map((t) => t.trim()) }
  }
  return []
}

function formatTime(time) {
  if (!time) return ''
  const d = new Date(time)
  const now = new Date()
  const diff = now.getTime() - d.getTime()
  const days = Math.floor(diff / 86400000)
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return days + '天前'
  if (days < 30) return Math.floor(days / 7) + '周前'
  return d.toLocaleDateString()
}

async function del(id) {
  try {
    await ElMessageBox.confirm('确认删除该笔记？', '提示', { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' })
    await noteApi.delete(id)
    ElMessage.success('已删除')
    notes.value = notes.value.filter(n => n.id !== id)
  } catch { /* 取消或失败 */ }
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await noteApi.myList({ page: 1, size: 50 })
    notes.value = res.records || []
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
})
</script>

<style scoped>
.page {
  padding-bottom: 90px;
  min-height: 100vh;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  position: sticky;
  top: 0;
  z-index: 10;
  gap: 8px
}

.btn-back {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--primary);
  cursor: pointer;
  font-weight: 500
}

.title {
  font-size: 16px;
  font-weight: 700
}

.list {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 10px
}

.card {
  background: var(--card);
  border-radius: 14px;
  padding: 14px;
  box-shadow: var(--shadow);
  cursor: pointer;
  position: relative
}

.card h3 {
  font-size: 15px;
  font-weight: 700;
  margin-bottom: 4px
}

.desc {
  font-size: 12px;
  color: var(--sub);
  margin-bottom: 6px
}

.meta {
  display: flex;
  gap: 14px;
  font-size: 11px;
  color: var(--sub)
}

.tags {
  margin-top: 6px
}

.tg {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 9px;
  font-weight: 500;
  margin-right: 3px
}

.tg.g {
  background: rgba(82, 196, 160, .1);
  color: var(--primary)
}

.tg.o {
  background: rgba(255, 183, 178, .15);
  color: var(--accent-deep)
}

.act-btns {
  position: absolute;
  top: 10px;
  right: 10px;
  display: flex;
  gap: 4px
}

.act-btn {
  padding: 3px 10px;
  border-radius: 10px;
  font-size: 10px;
  border: 1px solid rgba(0, 0, 0, .1);
  background: var(--card);
  color: var(--sub);
  cursor: pointer
}

.act-btn.danger {
  color: #E07060
}
</style>