import apiClient from './client'
import type { ReturnRequest, ReturnResponse, VedatApiResponse } from '@/types'

export const returnsApi = {
  create: (data: ReturnRequest) =>
    apiClient.post<VedatApiResponse<ReturnResponse>>('/returns', data).then(r => r.data),

  mine: () =>
    apiClient.get<VedatApiResponse<ReturnResponse[]>>('/returns/mine').then(r => r.data),

  // Seller
  sellerList: () =>
    apiClient.get<VedatApiResponse<ReturnResponse[]>>('/seller/returns').then(r => r.data),

  // Admin
  adminList: (status?: string) => {
    const params = status ? `?status=${status}` : ''
    return apiClient.get<VedatApiResponse<ReturnResponse[]>>(`/admin/returns${params}`).then(r => r.data)
  },

  adminApprove: (id: number) =>
    apiClient.post<VedatApiResponse<ReturnResponse>>(`/admin/returns/${id}/approve`).then(r => r.data),

  adminReject: (id: number, reason: string) =>
    apiClient.post<VedatApiResponse<ReturnResponse>>(`/admin/returns/${id}/reject`, { reason }).then(r => r.data),
}
