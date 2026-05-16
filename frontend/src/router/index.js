import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'projects',
        name: 'Projects',
        component: () => import('@/views/project/ProjectList.vue'),
        meta: { title: '项目列表', icon: 'FolderOpened' }
      },
      {
        path: 'projects/create',
        name: 'ProjectCreate',
        component: () => import('@/views/project/ProjectForm.vue'),
        meta: { title: '创建项目', hidden: true }
      },
      {
        path: 'projects/:id/edit',
        name: 'ProjectEdit',
        component: () => import('@/views/project/ProjectForm.vue'),
        meta: { title: '编辑项目', hidden: true }
      },
      {
        path: 'projects/:id',
        name: 'ProjectDetail',
        component: () => import('@/views/project/ProjectDetail.vue'),
        meta: { title: '项目详情', hidden: true }
      },
      {
        path: 'projects/:id/gantt',
        name: 'ProjectGantt',
        component: () => import('@/views/project/ProjectGantt.vue'),
        meta: { title: '甘特图', hidden: true }
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('@/views/task/TaskList.vue'),
        meta: { title: '任务管理', icon: 'List' }
      },
      {
        path: 'requirements',
        name: 'Requirements',
        component: () => import('@/views/requirement/RequirementList.vue'),
        meta: { title: '需求管理', icon: 'Document' }
      },
      {
        path: 'defects',
        name: 'Defects',
        component: () => import('@/views/defect/DefectList.vue'),
        meta: { title: '缺陷管理', icon: 'Warning' }
      },
      {
        path: 'resources',
        name: 'Resources',
        component: () => import('@/views/resource/ResourceList.vue'),
        meta: { title: '资源管理', icon: 'UserFilled' }
      },
      {
        path: 'collaboration',
        name: 'Collaboration',
        component: () => import('@/views/collaboration/Collaboration.vue'),
        meta: { title: '协同管理', icon: 'ChatDotRound' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/system/UserList.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'roles',
        name: 'Roles',
        component: () => import('@/views/system/RoleList.vue'),
        meta: { title: '角色管理', icon: 'Key', permission: 'system:role:list' }
      },
      {
        path: 'operation-logs',
        name: 'OperationLogs',
        component: () => import('@/views/system/OperationLog.vue'),
        meta: { title: '操作日志', icon: 'Notebook', permission: 'system:log:list' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/system/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth !== false && !token) {
    next('/login')
  } else if (to.path === '/login' && token) {
    next('/dashboard')
  } else {
    // 受保护路由的权限检查
    const requiredPerm = to.meta.permission
    if (requiredPerm) {
      const permissions = JSON.parse(localStorage.getItem('permissions') || '[]')
      if (!permissions.includes(requiredPerm)) {
        next('/dashboard')
        return
      }
    }
    next()
  }
})

export default router
