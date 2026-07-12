import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import Layout from '@/layout/index.vue'

export const constantRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { hidden: true },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' },
      },
    ],
  },
  {
    path: '/sample',
    component: Layout,
    children: [
      { path: 'list', name: 'SampleList', component: () => import('@/views/sample/SampleList.vue'), meta: { title: '样件列表', icon: 'Collection' } },
      { path: 'detail/:id', name: 'SampleDetail', component: () => import('@/views/sample/SampleDetail.vue'), meta: { title: '样件详情', hidden: true } },
      { path: 'analysis', name: 'SampleAnalysis', component: () => import('@/views/sample/Analysis.vue'), meta: { title: '样件分析', icon: 'DataAnalysis' } },
    ],
  },
  {
    path: '/project',
    component: Layout,
    children: [
      { path: 'list', name: 'ProjectList', component: () => import('@/views/project/ProjectList.vue'), meta: { title: '项目列表', icon: 'Folder' } },
      { path: 'detail/:id', name: 'ProjectDetail', component: () => import('@/views/project/ProjectDetail.vue'), meta: { title: '项目详情', hidden: true } },
      { path: 'task-board/:id', name: 'TaskBoard', component: () => import('@/views/project/TaskBoard.vue'), meta: { title: '任务看板', hidden: true } },
      { path: 'task-detail/:id', name: 'TaskDetail', component: () => import('@/views/project/TaskDetail.vue'), meta: { title: '任务详情', hidden: true } },
    ],
  },
  {
    path: '/product',
    component: Layout,
    children: [
      { path: 'list', name: 'ProductList', component: () => import('@/views/product/ProductList.vue'), meta: { title: '产品列表', icon: 'Goods' } },
      { path: 'detail/:id', name: 'ProductDetail', component: () => import('@/views/product/ProductDetail.vue'), meta: { title: '产品详情', hidden: true } },
    ],
  },
  {
    path: '/bom',
    component: Layout,
    children: [
      { path: 'list', name: 'BomList', component: () => import('@/views/bom/BomList.vue'), meta: { title: 'BOM列表', icon: 'Grid' } },
      { path: 'editor/:id', name: 'BomEditor', component: () => import('@/views/bom/BomEditor.vue'), meta: { title: 'BOM编辑', hidden: true } },
    ],
  },
  {
    path: '/part',
    component: Layout,
    children: [
      { path: 'list', name: 'PartList', component: () => import('@/views/part/PartList.vue'), meta: { title: '零件管理', icon: 'Setting' } },
    ],
  },
  {
    path: '/mold',
    component: Layout,
    children: [
      { path: 'list', name: 'MoldList', component: () => import('@/views/mold/MoldList.vue'), meta: { title: '模具列表', icon: 'Cpu' } },
      { path: 'detail/:id', name: 'MoldDetail', component: () => import('@/views/mold/MoldDetail.vue'), meta: { title: '模具详情', hidden: true } },
    ],
  },
  {
    path: '/change',
    component: Layout,
    children: [
      { path: 'list', name: 'ChangeList', component: () => import('@/views/change/ChangeList.vue'), meta: { title: '变更管理', icon: 'Refresh' } },
    ],
  },
  {
    path: '/supplier',
    component: Layout,
    children: [
      { path: 'list', name: 'SupplierList', component: () => import('@/views/supplier/SupplierList.vue'), meta: { title: '供应商管理', icon: 'UserFilled' } },
    ],
  },
  {
    path: '/quality',
    component: Layout,
    children: [
      { path: 'list', name: 'InspectionList', component: () => import('@/views/quality/InspectionList.vue'), meta: { title: '质量管理', icon: 'Check' } },
    ],
  },
  {
    path: '/document',
    component: Layout,
    children: [
      { path: 'list', name: 'DocumentList', component: () => import('@/views/document/DocumentList.vue'), meta: { title: '文档管理', icon: 'Document' } },
    ],
  },
  {
    path: '/cost',
    component: Layout,
    children: [
      { path: 'list', name: 'CostList', component: () => import('@/views/cost/CostList.vue'), meta: { title: '成本管理', icon: 'Money' } },
    ],
  },
  {
    path: '/knowledge',
    component: Layout,
    children: [
      { path: 'list', name: 'KnowledgeList', component: () => import('@/views/knowledge/KnowledgeList.vue'), meta: { title: '知识库', icon: 'Reading' } },
    ],
  },
  {
    path: '/report',
    component: Layout,
    children: [
      { path: 'dashboard', name: 'ReportDashboard', component: () => import('@/views/report/ReportDashboard.vue'), meta: { title: '报表看板', icon: 'PieChart' } },
    ],
  },
  {
    path: '/system',
    component: Layout,
    children: [
      { path: 'user', name: 'UserList', component: () => import('@/views/system/UserList.vue'), meta: { title: '用户管理', icon: 'User' } },
      { path: 'role', name: 'RoleList', component: () => import('@/views/system/RoleList.vue'), meta: { title: '角色管理', icon: 'Avatar' } },
      { path: 'menu', name: 'MenuList', component: () => import('@/views/system/MenuList.vue'), meta: { title: '菜单管理', icon: 'Menu' } },
      { path: 'dept', name: 'DeptList', component: () => import('@/views/system/DeptList.vue'), meta: { title: '部门管理', icon: 'OfficeBuilding' } },
      { path: 'log', name: 'LogList', component: () => import('@/views/system/LogList.vue'), meta: { title: '操作日志', icon: 'Tickets' } },
      { path: 'management', name: 'SystemManagement', component: () => import('@/views/system/SystemManagement.vue'), meta: { title: '系统管理', icon: 'Tools' } },
    ],
  },
  { path: '/404', name: '404', component: () => import('@/views/error/404.vue'), meta: { hidden: true } },
  { path: '/403', name: '403', component: () => import('@/views/error/403.vue'), meta: { hidden: true } },
  { path: '/:pathMatch(.*)*', redirect: '/404', meta: { hidden: true } },
]

const router = createRouter({
  history: createWebHistory(),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login') {
    next()
  } else {
    if (token) {
      next()
    } else {
      next('/login')
    }
  }
})

export default router
