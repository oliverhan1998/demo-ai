import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import HomePage from '@/views/HomePage.vue'

// Mock vue-router
vi.mock('vue-router', () => ({
  useRouter: () => ({
    push: vi.fn(),
  }),
  useRoute: () => ({
    meta: {},
  }),
}))

// Mock @element-plus/icons-vue
vi.mock('@element-plus/icons-vue', () => ({
  Box: { name: 'Box', template: '<span>Box</span>' },
  Monitor: { name: 'Monitor', template: '<span>Monitor</span>' },
  Link: { name: 'Link', template: '<span>Link</span>' },
  SetUp: { name: 'SetUp', template: '<span>SetUp</span>' },
}))

// Store references to mock functions for assertions
const mockGetBanners = vi.fn().mockResolvedValue({ data: { data: [] } })
const mockGetStatistics = vi.fn().mockResolvedValue({ data: { data: [] } })
const mockGetHomeNews = vi.fn().mockResolvedValue({ data: { data: [] } })
const mockGetPartners = vi.fn().mockResolvedValue({ data: { data: [] } })
const mockGetHomeCases = vi.fn().mockResolvedValue({ data: { data: [] } })

vi.mock('@/api', () => ({
  getBanners: (...args: any[]) => mockGetBanners(...args),
  getStatistics: (...args: any[]) => mockGetStatistics(...args),
  getHomeNews: (...args: any[]) => mockGetHomeNews(...args),
  getPartners: (...args: any[]) => mockGetPartners(...args),
  getHomeCases: (...args: any[]) => mockGetHomeCases(...args),
}))

describe('HomePage', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    // Reset to default resolved values
    mockGetBanners.mockResolvedValue({ data: { data: [] } })
    mockGetStatistics.mockResolvedValue({ data: { data: [] } })
    mockGetHomeNews.mockResolvedValue({ data: { data: [] } })
    mockGetPartners.mockResolvedValue({ data: { data: [] } })
    mockGetHomeCases.mockResolvedValue({ data: { data: [] } })
  })

  it('mounts successfully', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    expect(wrapper.find('.home-page').exists()).toBe(true)
  })

  it('renders hero banner section', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    expect(wrapper.find('.hero-banner').exists()).toBe(true)
    expect(wrapper.find('.hero-title').text()).toBe('山东省一体化算力服务平台')
    expect(wrapper.find('.hero-subtitle').text()).toContain('汇聚多品牌算力资源')
  })

  it('renders 4 feature highlight cards', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    const featureCards = wrapper.findAll('.feature-card')
    expect(featureCards.length).toBe(4)

    // Verify feature titles
    expect(featureCards[0].find('.feature-name').text()).toBe('汇聚多品牌算力资源')
    expect(featureCards[1].find('.feature-name').text()).toBe('全域算力监测')
    expect(featureCards[2].find('.feature-name').text()).toBe('全链路算力服务')
    expect(featureCards[3].find('.feature-name').text()).toBe('全场景灵活适配')
  })

  it('calls all API functions on mount', async () => {
    mount(HomePage)
    await flushPromises()

    expect(mockGetBanners).toHaveBeenCalledTimes(1)
    expect(mockGetStatistics).toHaveBeenCalledTimes(1)
    expect(mockGetHomeNews).toHaveBeenCalledTimes(1)
    expect(mockGetHomeNews).toHaveBeenCalledWith(6)
    expect(mockGetPartners).toHaveBeenCalledTimes(1)
    expect(mockGetHomeCases).toHaveBeenCalledTimes(1)
    expect(mockGetHomeCases).toHaveBeenCalledWith(4)
  })

  it('renders news section', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    expect(wrapper.find('.news-section').exists()).toBe(true)
    expect(wrapper.find('.section-title').exists()).toBe(true)
  })

  it('renders partner logos section', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    expect(wrapper.find('.partner-logos').exists()).toBe(true)
  })

  it('renders statistics panel section', async () => {
    const wrapper = mount(HomePage)
    await flushPromises()

    expect(wrapper.find('.statistics-panel').exists()).toBe(true)
  })

  it('handles API errors gracefully', async () => {
    // Spy on console.error to suppress and verify error handling
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {})

    mockGetBanners.mockRejectedValue(new Error('Network Error'))
    mockGetStatistics.mockRejectedValue(new Error('Network Error'))
    mockGetHomeNews.mockRejectedValue(new Error('Network Error'))
    mockGetPartners.mockRejectedValue(new Error('Network Error'))
    mockGetHomeCases.mockRejectedValue(new Error('Network Error'))

    const wrapper = mount(HomePage)
    await flushPromises()

    // Component should still mount without crashing
    expect(wrapper.find('.home-page').exists()).toBe(true)
    expect(consoleSpy).toHaveBeenCalled()

    consoleSpy.mockRestore()
  })
})
