import apiClient from './client'
import type { Cart, VedatApiResponse, VedatPagedResponse } from '@/types'

export const cartApi = {
  get: () =>
    apiClient.get<VedatApiResponse<Cart>>('/cart').then(r => r.data),

  addItem: (productId: number, quantity: number) =>
    apiClient.post<VedatApiResponse<Cart>>('/cart/items', { productId, quantity }).then(r => r.data),

  updateItem: (cartItemId: string, quantity: number) =>
    apiClient.put<VedatApiResponse<Cart>>(`/cart/items/${cartItemId}`, { quantity }).then(r => r.data),

  removeItem: (cartItemId: string) =>
    apiClient.delete<VedatApiResponse<Cart>>(`/cart/items/${cartItemId}`).then(r => r.data),

  clear: () =>
    apiClient.delete<VedatApiResponse<Cart>>('/cart/clear').then(r => r.data),

  applyCoupon: (code: string) =>
    apiClient.post<VedatApiResponse<Cart>>('/cart/apply-coupon', { code }).then(r => r.data),

  removeCoupon: () =>
    apiClient.delete<VedatApiResponse<Cart>>('/cart/remove-coupon').then(r => r.data),

  // Admin coupon CRUD
  adminListCoupons: (page = 0, size = 20) =>
    apiClient.get<VedatApiResponse<VedatPagedResponse<import('@/types').Coupon>>>(`/admin/coupons?page=${page}&size=${size}`).then(r => r.data),

  adminCreateCoupon: (data: Partial<import('@/types').Coupon>) =>
    apiClient.post<VedatApiResponse<import('@/types').Coupon>>('/admin/coupons', data).then(r => r.data),

  adminUpdateCoupon: (id: number, data: Partial<import('@/types').Coupon>) =>
    apiClient.put<VedatApiResponse<import('@/types').Coupon>>(`/admin/coupons/${id}`, data).then(r => r.data),

  adminDeleteCoupon: (id: number) =>
    apiClient.delete(`/admin/coupons/${id}`).then(r => r.data),

  adminToggleCoupon: (id: number) =>
    apiClient.patch<VedatApiResponse<import('@/types').Coupon>>(`/admin/coupons/${id}/toggle`).then(r => r.data),
}
