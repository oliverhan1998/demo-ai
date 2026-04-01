import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import EmptyState from '@/components/common/EmptyState.vue'

describe('EmptyState', () => {
  it('renders the default message "暂无数据"', () => {
    const wrapper = mount(EmptyState)

    expect(wrapper.find('.empty-state').exists()).toBe(true)
    // The el-empty stub renders the description prop text
    expect(wrapper.text()).toContain('暂无数据')
  })

  it('renders a custom message when message prop is provided', () => {
    const wrapper = mount(EmptyState, {
      props: {
        message: '没有找到相关数据',
      },
    })

    expect(wrapper.text()).toContain('没有找到相关数据')
  })

  it('renders a different custom message', () => {
    const wrapper = mount(EmptyState, {
      props: {
        message: '列表为空',
      },
    })

    expect(wrapper.text()).toContain('列表为空')
    expect(wrapper.text()).not.toContain('暂无数据')
  })

  it('has the correct wrapper class', () => {
    const wrapper = mount(EmptyState)

    expect(wrapper.find('.empty-state').exists()).toBe(true)
  })
})
