<template>
  <div class="page teacher-theme">
    <div class="bar">
      <div>
        <h1>📊 工作台</h1><span class="sub">{{ userStore.userInfo?.realName || '' }}，下午好</span>
      </div>
      <div class="av" @click="$router.push('/teacher/profile')"><svg viewBox="0 0 24 24" class="av-icon">
          <path
            d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
            fill="white" />
        </svg></div>
    </div>
    <div class="stats">
      <div class="sc" @click="$router.push('/teacher/students')">
        <div class="ico">👨‍🎓</div>
        <div class="n">{{ dash.totalStudents || 0 }}</div>
        <div class="l">全部学生</div>
      </div>
      <div class="sc" @click="$router.push('/teacher/plaza')">
        <div class="ico">📝</div>
        <div class="n">{{ dash.totalNotes || 0 }}</div>
        <div class="l">笔记总数</div>
      </div>
      <div class="sc" @click="$router.push('/teacher/active-today')">
        <div class="ico">🔥</div>
        <div class="n">{{ dash.activeToday || 0 }}</div>
        <div class="l">今日活跃</div>
      </div>
      <div class="sc">
        <div class="ico">📊</div>
        <div class="n">{{ dash.avgNotes || '0' }}</div>
        <div class="l">人均笔记</div>
      </div>
    </div>
    <div class="sec">
      <div class="sh"><span class="st">📈 笔记趋势（近7天）</span></div>
      <div class="cd"><v-chart :option="trendOption" autoresize style="height:220px" /></div>
    </div>
    <div class="sec">
      <div class="sh"><span class="st">🏆 班级笔记排行</span></div>
      <div class="cd"><v-chart :option="rankOption" autoresize style="height:180px" /></div>
    </div>
    <div class="sec">
      <div class="sh"><span class="st">📊 学科分布</span></div>
      <div class="cd"><v-chart :option="subjectOption" autoresize style="height:220px" /></div>
    </div>
    <div class="sec">
      <div class="sh"><span class="st">🕐 最近动态</span></div>
      <div class="al">
        <div v-for="a in recentActivities" :key="a.id" class="ai" @click="goToActivity(a)">
          <div class="aa" :class="a.colorClass || 'tl'">{{ (a.userName || '?').charAt(0) }}</div>
          <div class="ain">
            <div class="nm">{{ a.userName || '系统' }} {{ a.action || '' }}</div>
            <div class="ds">{{ a.content || a.title || '' }}</div>
          </div>
          <span class="ait">{{ formatTime(a.createTime) }}</span>
        </div>
        <div v-if="recentActivities.length === 0 && !loading" class="ai">
          <div class="ain">
            <div class="nm">暂无动态</div>
          </div>
        </div>
      </div>
    </div>
    <div class="export-row"><el-button size="small" @click="handleExport">📥 导出笔记Excel</el-button></div>
    <BottomNavT active="dashboard" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { useUserStore } from '@/stores/user'
import { statsApi } from '@/api/stats'
import { exportApi } from '@/api/export'
import BottomNavT from '@/components/BottomNavT.vue'

use([CanvasRenderer, LineChart, BarChart, PieChart, GridComponent, TooltipComponent, LegendComponent])

const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const dash = ref({})
const recentActivities = ref([])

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

function goToActivity(a) {
  if (a.noteId) router.push('/detail/' + a.noteId)
}

// ECharts options - will be populated from API data
const trendOption = ref({
  grid: { top: 15, right: 15, bottom: 25, left: 35 },
  xAxis: { type: 'category', data: ['6/5', '6/6', '6/7', '6/8', '6/9', '6/10', '6/11'], axisLabel: { fontSize: 10, color: '#7F8C8D' } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } }, axisLabel: { fontSize: 10, color: '#7F8C8D' } },
  series: [{ data: [15, 22, 18, 28, 25, 35, 32], type: 'line', smooth: true, symbol: 'circle', symbolSize: 6, lineStyle: { color: '#3A8F8F', width: 2.5 }, itemStyle: { color: '#3A8F8F' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(58,143,143,.2)' }, { offset: 1, color: 'rgba(58,143,143,.02)' }] } } }]
})

const rankOption = ref({
  grid: { top: 5, right: 25, bottom: 15, left: 90 },
  xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } } },
  yAxis: { type: 'category', data: ['CS2022', 'CS2023', '软件工程', '英语专业'], axisLabel: { fontSize: 10, color: '#2C3E50' }, axisTick: { show: false }, axisLine: { show: false } },
  series: [{ data: [210, 156, 145, 98], type: 'bar', barWidth: 14, itemStyle: { borderRadius: [0, 5, 5, 0], color: (p) => ['rgba(58,143,143,.3)', 'rgba(58,143,143,.5)', 'rgba(58,143,143,.7)', '#3A8F8F'][p.dataIndex] }, label: { show: true, position: 'right', color: '#3A8F8F', fontSize: 10, fontWeight: 600 } }]
})

const subjectOption = ref({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0, textStyle: { fontSize: 10, color: '#7F8C8D' } },
  series: [{
    type: 'pie', radius: ['40%', '68%'], center: ['50%', '45%'], itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 }, label: { fontSize: 10 }, emphasis: { scaleSize: 10 },
    data: [
      { value: 165, name: '计算机', itemStyle: { color: '#3A8F8F' } },
      { value: 112, name: '高数', itemStyle: { color: '#52C4A0' } },
      { value: 98, name: '英语', itemStyle: { color: '#F0A050' } },
      { value: 85, name: '思政', itemStyle: { color: '#FFB7B2' } },
      { value: 52, name: '其他', itemStyle: { color: '#8BA89A' } }
    ]
  }]
})

async function handleExport() {
  try {
    await exportApi.exportNotes()
  } catch { /* 导出失败 */ }
}

onMounted(async () => {
  try {
    const data = await statsApi.dashboard()
    if (data) {
      dash.value = data
      // 趋势数据
      if (data.trendDates && data.trendValues) {
        trendOption.value = {
          ...trendOption.value,
          xAxis: { ...(trendOption.value).xAxis, data: data.trendDates },
          series: [{ ...(trendOption.value).series[0], data: data.trendValues }]
        }
      }
      // 班级排行
      if (data.classRankNames && data.classRankValues) {
        rankOption.value = {
          ...rankOption.value,
          yAxis: { ...(rankOption.value).yAxis, data: data.classRankNames },
          series: [{ ...(rankOption.value).series[0], data: data.classRankValues }]
        }
      }
      // 学科分布
      if (data.subjectData) {
        subjectOption.value = {
          ...subjectOption.value,
          series: [{ ...(subjectOption.value).series[0], data: data.subjectData }]
        }
      }
      // 最近动态
      if (data.recentActivities) {
        recentActivities.value = data.recentActivities.map((a, i) => ({
          ...a,
          colorClass: i % 2 === 0 ? 'tl' : 'gd'
        }))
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
  justify-content: space-between;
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
  color: var(--primary)
}

.sub {
  font-size: 11px;
  color: var(--sub)
}

.av {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--accent));
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(58, 143, 143, .2)
}

.av-icon {
  width: 20px;
  height: 20px
}

.stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
  padding: 12px 14px
}

.sc {
  background: var(--card);
  border-radius: 14px;
  padding: 14px;
  box-shadow: var(--shadow);
  cursor: pointer
}

.sc:active {
  transform: scale(.98)
}

.ico {
  font-size: 20px;
  margin-bottom: 4px
}

.n {
  font-size: 24px;
  font-weight: 700
}

.l {
  font-size: 10px;
  color: var(--sub);
  margin-top: 2px
}

.sec {
  margin: 0 14px 10px
}

.st {
  font-size: 14px;
  font-weight: 700
}

.cd {
  background: var(--card);
  border-radius: 14px;
  padding: 10px;
  box-shadow: var(--shadow)
}

.al {
  display: flex;
  flex-direction: column;
  gap: 8px
}

.ai {
  background: var(--card);
  border-radius: 12px;
  padding: 12px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer
}

.aa {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 600;
  font-size: 13px;
  flex-shrink: 0
}

.aa.tl {
  background: var(--primary)
}

.aa.gd {
  background: var(--accent)
}

.ain {
  flex: 1;
  min-width: 0
}

.nm {
  font-size: 13px;
  font-weight: 600
}

.ds {
  font-size: 10px;
  color: var(--sub);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap
}

.ait {
  font-size: 10px;
  color: var(--sub);
  flex-shrink: 0
}
</style>