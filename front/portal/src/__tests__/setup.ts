import { config } from '@vue/test-utils'
import { vi } from 'vitest'

// Stub all Element Plus components used in tests to avoid full registration
config.global.stubs = {
  // Element Plus components
  'el-breadcrumb': {
    template: '<nav class="el-breadcrumb"><slot /></nav>',
  },
  'el-breadcrumb-item': {
    props: ['to'],
    template: '<span class="el-breadcrumb-item"><slot /></span>',
  },
  'el-pagination': {
    props: ['currentPage', 'pageSize', 'total', 'pageSizes', 'layout'],
    emits: ['update:currentPage', 'update:pageSize', 'current-change', 'size-change'],
    template: '<div class="el-pagination" data-testid="el-pagination">total={{ total }}</div>',
  },
  'el-empty': {
    props: ['description'],
    template: '<div class="el-empty">{{ description }}</div>',
  },
  'el-row': {
    props: ['gutter', 'justify'],
    template: '<div class="el-row"><slot /></div>',
  },
  'el-col': {
    props: ['span'],
    template: '<div class="el-col"><slot /></div>',
  },
  'el-icon': {
    props: ['size'],
    template: '<span class="el-icon"><slot /></span>',
  },
  // Router stubs
  'router-link': {
    props: ['to'],
    template: '<a class="router-link" :href="typeof to === \'string\' ? to : to?.path"><slot /></a>',
  },
  'router-view': {
    template: '<div class="router-view" />',
  },
}

// Mock window.requestAnimationFrame for jsdom
if (typeof window !== 'undefined' && !window.requestAnimationFrame) {
  window.requestAnimationFrame = (cb: FrameRequestCallback) => {
    return window.setTimeout(() => cb(performance.now()), 0)
  }
  window.cancelAnimationFrame = (id: number) => {
    window.clearTimeout(id)
  }
}

// Mock performance.now if not available
if (typeof performance === 'undefined' || !performance.now) {
  vi.stubGlobal('performance', { now: () => Date.now() })
}
