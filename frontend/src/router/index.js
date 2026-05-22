import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  // ======= 学生端 =======
  { path: '/login', name: 'Login', component: () => import('../views/login/index.vue') },
  { path: '/register', name: 'Register', component: () => import('../views/register/index.vue') },
  {
    path: '/home',
    component: () => import('../views/layout/StudentLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('../views/home/index.vue') },
      { path: 'profile', name: 'Profile', component: () => import('../views/profile/index.vue') },
      { path: 'profile/edit', name: 'ProfileEdit', component: () => import('../views/profile/edit.vue') },
      { path: 'profile/password', name: 'Password', component: () => import('../views/profile/password.vue') },
      // 量表
      { path: 'scale/list', name: 'ScaleList', component: () => import('../views/scale/list.vue') },
      { path: 'scale/answer/:scaleId', name: 'ScaleAnswer', component: () => import('../views/scale/answer.vue') },
      { path: 'scale/result/:recordId', name: 'ScaleResult', component: () => import('../views/scale/result.vue') },
      { path: 'scale/history/:scaleId', name: 'ScaleHistory', component: () => import('../views/scale/history.vue') },
      { path: 'scale/interpret/:recordId', name: 'ScaleInterpret', component: () => import('../views/scale/interpret.vue') },
      // 日记（多模态）
      { path: 'diary', name: 'DiaryList', component: () => import('../views/diary/list.vue') },
      { path: 'diary/write', name: 'DiaryWrite', component: () => import('../views/diary/write.vue') },
      { path: 'diary/:id', name: 'DiaryDetail', component: () => import('../views/diary/detail.vue') },
      { path: 'diary/voice', name: 'DiaryVoice', component: () => import('../views/diary/voice.vue') },
      { path: 'diary/drawing', name: 'DiaryDrawing', component: () => import('../views/diary/drawing.vue') },
      { path: 'diary/selfie', name: 'DiarySelfie', component: () => import('../views/diary/selfie.vue') },
      // AI 功能
      { path: 'chat', name: 'AIChat', component: () => import('../views/ai/chat.vue') },
      { path: 'meditate', name: 'Meditate', component: () => import('../views/ai/meditate.vue') },
      { path: 'music', name: 'Music', component: () => import('../views/ai/music.vue') },
      // 报告
      { path: 'report', name: 'Report', component: () => import('../views/report/index.vue') },
    ]
  },
  // ======= 管理员端 =======
  { path: '/admin/login', name: 'AdminLogin', component: () => import('../views/admin/login.vue') },
  {
    path: '/admin',
    component: () => import('../views/layout/AdminLayout.vue'),
    children: [
      { path: '', name: 'Dashboard', component: () => import('../views/admin/dashboard.vue') },
      { path: 'users', name: 'Users', component: () => import('../views/admin/users.vue') },
      { path: 'users/:userId', name: 'UserDetail', component: () => import('../views/admin/userDetail.vue') },
      { path: 'scales', name: 'Scales', component: () => import('../views/admin/scales.vue') },
      { path: 'scales/:scaleId/questions', name: 'Questions', component: () => import('../views/admin/questions.vue') },
      { path: 'alerts', name: 'Alerts', component: () => import('../views/admin/alerts.vue') },
      { path: 'alerts/:alertId', name: 'AlertDetail', component: () => import('../views/admin/alertDetail.vue') },
      { path: 'reports/template', name: 'ReportTemplate', component: () => import('../views/admin/reportTemplate.vue') },
      { path: 'settings', name: 'Settings', component: () => import('../views/admin/settings.vue') },
    ]
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
