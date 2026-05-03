import apiClient from './client'
import type { Payment, PaymentRequest, SavedPaymentCard, VedatApiResponse } from '@/types'

export const paymentApi = {
  initiate: (data: PaymentRequest) =>
    apiClient.post<VedatApiResponse<Payment>>('/payment/initiate', data).then(r => r.data),

  getByOrder: (orderNumber: string) =>
    apiClient.get<VedatApiResponse<Payment>>(`/payment/order/${orderNumber}`).then(r => r.data),

  myPayments: () =>
    apiClient.get<VedatApiResponse<Payment[]>>('/payment/my').then(r => r.data),

  savedCards: () =>
    apiClient.get<VedatApiResponse<SavedPaymentCard[]>>('/payment/cards').then(r => r.data),

  deleteSavedCard: (id: number) =>
    apiClient.delete<VedatApiResponse<void>>(`/payment/cards/${id}`).then(r => r.data),
}
