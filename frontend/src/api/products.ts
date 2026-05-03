import apiClient from './client'
import type { Category, Product, ProductFilter, VedatApiResponse, VedatPagedResponse } from '@/types'

export const productsApi = {
  list: (filter: ProductFilter = {}) => {
    const params = new URLSearchParams()
    if (filter.categoryId) params.set('categoryId', String(filter.categoryId))
    if (filter.category)   params.set('category', filter.category)
    if (filter.minPrice)   params.set('minPrice', String(filter.minPrice))
    if (filter.maxPrice)   params.set('maxPrice', String(filter.maxPrice))
    if (filter.minRating)  params.set('minRating', String(filter.minRating))
    if (filter.search)     params.set('q', filter.search)
    if (filter.inStock)    params.set('inStock', 'true')
    if (filter.sellerId)   params.set('sellerId', String(filter.sellerId))
    params.set('page', String(filter.page ?? 0))
    params.set('size', String(filter.size ?? 20))
    if (filter.sort)       params.set('sort', filter.sort)
    return apiClient.get<VedatApiResponse<VedatPagedResponse<Product>>>(`/products?${params}`).then(r => r.data)
  },

  detail: (id: number) =>
    apiClient.get<VedatApiResponse<Product>>(`/products/${id}`).then(r => r.data),

  reviews: (id: number) =>
    apiClient.get<VedatApiResponse<import('@/types').ProductReview[]>>(`/products/${id}/reviews`).then(r => r.data),

  benzerUrunler: (id: number, limit = 4) =>
    apiClient.get<VedatApiResponse<Product[]>>(`/products/${id}/similar?limit=${limit}`).then(r => r.data),

  categories: () =>
    apiClient.get<VedatApiResponse<Category[]>>('/categories').then(r => r.data),

  // Admin
  adminList: (filter: ProductFilter = {}) => {
    const params = new URLSearchParams()
    if (filter.categoryId) params.set('categoryId', String(filter.categoryId))
    if (filter.minPrice)   params.set('minPrice', String(filter.minPrice))
    if (filter.maxPrice)   params.set('maxPrice', String(filter.maxPrice))
    if (filter.search)     params.set('q', filter.search)
    if (filter.inStock)    params.set('inStock', 'true')
    if (filter.sellerId)   params.set('sellerId', String(filter.sellerId))
    params.set('page', String(filter.page ?? 0))
    params.set('size', String(filter.size ?? 20))
    if (filter.sort)       params.set('sort', filter.sort)
    return apiClient.get<VedatApiResponse<VedatPagedResponse<Product>>>(`/admin/products?${params}`).then(r => r.data)
  },
  adminCreate: (data: Partial<Product>) =>
    apiClient.post<VedatApiResponse<Product>>('/admin/products', data).then(r => r.data),

  adminUpdate: (id: number, data: Partial<Product>) =>
    apiClient.put<VedatApiResponse<Product>>(`/admin/products/${id}`, data).then(r => r.data),

  adminDelete: (id: number) =>
    apiClient.delete(`/admin/products/${id}`).then(r => r.data),

  adminUpdateStatus: (id: number, status: string) =>
    apiClient.patch(`/admin/products/${id}/status`, { status }).then(r => r.data),

  adminUploadImages: (id: number, files: File[]) => {
    const formData = new FormData()
    files.forEach(file => formData.append('files', file))
    return apiClient.post<VedatApiResponse<Product>>(`/admin/products/${id}/images`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }).then(r => r.data)
  },

  adminDeleteImage: (productId: number, imageId: number) =>
    apiClient.delete<VedatApiResponse<Product>>(`/admin/products/${productId}/images/${imageId}`).then(r => r.data),

  adminMakeMainImage: (productId: number, imageId: number) =>
    apiClient.patch<VedatApiResponse<Product>>(`/admin/products/${productId}/images/${imageId}/main`).then(r => r.data),
}
