import apiClient from './client'
import type { VedatApiResponse, ProductDetailsAggregate } from '@/types'

export const bffApi = {
  getProductDetailsAggregate: (id: number | string) =>
    apiClient.get<VedatApiResponse<ProductDetailsAggregate>>(`/bff/products/${id}/details-all`).then(r => r.data),
}
