import request from './request'

// Auth
export const login = (data: any) => request.post('/api/auth/login', data)
export const register = (data: any) => request.post('/api/auth/register', data)
export const refreshToken = (data: any) => request.post('/api/auth/refresh', data)
export const getCurrentUser = () => request.get('/api/auth/current-user')

// Home
export const getBanners = () => request.get('/api/portal/home/banners')
export const getStatistics = () => request.get('/api/portal/home/statistics')
export const getHomeNews = (limit = 6) => request.get('/api/portal/home/news', { params: { limit } })
export const getPartners = () => request.get('/api/portal/home/partners')
export const getHomeCases = (limit = 4) => request.get('/api/portal/home/cases', { params: { limit } })

// Product
export const getProductList = (params: any) => request.get('/api/portal/product/list', { params })
export const getProductDetail = (id: string | number) => request.get(`/api/portal/product/${id}`)
export const getProductCategories = () => request.get('/api/portal/product/categories')
export const getProductRegions = () => request.get('/api/portal/product/regions')

// Favorite
export const getFavoriteList = (params: any) => request.get('/api/portal/favorite/list', { params })
export const addFavorite = (data: any) => request.post('/api/portal/favorite', data)
export const removeFavorite = (data: any) => request.delete('/api/portal/favorite', { data })
export const checkFavorite = (targetId: number, targetType = 'product') =>
  request.get('/api/portal/favorite/check', { params: { targetId, targetType } })

// Instruction
export const getInstructionList = (params: any) => request.get('/api/portal/instruction/list', { params })
export const getInstructionDetail = (id: string | number) => request.get(`/api/portal/instruction/${id}`)
export const getInstructionCategories = () => request.get('/api/portal/instruction/categories')

// About
export const getAboutContent = () => request.get('/api/portal/about')

// Interact
export const getInteractList = (params: any) => request.get('/api/portal/interact/list', { params })
export const submitInteract = (data: any) => request.post('/api/portal/interact', data)
export const getInteractDetail = (id: string | number) => request.get(`/api/portal/interact/${id}`)

// Example Case
export const getCaseList = (params: any) => request.get('/api/portal/case/list', { params })
export const getCaseDetail = (id: string | number) => request.get(`/api/portal/case/${id}`)

// Industry Info (News)
export const getIndustryInfoList = (params: any) => request.get('/api/portal/industry-info/list', { params })
export const getIndustryInfoDetail = (id: string | number) => request.get(`/api/portal/industry-info/${id}`)

// Policy
export const getPolicyList = (params: any) => request.get('/api/portal/policy/list', { params })
export const getPolicyDetail = (id: string | number) => request.get(`/api/portal/policy/${id}`)
export const getPolicyCategories = () => request.get('/api/portal/policy/categories')

// Partner
export const getPartnerList = (params: any) => request.get('/api/portal/partner/list', { params })
export const getPartnerDetail = (id: string | number) => request.get(`/api/portal/partner/${id}`)

// Service Window
export const getServiceWindowList = (params: any) => request.get('/api/portal/service-window/list', { params })
export const getServiceWindowDetail = (id: string | number) => request.get(`/api/portal/service-window/${id}`)
