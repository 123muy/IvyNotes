<template>
  <div class="page teacher-theme">
    <div class="bar">
      <h1>👨‍🎓 学生与班级</h1>
    </div>
    <div class="classtabs">
      <button v-for="c in classes" :key="c.value" :class="{ active: curClass === c.value }"
        @click="curClass = c.value; filter()">{{ c.label }}</button>
    </div>
    <div class="stats">
      <div class="sc">
        <div class="n">{{ allStudents.length }}</div>
        <div class="l">学生数</div>
      </div>
      <div class="sc" @click="$router.push('/teacher/plaza')" style="cursor:pointer">
        <div class="n">{{ totalNotes }}</div>
        <div class="l">笔记数 ›</div>
      </div>
      <div class="sc" @click="$router.push('/teacher/active-today')" style="cursor:pointer">
        <div class="n">{{ activeCount }}</div>
        <div class="l">今日活跃 ›</div>
      </div>
    </div>
    <div class="classinfo" v-if="curClassInfo">
      <h4>{{ curClassInfo.name || curClassInfo.className }}</h4>
      <p>班导师：{{ curClassInfo.teacherName }} · 邀请码：{{ curClassInfo.inviteCode }} · {{ curClassInfo.studentCount || 0 }}人
      </p>
    </div>
    <div class="searchrow">
      <input placeholder="🔍 搜索..." v-model="keyword" @input="filter()" />
      <button @click="toggleSort">{{ sortAsc ? '📊 升序' : '📊 降序' }}</button>
    </div>
    <div class="slist">
      <div v-for="s in filteredStudents" :key="s.id" class="sitem" @click="$router.push('/user/' + s.id)">
        <div class="sav" :style="{ background: getColor(s.id) }">{{ (s.realName || s.name || '').charAt(0) }}</div>
        <div class="sif">
          <div class="nm">{{ s.realName || s.name }}</div>
          <div class="ds">{{ s.className || '' }} · {{ s.role || '学生' }}</div>
        </div>
        <div class="sst">
          <div class="v">{{ s.noteCount || 0 }}</div>
          <div class="l">笔记</div>
        </div>
      </div>
    </div>
    <div v-if="loading" style="text-align:center;padding:20px;color:var(--sub)">加载中...</div>
    <BottomNavT active="students" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { classApi } from '@/api/class'
import BottomNavT from '@/components/BottomNavT.vue'

const router = useRouter()
const curClass = ref('all')
const sortAsc = ref(false)
const keyword = ref('')
const loading = ref(true)
const allStudents = ref([])
const classList = ref([])
const curClassInfo = ref(null)
const totalNotes = ref(0)
const activeCount = ref(0)

const classes = computed(() => {
  const base = [{ label: '🌐 全部学生', value: 'all' }]
  classList.value.forEach((c) => {
    base.push({ label: '🏫 ' + (c.name || c.className), value: String(c.id) })
  })
  return base
})

const colors = ['var(--primary)', 'var(--accent)', '#52C4A0', '#FFB7B2', '#3A8F8F']
function getColor(id) { return colors[id % colors.length] }

const filteredStudents = computed(() => {
  let list = allStudents.value
  if (curClass.value !== 'all') {
    list = list.filter((s) => s.classId === Number(curClass.value))
    const cls = classList.value.find((c) => c.id === Number(curClass.value))
    curClassInfo.value = cls || null
  } else {
    curClassInfo.value = null
  }
  if (keyword.value) list = list.filter((s) => (s.realName || s.name || '').includes(keyword.value))
  list = [...list].sort((a, b) => sortAsc.value ? (a.noteCount || 0) - (b.noteCount || 0) : (b.noteCount || 0) - (a.noteCount || 0))
  return list
})

function filter() { }
function toggleSort() { sortAsc.value = !sortAsc.value }

onMounted(async () => {
  try {
    // 获取教师的所有班级
    const teacherClasses = await classApi.listTeacher()
    classList.value = teacherClasses || []
    // 收集所有班级的学生
    const allStu = []
    for (const cls of classList.value) {
      try {
        const stu = await classApi.students(cls.id)
        const list = stu?.students || stu || []
        list.forEach((s) => { s.classId = cls.id; s.className = cls.name || cls.className })
        allStu.push(...list)
      } catch { }
    }
    allStudents.value = allStu
    totalNotes.value = allStu.reduce((sum, s) => sum + (s.noteCount || 0), 0)
    activeCount.value = Math.floor(allStu.length * 0.3) // 估算活跃数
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
  padding: 14px 16px;
  background: var(--card);
  position: sticky;
  top: 0;
  z-index: 10;
  border-bottom: 1px solid rgba(0, 0, 0, .04)
}

.bar h1 {
  font-size: 19px;
  font-weight: 700;
  color: var(--primary)
}

.classtabs {
  display: flex;
  gap: 8px;
  padding: 12px 14px 8px;
  overflow-x: auto;
  scrollbar-width: none
}

.classtabs button {
  font-size: 12px;
  color: var(--sub);
  padding: 6px 14px;
  border-radius: 16px;
  cursor: pointer;
  white-space: nowrap;
  border: none;
  background: var(--card);
  box-shadow: var(--shadow)
}

.classtabs button.active {
  background: var(--primary);
  color: #fff;
  font-weight: 600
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
  padding: 12px;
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

.classinfo {
  margin: 0 14px 10px;
  padding: 14px;
  background: var(--card);
  border-radius: 14px;
  box-shadow: var(--shadow)
}

.classinfo h4 {
  font-size: 15px;
  font-weight: 700;
  color: var(--primary)
}

.classinfo p {
  font-size: 11px;
  color: var(--sub)
}

.searchrow {
  padding: 0 14px 10px;
  display: flex;
  gap: 8px
}

.searchrow input {
  flex: 1;
  height: 38px;
  border: 1.5px solid rgba(0, 0, 0, .08);
  border-radius: 10px;
  padding: 0 12px;
  font-size: 12px;
  background: var(--card);
  outline: none
}

.searchrow button {
  height: 38px;
  padding: 0 14px;
  border-radius: 10px;
  border: 1.5px solid rgba(0, 0, 0, .08);
  background: var(--card);
  font-size: 11px;
  color: var(--sub);
  cursor: pointer
}

.slist {
  padding: 0 14px;
  display: flex;
  flex-direction: column;
  gap: 8px
}

.sitem {
  background: var(--card);
  border-radius: 12px;
  padding: 14px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer
}

.sav {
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

.sif {
  flex: 1;
  min-width: 0
}

.nm {
  font-size: 14px;
  font-weight: 600
}

.ds {
  font-size: 10px;
  color: var(--sub)
}

.sst {
  display: flex;
  gap: 10px;
  flex-shrink: 0;
  text-align: center
}

.v {
  font-size: 15px;
  font-weight: 700;
  color: var(--primary)
}
</style>