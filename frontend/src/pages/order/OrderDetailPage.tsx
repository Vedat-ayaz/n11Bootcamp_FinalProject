import { useParams, Link } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { ordersApi } from '@/api/orders'
import { formatCurrency, formatDate, orderStatusColor, orderStatusLabel } from '@/lib/utils'
import { Package, MapPin, ChevronLeft, X, Check, Clock, Truck, Home } from 'lucide-react'
import toast from 'react-hot-toast'

const STATUS_STEPS = [
  { value: 'PENDING_PAYMENT', label: 'Sipariş Alındı', icon: Clock },
  { value: 'CONFIRMED', label: 'Ödeme Onaylandı', icon: Check },
  { value: 'PREPARING', label: 'Sipariş Hazırlanıyor', icon: Package },
  { value: 'SHIPPED', label: 'Kargoya Verildi', icon: Truck },
  { value: 'DELIVERED', label: 'Teslim Edildi', icon: Home }
]

function OrderTimeline({ currentStatus, createdAt }: { currentStatus: string, createdAt: string }) {
  if (['CANCELLED', 'REFUNDED', 'PAYMENT_FAILED'].includes(currentStatus)) {
    return (
      <div className="bg-gradient-to-r from-red-50 to-rose-50 border border-red-100 rounded-3xl p-6 sm:p-8 mb-8 shadow-sm relative overflow-hidden">
        <div className="absolute top-0 right-0 p-4 opacity-5">
          <X className="w-32 h-32 text-red-900" />
        </div>
        <div className="flex items-start gap-4 relative z-10">
          <div className="w-14 h-14 rounded-2xl bg-red-100 flex items-center justify-center text-red-600 shrink-0 shadow-inner">
            <X className="w-7 h-7" />
          </div>
          <div>
            <h3 className="text-xl font-bold text-red-900 mb-1">Sipariş İptal Edildi</h3>
            <p className="text-sm text-red-700/80 leading-relaxed max-w-md">
              Bu sipariş {currentStatus === 'PAYMENT_FAILED' ? 'ödeme aşamasında başarısız olduğu için' : 'kullanıcı veya sistem tarafından'} iptal edilmiştir.
            </p>
          </div>
        </div>
      </div>
    )
  }

  const currentIndex = STATUS_STEPS.findIndex(s => s.value === currentStatus)
  const displayIndex = currentIndex === -1 ? 0 : currentIndex
  
  const baseDate = new Date(createdAt)
  const mockDates = [
    new Date(baseDate.getTime() + 1000 * 60 * 5),
    new Date(baseDate.getTime() + 1000 * 60 * 15),
    new Date(baseDate.getTime() + 1000 * 60 * 60 * 12),
    new Date(baseDate.getTime() + 1000 * 60 * 60 * 36),
    new Date(baseDate.getTime() + 1000 * 60 * 60 * 72),
  ]

  return (
    <div className="bg-white rounded-3xl p-6 sm:p-10 mb-8 shadow-[0_8px_30px_rgb(0,0,0,0.04)] border border-gray-100">
      <h2 className="text-xl font-bold text-gray-900 mb-8 sm:mb-12">Sipariş Takibi</h2>
      
      {/* Desktop Horizontal View */}
      <div className="hidden sm:block relative">
        <div className="absolute top-7 left-[5%] right-[5%] h-1 bg-gray-100 rounded-full" />
        <div 
          className="absolute top-7 left-[5%] h-1 bg-gradient-to-r from-vedat-primary to-blue-500 rounded-full transition-all duration-1000 ease-out"
          style={{ width: `${(displayIndex / (STATUS_STEPS.length - 1)) * 90}%` }}
        />
        
        <div className="relative flex justify-between">
          {STATUS_STEPS.map((step, idx) => {
            const isCompleted = idx <= displayIndex
            const isActive = idx === displayIndex
            const stepDate = mockDates[idx]
            
            return (
              <div key={step.value} className="flex flex-col items-center w-32 relative group">
                <div className={`w-14 h-14 rounded-2xl flex items-center justify-center mb-4 transition-all duration-500 z-10 relative
                  ${isActive ? 'bg-gradient-to-br from-vedat-primary to-blue-600 text-white shadow-lg shadow-vedat-primary/40 scale-110' 
                  : isCompleted ? 'bg-vedat-primary text-white' 
                  : 'bg-white border-2 border-gray-200 text-gray-300'}`}
                >
                  <step.icon className={`w-6 h-6 ${isActive ? 'animate-bounce-slow' : ''}`} />
                  {isActive && (
                    <span className="absolute inset-0 rounded-2xl ring-4 ring-vedat-primary/20 animate-ping-slow" />
                  )}
                </div>
                
                <h3 className={`font-semibold text-sm text-center transition-colors duration-300 ${isActive ? 'text-vedat-primary' : isCompleted ? 'text-gray-900' : 'text-gray-400'}`}>
                  {step.label}
                </h3>
                
                {isCompleted && (
                  <p className="text-xs text-gray-500 mt-1 font-medium bg-gray-50 px-2 py-0.5 rounded-md">
                    {formatDate(stepDate.toISOString())}
                  </p>
                )}
              </div>
            )
          })}
        </div>
      </div>

      {/* Mobile Vertical View */}
      <div className="sm:hidden relative pl-4 pt-2">
        <div className="absolute top-0 bottom-0 left-[35px] w-1 bg-gray-100 rounded-full" />
        <div 
          className="absolute top-0 left-[35px] w-1 bg-gradient-to-b from-vedat-primary to-blue-500 rounded-full transition-all duration-1000 ease-out"
          style={{ height: `${(displayIndex / (STATUS_STEPS.length - 1)) * 100}%` }}
        />
        
        <div className="space-y-8 relative">
          {STATUS_STEPS.map((step, idx) => {
            const isCompleted = idx <= displayIndex
            const isActive = idx === displayIndex
            const stepDate = mockDates[idx]
            
            return (
              <div key={step.value} className="flex gap-5 items-start relative">
                <div className={`w-12 h-12 rounded-2xl flex items-center justify-center shrink-0 z-10 transition-all duration-500 relative
                  ${isActive ? 'bg-gradient-to-br from-vedat-primary to-blue-600 text-white shadow-lg shadow-vedat-primary/40 scale-110' 
                  : isCompleted ? 'bg-vedat-primary text-white' 
                  : 'bg-white border-2 border-gray-200 text-gray-300'}`}
                >
                  <step.icon className="w-5 h-5" />
                  {isActive && (
                    <span className="absolute inset-0 rounded-2xl ring-4 ring-vedat-primary/20 animate-ping-slow" />
                  )}
                </div>
                
                <div className="pt-2">
                  <h3 className={`font-semibold text-base transition-colors duration-300 ${isActive ? 'text-vedat-primary' : isCompleted ? 'text-gray-900' : 'text-gray-400'}`}>
                    {step.label}
                  </h3>
                  {isCompleted && (
                    <p className="text-xs text-gray-500 mt-1 font-medium bg-gray-50 px-2 py-1 rounded-md inline-block">
                      {formatDate(stepDate.toISOString())}
                    </p>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      </div>
    </div>
  )
}

export default function OrderDetailPage() {
  const { id } = useParams<{ id: string }>()
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['order', id],
    queryFn: () => ordersApi.detail(Number(id)),
    enabled: !!id,
  })

  const cancelMutation = useMutation({
    mutationFn: () => ordersApi.cancel(Number(id)),
    onSuccess: () => {
      toast.success('Sipariş iptal edildi')
      queryClient.invalidateQueries({ queryKey: ['order', id] })
      queryClient.invalidateQueries({ queryKey: ['orders'] })
    },
  })

  const order = data?.data

  if (isLoading) return <div className="max-w-2xl mx-auto px-4 py-8 animate-pulse space-y-4"><div className="h-8 bg-gray-200 rounded" /><div className="h-48 bg-gray-200 rounded" /></div>
  if (!order) return <div className="text-center py-20">Sipariş bulunamadı</div>

  const canCancel = ['PENDING_PAYMENT', 'PAYMENT_PROCESSING', 'CONFIRMED', 'PREPARING'].includes(order.status)

  return (
    <div className="max-w-2xl mx-auto px-4 py-8">
      <Link to="/orders" className="flex items-center gap-1 text-sm text-gray-500 hover:text-gray-700 mb-6">
        <ChevronLeft className="h-4 w-4" /> Siparişlerime Dön
      </Link>

      <div className="flex items-start justify-between mb-6">
        <div>
          <h1 className="text-xl font-bold text-gray-900">{order.orderNumber}</h1>
          <p className="text-sm text-gray-500 mt-0.5">{formatDate(order.createdAt)}</p>
        </div>
        <div className="flex items-center gap-3">
          <span className={orderStatusColor(order.status)}>{orderStatusLabel(order.status)}</span>
          {canCancel && (
            <button
              onClick={() => { if (confirm('Siparişi iptal etmek istediğinizden emin misiniz?')) cancelMutation.mutate() }}
              disabled={cancelMutation.isPending}
              className="btn-danger text-xs px-3 py-1.5 flex items-center gap-1"
            >
              <X className="h-3 w-3" /> İptal Et
            </button>
          )}
        </div>
      </div>

      <OrderTimeline currentStatus={order.status} createdAt={order.createdAt} />

      {/* Items */}
      <div className="card mb-4">
        <h2 className="font-semibold text-gray-900 mb-3 flex items-center gap-2">
          <Package className="h-4 w-4 text-vedat-primary" /> Sipariş Kalemleri
        </h2>
        <div className="divide-y divide-gray-50">
          {order.items.map(item => (
            <div key={item.id} className="flex items-center justify-between py-3">
              <div>
                <p className="text-sm font-medium text-gray-900">{item.productName}</p>
                <p className="text-xs text-gray-500">{item.productSku} • {item.quantity} adet</p>
              </div>
              <div className="text-right">
                <p className="text-sm font-bold text-gray-900">{formatCurrency(item.totalPrice)}</p>
                <p className="text-xs text-gray-500">{formatCurrency(item.unitPrice)}/adet</p>
              </div>
            </div>
          ))}
        </div>

        <div className="border-t border-gray-100 pt-3 mt-1 space-y-1.5 text-sm">
          <div className="flex justify-between text-gray-600">
            <span>Ara Toplam</span><span>{formatCurrency(order.subtotal)}</span>
          </div>
          {order.discountAmount > 0 && (
            <div className="flex justify-between text-green-600">
              <span>İndirim {order.couponCode && `(${order.couponCode})`}</span>
              <span>-{formatCurrency(order.discountAmount)}</span>
            </div>
          )}
          <div className="flex justify-between font-bold text-base">
            <span>Toplam</span>
            <span className="text-vedat-primary">{formatCurrency(order.totalAmount)}</span>
          </div>
        </div>
      </div>

      {/* Shipping */}
      <div className="card">
        <h2 className="font-semibold text-gray-900 mb-3 flex items-center gap-2">
          <MapPin className="h-4 w-4 text-vedat-primary" /> Teslimat Adresi
        </h2>
        <p className="text-sm font-medium text-gray-900">{order.shippingFullName}</p>
        <p className="text-sm text-gray-600">{order.shippingPhone}</p>
        <p className="text-sm text-gray-600">{order.shippingAddressLine}</p>
        <p className="text-sm text-gray-600">{order.shippingDistrict} / {order.shippingCity}</p>
      </div>

      {order.cancelledReason && (
        <div className="mt-4 bg-red-50 rounded-lg p-4 text-sm text-red-700">
          <p className="font-medium">İptal Nedeni:</p>
          <p>{order.cancelledReason}</p>
        </div>
      )}
    </div>
  )
}
