<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">←</button><span class="title">🏫 班级详情</span></div>
    <div class="info" v-if="classInfo">
      <h3>{{ classInfo.name || classInfo.className }}</h3>
      <p>班导师：{{ classInfo.teacherName }} · {{ classInfo.studentCount || 0 }}名学生</p>
    </div>
    <div class="stats" v-if="classInfo">
      <div class="sc">
        <div class="n">{{ classInfo.studentCount || 0 }}</div>
        <div class="l">同学</div>
      </div>
      <div class="sc">
        <div class="n">{{ classInfo.noteCount || 0 }}</div>
        <div class="l">笔记</div>
      </div>
      <div class="sc">
        <div class="n">{{ classInfo.activeToday || 0 }}</div>
        <div class="l">今日活跃</div>
      </div>
    </div>
    <div class="section" v-if="students.length > 0">
      <div class="sh">👨‍🎓 班级同学</div>
      <div v-for="s in students" :key="s.id" class="si" @click="$router.push('/user/' + s.id)">
        <div class="av sm" :style="{ background: getColor(s.id) }">{{ (s.realName || s.name || '').charAt(0) }}</div>
        <div class="if">
          <div class="nm">{{ s.realName || s.name }}</div>
          <div class="ds">{{ s.username || s.role || '' }}</div>
        </div>
        <div class="st">{{ s.noteCount || 0 }}篇</div>
      </div>
    </div>
    <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
    <el-empty v-if="!loading && !classInfo" description="班级不存在" :image-size="80" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { classApi } from '@/api/class'

const route = useRoute()
const loading = ref(true)
const classInfo = ref(null)
const students = ref([])

const colors = ['var(--primary)', 'var(--accent)', '#52C4A0', '#FFB7B2', '#3A8F8F']
function getColor(id) { return colors[id % colors.length] }

onMounted(async () => {
  const id = Number(route.params.id)
  if (!id) { loading.value = false; return }
  try {
    const [info, stuList] = await Promise.all([
      classApi.detail(id),
      classApi.students(id)
    ])
    classInfo.value = info
    students.value = stuList?.students || stuList || []
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
})
</script>

<style scoped>
.page {
  min-height: 100vh;
  padding-bottom: 80px;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: var(--card);
  position: sticky;
  top: 0;
  z-index: 10;
  gap: 8px;
  border-bottom: 1px solid rgba(0, 0, 0, .04)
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

.info {
  margin: 10px 14px;
  padding: 14px;
  background: var(--card);
  border-radius: 14px;
  box-shadow: var(--shadow)
}

.info h3 {
  font-size: 17px;
  font-weight: 700;
  color: var(--primary)
}

.info p {
  font-size: 11px;
  color: var(--sub);
  margin-top: 4px
}

.stats {
  display: flex;
  gap: 8px;
  padding: 0 14px 10px
}

.sc {
  flex: 1;
  background: var(--card);
  border-radius: 12px;
  padding: 10px;
  box-shadow: var(--shadow);
  text-align: center
}

.n {
  font-size: 20px;
  font-weight: 700;
  color: var(--primary)
}

.l {
  font-size: 9px;
  color: var(--sub)
}

.section {
  margin: 0 14px 10px
}

.sh {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 8px
}

.si {
  background: var(--card);
  border-radius: 12px;
  padding: 10px 14px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  cursor: pointer
}

.av.sm {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 14px
}

.if {
  flex: 1
}

.if .nm {
  font-size: 13px;
  font-weight: 600
}

.ds {
  font-size: 10px;
  color: var(--sub)
}

.st {
  font-size: 13px;
  font-weight: 700;
  color: var(--primary)
}
</style>