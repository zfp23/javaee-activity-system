import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/activity',
    children: [
      {
        path: 'activity',
        name: 'ActivityList',
        component: () => import('../views/ActivityList.vue'),
        meta: { title: '活动列表' }
      },
      {
        path: 'activity/:id',
        name: 'ActivityDetail',
        component: () => import('../views/ActivityDetail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: 'my-signup',
        name: 'MySignup',
        component: () => import('../views/MySignup.vue'),
        meta: { title: '我的报名' }
      },
      {
        path: 'my-checkin',
        name: 'MyCheckin',
        component: () => import('../views/MyCheckin.vue'),
        meta: { title: '我的签到' }
      },
      {
        path: 'admin/activity',
        name: 'AdminActivity',
        component: () => import('../views/admin/ActivityManage.vue'),
        meta: { title: '活动管理', role: 1 }
      },
      {
        path: 'admin/category',
        name: 'AdminCategory',
        component: () => import('../views/admin/CategoryManage.vue'),
        meta: { title: '分类管理', role: 1 }
      },
      {
        path: 'admin/location',
        name: 'AdminLocation',
        component: () => import('../views/admin/LocationManage.vue'),
        meta: { title: '地点管理', role: 1 }
      },
      {
        path: 'admin/signup',
        name: 'AdminSignup',
        component: () => import('../views/admin/SignupManage.vue'),
        meta: { title: '报名管理', role: 1 }
      },
      {
        path: 'admin/checkin',
        name: 'AdminCheckin',
        component: () => import('../views/admin/CheckinManage.vue'),
        meta: { title: '签到管理', role: 1 }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 全局前置守卫：登录校验 + 角色校验
router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '校园讲座/活动报名系统'
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
    return
  }
  if (!token) {
    next('/login')
    return
  }
  // 角色校验
  if (to.meta.role === 1) {
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
    if (!userInfo || userInfo.role !== 1) {
      next('/activity')
      return
    }
  }
  next()
})

export default router
