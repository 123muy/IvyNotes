<template>
  <div class="page">
    <div class="profile-header">
      <div class="big-av" @click="$router.push('/profile/edit')">
        <svg viewBox="0 0 24 24" class="av-icon">
          <path
            d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
            fill="white" />
        </svg>
      </div>
      <div class="info">
        <h2 @click="$router.push('/profile/edit')">{{ userStore.userInfo?.realName || '未设置' }}</h2>
        <p>{{ userStore.userInfo?.username || '' }} · {{ userStore.role === 'TEACHER' ? '教师' : '学生' }}</p>
        <span class="badge" v-if="userStore.isTeacher">👨‍🏫 教师</span>
        <span class="badge" v-else>📝 笔记达人</span>
      </div>
    </div>
    <div class="stats-row">
      <div class="stat-card" @click="$router.push('/notes')">
        <div class="num">{{ myCount }}</div>
        <div class="lbl">我的笔记</div>
      </div>
      <div class="stat-card">
        <div class="num">{{ likeCount }}</div>
        <div class="lbl">获赞</div>
      </div>
      <div class="stat-card" @click="goToClass">
        <div class="num">{{ className }}</div>
        <div class="lbl">我的班级</div>
      </div>
    </div>
    <div class="section">
      <div class="st">笔记管理</div>
      <div class="menu">
        <div class="mi" @click="$router.push('/notes')"><span>📄</span>
          <div>
            <div class="ml">我的笔记</div>
            <div class="md">管理已发布的笔记</div>
          </div><span class="ar">›</span>
        </div>
        <div class="mi" @click="$router.push('/editor')"><span>✏️</span>
          <div>
            <div class="ml">写笔记</div>
            <div class="md">发布新笔记</div>
          </div><span class="ar">›</span>
        </div>
        <div class="mi" @click="$router.push('/plaza')"><span>📚</span>
          <div>
            <div class="ml">知识广场</div>
            <div class="md">浏览同学笔记和老师干货</div>
          </div><span class="ar">›</span>
        </div>
        <div class="mi" @click="goToClass"><span>🏫</span>
          <div>
            <div class="ml">我的班级</div>
            <div class="md">查看班级同学和笔记</div>
          </div><span class="ar">›</span>
        </div>
      </div>
    </div>
    <div class="section">
      <div class="st">互动</div>
      <div class="menu">
        <div class="mi" @click="$router.push('/messages')"><span>💬</span>
          <div>
            <div class="ml">消息中心</div>
            <div class="md">评论回复、收藏通知</div>
          </div><span class="ar">›</span>
        </div>
      </div>
    </div>
    <div class="section">
      <div class="st">账号设置</div>
      <div class="menu">
        <div class="mi" @click="$router.push('/profile/edit')"><span>👤</span>
          <div>
            <div class="ml">编辑资料</div>
            <div class="md">修改姓名、手机号等</div>
          </div><span class="ar">›</span>
        </div>
        <div class="mi" @click="$router.push('/profile/password')"><span>🔒</span>
          <div>
            <div class="ml">修改密码</div>
            <div class="md">更新登录密码</div>
          </div><span class="ar">›</span>
        </div>
      </div>
    </div>
    <button class="logout" @click="handleLogout">
      <svg viewBox="0 0 24 24" class="logout-icon">
        <path
          d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z" />
      </svg>
      <span>退出登录</span>
    </button>
    <BottomNav active="profile" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { noteApi } from '@/api/note'
import BottomNav from '@/components/BottomNav.vue'

const router = useRouter()
const userStore = useUserStore()
const myCount = ref(0)
const likeCount = ref(0)
const className = ref('未加入')

function goToClass() { router.push('/class/1') }

function handleLogout() { userStore.logout(); router.push('/login') }

onMounted(async () => {
  try {
    const res = await noteApi.myList({ page: 1, size: 1 })
    myCount.value = res?.total || 0
  } catch { }
})
</script>

<style scoped>
.page {
  padding-bottom: 90px
}

.profile-header {
  background: var(--card);
  padding: 36px 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  border-bottom: 1px solid rgba(0, 0, 0, .04)
}

.big-av {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--accent));
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(82, 196, 160, .2)
}

.av-icon {
  width: 30px;
  height: 30px
}

.info h2 {
  font-size: 20px;
  font-weight: 700;
  cursor: pointer
}

.info p {
  font-size: 12px;
  color: var(--sub);
  margin-top: 2px
}

.badge {
  display: inline-block;
  background: rgba(82, 196, 160, .12);
  color: var(--primary);
  font-size: 10px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
  margin-top: 4px
}

.stats-row {
  display: flex;
  gap: 10px;
  padding: 14px 16px
}

.stat-card {
  flex: 1;
  background: var(--card);
  border-radius: 14px;
  padding: 14px;
  box-shadow: var(--shadow);
  text-align: center;
  cursor: pointer
}

.stat-card:active {
  transform: scale(.97)
}

.num {
  font-size: 22px;
  font-weight: 700;
  color: var(--primary)
}

.lbl {
  font-size: 10px;
  color: var(--sub)
}

.section {
  margin: 0 14px 12px
}

.st {
  font-size: 12px;
  color: var(--sub);
  font-weight: 600;
  padding: 0 4px 8px;
  letter-spacing: 1px
}

.menu {
  background: var(--card);
  border-radius: 16px;
  box-shadow: var(--shadow);
  overflow: hidden
}

.mi {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid rgba(0, 0, 0, .02);
  cursor: pointer;
  gap: 12px;
  font-size: 14px
}

.mi:last-child {
  border: none
}

.ml {
  font-weight: 500
}

.md {
  font-size: 11px;
  color: var(--sub);
  margin-top: 2px
}

.ar {
  color: #ccc;
  flex-shrink: 0
}

.logout {
  margin: 24px 16px;
  width: calc(100% - 32px);
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #fff, #fef5f5);
  border: 1.5px solid rgba(224, 112, 96, .15);
  border-radius: 14px;
  color: #E07060;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all .2s
}

.logout:hover {
  background: linear-gradient(135deg, #fef5f5, #fde8e6);
  border-color: rgba(224, 112, 96, .3);
  box-shadow: 0 4px 12px rgba(224, 112, 96, .08);
  transform: translateY(-1px)
}

.logout:active {
  transform: scale(.97)
}

.logout-icon {
  width: 18px;
  height: 18px;
  fill: #E07060
}
</style>