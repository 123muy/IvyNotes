<template>
  <div class="login-page">
    <transition name="splash">
      <div v-if="showSplash" class="splash-screen">
        <div class="splash-glow glow-green"></div>
        <div class="splash-glow glow-pink"></div>
        <div class="splash-logo">🌿 IvyNotes</div>
        <div class="splash-sub">春藤笔记 · 拾光</div>
      </div>
    </transition>
    <div class="login-container">
      <div class="login-header">
        <h1>欢迎回来 <span class="pink-icon">🌸</span></h1>
        <p>继续你的春藤学习笔记之旅</p>
      </div>
      <el-form ref="formRef" :model="form" :rules="rules" size="large" class="form-wrap">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="手机号 / 学号" :prefix-icon="User" class="custom-input" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" :prefix-icon="Lock" show-password
            class="custom-input" />
        </el-form-item>
        <el-form-item>
          <el-button class="login-btn" :loading="loading" @click="handleLogin" round>登 录</el-button>
        </el-form-item>
      </el-form>
      <div class="login-links">
        <router-link to="/register" class="link-green">新用户注册</router-link>
        <a href="javascript:;" class="link-pink" @click="forgotPwd">忘记密码？</a>
      </div>
      <div class="login-footer-decor">
        <span class="dot pink"></span><span class="dot green"></span><span class="dot pink"></span>
        <span>春藤·拾光</span>
        <span class="dot green"></span><span class="dot pink"></span><span class="dot green"></span>
      </div>
      <div class="teacher-entry"><router-link to="/teacher/login">👨‍🏫 教师端入口</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const showSplash = ref(true)
const form = reactive({ username: 'S2022001', password: '123456' })
const rules = {
  username: [{ required: true, message: '请输入手机号或学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}
onMounted(() => { setTimeout(() => { showSplash.value = false }, 2600) })
async function handleLogin() {
  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('✅ 登录成功！欢迎回到春藤笔记 🌿')
    router.push('/home')
  } catch { /* 登录失败 */ }
  finally { loading.value = false }
}
function forgotPwd() { ElMessage.info('🌸 重置链接已发送至绑定手机/邮箱') }
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: var(--bg);
  overflow: hidden
}

.splash-screen {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: var(--bg);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center
}

.splash-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(60px);
  opacity: .5
}

.glow-green {
  width: 200px;
  height: 200px;
  background: var(--primary);
  top: 30%;
  left: 20%;
  animation: pulseGlow 2s infinite alternate
}

.glow-pink {
  width: 180px;
  height: 180px;
  background: var(--accent);
  bottom: 30%;
  right: 20%;
  animation: pulseGlow 2s infinite alternate 1s
}

.splash-logo {
  font-size: 36px;
  font-weight: 800;
  color: var(--primary);
  z-index: 1001
}

.splash-sub {
  font-size: 14px;
  color: var(--sub);
  margin-top: 10px;
  letter-spacing: 4px;
  z-index: 1001
}

.splash-leave-active {
  transition: opacity .6s
}

.splash-leave-to {
  opacity: 0;
  pointer-events: none
}

@keyframes pulseGlow {
  from {
    transform: scale(1);
    opacity: .4
  }

  to {
    transform: scale(1.2);
    opacity: .6
  }
}

.login-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px
}

.login-header {
  text-align: center;
  margin-bottom: 32px
}

.login-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: var(--text);
  margin-bottom: 6px
}

.pink-icon {
  color: var(--accent)
}

.login-header p {
  font-size: 13px;
  color: var(--sub)
}

.form-wrap {
  width: 100%;
  max-width: 340px
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  border: none;
  box-shadow: var(--shadow);
  background: var(--card);
  height: 48px
}

.custom-input :deep(.is-focus) {
  box-shadow: 0 0 0 2px rgba(82, 196, 160, .2) !important
}

.login-btn {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  background: var(--primary);
  border: none;
  box-shadow: 0 4px 12px rgba(82, 196, 160, .3);
  margin-top: 8px
}

.login-btn:active {
  transform: scale(.98)
}

.login-links {
  display: flex;
  justify-content: space-between;
  width: 100%;
  max-width: 340px;
  margin-top: 16px;
  font-size: 13px
}

.link-green {
  color: var(--primary)
}

.link-pink {
  color: var(--accent-deep)
}

.login-footer-decor {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 40px;
  font-size: 11px;
  color: var(--sub)
}

.login-footer-decor .dot {
  width: 6px;
  height: 6px;
  border-radius: 50%
}

.dot.pink {
  background: var(--accent)
}

.dot.green {
  background: var(--primary)
}

.teacher-entry {
  margin-top: 28px;
  font-size: 12px
}

.teacher-entry a {
  color: var(--sub)
}

.teacher-entry a:hover {
  color: var(--primary)
}
</style>
