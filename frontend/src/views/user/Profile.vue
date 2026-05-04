<template>
  <div class="profile-page">
    <div class="page-header">
      <el-button
        v-if="isStudentProfile"
        class="profile-back-btn"
        text
        @click="goBackStudent"
      >
        <el-icon><ArrowLeft /></el-icon>
        返回
      </el-button>
      <h2>个人设置</h2>
      <p>可修改登录用户名与密码；真实姓名、邮箱、手机号等如需变更请联系管理员。</p>
    </div>

    <el-card class="profile-card" shadow="never">
      <template #header>
        <span>账号信息</span>
      </template>

      <el-form
        ref="usernameFormRef"
        :model="profileForm"
        :rules="usernameRules"
        label-width="100px"
        class="profile-form"
      >
        <el-form-item label="真实姓名">
          <el-input :model-value="profileForm.name || '—'" disabled />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="profileForm.username" placeholder="登录用户名" maxlength="20" show-word-limit />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input :model-value="profileForm.email || '—'" disabled />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input :model-value="profileForm.phone || '—'" disabled />
        </el-form-item>
        <el-form-item label="角色">
          <el-input :model-value="profileForm.roleName || getRoleDisplayName(profileForm.role)" disabled />
        </el-form-item>
        <el-form-item label="状态">
          <el-tag :type="profileForm.isActive ? 'success' : 'danger'">
            {{ profileForm.isActive ? '正常' : '禁用' }}
          </el-tag>
        </el-form-item>
        <el-form-item label="注册时间">
          <span>{{ formatDateTime(profileForm.createTime) }}</span>
        </el-form-item>
        <el-form-item label="最后登录">
          <span>{{ formatDateTime(profileForm.lastLoginTime) }}</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveUsername">保存用户名</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="profile-card" shadow="never">
      <template #header>
        <span>修改密码</span>
      </template>
      <el-form
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
        class="profile-form"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input
            v-model="passwordForm.currentPassword"
            type="password"
            placeholder="请输入当前密码"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="passwordLoading" @click="changePassword">修改密码</el-button>
          <el-button @click="resetPasswordForm">清空</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getUserInfo, updateProfile, changePassword as changePasswordApi } from '../../api/user'

const route = useRoute()
const router = useRouter()

const isStudentProfile = computed(() => route.name === 'UserPersonalSettings')

const goBackStudent = () => {
  router.push('/user/exam')
}

const saving = ref(false)
const passwordLoading = ref(false)
const usernameFormRef = ref()
const passwordFormRef = ref()

const profileForm = reactive({
  id: null,
  name: '',
  username: '',
  email: '',
  phone: '',
  role: '',
  roleName: '',
  isActive: true,
  createTime: null,
  lastLoginTime: null
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const usernameRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loadUserInfo = async () => {
  try {
    const response = await getUserInfo()
    if (response.code === 200 && response.data) {
      Object.assign(profileForm, response.data)
    } else {
      ElMessage.error(response.message || '获取用户信息失败')
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
    ElMessage.error('获取用户信息失败')
  }
}

const saveUsername = async () => {
  try {
    await usernameFormRef.value.validate()
    saving.value = true
    const response = await updateProfile({ username: profileForm.username.trim() })
    if (response.code === 200) {
      ElMessage.success('用户名已更新')
      if (response.data) {
        Object.assign(profileForm, response.data)
      }
      const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
      userInfo.username = profileForm.username
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
    }
  } catch (error) {
    console.error('更新用户名失败:', error)
  } finally {
    saving.value = false
  }
}

const changePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    passwordLoading.value = true
    const response = await changePasswordApi({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    if (response.code === 200) {
      ElMessage.success('密码修改成功')
      resetPasswordForm()
    }
  } catch (error) {
    console.error('修改密码失败:', error)
  } finally {
    passwordLoading.value = false
  }
}

const resetPasswordForm = () => {
  passwordForm.currentPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordFormRef.value?.resetFields()
}

const getRoleDisplayName = (role) => {
  const roleMap = {
    SUPER_ADMIN: '超级管理员',
    TEACHER: '教师',
    USER: '学生'
  }
  return roleMap[role] || role || '—'
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return '—'
  return new Date(dateTime).toLocaleString('zh-CN')
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.profile-back-btn {
  padding: 0 4px 0 0;
  margin: 0 0 10px -4px;
  height: auto;
  font-size: 14px;
  color: #606266;
}

.profile-back-btn:hover {
  color: #409eff;
}

.page-header h2 {
  margin: 0 0 8px 0;
  color: #303133;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.profile-card {
  margin-bottom: 20px;
}

.profile-form {
  max-width: 560px;
}
</style>
