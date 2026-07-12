<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="login-title">PMS-PLM 管理系统</h2>
      <el-form ref="formRef" :model="form" :rules="rules" size="large">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />
        </el-form-item>
        <el-form-item prop="captcha">
          <div class="captcha-row">
            <el-input v-model="form.captcha" placeholder="验证码" prefix-icon="Key" />
            <div class="captcha-img" v-html="captchaSvg" @click="refreshCaptcha" />
          </div>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.remember" label="记住密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleLogin">登 录</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const captchaSvg = ref('')

const form = reactive({ username: 'admin', password: '123456', captcha: '', remember: false })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captcha: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
}

function refreshCaptcha() {
  captchaSvg.value = '<svg width="100" height="36"><rect width="100" height="36" fill="#f0f2f5"/><text x="15" y="24" font-size="18" fill="#333">ABCD</text></svg>'
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login({ username: form.username, password: form.password, captcha: form.captcha })
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e: any) {
    ElMessage.error(e.message || '登录失败')
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(() => refreshCaptcha())
</script>

<style lang="scss" scoped>
.login-container {
  display: flex; align-items: center; justify-content: center; height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.login-box {
  width: 420px; padding: 40px; background: #fff; border-radius: 8px; box-shadow: 0 4px 30px rgba(0, 0, 0, 0.15);
  .login-title { text-align: center; margin-bottom: 30px; font-size: 22px; color: #303133; }
  .captcha-row { display: flex; gap: 12px; .captcha-img { cursor: pointer; flex-shrink: 0; } }
}
</style>
