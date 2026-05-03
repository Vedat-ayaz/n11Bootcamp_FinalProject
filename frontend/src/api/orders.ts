import apiClient from './client'
import type { CreateOrderRequest, Order, VedatApiResponse, VedatPagedResponse } from '@/types'

export const ordersApi = {
  create: (data: CreateOrderRequest) =>
    apiClient.post<VedatApiResponse<Order>>('/orders', data).then(r => r.data),

  list: (page = 0, size = 10) =>
    apiClient.get<VedatApiResponse<VedatPagedResponse<Order>>>(`/orders?page=${page}&size=${size}`).then(r => r.data),

  detail: (id: number) =>
    apiClient.get<VedatApiResponse<Order>>(`/orders/${id}`).then(r => r.data),

  cancel: (id: number, neden = 'Müşteri talebi') =>
    apiClient.post<VedatApiResponse<void>>(`/orders/${id}/cancel?neden=${encodeURIComponent(neden)}`).then(r => r.data),

  // Admin
  adminList: (page = 0, size = 20, status?: string) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    if (status) params.set('status', status)
    return apiClient.get<VedatApiResponse<VedatPagedResponse<Order>>>(`/admin/orders?${params}`).then(r => r.data)
  },

  adminUpdateStatus: (id: number, status: string, neden?: string) =>
    apiClient.patch<VedatApiResponse<Order>>(`/admin/orders/${id}/status`, { status, neden }).then(r => r.data),
}
