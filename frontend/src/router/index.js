import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/login' },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/student',
    name: 'StudentHome',
    component: () => import('../views/StudentHome.vue'),
    meta: { title: '学生主页', requiresAuth: true, role: '学生' }
  },
  {
    path: '/student/skill-submit',
    name: 'SkillSubmit',
    component: () => import('../views/SkillSubmit.vue'),
    meta: { title: '提交技能', requiresAuth: true, role: '学生' }
  },
  {
    path: '/teacher',
    name: 'TeacherDashboard',
    component: () => import('../views/TeacherDashboard.vue'),
    meta: { title: '教师工作台', requiresAuth: true, role: '老师' }
  },
  {
    path: '/company',
    name: 'CompanyDashboard',
    component: () => import('../views/CompanyDashboard.vue'),
    meta: { title: '企业工作台', requiresAuth: true, role: '企业' }
  },
  {
    path: '/company/post-job',
    name: 'PostJob',
    component: () => import('../views/PostJob.vue'),
    meta: { title: '发布兼职', requiresAuth: true, role: '企业' }
  },
  {
    path: '/admin',
    name: 'AdminDashboard',
    component: () => import('../views/AdminDashboard.vue'),
    meta: { title: '管理员面板', requiresAuth: true, role: '管理员' }
  },
  {
    path: '/school-reviewer',
    name: 'SchoolReviewerDashboard',
    component: () => import('../views/SchoolReviewerDashboard.vue'),
    meta: { title: '校级审核工作台', requiresAuth: true, role: '校级审核员' }
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? to.meta.title + ' - 校园技能平台' : '校园技能认证与兼职可信平台'
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else if (to.meta.role && to.meta.role !== role) {
    next('/login')
  } else {
    next()
  }
})

export default router
