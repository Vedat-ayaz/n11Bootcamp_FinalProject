import apiClient from './client'
import type { VedatApiResponse, VedatPagedResponse } from '@/types'

export interface InventoryItem {
  id: number
  productId: number
  productName?: string | null
  sku?: string | null
  type: string
  transactionType?: string
  quantity: number
  reason: string | null
  referenceType: string | null
  referenceId: number | null
  note?: string | null
  correlationId: string | null
  createdAt: string
}

export const inventoryApi = {
  adminList: (page = 0, size = 20, _lowStock = false) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    return apiClient.get<VedatApiResponse<VedatPagedResponse<InventoryItem>>>(`/admin/inventory/transactions?${params}`).then(r => r.data)
  },

  transactionsByProduct: (productId: number, page = 0, size = 50) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) })
    return apiClient.get<VedatApiResponse<VedatPagedResponse<InventoryItem>>>(`/admin/inventory/transactions/by-product/${productId}?${params}`).then(r => r.data)
  },

  adminAdjust: (productId: number, delta: number, reason: string) =>
    apiClient.post<VedatApiResponse<InventoryItem>>(`/admin/inventory/${productId}/adjust`, { delta, reason }).then(r => r.data),

  adminSet: (productId: number, quantity: number) =>
    apiClient.put<VedatApiResponse<InventoryItem>>(`/admin/inventory/${productId}`, { quantity }).then(r => r.data),
}
