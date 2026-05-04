<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="200px" class="sidebar">
        <div class="logo">
          <h3>系统管理</h3>
        </div>
        <el-menu
          :default-active="$route.path"
          class="sidebar-menu"
          router
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/admin/dashboard">
            <el-icon><House /></el-icon>
            <span>仪表盘</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/major-management" :route="{ path: '/admin/major-management' }">
            <el-icon><Reading /></el-icon>
            <span>专业管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/class-management" :route="{ path: '/admin/class-management' }">
            <el-icon><School /></el-icon>
            <span>班级管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/usage-doc" :route="{ path: '/admin/usage-doc' }">
            <el-icon><Document /></el-icon>
            <span>流程说明</span>
          </el-menu-item>
          
          <!-- <el-menu-item index="/admin/roles">
            <el-icon><UserFilled /></el-icon>
            <span>角色管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/permissions">
            <el-icon><Lock /></el-icon>
            <span>权限管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/menus">
            <el-icon><Menu /></el-icon>
            <span>菜单管理</span>
          </el-menu-item> -->
          <el-menu-item index="/admin/ip-access" :route="{ path: '/admin/ip-access' }">
            <el-icon><Monitor /></el-icon>
            <span>考试 IP 访问</span>
          </el-menu-item>
          <el-menu-item index="/admin/settings" :route="{ path: '/admin/settings' }">
            <el-icon><Setting /></el-icon>
            <span>个人设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航 -->
        <el-header class="header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item>{{ getCurrentPageTitle() }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-dropdown>
              <span class="user-info">
                <el-icon><User /></el-icon>
                {{ userInfo.username }}
                <el-icon class="el-icon--right"><arrow-down /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item @click="goPersonalSettings">个人设置</el-dropdown-item>
                  <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 内容区域 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { House, User, UserFilled, Lock, Menu, Monitor, ArrowDown, Setting, Document } from '@element-plus/icons-vue'
import { getUserInfo } from '@/api/user'

const router = useRouter()
const route = useRoute()

const userInfo = ref({
  username: ''
})

// 获取当前页面标题
const getCurrentPageTitle = () => {
  const routeMap = {
    '/admin/dashboard': '仪表盘',
    '/admin/users': '用户管理',
    '/admin/major-management': '专业管理',
    '/admin/class-management': '班级管理',
    '/admin/usage-doc': '流程说明',
    // '/admin/roles': '角色管理',
    // '/admin/permissions': '权限管理',
    // '/admin/menus': '菜单管理',
    '/admin/ip-access': '考试 IP 访问',
    '/admin/settings': '个人设置',
  }
  return routeMap[route.path] || '未知页面'
}

const goPersonalSettings = () => {
  router.push('/admin/settings')
}

// 退出登录
const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 清除本地存储
    localStorage.removeItem('token')
    localStorage.removeItem('remember_token')
    localStorage.removeItem('remember_me')
    
    ElMessage.success('退出成功')
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}

// 获取用户信息
const fetchUserInfo = async () => {
  try {
    const response = await getUserInfo()
    if (response.code === 200) {
      userInfo.value = response.data
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  background: transparent;
}

.sidebar {
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(14px);
  border-right: 1px solid rgba(17, 24, 39, 0.08);
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.65);
  color: rgba(15, 23, 42, 0.92);
  margin: 0;
  border-bottom: 1px solid rgba(17, 24, 39, 0.08);
}

.logo h3 {
  margin: 0;
  font-size: 18px;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  border: none;
  height: calc(100vh - 60px);
  background: transparent;
}

.header {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(17, 24, 39, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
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
}

.user-info .el-icon {
  margin-right: 5px;
}

.main-content {
  background: transparent;
  padding: 18px 18px 22px;
}
</style>
