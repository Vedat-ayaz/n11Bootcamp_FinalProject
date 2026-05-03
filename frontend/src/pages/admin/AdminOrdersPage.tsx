import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { ordersApi } from '@/api/orders'
import React, { useState } from 'react'
import toast from 'react-hot-toast'
import { formatCurrency, formatDate, orderStatusLabel, orderStatusColor } from '@/lib/utils'
import type { Order } from '@/types'
import * as Dialog from '@radix-ui/react-dialog'

const ALL_STATUSES: { value: string; label: string }[] = [
  { value: '', label: 'Tümü' },
  { value: 'PENDING_PAYMENT',   label: 'Ödeme Bekliyor' },
  { value: 'CONFIRMED',         label: 'Onaylandı' },
  { value: 'PREPARING',         label: 'Hazırlanıyor' },
  { value: 'SHIPPED',           label: 'Kargoda' },
  { value: 'DELIVERED',         label: 'Teslim Edildi' },
  { value: 'CANCELLED',         label: 'İptal' },
  { value: 'REFUNDED',          label: 'İade' },
]

export default function AdminOrdersPage() {
  const queryClient = useQueryClient()
  const [page, setPage]       = useState(0)
  const [status, setStatus]   = useState('')
  const [expanded, setExpanded] = useState<number | null>(null)
  
  // Dialog State
  const [confirmOpen, setConfirmOpen] = useState(false)
  const [pendingUpdate, setPendingUpdate] = useState<{id: number, status: string, orderNumber: string} | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['admin-orders', page, status],
    queryFn: () => ordersApi.adminList(page, 15, status || undefined),
  })

  const orders     = data?.data.content ?? []
  const totalPages = data?.data.totalPages ?? 1

  const updateMutation = useMutation({
    mutationFn: ({ id, status }: { id: number; status: string }) =>
      ordersApi.adminUpdateStatus(id, status),
    onSuccess: () => {
      toast.success('Sipariş durumu güncellendi')
      queryClient.invalidateQueries({ queryKey: ['admin-orders'] })
      setConfirmOpen(false)
      setPendingUpdate(null)
    },
    onError: () => {
      toast.error('Sipariş durumu güncellenirken bir hata oluştu')
    }
  })

  const handleStatusChange = (order: Order, newStatus: string) => {
    if (order.status === newStatus) return;
    setPendingUpdate({ id: order.id, status: newStatus, orderNumber: order.orderNumber })
    setConfirmOpen(true)
  }

  const confirmStatusUpdate = () => {
    if (pendingUpdate) {
      updateMutation.mutate({ id: pendingUpdate.id, status: pendingUpdate.status })
    }
  }

  return (
    <div className="p-6 space-y-5">
      <h1 className="text-2xl font-bold text-gray-900">Sipariş Yönetimi</h1>

      {/* Status filter */}
      <div className="flex overflow-x-auto border-b border-gray-200 mb-6 pb-[1px] no-scrollbar">
        {ALL_STATUSES.map(s => (
          <button key={s.value} onClick={() => { setStatus(s.value); setPage(0) }}
            className={`whitespace-nowrap px-4 py-3 text-sm font-medium border-b-2 transition-colors ${
              status === s.value ? 'border-vedat-primary text-vedat-primary' : 'border-transparent text-gray-500 hover:text-gray-700 hover:border-gray-300'
            }`}>
            {s.label}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <div className="p-8 text-center text-sm text-gray-400">Yükleniyor...</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th className="px-4 py-3 text-left">Sipariş No</th>
                <th className="px-4 py-3 text-left">Müşteri</th>
                <th className="px-4 py-3 text-left">Tarih</th>
                <th className="px-4 py-3 text-right">Tutar</th>
                <th className="px-4 py-3 text-center">Durum</th>
                <th className="px-4 py-3 text-center">İşlem</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {orders.map(order => (
                <React.Fragment key={order.id}>
                  <tr className="hover:bg-gray-50/50 cursor-pointer transition-colors"
                    onClick={() => setExpanded(expanded === order.id ? null : order.id)}>
                    <td className="px-4 py-3 font-mono text-xs font-medium text-gray-800">#{order.orderNumber}</td>
                    <td className="px-4 py-3">
                      <p className="font-medium text-gray-900">{order.shippingFullName}</p>
                      <p className="text-xs text-gray-400">{order.shippingCity}</p>
                    </td>
                    <td className="px-4 py-3 text-gray-500 text-xs">{formatDate(order.createdAt)}</td>
                    <td className="px-4 py-3 text-right font-semibold">{formatCurrency(order.totalAmount)}</td>
                    <td className="px-4 py-3 text-center">
                      <span className={`text-xs px-2 py-0.5 rounded-full font-medium ${orderStatusColor(order.status)}`}>
                        {orderStatusLabel(order.status)}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-center" onClick={e => e.stopPropagation()}>
                      <div className="relative inline-block text-left w-36">
                        <select
                          value={order.status}
                          onChange={e => handleStatusChange(order, e.target.value)}
                          className="appearance-none w-full text-xs px-3 py-1.5 bg-white border border-gray-200 rounded-lg text-gray-700 outline-none focus:border-vedat-primary focus:ring-1 focus:ring-vedat-primary hover:border-gray-300 cursor-pointer shadow-sm transition-all"
                        >
                          {ALL_STATUSES.filter(s => s.value !== '').map(s => (
                            <option key={s.value} value={s.value}>{s.label}</option>
                          ))}
                        </select>
                        <div className="pointer-events-none absolute inset-y-0 right-0 flex items-center px-2 text-gray-500">
                          <svg className="h-3 w-3" fill="none" stroke="currentColor" viewBox="0 0 24 24"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M19 9l-7 7-7-7"></path></svg>
                        </div>
                      </div>
                    </td>
                  </tr>
                  {expanded === order.id && (
                    <tr key={`${order.id}-detail`}>
                      <td colSpan={6} className="px-4 pb-3 bg-gray-50/50">
                        <OrderDetailRow order={order} />
                      </td>
                    </tr>
                  )}
                </React.Fragment>
              ))}
              {orders.length === 0 && (
                <tr><td colSpan={6} className="text-center text-gray-400 py-10">Sipariş bulunamadı</td></tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {totalPages > 1 && (
        <div className="flex justify-center gap-1">
          {Array.from({ length: totalPages }, (_, i) => (
            <button key={i} onClick={() => setPage(i)}
              className={`px-3 py-1 rounded text-sm ${i === page ? 'bg-vedat-primary text-white' : 'bg-white border text-gray-600 hover:bg-gray-50'}`}>
              {i + 1}
            </button>
          ))}
        </div>
      )}

      {/* Confirmation Dialog */}
      <Dialog.Root open={confirmOpen} onOpenChange={setConfirmOpen}>
        <Dialog.Portal>
          <Dialog.Overlay className="fixed inset-0 bg-black/40 backdrop-blur-sm z-50 transition-opacity" />
          <Dialog.Content className="fixed top-1/2 left-1/2 -translate-x-1/2 -translate-y-1/2 bg-white rounded-2xl p-6 shadow-2xl w-[90vw] max-w-md z-50 animate-in fade-in zoom-in-95 duration-200">
            <Dialog.Title className="text-lg font-bold text-gray-900 mb-2">Durum Güncelleme Onayı</Dialog.Title>
            <Dialog.Description className="text-sm text-gray-500 mb-6">
              <span className="font-medium text-gray-900">#{pendingUpdate?.orderNumber}</span> numaralı siparişin durumunu 
              <span className="font-medium text-vedat-primary mx-1">
                {pendingUpdate ? orderStatusLabel(pendingUpdate.status as any) : ''}
              </span> 
              olarak güncellemek istediğinize emin misiniz?
            </Dialog.Description>
            <div className="flex justify-end gap-3 mt-4">
              <Dialog.Close asChild>
                <button className="px-4 py-2 text-sm font-medium text-gray-600 bg-gray-100 hover:bg-gray-200 rounded-lg transition-colors">
                  İptal
                </button>
              </Dialog.Close>
              <button 
                onClick={confirmStatusUpdate}
                disabled={updateMutation.isPending}
                className="px-4 py-2 text-sm font-medium text-white bg-vedat-primary hover:bg-vedat-primary/90 rounded-lg transition-colors flex items-center gap-2"
              >
                {updateMutation.isPending ? 'Güncelleniyor...' : 'Evet, Güncelle'}
              </button>
            </div>
          </Dialog.Content>
        </Dialog.Portal>
      </Dialog.Root>
    </div>
  )
}

function OrderDetailRow({ order }: { order: Order }) {
  return (
    <div className="py-2 space-y-2">
      <p className="text-xs font-medium text-gray-600">Ürünler</p>
      <div className="space-y-1">
        {order.items.map(item => (
          <div key={item.id} className="flex justify-between text-xs text-gray-700">
            <span>{item.productName} × {item.quantity}</span>
            <span>{formatCurrency(item.totalPrice)}</span>
          </div>
        ))}
      </div>
      <div className="border-t pt-2 text-xs text-gray-500 space-y-0.5">
        <div className="flex justify-between"><span>Ara Toplam</span><span>{formatCurrency(order.subtotal)}</span></div>
        {order.discountAmount > 0 && <div className="flex justify-between text-green-600"><span>İndirim</span><span>-{formatCurrency(order.discountAmount)}</span></div>}
        <div className="flex justify-between font-semibold text-gray-900"><span>Toplam</span><span>{formatCurrency(order.totalAmount)}</span></div>
      </div>
      <p className="text-xs text-gray-500">{order.shippingAddressLine}, {order.shippingDistrict} / {order.shippingCity}</p>
    </div>
  )
}
