import apiClient from './client'
import type { 
  VedatApiResponse, 
  AnalyticsSummary, 
  SalesByDay, 
  TopProduct, 
  OrderStatusDistribution 
} from '@/types'

export interface PlatformStats {
  totalUsers: number
  totalSellers: number
  totalProducts: number
  activeProducts: number
}

export const analyticsApi = {
  getSummary: (days: number = 30) =>
    apiClient.get<VedatApiResponse<AnalyticsSummary>>(`/admin/analytics/summary?days=${days}`, { _suppressToast: true } as any).then(r => r.data),

  getSalesByDay: (days: number = 30) =>
    apiClient.get<VedatApiResponse<SalesByDay[]>>(`/admin/analytics/sales-by-day?days=${days}`, { _suppressToast: true } as any).then(r => r.data),

  getTopProducts: (days: number = 30, limit: number = 10) =>
    apiClient.get<VedatApiResponse<TopProduct[]>>(`/admin/analytics/top-products?days=${days}&limit=${limit}`, { _suppressToast: true } as any).then(r => r.data),

  getOrderStatusDistribution: (days: number = 30) =>
    apiClient.get<VedatApiResponse<OrderStatusDistribution[]>>(`/admin/analytics/order-status?days=${days}`, { _suppressToast: true } as any).then(r => r.data),

  getSellerAnalytics: (sellerId: number) =>
    apiClient.get<VedatApiResponse<any>>(`/admin/analytics/seller/${sellerId}`, { _suppressToast: true } as any).then(r => r.data),

  getPlatformStats: async (): Promise<PlatformStats> => {
    try {
      const [userStatsRes, productStatsRes] = await Promise.all([
        apiClient.get<VedatApiResponse<any>>('/admin/users/stats'),
        apiClient.get<VedatApiResponse<any>>('/admin/products/stats')
      ])
      
      const userStats = userStatsRes.data.data
      const productStats = productStatsRes.data.data
      
      return {
        totalUsers: userStats?.totalUsers || 0,
        totalSellers: userStats?.totalSellers || 0,
        totalProducts: productStats?.totalProducts || 0,
        activeProducts: productStats?.activeProducts || 0
      }
    } catch (error) {
      console.error("Platform stats fetch error", error)
      return {
        totalUsers: 0,
        totalSellers: 0,
        totalProducts: 0,
        activeProducts: 0
      }
    }
  },

  // Satıcıya özel analizler
  getSellerSalesByDay: (days: number = 30) =>
    apiClient.get<VedatApiResponse<SalesByDay[]>>(`/seller/analytics/sales-by-day?days=${days}`, { _suppressToast: true } as any)
      .then(r => r.data)
      .catch(() => ({ success: false, data: [] as SalesByDay[], message: null, timestamp: '' })),

  getSellerTopProducts: (limit: number = 5) =>
    apiClient.get<VedatApiResponse<TopProduct[]>>(`/seller/analytics/top-products?limit=${limit}`, { _suppressToast: true } as any)
      .then(r => r.data)
      .catch(() => ({ success: false, data: [] as TopProduct[], message: null, timestamp: '' })),

  getSellerSummary: () =>
    apiClient.get<VedatApiResponse<AnalyticsSummary>>(`/seller/analytics/summary`, { _suppressToast: true } as any)
      .then(r => r.data)
      .catch(() => ({ success: false, data: null as any, message: null, timestamp: '' })),
}
