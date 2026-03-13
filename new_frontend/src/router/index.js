import { createRouter, createWebHistory } from 'vue-router'
import Layout from '@/pages/Layout/Layout.vue'
import Main from '@/pages/views/Main.vue'

// 登录 & 主页
import Login from '@/pages/Login.vue'
import HomePage from '@/pages/HomePage.vue'
import { useAuthStore } from '@/utils/auth'
import defaultPage from '@/pages/default.vue'
const routes = [
  { path: '/', redirect: '/login' },  // 默认跳转到登录页
  { path: '/login', name: 'Login', component: Login },
  {
    path: '/views',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      { path: '/main', name: 'Main', component: Main },
      // 学习资料
      { path: '/study/materials', name: 'StudyMaterials', component: () => import('@/pages/views/StudyMaterials.vue'), meta: { requiresAuth: true } },
      // 我的学习计划
      { path: '/study/plan', name: 'MyStudyPlan', component: () => import('@/pages/views/MyStudyPlan.vue'), meta: { requiresAuth: true } },
      // AI 咨询
      { path: '/ai/chat', name: 'AiChat', component: () => import('@/pages/views/AiChat.vue'), meta: { requiresAuth: true } },
      // 学习过程反馈与记录
      { path: '/study/log', name: 'StudyProcessLog', component: () => import('@/pages/views/StudyProcessLog.vue'), meta: { requiresAuth: true } },
      // 学习讨论
      { path: '/study/question', name: 'StudyQuestion', component: () => import('@/pages/views/StudyQuestion.vue'), meta: { requiresAuth: true } },
      // 个人中心
      { path: '/user/profile', name: 'UserProfile', component: () => import('@/pages/views/UserProfile.vue'), meta: { requiresAuth: true } },
      // 我的收藏
      { path: '/user/favorites', name: 'MyFavorites', component: () => import('@/pages/views/MyFavorites.vue'), meta: { requiresAuth: true } },
    ]
  },
  {
    path: '/homepage',
    name: 'HomePage', 
    component: HomePage,
    meta: { requiresAuth: true },  // 需要登录
    children: [
      { path: '/homepage/default', name: 'defaultPage', component:defaultPage},
      //用户
      { path: '/user/manage', name: 'UsersManage', component: () => import('@/pages/Users/UsersManage.vue') },
      { path: '/settings/profile', name: 'SettingsProfile', component: () => import('@/pages/Settings/Profile.vue') },
      { path: '/settings/password', name: 'SettingsPassword', component: () => import('@/pages/Settings/ChangePassword.vue') },
      //学习资料管理
      { path: '/study/manage', name: 'StudyMaterialsManage', component: () => import('@/pages/StudyMaterialsManage.vue') },
      //内容审核管理
      { path: '/content/audit', name: 'ContentAudit', component: () => import('@/pages/ContentAudit.vue') },
      //评论管理
      { path: '/comment/manage', name: 'CommentManage', component: () => import('@/pages/CommentManage.vue') },
      { path: '/view/manage', name: 'ViewManage', component: () => import('@/pages/view.vue') }


    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})


// **添加全局前置守卫**

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore()
  console.log('🔍 当前路由:', to.path)
  console.log('🛡️ 用户 Token:', authStore.userToken)

  if (to.meta.requiresAuth && !authStore.userToken) {
    console.log('🚨 未登录，跳转至 /login')
    next('/login')
  } else {
    next()
  }
})
export default router
