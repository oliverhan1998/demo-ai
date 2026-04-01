import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import PaginationBar from '@/components/common/PaginationBar.vue'

describe('PaginationBar', () => {
  it('renders with total prop', () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 100,
      },
    })

    expect(wrapper.find('.pagination-bar').exists()).toBe(true)
    // The stubbed el-pagination renders total value
    expect(wrapper.text()).toContain('100')
  })

  it('renders with default page and pageSize', () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 50,
      },
    })

    expect(wrapper.find('.pagination-bar').exists()).toBe(true)
  })

  it('renders with custom page and pageSize props', () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 200,
        page: 3,
        pageSize: 20,
      },
    })

    expect(wrapper.find('.pagination-bar').exists()).toBe(true)
    expect(wrapper.text()).toContain('200')
  })

  it('emits page-change event when handlePageChange is triggered', async () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 100,
      },
    })

    // Directly call the component's internal method via vm
    const vm = wrapper.vm as any
    vm.handlePageChange(3)

    expect(wrapper.emitted('page-change')).toBeTruthy()
    expect(wrapper.emitted('page-change')![0]).toEqual([3])
  })

  it('emits size-change event when handleSizeChange is triggered', async () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 100,
      },
    })

    const vm = wrapper.vm as any
    vm.handleSizeChange(20)

    expect(wrapper.emitted('size-change')).toBeTruthy()
    expect(wrapper.emitted('size-change')![0]).toEqual([20])
  })

  it('emits size-change with different sizes', async () => {
    const wrapper = mount(PaginationBar, {
      props: {
        total: 100,
      },
    })

    const vm = wrapper.vm as any
    vm.handleSizeChange(50)

    expect(wrapper.emitted('size-change')![0]).toEqual([50])
  })
})
