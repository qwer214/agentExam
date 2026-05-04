<template>
  <div class="teacher-layout">
    <!-- 侧边栏 -->
    <div class="sidebar">
      <div class="logo">
        <div class="logo-icon">考</div>
        <div class="logo-text">在线考试系统</div>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        @select="handleMenuSelect"
      >
        <el-menu-item index="dashboard">
          <el-icon><House /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="usage-flow">
          <el-icon><Guide /></el-icon>
          <span>使用流程</span>
        </el-menu-item>
        <el-menu-item index="student-management">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        <el-menu-item index="course-management">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="question-bank">
          <el-icon><Collection /></el-icon>
          <span>题库管理</span>
        </el-menu-item>
        <el-menu-item index="exam-grouping">
          <el-icon><Document /></el-icon>
          <span>组卷管理</span>
        </el-menu-item>
        <el-menu-item index="exam-management">
          <el-icon><List /></el-icon>
          <span>考试管理</span>
        </el-menu-item>
        <el-menu-item index="score-analysis">
          <el-icon><TrendCharts /></el-icon>
          <span>批改试卷</span>
        </el-menu-item>
        <el-menu-item index="monitoring">
          <el-icon><View /></el-icon>
          <span>监考中心</span>
        </el-menu-item>
        <el-menu-item index="settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </div>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航 -->
      <div class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-icon><User /></el-icon>
              <span>{{ userInfo.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人设置</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 内容区域 -->
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  House,
  Guide,
  Collection,
  Reading,
  Document,
  List,
  User,
  TrendCharts,
  View,
  Setting,
  ArrowDown
} from '@element-plus/icons-vue'
import { logout } from '../api/user'

const router = useRouter()
const route = useRoute()

const userInfo = ref({
  username: '',
  email: '',
  role: ''
})

// 当前激活的菜单
const activeMenu = ref('dashboard')

// 当前页面标题
const currentPageTitle = computed(() => {
  if (route.path.includes('/teacher/personal-settings')) {
    return '个人设置'
  }
  const titleMap = {
    'dashboard': '仪表盘',
    'usage-flow': '使用流程',
    'student-management': '学生管理',
    'course-management': '课程管理',
    'question-bank': '题库管理',
    'exam-grouping': '组卷管理',
    'exam-management': '考试管理',
    'score-analysis': '批改试卷',
    'monitoring': '监考中心',
    'settings': '系统设置'
  }
  return titleMap[activeMenu.value] || '仪表盘'
})

// 获取用户信息
const getUserInfo = () => {
  const storedUserInfo = localStorage.getItem('userInfo')
  if (storedUserInfo) {
    userInfo.value = JSON.parse(storedUserInfo)
  }
}

// 根据当前路由设置激活菜单
const setActiveMenuFromRoute = () => {
  const currentPath = route.path
  if (currentPath.includes('/teacher/usage-flow')) {
    activeMenu.value = 'usage-flow'
  } else if (currentPath.includes('/teacher/course-management')) {
    activeMenu.value = 'course-management'
  } else if (currentPath.includes('/teacher/question-bank') || currentPath.includes('/teacher/course-question-bank')) {
    activeMenu.value = 'question-bank'
  } else if (currentPath.includes('/teacher/exam-grouping') || currentPath.includes('/teacher/manual-paper-grouping')) {
    activeMenu.value = 'exam-grouping'
  } else if (currentPath.includes('/teacher/exam-management')) {
    activeMenu.value = 'exam-management'
  } else if (currentPath.includes('/teacher/student-management')) {
    activeMenu.value = 'student-management'
  } else if (currentPath.includes('/teacher/score-analysis')) {
    activeMenu.value = 'score-analysis'
  } else if (currentPath.includes('/teacher/dashboard')) {
    activeMenu.value = 'dashboard'
  }
  // 可以根据需要添加更多路由判断
}

// 菜单选择处理
const handleMenuSelect = (index) => {
  activeMenu.value = index
  
  // 根据菜单项跳转到对应页面
  const routeMap = {
    'dashboard': '/teacher/dashboard',
    'usage-flow': '/teacher/usage-flow',
    'student-management': '/teacher/student-management',
    'course-management': '/teacher/course-management',
    'question-bank': '/teacher/question-bank',
    'exam-grouping': '/teacher/exam-grouping',
    'exam-management': '/teacher/exam-management',
    'score-analysis': '/teacher/score-analysis',
    'monitoring': '/teacher/monitoring',
    'settings': '/teacher/settings'
  }
  
  const targetRoute = routeMap[index]
  if (targetRoute) {
    router.push(targetRoute)
  }
}

// 用户下拉菜单处理
const handleUserCommand = async (command) => {
  if (command === 'profile') {
    router.push('/teacher/personal-settings')
  } else if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      
      // 调用退出登录接口
      await logout()
      
      // 清除所有本地存储
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('captchaId')
      localStorage.removeItem('remember_token')
      localStorage.removeItem('remember_me')
      
      ElMessage.success('退出登录成功')
      router.push('/login')
    } catch (error) {
      if (error !== 'cancel') {
        console.error('退出登录失败:', error)
        ElMessage.error('退出登录失败')
      }
    }
  }
}

onMounted(() => {
  getUserInfo()
  setActiveMenuFromRoute()
})

// 监听路由变化
watch(() => route.path, () => {
  setActiveMenuFromRoute()
})
</script>

<style scoped>
.teacher-layout {
  height: 100vh;
  display: flex;
  background: transparent;
}

/* 侧边栏样式 */
.sidebar {
  width: 200px;
  flex: 0 0 200px;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(14px);
  border-right: 1px solid rgba(17, 24, 39, 0.08);
  display: flex;
  flex-direction: column;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.65);
  color: rgba(15, 23, 42, 0.92);
  gap: 8px;
  border-bottom: 1px solid rgba(17, 24, 39, 0.08);
}

.logo-icon {
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #2563eb 0%, #7c3aed 100%);
  color: white;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: bold;
  box-shadow: 0 10px 20px rgba(37, 99, 235, 0.22);
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  flex: 1;
  border: none;
  padding: 0;
  background: transparent;
}

.sidebar-menu .el-menu-item {
  height: 50px;
  line-height: 50px;
  padding: 0 20px;
  border-radius: 10px;
  margin: 6px 10px;
  color: rgba(15, 23, 42, 0.72) !important;
}

.sidebar-menu .el-menu-item:hover {
  background: rgba(37, 99, 235, 0.08) !important;
}

.sidebar-menu .el-menu-item.is-active {
  background: rgba(37, 99, 235, 0.12) !important;
  color: rgba(15, 23, 42, 0.92) !important;
  border-right: none;
  box-shadow: 0 8px 18px rgba(37, 99, 235, 0.14);
}

/* 主内容区样式 */
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.header {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(17, 24, 39, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: rgba(15, 23, 42, 0.74);
  padding: 8px 12px;
  border-radius: 10px;
  transition: all 0.3s;
  gap: 5px;
}

.user-info:hover {
  background: rgba(15, 23, 42, 0.06);
}

.main-content {
  flex: 1;
  background: transparent;
  overflow-y: auto;
  padding: 18px 18px 22px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 60px;
  }
  
  .logo-text {
    display: none;
  }
  
  .sidebar-menu .el-menu-item span {
    display: none;
  }
}
</style>
