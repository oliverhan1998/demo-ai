import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const AdminLayout = () => import('@/layouts/AdminLayout.vue')
const AdminLogin = () => import('@/views/AdminLogin.vue')
const DashboardPage = () => import('@/views/DashboardPage.vue')
const BannerListPage = () => import('@/views/BannerListPage.vue')
const NewsListPage = () => import('@/views/NewsListPage.vue')
const NewsEditPage = () => import('@/views/NewsEditPage.vue')
const IndustryInfoListPage = () => import('@/views/IndustryInfoListPage.vue')
const IndustryInfoEditPage = () => import('@/views/IndustryInfoEditPage.vue')
const PolicyListPage = () => import('@/views/PolicyListPage.vue')
const PolicyEditPage = () => import('@/views/PolicyEditPage.vue')
const InstructionListPage = () => import('@/views/InstructionListPage.vue')
const InstructionEditPage = () => import('@/views/InstructionEditPage.vue')
const CaseListPage = () => import('@/views/CaseListPage.vue')
const CaseEditPage = () => import('@/views/CaseEditPage.vue')
const AboutEditPage = () => import('@/views/AboutEditPage.vue')
const ProductListPage = () => import('@/views/ProductListPage.vue')
const ProductEditPage = () => import('@/views/ProductEditPage.vue')
const InteractListPage = () => import('@/views/InteractListPage.vue')
const PartnerListPage = () => import('@/views/PartnerListPage.vue')
const PartnerDetailPage = () => import('@/views/PartnerDetailPage.vue')
const ServiceWindowListPage = () => import('@/views/ServiceWindowListPage.vue')
const ServiceWindowEditPage = () => import('@/views/ServiceWindowEditPage.vue')
const CategoryManagePage = () => import('@/views/CategoryManagePage.vue')
const UserListPage = () => import('@/views/UserListPage.vue')
const SystemConfigPage = () => import('@/views/SystemConfigPage.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: AdminLogin,
    meta: { title: '管理员登录', requiresAuth: false }
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'DashboardPage',
        component: DashboardPage,
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      // ---- Content Management ----
      {
        path: 'content/banner',
        name: 'BannerListPage',
        component: BannerListPage,
        meta: { title: '轮播图管理', parent: '内容管理' }
      },
      {
        path: 'content/news',
        name: 'NewsListPage',
        component: NewsListPage,
        meta: { title: '新闻管理', parent: '内容管理' }
      },
      {
        path: 'content/news/edit/:id?',
        name: 'NewsEditPage',
        component: NewsEditPage,
        meta: { title: '编辑新闻', parent: '内容管理', hidden: true }
      },
      {
        path: 'content/industry-info',
        name: 'IndustryInfoListPage',
        component: IndustryInfoListPage,
        meta: { title: '行业资讯管理', parent: '内容管理' }
      },
      {
        path: 'content/industry-info/edit/:id?',
        name: 'IndustryInfoEditPage',
        component: IndustryInfoEditPage,
        meta: { title: '编辑行业资讯', parent: '内容管理', hidden: true }
      },
      {
        path: 'content/policy',
        name: 'PolicyListPage',
        component: PolicyListPage,
        meta: { title: '政策管理', parent: '内容管理' }
      },
      {
        path: 'content/policy/edit/:id?',
        name: 'PolicyEditPage',
        component: PolicyEditPage,
        meta: { title: '编辑政策', parent: '内容管理', hidden: true }
      },
      {
        path: 'content/instruction',
        name: 'InstructionListPage',
        component: InstructionListPage,
        meta: { title: '操作指南管理', parent: '内容管理' }
      },
      {
        path: 'content/instruction/edit/:id?',
        name: 'InstructionEditPage',
        component: InstructionEditPage,
        meta: { title: '编辑操作指南', parent: '内容管理', hidden: true }
      },
      {
        path: 'content/case',
        name: 'CaseListPage',
        component: CaseListPage,
        meta: { title: '优秀案例管理', parent: '内容管理' }
      },
      {
        path: 'content/case/edit/:id?',
        name: 'CaseEditPage',
        component: CaseEditPage,
        meta: { title: '编辑案例', parent: '内容管理', hidden: true }
      },
      {
        path: 'content/about',
        name: 'AboutEditPage',
        component: AboutEditPage,
        meta: { title: '关于我们', parent: '内容管理' }
      },
      // ---- Product Management ----
      {
        path: 'product/list',
        name: 'ProductListPage',
        component: ProductListPage,
        meta: { title: '产品列表', parent: '产品管理' }
      },
      {
        path: 'product/edit/:id?',
        name: 'ProductEditPage',
        component: ProductEditPage,
        meta: { title: '编辑产品', parent: '产品管理', hidden: true }
      },
      // ---- Interact Management ----
      {
        path: 'interact/list',
        name: 'InteractListPage',
        component: InteractListPage,
        meta: { title: '互动交流管理', icon: 'ChatDotRound' }
      },
      // ---- Partner Management ----
      {
        path: 'partner/list',
        name: 'PartnerListPage',
        component: PartnerListPage,
        meta: { title: '合作伙伴列表', parent: '合作伙伴' }
      },
      {
        path: 'partner/detail/:id',
        name: 'PartnerDetailPage',
        component: PartnerDetailPage,
        meta: { title: '合作伙伴详情', parent: '合作伙伴', hidden: true }
      },
      // ---- Service Window ----
      {
        path: 'service-window/list',
        name: 'ServiceWindowListPage',
        component: ServiceWindowListPage,
        meta: { title: '办事窗口列表', parent: '办事窗口' }
      },
      {
        path: 'service-window/edit/:id?',
        name: 'ServiceWindowEditPage',
        component: ServiceWindowEditPage,
        meta: { title: '编辑办事窗口', parent: '办事窗口', hidden: true }
      },
      // ---- Category ----
      {
        path: 'category',
        name: 'CategoryManagePage',
        component: CategoryManagePage,
        meta: { title: '分类管理', icon: 'Menu' }
      },
      // ---- User Management ----
      {
        path: 'user',
        name: 'UserListPage',
        component: UserListPage,
        meta: { title: '用户管理', icon: 'User' }
      },
      // ---- System ----
      {
        path: 'system/config',
        name: 'SystemConfigPage',
        component: SystemConfigPage,
        meta: { title: '系统配置', parent: '系统设置' }
      }
    ]
  },
  // Catch-all redirect
  {
    path: '/:pathMatch(.*)*',
    redirect: '/admin/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// Navigation guard
router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('admin_token')

  if (to.path === '/admin/login') {
    // Already on login page
    if (token) {
      next('/admin/dashboard')
    } else {
      next()
    }
    return
  }

  // All /admin/* routes require auth by default
  if (to.path.startsWith('/admin') && to.meta.requiresAuth !== false) {
    if (!token) {
      next('/admin/login')
      return
    }
  }

  next()
})

export default router
