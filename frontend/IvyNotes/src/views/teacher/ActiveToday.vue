<template>
  <div class="page teacher-theme">
    <div class="bar"><button class="btn-back" @click="$router.back()">← 返回</button>
      <h1>🔥 今日活跃学生</h1>
    </div>
    <div class="summary">
      <div class="sm">
        <div class="n">{{ activeCount }}</div>
        <div class="l">今日活跃</div>
      </div>
      <div class="sm">
        <div class="n">{{ newNoteCount }}</div>
        <div class="l">新笔记</div>
      </div>
      <div class="sm">
        <div class="n">{{ interactCount }}</div>
        <div class="l">互动数</div>
      </div>
    </div>
    <div class="list">
      <div v-for="s in students" :key="s.id" class="item" @click="$router.push('/user/' + s.id)">
        <div class="av" :style="{ background: getColor(s.id) }">{{ (s.realName || s.name || '').charAt(0) }}</div>
        <div class="info">
          <div class="nm">{{ s.realName || s.name }}</div>
          <div class="ds">{{ s.className || '' }} · {{ s.desc || '今日活跃' }}</div>
        </div>
        <div class="st"><span>📝 {{ s.noteCount || 0 }}</span><span>💬 {{ s.commentCount || 0 }}</span></div>
      </div>
      <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
      <el-empty v-if="!loading && students.length === 0" description="暂无活跃学生" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { statsApi } from '@/api/stats'

const loading = ref(true)
const students = ref([])
const activeCount = ref(0)
const newNoteCount = ref(0)
const interactCount = ref(0)

const colors = ['var(--primary)', 'var(--accent)', '#52C4A0', '#FFB7B2', '#3A8F8F']
function getColor(id) { return colors[id % colors.length] }

onMounted(async () => {
  try {
    const data = await statsApi.dashboard()
    if (data) {
      activeCount.value = data.activeToday || 0
      if (data.activeStudents) {
        students.value = data.activeStudents
        newNoteCount.value = data.activeStudents.reduce((s, stu) => s + (stu.noteCount || 0), 0)
        interactCount.value = data.activeStudents.reduce((s, stu) => s + (stu.commentCount || 0), 0)
      }
    }
  } catch { /* 使用默认数据 */ }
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
  padding: 14px 16px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  position: sticky;
  top: 0;
  z-index: 10;
  gap: 10px
}

.btn-back {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--primary);
  cursor: pointer;
  font-weight: 500
}

.bar h1 {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary)
}

.summary {
  padding: 12px 14px;
  display: flex;
  gap: 8px
}

.sm {
  flex: 1;
  background: var(--card);
  border-radius: 12px;
  padding: 12px;
  box-shadow: var(--shadow);
  text-align: center
}

.n {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary)
}

.l {
  font-size: 10px;
  color: var(--sub)
}

.list {
  padding: 0 14px;
  display: flex;
  flex-direction: column;
  gap: 8px
}

.item {
  background: var(--card);
  border-radius: 12px;
  padding: 12px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer
}

.item:active {
  transform: scale(.98)
}

.av {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  flex-shrink: 0
}

.info {
  flex: 1
}

.nm {
  font-size: 14px;
  font-weight: 600
}

.ds {
  font-size: 10px;
  color: var(--sub)
}

.st {
  display: flex;
  gap: 12px;
  font-size: 11px;
  color: var(--sub);
  flex-shrink: 0
}
</style>