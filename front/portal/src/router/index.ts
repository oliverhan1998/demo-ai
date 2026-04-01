import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/portal/index'
  },
  {
    path: '/portal',
    component: () => import('@/layouts/PortalLayout.vue'),
    children: [
      {
        path: 'index',
        name: 'Home',
        component: () => import('@/views/HomePage.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'power-market',
        name: 'PowerMarket',
        component: () => import('@/views/PowerMarketList.vue'),
        meta: { title: '算力市场', breadcrumb: ['首页', '算力市场'] }
      },
      {
        path: 'powerMarket/computingPowerDetail/:id',
        name: 'ComputingPowerDetail',
        component: () => import('@/views/ComputingPowerDetail.vue'),
        meta: { title: '产品详情', breadcrumb: ['首页', '算力市场', '产品详情'] }
      },
      {
        path: 'powerMarket/myCollection/:type',
        name: 'MyCollection',
        component: () => import('@/views/MyCollection.vue'),
        meta: { title: '我的收藏', breadcrumb: ['首页', '算力市场', '我的收藏'] }
      },
      {
        path: 'instructions',
        name: 'Instructions',
        component: () => import('@/views/InstructionsPage.vue'),
        meta: { title: '操作指南', breadcrumb: ['首页', '操作指南'] }
      },
      {
        path: 'about-us',
        name: 'AboutUs',
        component: () => import('@/views/AboutUsPage.vue'),
        meta: { title: '关于我们', breadcrumb: ['首页', '关于我们'] }
      },
      {
        path: 'interact',
        name: 'Interact',
        component: () => import('@/views/InteractPage.vue'),
        meta: { title: '互动交流', breadcrumb: ['首页', '互动交流'] }
      },
      {
        path: 'home/exampleDetail/:id',
        name: 'ExampleDetail',
        component: () => import('@/views/ExampleDetailPage.vue'),
        meta: { title: '案例详情', breadcrumb: ['首页', '优秀案例', '案例详情'] }
      },
      {
        path: 'industry-info',
        name: 'IndustryInfo',
        component: () => import('@/views/IndustryInfoPage.vue'),
        meta: { title: '行业资讯', breadcrumb: ['首页', '行业资讯'] }
      },
      {
        path: 'industry-info/detail/:id',
        name: 'IndustryInfoDetail',
        component: () => import('@/views/IndustryInfoDetailPage.vue'),
        meta: { title: '资讯详情', breadcrumb: ['首页', '行业资讯', '资讯详情'] }
      },
      {
        path: 'policy-service',
        name: 'PolicyService',
        component: () => import('@/views/PolicyServiceList.vue'),
        meta: { title: '政策服务', breadcrumb: ['首页', '政策服务'] }
      },
      {
        path: 'policyServiceInfo/view/:id',
        name: 'PolicyServiceDetail',
        component: () => import('@/views/PolicyServiceDetail.vue'),
        meta: { title: '政策详情', breadcrumb: ['首页', '政策服务', '政策详情'] }
      },
      {
        path: 'home/ecoPartnerInfo',
        name: 'EcoPartnerInfo',
        component: () => import('@/views/EcoPartnerInfoPage.vue'),
        meta: { title: '入驻企业信息', breadcrumb: ['首页', '入驻企业信息'] }
      },
      {
        path: 'ServiceWindow',
        name: 'ServiceWindow',
        component: () => import('@/views/ServiceWindowPage.vue'),
        meta: { title: '办事窗口', breadcrumb: ['首页', '办事窗口'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  }
})

export default router
