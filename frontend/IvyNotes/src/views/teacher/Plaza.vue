<template>
  <div class="page teacher-theme">
    <div class="bar">
      <h1>📚 知识广场</h1><button class="btn-add" @click="$router.push('/teacher/editor')">+ 发布</button>
    </div>
    <div class="tabs">
      <button v-for="t in tabs" :key="t.value" :class="{ active: curType === t.value }"
        @click="curType = t.value; fetchNotes()">{{ t.label }}</button>
    </div>
    <div class="filter-row">
      <button v-for="s in subjects" :key="s.value" :class="{ active: curSub === s.value }"
        @click="curSub = s.value; fetchNotes()">{{ s.label }}</button>
    </div>
    <div class="list">
      <div v-for="n in notes" :key="n.id" class="card" @click="$router.push('/detail/' + n.id)">
        <h3>{{ n.title }}</h3>
        <p class="desc">{{ n.summary || n.content?.replace(/<[^>]+>/g, '').substring(0, 80) }}</p>
        <div class="meta"><span class="author"><span v-if="n.type === 'TEACHER'" class="ba">老师</span>{{ n.authorName ||
          n.author }}</span><span class="stars">⭐ {{ n.starCount || 0 }} · 💬 {{ n.commentCount || 0 }}</span></div>
        <div class="tags"><span v-for="(t, i) in parseTags(n.tags)" :key="t" class="tg"
            :class="i % 2 === 0 ? 'g' : 'o'">{{ t }}</span></div>
        <div class="act-btns">
          <button class="act-btn" @click.stop="$router.push('/teacher/editor?id=' + n.id)">编辑</button>
          <button class="act-btn danger" @click.stop="del(n.id)">删除</button>
        </div>
      </div>
      <el-empty v-if="notes.length === 0 && !loading" description="暂无笔记" />
      <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
    </div>
    <div class="pagination" v-if="total > size">
      <el-pagination small layout="prev, pager, next" :total="total" :page-size="size" :current-page="page"
        @current-change="onPageChange" />
    </div>
    <BottomNavT active="plaza" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { noteApi } from '@/api/note'
import BottomNavT from '@/components/BottomNavT.vue'

const route = useRoute()
const curType = ref('all')
const curSub = ref((route.query.subject) || 'all')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const loading = ref(false)
const notes = ref([])

const tabs = [
  { label: '全部', value: 'all' },
  { label: '👨‍🏫 老师干货', value: 'TEACHER' },
  { label: '👩‍🎓 同学分享', value: 'STUDENT' }
]
const subjects = [
  { label: '全部', value: 'all' },
  { label: '计算机', value: 'cs' },
  { label: '高数', value: 'math' },
  { label: '英语', value: 'eng' },
  { label: '其他', value: 'other' }
]

function parseTags(tags) {
  if (!tags) return []
  if (Array.isArray(tags)) return tags
  if (typeof tags === 'string') {
    try { return JSON.parse(tags) } catch { return tags.split(',').map((t) => t.trim()) }
  }
  return []
}

async function fetchNotes() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    if (curType.value !== 'all') params.type = curType.value
    if (curSub.value !== 'all') params.subject = curSub.value
    const res = await noteApi.list(params)
    notes.value = res.records || []
    total.value = res.total || 0
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
}

function onPageChange(p) { page.value = p; fetchNotes() }

async function del(id) {
  try {
    await ElMessageBox.confirm('确认删除该笔记？', '提示', { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' })
    await noteApi.delete(id)
    ElMessage.success('已删除')
    notes.value = notes.value.filter(n => n.id !== id)
  } catch { }
}

onMounted(() => { fetchNotes() })
</script>

<style scoped>
.page {
  padding-bottom: 80px;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  position: sticky;
  top: 0;
  z-index: 10
}

.bar h1 {
  font-size: 19px;
  font-weight: 700;
  color: var(--primary);
  flex: 1
}

.btn-add {
  background: var(--primary);
  color: #fff;
  border: none;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 11px;
  font-weight: 600;
  cursor: pointer
}

.tabs {
  display: flex;
  gap: 12px;
  padding: 10px 14px 0;
  overflow-x: auto;
  scrollbar-width: none
}

.tabs button {
  font-size: 12px;
  color: var(--sub);
  padding: 6px 14px;
  border-radius: 16px;
  cursor: pointer;
  white-space: nowrap;
  border: none;
  background: transparent
}

.tabs button.active {
  background: var(--primary);
  color: #fff;
  font-weight: 600
}

.filter-row {
  padding: 8px 14px;
  display: flex;
  gap: 6px;
  overflow-x: auto;
  scrollbar-width: none
}

.filter-row button {
  font-size: 10px;
  padding: 4px 10px;
  border-radius: 12px;
  border: 1.5px solid rgba(0, 0, 0, .08);
  color: var(--sub);
  cursor: pointer;
  white-space: nowrap;
  background: transparent
}

.filter-row button.active {
  border-color: var(--accent);
  background: rgba(240, 160, 80, .08);
  color: var(--accent-deep);
  font-weight: 600
}

.list {
  padding: 0 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 8px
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
  font-weight: 700
}

.desc {
  font-size: 12px;
  color: var(--sub);
  margin: 4px 0
}

.meta {
  display: flex;
  justify-content: space-between;
  font-size: 10px;
  color: var(--sub)
}

.ba {
  font-size: 9px;
  padding: 2px 6px;
  border-radius: 6px;
  background: rgba(58, 143, 143, .1);
  color: var(--primary);
  margin-right: 4px
}

.stars {
  color: var(--accent-deep);
  font-weight: 600
}

.tags {
  margin-top: 6px
}

.tg {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 9px
}

.tg.g {
  background: rgba(58, 143, 143, .1);
  color: var(--primary)
}

.tg.o {
  background: rgba(240, 160, 80, .12);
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

.pagination {
  display: flex;
  justify-content: center;
  padding: 16px 0
}
</style>