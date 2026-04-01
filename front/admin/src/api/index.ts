import request from './request'

// Auth
export const adminLogin = (data: any) => request.post('/api/auth/login', data)
export const getCurrentUser = () => request.get('/api/auth/current-user')

// Dashboard
export const getDashboardOverview = () => request.get('/api/admin/dashboard/overview')
export const getDashboardStatistics = () => request.get('/api/admin/dashboard/statistics')
export const updateDashboardStatistics = (data: any) => request.put('/api/admin/dashboard/statistics', data)

// User
export const getUserList = (params: any) => request.get('/api/admin/user/list', { params })
export const updateUserStatus = (id: number, data: any) => request.put(`/api/admin/user/${id}/status`, data)
export const resetUserPassword = (id: number) => request.put(`/api/admin/user/${id}/reset-password`)

// Product
export const getAdminProductList = (params: any) => request.get('/api/admin/product/list', { params })
export const getAdminProductDetail = (id: number) => request.get(`/api/admin/product/${id}`)
export const createProduct = (data: any) => request.post('/api/admin/product', data)
export const updateProduct = (id: number, data: any) => request.put(`/api/admin/product/${id}`, data)
export const deleteProduct = (id: number) => request.delete(`/api/admin/product/${id}`)
export const updateProductStatus = (id: number, data: any) => request.put(`/api/admin/product/${id}/status`, data)

// Category
export const getCategoryTree = (type: string) => request.get('/api/admin/category/tree', { params: { type } })
export const createCategory = (data: any) => request.post('/api/admin/category', data)
export const updateCategory = (id: number, data: any) => request.put(`/api/admin/category/${id}`, data)
export const deleteCategory = (id: number) => request.delete(`/api/admin/category/${id}`)

// News
export const getAdminNewsList = (params: any) => request.get('/api/admin/news/list', { params })
export const createNews = (data: any) => request.post('/api/admin/news', data)
export const updateNews = (id: number, data: any) => request.put(`/api/admin/news/${id}`, data)
export const deleteNews = (id: number) => request.delete(`/api/admin/news/${id}`)
export const publishNews = (id: number, data: any) => request.put(`/api/admin/news/${id}/publish`, data)

// Policy
export const getAdminPolicyList = (params: any) => request.get('/api/admin/policy/list', { params })
export const createPolicy = (data: any) => request.post('/api/admin/policy', data)
export const updatePolicy = (id: number, data: any) => request.put(`/api/admin/policy/${id}`, data)
export const deletePolicy = (id: number) => request.delete(`/api/admin/policy/${id}`)

// Instruction
export const getAdminInstructionList = (params: any) => request.get('/api/admin/instruction/list', { params })
export const createInstruction = (data: any) => request.post('/api/admin/instruction', data)
export const updateInstruction = (id: number, data: any) => request.put(`/api/admin/instruction/${id}`, data)
export const deleteInstruction = (id: number) => request.delete(`/api/admin/instruction/${id}`)

// Interact
export const getAdminInteractList = (params: any) => request.get('/api/admin/interact/list', { params })
export const replyInteract = (id: number, data: any) => request.post(`/api/admin/interact/${id}/reply`, data)
export const deleteInteract = (id: number) => request.delete(`/api/admin/interact/${id}`)

// Case
export const getAdminCaseList = (params: any) => request.get('/api/admin/case/list', { params })
export const getAdminCaseById = (id: number) => request.get(`/api/admin/case/${id}`)
export const createCase = (data: any) => request.post('/api/admin/case', data)
export const updateCase = (id: number, data: any) => request.put(`/api/admin/case/${id}`, data)
export const deleteCase = (id: number) => request.delete(`/api/admin/case/${id}`)

// Partner
export const getAdminPartnerList = (params: any) => request.get('/api/admin/partner/list', { params })
export const getAdminPartnerDetail = (id: number) => request.get(`/api/admin/partner/${id}`)
export const auditPartner = (id: number, data: any) => request.put(`/api/admin/partner/${id}/audit`, data)
export const deletePartner = (id: number) => request.delete(`/api/admin/partner/${id}`)

// Banner
export const getAdminBannerList = () => request.get('/api/admin/banner/list')
export const createBanner = (data: any) => request.post('/api/admin/banner', data)
export const updateBanner = (id: number, data: any) => request.put(`/api/admin/banner/${id}`, data)
export const deleteBanner = (id: number) => request.delete(`/api/admin/banner/${id}`)

// Service Window
export const getAdminServiceWindowList = (params: any) => request.get('/api/admin/service-window/list', { params })
export const getAdminServiceWindowDetail = (id: number) => request.get(`/api/admin/service-window/${id}`)
export const createServiceWindow = (data: any) => request.post('/api/admin/service-window', data)
export const updateServiceWindow = (id: number, data: any) => request.put(`/api/admin/service-window/${id}`, data)
export const deleteServiceWindow = (id: number) => request.delete(`/api/admin/service-window/${id}`)

// About
export const getAdminAbout = () => request.get('/api/admin/about')
export const updateAdminAbout = (data: any) => request.put('/api/admin/about', data)

// System Config
export const getSystemConfig = () => request.get('/api/admin/system/config')
export const updateSystemConfig = (data: any) => request.put('/api/admin/system/config', data)

// File
export const uploadFile = (file: File) => {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/api/file/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
}
