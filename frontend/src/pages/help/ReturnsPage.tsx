import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { Package, ArrowLeft, ChevronDown, ChevronUp, CheckCircle2, XCircle, Clock, Truck } from 'lucide-react'
import { ordersApi } from '@/api/orders'
import { returnsApi } from '@/api/returns'
import { useAuthStore } from '@/store/authStore'
import type { Order, OrderItem, ReturnResponse } from '@/types'
import toast from 'react-hot-toast'

const RETURN_REASONS = [
  'Ürün hasarlı geldi',
  'Yanlış ürün gönderildi',
  'Ürün açıklamayla uyuşmuyor',
  'Beğenmedim / Fikir değiştirdim',
  'Beden/renk uyumsuzluğu',
  'Diğer',
]

const STATUS_META: Record<string, { label: string; color: string; icon: React.ReactNode }> = {
  REQUESTED:        { label: 'Talep Alındı',        color: 'bg-yellow-100 text-yellow-800', icon: <Clock className="w-4 h-4" /> },
  APPROVED:         { label: 'Onaylandı',            color: 'bg-blue-100 text-blue-800',   icon: <Truck className="w-4 h-4" /> },
  PRODUCT_RECEIVED: { label: 'Ürün Teslim Alındı',  color: 'bg-purple-100 text-purple-800', icon: <Package className="w-4 h-4" /> },
  COMPLETED:        { label: 'Tamamlandı',           color: 'bg-green-100 text-green-800', icon: <CheckCircle2 className="w-4 h-4" /> },
  REJECTED:         { label: 'Reddedildi',           color: 'bg-red-100 text-red-800',     icon: <XCircle className="w-4 h-4" /> },
}

function ReturnStatusBadge({ status }: { status: string }) {
  const meta = STATUS_META[status] ?? { label: status, color: 'bg-gray-100 text-gray-700', icon: null }
  return (
    <span className={`inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium ${meta.color}`}>
      {meta.icon}
      {meta.label}
    </span>
  )
}

interface ReturnFormProps {
  order: Order
  item: OrderItem
  onClose: () => void
  onSuccess: () => void
}

function ReturnForm({ order, item, onClose, onSuccess }: ReturnFormProps) {
  const [reason, setReason] = useState('')
  const [description, setDescription] = useState('')
  const [quantity, setQuantity] = useState(item.quantity)
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!reason) { toast.error('Lütfen iade nedeni seçin'); return }
    setLoading(true)
    try {
      await returnsApi.create({ orderId: order.id, orderItemId: item.id, quantity, reason, description })
      toast.success('İade talebiniz alındı!')
      onSuccess()
    } catch (err: any) {
      toast.error(err?.response?.data?.message ?? 'İade talebi oluşturulamadı')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-md">
        <div className="p-6 border-b border-gray-100">
          <h3 className="font-semibold text-gray-900 text-lg">İade Talebi Oluştur</h3>
          <p className="text-sm text-gray-500 mt-1">Sipariş #{order.orderNumber} · {item.productName}</p>
        </div>
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1.5">İade Miktarı</label>
            <div className="flex items-center gap-3">
              <button type="button" onClick={() => setQuantity(q => Math.max(1, q - 1))}
                className="w-8 h-8 rounded-full border border-gray-300 flex items-center justify-center hover:bg-gray-50">−</button>
              <span className="w-8 text-center font-medium">{quantity}</span>
              <button type="button" onClick={() => setQuantity(q => Math.min(item.quantity, q + 1))}
                className="w-8 h-8 rounded-full border border-gray-300 flex items-center justify-center hover:bg-gray-50">+</button>
              <span className="text-sm text-gray-500">/ {item.quantity} adet</span>
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1.5">İade Nedeni <span className="text-red-500">*</span></label>
            <select value={reason} onChange={e => setReason(e.target.value)}
              className="w-full border border-gray-300 rounded-xl px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-orange-500">
              <option value="">Neden seçin...</option>
              {RETURN_REASONS.map(r => <option key={r} value={r}>{r}</option>)}
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1.5">Açıklama (isteğe bağlı)</label>
            <textarea value={description} onChange={e => setDescription(e.target.value)}
              rows={3} maxLength={512} placeholder="Durumu daha ayrıntılı açıklayın..."
              className="w-full border border-gray-300 rounded-xl px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-orange-500 resize-none" />
          </div>

          <div className="flex gap-3 pt-2">
            <button type="button" onClick={onClose}
              className="flex-1 py-2.5 border border-gray-300 rounded-xl text-sm font-medium hover:bg-gray-50 transition-colors">
              İptal
            </button>
            <button type="submit" disabled={loading}
              className="flex-1 py-2.5 bg-orange-500 text-white rounded-xl text-sm font-medium hover:bg-orange-600 transition-colors disabled:opacity-50">
              {loading ? 'Gönderiliyor...' : 'Talebi Gönder'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}

export default function ReturnsPage() {
  const isAuthenticated = useAuthStore(s => s.isAuthenticated)
  const navigate = useNavigate()

  const [orders, setOrders] = useState<Order[]>([])
  const [myReturns, setMyReturns] = useState<ReturnResponse[]>([])
  const [loadingOrders, setLoadingOrders] = useState(false)
  const [expandedOrder, setExpandedOrder] = useState<number | null>(null)
  const [formState, setFormState] = useState<{ order: Order; item: OrderItem } | null>(null)
  const [activeTab, setActiveTab] = useState<'new' | 'history'>('new')

  const loadData = async () => {
    setLoadingOrders(true)
    try {
      const [ordersRes, returnsRes] = await Promise.all([
        ordersApi.list(0, 50),
        returnsApi.mine(),
      ])
      const delivered = (ordersRes.data?.content ?? []).filter(o => o.status === 'DELIVERED')
      setOrders(delivered)
      setMyReturns(returnsRes.data ?? [])
    } catch {
      toast.error('Veriler yüklenemedi')
    } finally {
      setLoadingOrders(false)
    }
  }

  useEffect(() => {
    if (isAuthenticated) loadData()
  }, [isAuthenticated])

  if (!isAuthenticated) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center">
        <Package className="w-16 h-16 text-gray-300 mx-auto mb-4" />
        <h2 className="text-xl font-semibold text-gray-800 mb-2">Giriş Yapmanız Gerekiyor</h2>
        <p className="text-gray-500 mb-6">İade talepleri için hesabınıza giriş yapın.</p>
        <button onClick={() => navigate('/login')} className="px-6 py-2.5 bg-orange-500 text-white rounded-xl font-medium hover:bg-orange-600 transition-colors">
          Giriş Yap
        </button>
      </div>
    )
  }

  const activeReturnItemIds = new Set(myReturns
    .filter(r => ['REQUESTED', 'APPROVED', 'PRODUCT_RECEIVED'].includes(r.status))
    .map(r => r.productId))

  return (
    <div className="max-w-4xl mx-auto px-4 py-10">
      <div className="flex items-center gap-3 mb-8">
        <button onClick={() => navigate(-1)} className="p-2 rounded-xl hover:bg-gray-100 transition-colors">
          <ArrowLeft className="w-5 h-5 text-gray-600" />
        </button>
        <div>
          <h1 className="text-2xl font-bold text-gray-900">İade & Değişim</h1>
          <p className="text-sm text-gray-500 mt-0.5">Teslim aldığınız ürünler için iade veya değişim talebi oluşturun.</p>
        </div>
      </div>

      {/* Tabs */}
      <div className="flex border-b border-gray-200 mb-6">
        {[
          { key: 'new', label: 'Yeni Talep' },
          { key: 'history', label: `Taleplerim (${myReturns.length})` },
        ].map(tab => (
          <button key={tab.key} onClick={() => setActiveTab(tab.key as any)}
            className={`px-5 py-3 text-sm font-medium border-b-2 transition-colors ${
              activeTab === tab.key
                ? 'border-orange-500 text-orange-600'
                : 'border-transparent text-gray-500 hover:text-gray-700'
            }`}>
            {tab.label}
          </button>
        ))}
      </div>

      {/* New Return Tab */}
      {activeTab === 'new' && (
        <div>
          {loadingOrders ? (
            <div className="flex justify-center py-16">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-orange-500" />
            </div>
          ) : orders.length === 0 ? (
            <div className="text-center py-16 text-gray-500">
              <Package className="w-12 h-12 text-gray-300 mx-auto mb-3" />
              <p className="font-medium">Teslim alınan siparişiniz yok</p>
              <p className="text-sm mt-1">İade talebi açmak için önce ürünlerin teslim edilmiş olması gerekmektedir.</p>
            </div>
          ) : (
            <div className="space-y-3">
              {orders.map(order => (
                <div key={order.id} className="bg-white border border-gray-200 rounded-2xl overflow-hidden">
                  <button
                    onClick={() => setExpandedOrder(expandedOrder === order.id ? null : order.id)}
                    className="w-full flex items-center justify-between px-5 py-4 hover:bg-gray-50 transition-colors"
                  >
                    <div className="text-left">
                      <p className="font-medium text-gray-900">Sipariş #{order.orderNumber}</p>
                      <p className="text-sm text-gray-500 mt-0.5">
                        {order.items.length} ürün · {new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(order.totalAmount)}
                      </p>
                    </div>
                    {expandedOrder === order.id ? <ChevronUp className="w-5 h-5 text-gray-400" /> : <ChevronDown className="w-5 h-5 text-gray-400" />}
                  </button>

                  {expandedOrder === order.id && (
                    <div className="border-t border-gray-100 divide-y divide-gray-100">
                      {order.items.map(item => {
                        const hasActiveReturn = activeReturnItemIds.has(item.productId)
                        return (
                          <div key={item.id} className="flex items-center justify-between px-5 py-4">
                            <div>
                              <p className="text-sm font-medium text-gray-800">{item.productName}</p>
                              <p className="text-xs text-gray-500 mt-0.5">
                                {item.quantity} adet · {new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' }).format(item.totalPrice)}
                              </p>
                            </div>
                            {hasActiveReturn ? (
                              <span className="text-xs text-yellow-700 bg-yellow-50 px-3 py-1.5 rounded-full font-medium">Aktif talep var</span>
                            ) : (
                              <button
                                onClick={() => setFormState({ order, item })}
                                className="text-sm font-medium text-orange-600 hover:text-orange-700 bg-orange-50 hover:bg-orange-100 px-4 py-1.5 rounded-full transition-colors"
                              >
                                İade Talebi Aç
                              </button>
                            )}
                          </div>
                        )
                      })}
                    </div>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* History Tab */}
      {activeTab === 'history' && (
        <div>
          {myReturns.length === 0 ? (
            <div className="text-center py-16 text-gray-500">
              <Package className="w-12 h-12 text-gray-300 mx-auto mb-3" />
              <p>Henüz iade talebiniz bulunmuyor.</p>
            </div>
          ) : (
            <div className="space-y-4">
              {myReturns.map(ret => (
                <div key={ret.id} className="bg-white border border-gray-200 rounded-2xl p-5">
                  <div className="flex items-start justify-between gap-4 mb-3">
                    <div>
                      <p className="font-semibold text-gray-900">{ret.productName}</p>
                      <p className="text-sm text-gray-500 mt-0.5">Sipariş #{ret.orderNumber} · {ret.quantity} adet</p>
                    </div>
                    <ReturnStatusBadge status={ret.status} />
                  </div>

                  <div className="text-sm text-gray-600 space-y-1">
                    <p><span className="font-medium">Neden:</span> {ret.reason}</p>
                    {ret.description && <p><span className="font-medium">Açıklama:</span> {ret.description}</p>}
                    {ret.returnCargoCode && (
                      <div className="mt-3 p-3 bg-blue-50 rounded-xl">
                        <p className="font-medium text-blue-800 mb-1">Kargo Bilgileri</p>
                        <p className="text-blue-700">Kargo Kodu: <span className="font-mono font-bold">{ret.returnCargoCode}</span></p>
                        {ret.returnInstructions && <p className="text-blue-600 mt-1 text-xs">{ret.returnInstructions}</p>}
                      </div>
                    )}
                    {ret.rejectionReason && (
                      <div className="mt-3 p-3 bg-red-50 rounded-xl">
                        <p className="font-medium text-red-800 mb-1">Red Nedeni</p>
                        <p className="text-red-700 text-xs">{ret.rejectionReason}</p>
                      </div>
                    )}
                  </div>

                  <p className="text-xs text-gray-400 mt-3">
                    {new Date(ret.createdAt).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })}
                  </p>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Info Banner */}
      <div className="mt-8 bg-orange-50 border border-orange-200 rounded-2xl p-5">
        <h3 className="font-semibold text-orange-900 mb-2">İade Koşulları</h3>
        <ul className="text-sm text-orange-800 space-y-1 list-disc pl-4">
          <li>İade talebi teslim tarihinden itibaren <strong>14 gün</strong> içinde açılmalıdır.</li>
          <li>Ürün orijinal ambalajında ve kullanılmamış olmalıdır.</li>
          <li>Talebiniz onaylandıktan sonra kargo bilgileri size iletilecektir.</li>
          <li>İade süreci genellikle <strong>3-7 iş günü</strong> içinde tamamlanır.</li>
        </ul>
      </div>

      {/* Modal */}
      {formState && (
        <ReturnForm
          order={formState.order}
          item={formState.item}
          onClose={() => setFormState(null)}
          onSuccess={() => { setFormState(null); loadData(); setActiveTab('history') }}
        />
      )}
    </div>
  )
}
