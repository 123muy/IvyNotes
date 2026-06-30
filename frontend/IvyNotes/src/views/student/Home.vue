<template>
  <div class="page">
    <header class="header">
      <h1>🌿 IvyNotes</h1>
      <div class="avatar" @click="$router.push('/profile')">
        <el-avatar :size="36" :style="{ background: 'var(--accent)' }">{{ userStore.userInfo?.realName?.charAt(0) || '我'
          }}</el-avatar>
      </div>
    </header>
    <div class="container">
      <div class="section-hd"><span class="st">🔥 发现好笔记</span><span class="more" @click="$router.push('/plaza')">更多
          ›</span></div>
      <div class="inner-tabs">
        <button v-for="t in tabs" :key="t.value" :class="{ active: curTab === t.value }" @click="switchTab(t.value)">{{
          t.label }}</button>
      </div>
      <div v-if="curTab === 'teacher' || curTab === 'all'" class="scroll-x active">
        <div v-for="n in teacherNotes" :key="n.id" class="teacher-card" @click="$router.push('/detail/' + n.id)">
          <h3>{{ n.title }}</h3>
          <p>{{ n.authorName }} · ⭐ {{ n.starCount }}</p>
        </div>
      </div>
      <div v-if="curTab === 'student' || curTab === 'all'" class="scroll-x active"
        :style="curTab === 'all' ? { marginTop: '12px' } : {}">
        <div v-for="n in studentNotes" :key="n.id" class="teacher-card" @click="$router.push('/detail/' + n.id)">
          <h3>{{ n.title }}</h3>
          <p>{{ n.authorName }} · ⭐ {{ n.starCount }}</p>
        </div>
      </div>
      <div class="section-hd" style="margin-top:20px"><span class="st">📝 我的近期笔记</span></div>
      <div v-for="n in myNotes" :key="n.id" class="note-card" @click="$router.push('/detail/' + n.id)">
        <div class="nc-title">{{ n.title }}</div>
        <div class="nc-desc">{{ n.summary }}</div>
        <span v-for="(t, i) in parseTags(n.tags)" :key="t" class="tag" :class="i % 2 === 0 ? 'green' : 'pink'">{{ t
          }}</span>
      </div>
    </div>
    <div class="fab" @click="$router.push('/editor')">+</div>
    <BottomNav active="home" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { noteApi } from '@/api/note'
import BottomNav from '@/components/BottomNav.vue'

const userStore = useUserStore()
const curTab = ref('all')
const tabs = [
  { label: '全部', value: 'all' },
  { label: '👨‍🏫 老师干货', value: 'teacher' },
  { label: '👩‍🎓 同学分享', value: 'student' }
]
const teacherNotes = ref([])
const studentNotes = ref([])
const myNotes = ref([])

function parseTags(tags) {
  if (!tags) return []
  try { return JSON.parse(tags) } catch { return tags.split(',').map(t => t.trim()) }
}

async function switchTab(tab) {
  curTab.value = tab
  if (tab === 'teacher') {
    const res = await noteApi.list({ page: 1, size: 10, type: 'TEACHER' })
    teacherNotes.value = res.records || []
  } else if (tab === 'student') {
    const res = await noteApi.list({ page: 1, size: 10, type: 'STUDENT' })
    studentNotes.value = res.records || []
  }
}

onMounted(async () => {
  // DEBUG: 验证 Promise.all 中哪个接口失败
  const teacherPromise = noteApi.list({ page: 1, size: 10, type: 'TEACHER' })
  const studentPromise = noteApi.list({ page: 1, size: 10, type: 'STUDENT' })
  const myPromise = noteApi.myList({ page: 1, size: 5 })

  const teacherRes = await teacherPromise.catch(e => {
    console.error('DEBUG teacher fail', e)
    return null
  })
  const studentRes = await studentPromise.catch(e => {
    console.error('DEBUG student fail', e)
    return null
  })
  const myRes = await myPromise.catch(e => {
    console.error('DEBUG my fail', e)
    return null
  })

  console.log('DEBUG results:', { teacherRes, studentRes, myRes })

  teacherNotes.value = (teacherRes && teacherRes.records) || []
  studentNotes.value = (studentRes && studentRes.records) || []
  myNotes.value = (myRes && myRes.records) || []
})
</script>

<style scoped>
.page {
  padding-bottom: 90px
}

.header {
  padding: 20px 20px 10px;
  display: flex;
  justify-content: space-between;
  align-items: center
}

.header h1 {
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(90deg, var(--primary), var(--accent));
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent
}

.container {
  padding: 0 16px
}

.section-hd {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 10px 0 8px
}

.st {
  font-size: 16px;
  font-weight: 700
}

.more {
  font-size: 12px;
  color: var(--primary);
  cursor: pointer
}

.inner-tabs {
  display: flex;
  gap: 10px;
  margin-bottom: 12px
}

.inner-tabs button {
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 12px;
  background: var(--card);
  color: var(--sub);
  cursor: pointer;
  border: none
}

.inner-tabs button.active {
  background: var(--primary);
  color: #fff;
  font-weight: 600;
  box-shadow: 0 4px 10px rgba(82, 196, 160, .2)
}

.scroll-x {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  scrollbar-width: none
}

.scroll-x::-webkit-scrollbar {
  display: none
}

.teacher-card {
  min-width: 140px;
  background: var(--card);
  border-radius: 14px;
  padding: 14px;
  box-shadow: var(--shadow);
  cursor: pointer;
  flex-shrink: 0
}

.teacher-card h3 {
  font-size: 14px;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis
}

.teacher-card p {
  font-size: 11px;
  color: var(--sub)
}

.note-card {
  background: var(--card);
  border-radius: 16px;
  padding: 18px;
  margin-bottom: 14px;
  box-shadow: var(--shadow);
  cursor: pointer
}

.nc-title {
  font-size: 15px;
  font-weight: 700;
  margin-bottom: 4px
}

.nc-desc {
  font-size: 12px;
  color: var(--sub);
  margin-bottom: 8px
}

.tag {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 8px;
  font-size: 10px;
  font-weight: 500;
  margin-right: 4px;
  margin-top: 4px
}

.tag.green {
  background: rgba(82, 196, 160, .1);
  color: var(--primary)
}

.tag.pink {
  background: rgba(255, 183, 178, .15);
  color: var(--accent-deep)
}

.fab {
  position: fixed;
  bottom: 80px;
  right: 20px;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--accent));
  color: #fff;
  font-size: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(82, 196, 160, .3);
  z-index: 10
}
</style>
