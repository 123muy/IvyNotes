<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">←</button><span class="t">修改密码</span></div>
    <div class="form">
      <label>原密码</label><input v-model="form.oldPassword" type="password" placeholder="请输入原密码" />
      <label>新密码</label><input v-model="form.newPassword" type="password" placeholder="请输入新密码（6位以上）" />
      <label>确认新密码</label><input v-model="form.confirmPwd" type="password" placeholder="请再次输入新密码" />
      <p class="hint">密码需包含字母和数字，长度6-20位</p>
    </div>
    <button class="btn-save" @click="save" :disabled="saving">{{ saving ? '修改中...' : '确认修改' }}</button>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { userApi } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const saving = ref(false)
const form = reactive({ oldPassword: '', newPassword: '', confirmPwd: '' })

async function save() {
  if (!form.oldPassword || !form.newPassword) { ElMessage.warning('请填写完整'); return }
  if (form.newPassword.length < 6) { ElMessage.warning('新密码至少6位'); return }
  if (form.newPassword !== form.confirmPwd) { ElMessage.warning('两次密码不一致'); return }
  saving.value = true
  try {
    await userApi.updatePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    router.push('/login')
  } catch { /* 错误已在拦截器处理 */ }
  finally { saving.value = false }
}
</script>

<style scoped>
.page {
  min-height: 100vh;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  gap: 8px
}

.btn-back {
  background: none;
  border: none;
  font-size: 15px;
  color: var(--primary);
  cursor: pointer;
  font-weight: 500
}

.t {
  font-size: 15px;
  font-weight: 600
}

.form {
  margin: 20px 14px;
  padding: 16px;
  background: var(--card);
  border-radius: 16px;
  box-shadow: var(--shadow)
}

.form label {
  display: block;
  font-size: 12px;
  color: var(--sub);
  margin: 12px 0 4px
}

.form label:first-child {
  margin-top: 0
}

.form input {
  width: 100%;
  height: 44px;
  border: 1.5px solid rgba(0, 0, 0, .08);
  border-radius: 12px;
  padding: 0 14px;
  font-size: 14px;
  outline: none;
  background: var(--bg);
  color: var(--text)
}

.form input:focus {
  border-color: var(--primary)
}

.hint {
  font-size: 10px;
  color: var(--sub);
  margin-top: 4px
}

.btn-save {
  margin: 20px 14px;
  width: calc(100% - 28px);
  height: 46px;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 14px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(58, 143, 143, .3)
}

.btn-save:disabled {
  opacity: .6;
  cursor: not-allowed
}
</style>