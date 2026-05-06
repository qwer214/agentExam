<template>
  <div class="login-container app-auth">
    <div class="login-bg" aria-hidden="true" />

    <div class="login-side">
      <div class="login-box app-card app-auth__panel">
        <div class="login-header">
          <div class="logo">
            <div class="logo-icon app-brand-icon">考</div>
            <div class="logo-text">在线考试系统</div>
          </div>
          <h2>用户登录</h2>
          <p>欢迎回来</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="loginRules"
          class="login-form"
          @submit.prevent="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
            />
          </el-form-item>
          
          <el-form-item prop="captcha">
            <div class="captcha-container">
              <el-input
                v-model="loginForm.captcha"
                placeholder="请输入验证码"
                prefix-icon="Key"
                size="large"
                class="captcha-input"
              />
              <div class="captcha-image" @click="refreshCaptcha">
                <img v-if="captchaUrl" :src="captchaUrl" alt="验证码" />
                <span v-else>点击获取验证码</span>
              </div>
            </div>
          </el-form-item>
          
          <el-form-item>
            <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              立即登录
            </el-button>
          </el-form-item>
          
          <!-- <div class="register-link">
            还没有账号？
            <router-link to="/register">立即注册</router-link>
          </div> -->
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, getCaptcha } from '../api/user'

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)
const captchaUrl = ref('')

const loginForm = reactive({
  username: '',
  password: '',
  captcha: '',
  rememberMe: false
})

// 表单验证规则
const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 6, message: '验证码长度在 4 到 6 个字符', trigger: 'blur' }
  ]
}

// 获取验证码
const refreshCaptcha = async () => {
  try {
    const response = await getCaptcha()
    captchaUrl.value = `data:image/png;base64,${response.data.image}`
    // 存储验证码ID用于后端验证
    localStorage.setItem('captchaId', response.data.captchaId)
  } catch (error) {
    ElMessage.error('获取验证码失败')
  }
}

// 登录处理
const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  try {
    await loginFormRef.value.validate()
    loading.value = true
    
    const { username, password, captcha, rememberMe } = loginForm
    const captchaId = localStorage.getItem('captchaId')

    const response = await login({ 
      username, 
      password, 
      captcha, 
      captchaId,
      rememberMe 
    })
    
    // 保存token和用户信息
    localStorage.setItem('token', response.data.token)
    localStorage.setItem('userInfo', JSON.stringify(response.data.userInfo))
    
    ElMessage.success('登录成功！')
    
    // 跳转到成功页面，显示用户信息
    router.push('/success')
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

// 检查是否有保存的登录信息（简化版本，主要让路由守卫处理）
const checkSavedLoginInfo = () => {
  // 这里不再自动跳转，让路由守卫来处理
  // 如果需要，可以在这里添加一些初始化逻辑
  
  // 添加一些调试信息
  const token = localStorage.getItem('token')
  const rememberMe = localStorage.getItem('remember_me')
  const rememberToken = localStorage.getItem('remember_token')
  
  console.log('当前登录状态:', {
    hasToken: !!token,
    hasRememberMe: rememberMe === 'true',
    hasRememberToken: !!rememberToken
  })
}

// 页面加载时获取验证码和检查登录状态
onMounted(() => {
  refreshCaptcha()
  checkSavedLoginInfo()
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: stretch;
  background: transparent;
}

.login-bg {
  flex: 1;
  min-width: 0;
  position: relative;
  overflow: hidden;
  background:
    radial-gradient(1000px 600px at 20% 20%, rgba(37, 99, 235, 0.22) 0%, rgba(37, 99, 235, 0) 60%),
    radial-gradient(900px 520px at 70% 60%, rgba(124, 58, 237, 0.20) 0%, rgba(124, 58, 237, 0) 62%),
    linear-gradient(135deg, rgba(15, 23, 42, 0.06), rgba(255, 255, 255, 0.0));
}

.login-bg::after {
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

.login-side {
  width: 540px;
  flex: 0 0 540px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 48px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(16px);
  border-left: 1px solid rgba(17, 24, 39, 0.08);
}

.login-box {
  position: relative;
  width: 100%;
  max-width: 420px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
  gap: 8px;
}

.logo-icon {
  font-size: 20px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: rgba(15, 23, 42, 0.92);
  letter-spacing: 1px;
}

.login-header h2 {
  color: rgba(15, 23, 42, 0.92);
  margin-bottom: 8px;
  font-size: 28px;
}

.login-header p {
  color: rgba(15, 23, 42, 0.72);
  font-size: 14px;
}

.login-form {
  margin-top: 20px;
}

.captcha-container {
  display: flex;
  gap: 12px;
}

.captcha-input {
  flex: 1;
}

.captcha-image {
  width: 130px;
  height: 45px;
  border: 1px solid rgba(17, 24, 39, 0.14);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: #ffffff;
  transition: all 0.3s;
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
}

.captcha-image:hover {
  border-color: rgba(37, 99, 235, 0.45);
  background: rgba(37, 99, 235, 0.04);
  box-shadow: 0 10px 22px rgba(37, 99, 235, 0.14);
  transform: translateY(-1px);
}

.captcha-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
  border-radius: 4px;
  image-rendering: -webkit-optimize-contrast;
  image-rendering: crisp-edges;
  image-rendering: pixelated;
}

.captcha-image span {
  color: #909399;
  font-size: 12px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  border-radius: 12px;
}
/* 
.register-link {
  text-align: center;
  margin-top: 20px;
  color: rgba(15, 23, 42, 0.72);
  font-size: 14px;
}

.register-link a {
  color: rgb(37, 99, 235);
  text-decoration: none;
}

.register-link a:hover {
  text-decoration: underline;
} 
*/
</style>
