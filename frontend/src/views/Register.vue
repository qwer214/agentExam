<template>
  <div class="register-container app-auth">
    <div class="register-bg" aria-hidden="true" />

    <div class="register-side">
      <div class="register-box app-card app-auth__panel">
        <div class="register-header">
          <div class="logo">
            <div class="logo-text">在线考试系统</div>
          </div>
          <h2>用户注册</h2>
          <p>欢迎加入我们</p>
        </div>

        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
          @submit.prevent="handleRegister"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item prop="name">
            <el-input
              v-model="registerForm.name"
              placeholder="请输入您的真实姓名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请确认密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>

          <el-form-item prop="phone">
            <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号"
              prefix-icon="Phone"
              size="large"
              maxlength="11"
            />
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱"
              prefix-icon="Message"
              size="large"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              立即注册
            </el-button>
          </el-form-item>

          <div class="login-link">
            已有账号？
            <router-link to="/login">立即登录</router-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register } from '../api/user'

const router = useRouter()
const registerFormRef = ref()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  name: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: ''
})

const registerRules = {
  name: [
    { required: true, message: '请输入您的真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '用户姓名长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!registerFormRef.value) return

  try {
    await registerFormRef.value.validate()
    loading.value = true

    const { name, username, password, phone, email } = registerForm
    await register({ name, username, password, phone, email })

    ElMessage.success('注册成功！')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: stretch;
  background: transparent;
}

.register-bg {
  flex: 1;
  min-width: 0;
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(1000px 600px at 20% 20%, rgba(37, 99, 235, 0.22) 0%, rgba(37, 99, 235, 0) 60%),
    radial-gradient(900px 520px at 70% 60%, rgba(124, 58, 237, 0.20) 0%, rgba(124, 58, 237, 0) 62%),
    linear-gradient(135deg, rgba(15, 23, 42, 0.06), rgba(255, 255, 255, 0));
}

.register-bg::after {
  content: "";
  position: absolute;
  inset: -2px;
  background-image:
    linear-gradient(rgba(15, 23, 42, 0.06) 1px, transparent 1px),
    linear-gradient(90deg, rgba(15, 23, 42, 0.06) 1px, transparent 1px);
  background-size: 48px 48px;
  opacity: 0.35;
  pointer-events: none;
}

.register-side {
  width: 540px;
  flex: 0 0 540px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 32px 48px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(16px);
  border-left: 1px solid rgba(17, 24, 39, 0.08);
  overflow-y: auto;
}

.register-box {
  position: relative;
  width: 100%;
  max-width: 420px;
}

.register-header {
  text-align: center;
  margin-bottom: 24px;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  gap: 8px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: rgba(15, 23, 42, 0.92);
  letter-spacing: 1px;
}

.register-header h2 {
  color: rgba(15, 23, 42, 0.92);
  margin-bottom: 8px;
  font-size: 28px;
}

.register-header p {
  color: rgba(15, 23, 42, 0.72);
  font-size: 14px;
}

.register-form {
  margin-top: 8px;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.register-form :deep(.el-input) {
  width: 100%;
}

.register-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 12px;
}

.login-link {
  text-align: center;
  margin-top: 16px;
  color: rgba(15, 23, 42, 0.72);
  font-size: 14px;
}

.login-link a {
  color: rgb(37, 99, 235);
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}

@media (max-width: 900px) {
  .register-container {
    flex-direction: column;
  }

  .register-bg {
    min-height: 180px;
    flex: 0 0 180px;
  }

  .register-side {
    width: 100%;
    flex: 1;
    border-left: none;
    border-top: 1px solid rgba(17, 24, 39, 0.08);
    padding: 32px 24px;
  }
}
</style>
