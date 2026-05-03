import { useState, useEffect } from 'react'
import { Package, RotateCcw, Clock, CheckCircle2, XCircle, Truck } from 'lucide-react'
import { returnsApi } from '@/api/returns'
import type { ReturnResponse, ReturnStatus } from '@/types'
import toast from 'react-hot-toast'

const STATUS_META: Record<ReturnStatus, { label: string; color: string; icon: React.ReactNode }> = {
  REQUESTED:        { label: 'Talep Alındı',       color: 'bg-yellow-100 text-yellow-800', icon: <Clock className="w-3.5 h-3.5" /> },
  APPROVED:         { label: 'Onaylandı',           color: 'bg-blue-100 text-blue-800',    icon: <Truck className="w-3.5 h-3.5" /> },
  PRODUCT_RECEIVED: { label: 'Ürün Alındı',         color: 'bg-purple-100 text-purple-800', icon: <Package className="w-3.5 h-3.5" /> },
  COMPLETED:        { label: 'Tamamlandı',          color: 'bg-green-100 text-green-800',  icon: <CheckCircle2 className="w-3.5 h-3.5" /> },
  REJECTED:         { label: 'Reddedildi',          color: 'bg-red-100 text-red-800',      icon: <XCircle className="w-3.5 h-3.5" /> },
}

const ALL_STATUSES: ReturnStatus[] = ['REQUESTED', 'APPROVED', 'PRODUCT_RECEIVED', 'COMPLETED', 'REJECTED']

export default function SellerReturnsPage() {
  const [returns, setReturns] = useState<ReturnResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState<ReturnStatus | 'ALL'>('ALL')

  const load = async () => {
    setLoading(true)
    try {
      const res = await returnsApi.sellerList()
      setReturns(res.data ?? [])
    } catch {
      toast.error('İade talepleri yüklenemedi')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const filtered = filter === 'ALL' ? returns : returns.filter(r => r.status === filter)

  const counts: Record<string, number> = {}
  returns.forEach(r => { counts[r.status] = (counts[r.status] ?? 0) + 1 })

  return (
    <div className="p-6 max-w-5xl mx-auto">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-orange-100 rounded-xl flex items-center justify-center">
          <RotateCcw className="w-5 h-5 text-orange-600" />
        </div>
        <div>
          <h1 className="text-xl font-bold text-gray-900">İade Talepleri</h1>
          <p className="text-sm text-gray-500">Müşterilerinizin ürün iade talepleri</p>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3 mb-6">
        {[
          { label: 'Toplam', value: returns.length, color: 'text-gray-900' },
          { label: 'Bekleyen', value: counts['REQUESTED'] ?? 0, color: 'text-yellow-700' },
          { label: 'Onaylanan', value: counts['APPROVED'] ?? 0, color: 'text-blue-700' },
          { label: 'Tamamlanan', value: counts['COMPLETED'] ?? 0, color: 'text-green-700' },
        ].map(stat => (
          <div key={stat.label} className="bg-white border border-gray-200 rounded-xl p-4 text-center">
            <p className={`text-2xl font-bold ${stat.color}`}>{stat.value}</p>
            <p className="text-xs text-gray-500 mt-1">{stat.label}</p>
          </div>
        ))}
      </div>

      {/* Filter */}
      <div className="flex gap-2 flex-wrap mb-5">
        <button onClick={() => setFilter('ALL')}
          className={`px-4 py-1.5 rounded-full text-sm font-medium transition-colors ${filter === 'ALL' ? 'bg-slate-800 text-white' : 'bg-white border border-gray-200 text-gray-600 hover:bg-gray-50'}`}>
          Tümü ({returns.length})
        </button>
        {ALL_STATUSES.map(s => (
          <button key={s} onClick={() => setFilter(s)}
            className={`px-4 py-1.5 rounded-full text-sm font-medium transition-colors ${filter === s ? 'bg-slate-800 text-white' : 'bg-white border border-gray-200 text-gray-600 hover:bg-gray-50'}`}>
            {STATUS_META[s].label} {counts[s] ? `(${counts[s]})` : ''}
          </button>
        ))}
      </div>

      {/* Table */}
      {loading ? (
        <div className="flex justify-center py-16">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-orange-500" />
        </div>
      ) : filtered.length === 0 ? (
        <div className="text-center py-16 bg-white border border-gray-200 rounded-2xl">
          <RotateCcw className="w-12 h-12 text-gray-200 mx-auto mb-3" />
          <p className="text-gray-500">Bu kategoride iade talebi bulunmuyor.</p>
        </div>
      ) : (
        <div className="space-y-3">
          {filtered.map(ret => {
            const meta = STATUS_META[ret.status]
            return (
              <div key={ret.id} className="bg-white border border-gray-200 rounded-2xl p-5">
                <div className="flex flex-col sm:flex-row sm:items-start sm:justify-between gap-3">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 flex-wrap mb-1">
                      <span className="font-semibold text-gray-900">{ret.productName}</span>
                      <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium ${meta.color}`}>
                        {meta.icon}{meta.label}
                      </span>
                    </div>
                    <p className="text-sm text-gray-500">
                      Sipariş #{ret.orderNumber} · {ret.quantity} adet
                    </p>
                    <div className="mt-2 text-sm text-gray-700 space-y-1">
                      <p><span className="font-medium text-gray-600">Neden:</span> {ret.reason}</p>
                      {ret.description && <p><span className="font-medium text-gray-600">Açıklama:</span> {ret.description}</p>}
                    </div>
                    {ret.returnCargoCode && (
                      <div className="mt-3 inline-flex items-center gap-2 bg-blue-50 text-blue-700 px-3 py-1.5 rounded-lg text-sm">
                        <Truck className="w-4 h-4" />
                        Kargo Kodu: <span className="font-mono font-bold">{ret.returnCargoCode}</span>
                      </div>
                    )}
                    {ret.rejectionReason && (
                      <p className="mt-2 text-sm text-red-600 bg-red-50 px-3 py-1.5 rounded-lg">
                        <span className="font-medium">Red Nedeni:</span> {ret.rejectionReason}
                      </p>
                    )}
                  </div>
                  <p className="text-xs text-gray-400 shrink-0">
                    {new Date(ret.createdAt).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', year: 'numeric' })}
                  </p>
                </div>
              </div>
            )
          })}
        </div>
      )}
    </div>
  )
}
