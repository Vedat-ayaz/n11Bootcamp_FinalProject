import apiClient from './client'
import type { Address, Coupon, Order, UserProfile, VedatApiResponse } from '@/types'

export const userApi = {
  getProfile: () =>
    apiClient.get<VedatApiResponse<UserProfile>>('/users/me').then(r => r.data),

  updateProfile: (data: Partial<UserProfile>) =>
    apiClient.put<VedatApiResponse<UserProfile>>('/users/me', data).then(r => r.data),

  getAddresses: () =>
    apiClient.get<VedatApiResponse<Address[]>>('/users/me/addresses').then(r => r.data),

  addAddress: (data: Omit<Address, 'id' | 'country'>) =>
    apiClient.post<VedatApiResponse<Address>>('/users/me/addresses', data).then(r => r.data),

  updateAddress: (id: number, data: Partial<Address>) =>
    apiClient.put<VedatApiResponse<Address>>(`/users/me/addresses/${id}`, data).then(r => r.data),

  deleteAddress: (id: number) =>
    apiClient.delete(`/users/me/addresses/${id}`).then(r => r.data),

  setDefaultAddress: (id: number) =>
    apiClient.patch<VedatApiResponse<Address>>(`/users/me/addresses/${id}/default`).then(r => r.data),
}

export const adminApi = {
  getCoupons: () =>
    apiClient.get<VedatApiResponse<Coupon[]>>('/admin/coupons').then(r => r.data),

  createCoupon: (data: Partial<Coupon>) =>
    apiClient.post<VedatApiResponse<Coupon>>('/admin/coupons', data).then(r => r.data),

  updateCoupon: (id: number, data: Partial<Coupon>) =>
    apiClient.put<VedatApiResponse<Coupon>>(`/admin/coupons/${id}`, data).then(r => r.data),

  deleteCoupon: (id: number) =>
    apiClient.delete(`/admin/coupons/${id}`).then(r => r.data),

  getOrders: (orderNumber?: string) =>
    orderNumber
      ? apiClient.get<VedatApiResponse<Order>>(`/admin/orders/${orderNumber}`).then(r => r.data)
      : apiClient.get<VedatApiResponse<Order[]>>('/admin/orders').then(r => r.data),

  updateOrderStatus: (id: number, status: string, neden = '') =>
    apiClient.put(`/admin/orders/${id}/status?status=${status}&neden=${encodeURIComponent(neden)}`).then(r => r.data),
}
