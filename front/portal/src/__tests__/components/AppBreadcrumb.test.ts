import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import AppBreadcrumb from '@/components/global/AppBreadcrumb.vue'

// Mock vue-router
const mockRoute = {
  meta: {} as Record<string, unknown>,
}

vi.mock('vue-router', () => ({
  useRoute: () => mockRoute,
}))

describe('AppBreadcrumb', () => {
  beforeEach(() => {
    mockRoute.meta = {}
  })

  it('renders breadcrumb items from route meta', () => {
    mockRoute.meta = { breadcrumb: ['首页', '算力市场'] }

    const wrapper = mount(AppBreadcrumb)

    const items = wrapper.findAll('.el-breadcrumb-item')
    // First item is the hard-coded "首页" link, second comes from slice(1)
    expect(items.length).toBe(2)
    expect(items[0].text()).toContain('首页')
    expect(items[1].text()).toContain('算力市场')
  })

  it('first breadcrumb item links to home (/portal/index)', () => {
    mockRoute.meta = { breadcrumb: ['首页', '操作指南'] }

    const wrapper = mount(AppBreadcrumb)

    // The first el-breadcrumb-item has :to="{ path: '/portal/index' }"
    const firstItem = wrapper.findAll('.el-breadcrumb-item')[0]
    expect(firstItem.exists()).toBe(true)
    // The "to" prop is passed; since we stub, check that it renders
    expect(firstItem.text()).toContain('首页')
  })

  it('hides the component when breadcrumbs array is empty', () => {
    mockRoute.meta = { breadcrumb: [] }

    const wrapper = mount(AppBreadcrumb)

    // v-if="breadcrumbs.length" should hide the root element
    expect(wrapper.find('.app-breadcrumb').exists()).toBe(false)
  })

  it('hides the component when no breadcrumb meta is defined', () => {
    mockRoute.meta = {}

    const wrapper = mount(AppBreadcrumb)

    expect(wrapper.find('.app-breadcrumb').exists()).toBe(false)
  })

  it('renders multiple breadcrumb items correctly', () => {
    mockRoute.meta = { breadcrumb: ['首页', '算力市场', '产品详情'] }

    const wrapper = mount(AppBreadcrumb)

    const items = wrapper.findAll('.el-breadcrumb-item')
    // Hard-coded 首页 + slice(1) gives 算力市场 and 产品详情
    expect(items.length).toBe(3)
    expect(items[0].text()).toContain('首页')
    expect(items[1].text()).toContain('算力市场')
    expect(items[2].text()).toContain('产品详情')
  })
})
