<template>
  <div class="page">
    <div class="bar"><button class="btn-back" @click="$router.back()">←</button><span class="t">编辑资料</span></div>
    <div class="av-section">
      <div class="av" @click="changeAvatar"><svg viewBox="0 0 24 24" class="av-icon">
          <path
            d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"
            fill="white" />
        </svg></div>
      <p class="hint">点击更换头像</p>
    </div>
    <div class="form">
      <div class="fi"><span class="lbl">姓名</span><input v-model="form.realName" placeholder="请输入姓名" /></div>
      <div class="fi"><span class="lbl">学号</span><span class="val">{{ userStore.userInfo?.username || '' }}</span></div>
      <div class="fi"><span class="lbl">手机</span><input v-model="form.phone" placeholder="绑定手机号" /></div>
      <div class="fi"><span class="lbl">邮箱</span><input v-model="form.email" placeholder="绑定邮箱" /></div>
      <div class="fi"><span class="lbl">院系</span><input v-model="form.department" placeholder="请输入院系" /></div>
    </div>
    <div class="form" style="margin-top:10px">
      <div class="fi c" @click="$router.push('/profile/password')"><span class="lbl">修改密码</span><span class="ar"
          style="margin-left:auto">›</span></div>
    </div>
    <button class="btn-save" @click="confirmSave" :disabled="saving">
      <svg viewBox="0 0 24 24" class="save-icon">
        <path
          d="M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z" />
      </svg>
      <span>{{ saving ? '保存中...' : '保存修改' }}</span>
    </button>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()
const saving = ref(false)
const form = reactive({ realName: '', phone: '', email: '', department: '' })

onMounted(() => {
  if (userStore.userInfo) {
    form.realName = userStore.userInfo.realName || ''
    form.phone = userStore.userInfo.phone || ''
    form.email = userStore.userInfo.email || ''
    form.department = userStore.userInfo.department || ''
  }
})

function changeAvatar() { ElMessage.info('更换头像功能开发中') }

async function confirmSave() {
  saving.value = true
  try {
    await ElMessageBox.confirm('确认保存修改？', '提示', { confirmButtonText: '确认修改', cancelButtonText: '取消', type: 'warning' })
    await userApi.updateMe({
      realName: form.realName,
      phone: form.phone,
      email: form.email,
      department: form.department
    })
    ElMessage.success('资料已保存')
    await userStore.fetchUserInfo()
    router.back()
  } catch { /* 取消或失败 */ }
  finally { saving.value = false }
}
</script>

<style scoped>
.page {
  padding-bottom: 80px;
  min-height: 100vh;
  background: var(--bg)
}

.bar {
  display: flex;
  align-items: center;
  padding: 12px 14px;
  background: var(--card);
  border-bottom: 1px solid rgba(0, 0, 0, .04);
  position: sticky;
  top: 0;
  z-index: 10;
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

.av-section {
  text-align: center;
  padding: 20px 0 10px
}

.av {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--primary), var(--accent));
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 8px;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(82, 196, 160, .2)
}

.av-icon {
  width: 34px;
  height: 34px
}

.hint {
  font-size: 11px;
  color: var(--sub)
}

.form {
  margin: 10px 14px;
  background: var(--card);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: var(--shadow)
}

.fi {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid rgba(0, 0, 0, .02)
}

.fi:last-child {
  border: none
}

.lbl {
  width: 60px;
  font-size: 13px;
  color: var(--sub);
  flex-shrink: 0
}

.fi input,
.val {
  flex: 1;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--text);
  background: transparent;
  text-align: right
}

.fi input:focus {
  border-bottom: 2px solid var(--primary)
}

.ar {
  color: #ccc
}

.c {
  cursor: pointer
}

.btn-save {
  margin: 20px 14px;
  width: calc(100% - 28px);
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, var(--primary), #3CC49C);
  color: #fff;
  border: none;
  border-radius: 14px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 6px 18px rgba(82, 196, 160, .25);
  transition: all .2s
}

.btn-save:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(82, 196, 160, .35);
  background: linear-gradient(135deg, #3CC49C, var(--primary))
}

.btn-save:active {
  transform: scale(.97)
}

.btn-save:disabled {
  opacity: .6;
  cursor: not-allowed
}

.save-icon {
  width: 18px;
  height: 18px;
  fill: #fff
}
</style>