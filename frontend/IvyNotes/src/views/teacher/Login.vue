<template>
  <div class="login-wrapper teacher-theme">
    <transition name="splash">
      <div v-if="showSplash" class="splash-screen">
        <div class="splash-glow sg1"></div>
        <div class="splash-glow sg2"></div>
        <div class="splash-logo"><svg viewBox="0 0 24 24" class="logo-svg">
            <path
              d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
              fill="white" />
          </svg> IvyNotes</div>
        <div class="splash-sub">教师工作台 · 拾光</div>
      </div>
    </transition>
    <div class="bg-circle c1"></div>
    <div class="bg-circle c2"></div>
    <div class="bg-circle c3"></div>
    <div class="login-card">
      <div class="badge">👨‍🏫 教师端</div>
      <h1>IvyNotes</h1>
      <p class="sub">教师工作台 · 数据驱动教学</p>
      <el-form :model="form" size="large" :rules="rules" ref="formRef">
        <el-form-item prop="username"><el-input v-model="form.username" placeholder="工号 / 手机号"
            size="large" /></el-form-item>
        <el-form-item prop="password"><el-input v-model="form.password" type="password" placeholder="密码" show-password
            size="large" /></el-form-item>
        <el-form-item><el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin" round>登
            录</el-button></el-form-item>
      </el-form>
      <div class="links"><router-link to="/teacher/register" class="link-green">新教师注册</router-link><a
          href="javascript:;" class="link-amber" @click="forgotPwd">忘记密码？</a></div>
      <div class="footer-link"><router-link to="/login">← 学生端登录</router-link></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'; import { useRouter } from 'vue-router'; import { useUserStore } from '@/stores/user'; import { ElMessage } from 'element-plus'
const router = useRouter(); const userStore = useUserStore(); const loading = ref(false); const showSplash = ref(true)
const form = reactive({ username: 'T2022001', password: '123456' })
const rules = { username: [{ required: true, message: '请输入工号或手机号', trigger: 'blur' }], password: [{ required: true, message: '请输入密码', trigger: 'blur' }] }
onMounted(() => { setTimeout(() => { showSplash.value = false }, 2000) })
async function handleLogin() { loading.value = true; try { await userStore.login(form); ElMessage.success('登录成功！'); router.push('/teacher/dashboard') } catch { /* 登录失败，错误已在拦截器中提示 */ } finally { loading.value = false } }
function forgotPwd() { ElMessage.info('🔑 重置链接已发送至绑定邮箱') }
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: var(--bg);
  overflow: hidden;
  position: relative
}

.splash-screen {
  position: fixed;
  inset: 0;
  z-index: 1001;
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
  opacity: .45
}

.sg1 {
  width: 220px;
  height: 220px;
  background: var(--primary);
  top: 25%;
  left: 15%;
  animation: pulseGlow 2s infinite alternate
}

.sg2 {
  width: 200px;
  height: 200px;
  background: var(--accent);
  bottom: 25%;
  right: 15%;
  animation: pulseGlow 2s infinite alternate 1s
}

.splash-logo {
  font-size: 36px;
  font-weight: 800;
  color: var(--primary);
  z-index: 1002;
  display: flex;
  align-items: center;
  gap: 8px
}

.logo-svg {
  width: 40px;
  height: 40px;
  background: var(--primary);
  border-radius: 50%;
  padding: 8px
}

.splash-sub {
  font-size: 14px;
  color: var(--sub);
  margin-top: 8px;
  letter-spacing: 4px;
  z-index: 1002
}

.splash-leave-active {
  transition: opacity .5s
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
    opacity: .5
  }
}

.bg-circle {
  position: fixed;
  border-radius: 50%;
  opacity: .06;
  z-index: 0
}

.c1 {
  width: 300px;
  height: 300px;
  background: var(--primary);
  top: -100px;
  right: -80px
}

.c2 {
  width: 250px;
  height: 250px;
  background: var(--accent);
  bottom: -80px;
  left: -60px
}

.c3 {
  width: 180px;
  height: 180px;
  background: var(--primary);
  top: 40%;
  left: 60%
}

.login-card {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 400px;
  padding: 36px 28px;
  background: var(--card);
  border-radius: 20px;
  box-shadow: var(--shadow)
}

.badge {
  display: inline-block;
  background: rgba(240, 160, 80, .12);
  color: var(--accent-deep);
  font-size: 11px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 20px;
  margin-bottom: 16px
}

h1 {
  font-size: 26px;
  font-weight: 700;
  color: var(--primary);
  margin-bottom: 4px
}

.sub {
  font-size: 13px;
  color: var(--sub);
  margin-bottom: 28px
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px
}

.links {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-top: 16px
}

.link-green {
  color: var(--primary)
}

.link-amber {
  color: var(--accent-deep)
}

.footer-link {
  text-align: center;
  font-size: 13px;
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px solid rgba(0, 0, 0, .04)
}
</style>
