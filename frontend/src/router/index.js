import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Success from '../views/Success.vue'
import AdminLayout from '../views/AdminLayout.vue'
import Dashboard from '../views/admin/Dashboard.vue'
import UserManagement from '../views/admin/UserManagement.vue'
import UserLayout from '../views/UserLayout.vue'
import Profile from '../views/user/Profile.vue'
import StudentDashboard from '../views/StudentDashboard.vue'
import TeacherLayout from '../views/TeacherLayout.vue'
import TeacherDashboard from '../views/TeacherDashboard.vue'
import QuestionBankManagement from '../views/teacher/QuestionBankManagement.vue'
import GradingInterface from '../views/teacher/GradingInterface.vue'
import SwaggerTest from '../views/SwaggerTest.vue'
import { getUserInfo } from '../api/user'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/success',
    name: 'Success',
    component: Success,
    meta: { requiresAuth: true }
  },
  {
    path: '/swagger',
    name: 'SwaggerTest',
    component: SwaggerTest
  },
  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, role: 'SUPER_ADMIN' },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
      {
        path: 'users',
        name: 'UserManagement',
        component: UserManagement,
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
      {
        path: 'major-management',
        name: 'AdminMajorManagement',
        component: () => import('../views/teacher/MajorManagement.vue'),
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
      {
        path: 'class-management',
        name: 'AdminClassManagement',
        // 修正后（相对路径，和路由文件位置对应）
        component: () => import('../views/teacher/ClassManagement.vue'),
        meta: { requiresAuth: true, role: 'SUPER_ADMIN'}
      },
      {
        path: 'usage-doc',
        name: 'AdminUsageDoc',
        component: () => import('../views/admin/AdminUsageDoc.vue'),
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
      {
        path: 'ip-access',
        name: 'IpAccessManagement',
        component: () => import('../views/admin/IpAccessManagement.vue'),
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
      {
        path: 'settings',
        name: 'AdminPersonalSettings',
        component: Profile,
        meta: { requiresAuth: true, role: 'SUPER_ADMIN' }
      },
    ]
  },
  {
    path: '/user',
    component: UserLayout,
    meta: { requiresAuth: true, role: 'USER' },
    children: [
      {
        path: '',
        redirect: '/user/exam'
      },
      {
        path: 'exam',
        name: 'StudentDashboard',
        component: StudentDashboard,
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'settings',
        name: 'UserPersonalSettings',
        component: Profile,
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'profile',
        redirect: '/user/settings'
      },
      {
        path: 'exam/:id/info',
        name: 'ExamInfo',
        component: () => import('@/views/student/ExamInfo.vue'),
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'exam/:id/face-verify',
        name: 'ExamFaceVerify',
        component: () => import('@/views/student/ExamFaceVerify.vue'),
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'exam/:id/preview',
        name: 'ExamPreview',
        component: () => import('@/views/student/ExamPreview.vue'),
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'exam/:id/result',
        name: 'ExamResult',
        component: () => import('@/views/student/ExamResult.vue'),
        meta: { requiresAuth: true, role: 'USER' }
      },
      {
        path: 'exam/:examId/review',
        name: 'ExamReview',
        component: () => import('@/views/student/ExamReview.vue'),
        meta: { requiresAuth: true, role: 'USER' }
      }
    ]
  },
  {
    path: '/teacher',
    component: TeacherLayout,
    meta: { requiresAuth: true, role: ['TEACHER'] },
    children: [
      {
        path: '',
        redirect: '/teacher/dashboard'
      },
      {
        path: 'dashboard',
        name: 'TeacherDashboard',
        component: TeacherDashboard,
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'usage-flow',
        name: 'TeacherUsageFlow',
        component: () => import('@/views/teacher/TeacherUsageFlow.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'question-bank',
        name: 'QuestionBankManagement',
        component: QuestionBankManagement,
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'course-management',
        name: 'CourseManagement',
        component: () => import('@/views/teacher/CourseManagement.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'course-question-bank',
        name: 'CourseQuestionBank',
        component: () => import('@/views/teacher/CourseQuestionBank.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'student-management',
        name: 'StudentManagement',
        component: () => import('@/views/teacher/StudentManagement.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'exam-grouping',
        name: 'ExamGrouping',
        component: () => import('@/views/teacher/ExamGrouping.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'manual-paper-grouping',
        name: 'ManualPaperGrouping',
        component: () => import('@/views/teacher/ManualPaperGrouping.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'exam-management',
        name: 'ExamManagement',
        component: () => import('@/views/teacher/ExamManagement.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'score-analysis',
        name: 'GradingAnalysis',
        component: () => import('@/views/teacher/GradingAnalysis.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'score-analysis/students/:examId',
        name: 'StudentSelection',
        component: () => import('@/views/teacher/StudentSelection.vue'),
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'score-analysis/:examId/student/:studentId',
        name: 'GradingInterface',
        component: GradingInterface,
        meta: { requiresAuth: true, role: 'TEACHER' }
      },
      {
        path: 'personal-settings',
        name: 'TeacherPersonalSettings',
        component: Profile,
        meta: { requiresAuth: true, role: 'TEACHER' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 检查登录状态的函数
const checkAuthStatus = async () => {
  let token = localStorage.getItem('token')
  const rememberMe = localStorage.getItem('remember_me')
  const rememberToken = localStorage.getItem('remember_token')

  // 无当前 token 但存在记住我凭证：恢复 token 后再校验
  if (!token && rememberMe === 'true' && rememberToken) {
    localStorage.setItem('token', rememberToken)
    token = rememberToken
  }

  if (token) {
    try {
      const response = await getUserInfo()
      if (response.code === 200) {
        localStorage.setItem('userInfo', JSON.stringify(response.data))
        return {
          isAuthenticated: true,
          tokenType: rememberMe === 'true' && rememberToken === token ? 'remember' : 'access',
          role: response.data.role
        }
      }
    } catch {
      localStorage.removeItem('token')
      if (rememberMe === 'true') {
        localStorage.removeItem('remember_token')
        localStorage.removeItem('remember_me')
      }
      localStorage.removeItem('userInfo')
    }
  }

  return { isAuthenticated: false, tokenType: null, role: null }
}

// 路由守卫
router.beforeEach(async (to, from, next) => {
  // 如果访问登录页面，检查是否已经登录
  if (to.path === '/login') {
    const authStatus = await checkAuthStatus()
    if (authStatus.isAuthenticated) {
      // 已登录，根据角色跳转
      if (authStatus.role === 'SUPER_ADMIN') {
        next('/admin/dashboard')
      } else if (authStatus.role === 'TEACHER') {
        next('/teacher/dashboard')
      } else {
        next('/user/exam')
      }
      return
    }
    next()
    return
  }
  
  // 如果访问需要认证的页面
  if (to.meta.requiresAuth) {
    const authStatus = await checkAuthStatus()
    if (authStatus.isAuthenticated) {
      // 检查角色权限（支持 meta.role 为字符串或字符串数组）
      if (to.meta.role) {
        const allowed = Array.isArray(to.meta.role) ? to.meta.role : [to.meta.role]
        if (!allowed.includes(authStatus.role)) {
          if (authStatus.role === 'SUPER_ADMIN') {
            next('/admin/dashboard')
          } else if (authStatus.role === 'TEACHER') {
            next('/teacher/dashboard')
          } else {
            next('/user/exam')
          }
          return
        }
      }
      // 已认证且角色匹配，允许访问
      next()
    } else {
      // 未认证，跳转到登录页
      next('/login')
    }
  } else {
    next()
  }
})

export default router
