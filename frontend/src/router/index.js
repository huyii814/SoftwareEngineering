import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
  { path: '/input', name: 'input', component: () => import('../views/DataInput.vue'), meta: { title: '数据输入' } },
  { path: '/manage', name: 'manage', component: () => import('../views/DataManage.vue'), meta: { title: '数据管理' } },
  { path: '/statistics', name: 'statistics', component: () => import('../views/Statistics.vue'), meta: { title: '查询统计' } },
  { path: '/report', name: 'report', component: () => import('../views/Report.vue'), meta: { title: '报告生成' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
