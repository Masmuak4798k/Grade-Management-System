import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '首页概览', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'students', name: 'students', component: () => import('../views/admin/StudentList.vue'), meta: { title: '学生管理', roles: ['ADMIN'] } },
      { path: 'teachers', name: 'teachers', component: () => import('../views/admin/TeacherList.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'classes', name: 'classes', component: () => import('../views/admin/ClassList.vue'), meta: { title: '专业与班级', roles: ['ADMIN'] } },
      { path: 'courses', name: 'courses', component: () => import('../views/admin/CourseList.vue'), meta: { title: '课程管理', roles: ['ADMIN'] } },
      { path: 'offerings', name: 'offerings', component: () => import('../views/admin/OfferingList.vue'), meta: { title: '教学班管理', roles: ['ADMIN'] } },
      { path: 'audit', name: 'audit', component: () => import('../views/admin/ScoreAudit.vue'), meta: { title: '成绩审核', roles: ['ADMIN'] } },
      { path: 'statistics', name: 'statistics', component: () => import('../views/admin/Statistics.vue'), meta: { title: '成绩统计', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'score-entry', name: 'scoreEntry', component: () => import('../views/teacher/ScoreEntry.vue'), meta: { title: '成绩录入', roles: ['TEACHER'] } },
      { path: 'my-scores', name: 'myScores', component: () => import('../views/student/MyScores.vue'), meta: { title: '我的成绩', roles: ['STUDENT'] } },
      { path: 'course-select', name: 'courseSelect', component: () => import('../views/student/CourseSelect.vue'), meta: { title: '网上选课', roles: ['STUDENT'] } },
      { path: 'profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { title: '个人中心', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const info = JSON.parse(localStorage.getItem('userInfo') || 'null')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
  if (to.meta?.roles && info && !to.meta.roles.includes(info.role)) {
    return '/dashboard'
  }
  return true
})

export default router
