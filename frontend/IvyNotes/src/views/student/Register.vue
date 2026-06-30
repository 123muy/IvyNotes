<template>
  <div class="page">
    <div class="logo">🌸 加入春藤</div>
    <el-form :model="form" :rules="rules" ref="f" size="large" class="frm">
      <el-form-item prop="realName"><el-input v-model="form.realName" placeholder="真实姓名" class="ci" /></el-form-item>
      <el-form-item prop="username"><el-input v-model="form.username" placeholder="学号 / 手机号"
          class="ci" /></el-form-item>
      <el-form-item prop="password"><el-input v-model="form.password" type="password" placeholder="设置密码" class="ci"
          show-password /></el-form-item>
      <el-form-item prop="confirmPwd"><el-input v-model="form.confirmPwd" type="password" placeholder="确认密码" class="ci"
          show-password /></el-form-item>
      <el-form-item><el-button class="btn" :loading="loading" @click="handleRegister" round>注
          册</el-button></el-form-item>
    </el-form>
    <p class="link">已有账号？<router-link to="/login">返回登录</router-link></p>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/request'

const router = useRouter()
const loading = ref(false)
const form = reactive({ realName: '', username: '', password: '', confirmPwd: '' })

const validateConfirm = (_rule, value, cb) => {
  if (value !== form.password) cb(new Error('两次密码不一致'))
  else cb()
}
const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入学号或手机号', trigger: 'blur' }],
  password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }],
  confirmPwd: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function handleRegister() {
  loading.value = true
  try {
    await request.post('/auth/register', {
      realName: form.realName,
      username: form.username,
      password: form.password
    })
    ElMessage.success('注册成功！请登录')
    router.push('/login')
  } catch { /* 错误已在拦截器处理 */ }
  finally { loading.value = false }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 20px;
  background: var(--bg)
}

.logo {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary);
  margin-bottom: 36px
}

.frm {
  width: 100%;
  max-width: 340px
}

.ci :deep(.el-input__wrapper) {
  border-radius: 12px;
  height: 48px;
  background: var(--card);
  box-shadow: var(--shadow);
  border: none
}

.btn {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: var(--primary);
  border: none;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 12px rgba(82, 196, 160, .3);
  margin-top: 8px
}

.link {
  margin-top: 25px;
  font-size: 13px;
  color: var(--sub)
}

.link a {
  color: var(--primary);
  font-weight: 500
}
</style>