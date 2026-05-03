import { useState, useEffect } from 'react'
import { RotateCcw, CheckCircle2, XCircle, Clock, Truck, Package } from 'lucide-react'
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

const FILTER_TABS: Array<{ key: ReturnStatus | 'ALL'; label: string }> = [
  { key: 'ALL', label: 'Tümü' },
  { key: 'REQUESTED', label: 'Bekleyen' },
  { key: 'APPROVED', label: 'Onaylanan' },
  { key: 'PRODUCT_RECEIVED', label: 'Ürün Alındı' },
  { key: 'COMPLETED', label: 'Tamamlanan' },
  { key: 'REJECTED', label: 'Reddedilen' },
]

function RejectModal({ onClose, onReject }: { returnId: number; onClose: () => void; onReject: (reason: string) => void }) {
  const [reason, setReason] = useState('')
  return (
    <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50 p-4">
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6">
        <h3 className="font-semibold text-gray-900 mb-4">İade Talebini Reddet</h3>
        <textarea value={reason} onChange={e => setReason(e.target.value)}
          placeholder="Red nedeni girin..." rows={3}
          className="w-full border border-gray-300 rounded-xl px-3 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-red-500 resize-none mb-4" />
        <div className="flex gap-3">
          <button onClick={onClose} className="flex-1 py-2.5 border border-gray-300 rounded-xl text-sm font-medium hover:bg-gray-50">İptal</button>
          <button onClick={() => { if (reason.trim()) onReject(reason); else toast.error('Red nedeni girin') }}
            className="flex-1 py-2.5 bg-red-500 text-white rounded-xl text-sm font-medium hover:bg-red-600">Reddet</button>
        </div>
      </div>
    </div>
  )
}

export default function AdminReturnsPage() {
  const [returns, setReturns] = useState<ReturnResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [filter, setFilter] = useState<ReturnStatus | 'ALL'>('ALL')
  const [rejectTarget, setRejectTarget] = useState<number | null>(null)
  const [actionLoading, setActionLoading] = useState<number | null>(null)

  const load = async () => {
    setLoading(true)
    try {
      const res = await returnsApi.adminList()
      setReturns(res.data ?? [])
    } catch {
      toast.error('İade talepleri yüklenemedi')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => { load() }, [])

  const handleApprove = async (id: number) => {
    setActionLoading(id)
    try {
      await returnsApi.adminApprove(id)
      toast.success('İade talebi onaylandı')
      await load()
    } catch (err: any) {
      toast.error(err?.response?.data?.message ?? 'İşlem başarısız')
    } finally {
      setActionLoading(null)
    }
  }

  const handleReject = async (id: number, reason: string) => {
    setActionLoading(id)
    setRejectTarget(null)
    try {
      await returnsApi.adminReject(id, reason)
      toast.success('İade talebi reddedildi')
      await load()
    } catch (err: any) {
      toast.error(err?.response?.data?.message ?? 'İşlem başarısız')
    } finally {
      setActionLoading(null)
    }
  }

  const filtered = filter === 'ALL' ? returns : returns.filter(r => r.status === filter)
  const counts: Record<string, number> = {}
  returns.forEach(r => { counts[r.status] = (counts[r.status] ?? 0) + 1 })

  return (
    <div className="p-6 max-w-6xl mx-auto">
      <div className="flex items-center gap-3 mb-6">
        <div className="w-10 h-10 bg-orange-100 rounded-xl flex items-center justify-center">
          <RotateCcw className="w-5 h-5 text-orange-600" />
        </div>
        <div>
          <h1 className="text-xl font-bold text-slate-900">İade Talepleri</h1>
          <p className="text-sm text-slate-500">Tüm satıcılara ait müşteri iade talepleri</p>
        </div>
      </div>

      {/* Stats */}
      <div className="grid grid-cols-2 sm:grid-cols-5 gap-3 mb-6">
        {[
          { label: 'Toplam', value: returns.length },
          { label: 'Bekleyen', value: counts['REQUESTED'] ?? 0 },
          { label: 'Onaylanan', value: counts['APPROVED'] ?? 0 },
          { label: 'Tamamlanan', value: counts['COMPLETED'] ?? 0 },
          { label: 'Reddedilen', value: counts['REJECTED'] ?? 0 },
        ].map(s => (
          <div key={s.label} className="bg-white border border-gray-200 rounded-xl p-4 text-center">
            <p className="text-2xl font-bold text-slate-900">{s.value}</p>
            <p className="text-xs text-slate-500 mt-1">{s.label}</p>
          </div>
        ))}
      </div>

      {/* Tabs */}
      <div className="flex gap-2 flex-wrap mb-5">
        {FILTER_TABS.map(tab => (
          <button key={tab.key} onClick={() => setFilter(tab.key)}
            className={`px-4 py-1.5 rounded-full text-sm font-medium transition-colors ${
              filter === tab.key ? 'bg-slate-800 text-white' : 'bg-white border border-gray-200 text-slate-600 hover:bg-gray-50'
            }`}>
            {tab.label} {tab.key !== 'ALL' && counts[tab.key] ? `(${counts[tab.key]})` : tab.key === 'ALL' ? `(${returns.length})` : ''}
          </button>
        ))}
      </div>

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
                <div className="flex flex-col sm:flex-row sm:items-start gap-4">
                  <div className="flex-1">
                    <div className="flex items-center gap-2 flex-wrap mb-1">
                      <span className="font-semibold text-slate-900">{ret.productName}</span>
                      <span className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-xs font-medium ${meta.color}`}>
                        {meta.icon}{meta.label}
                      </span>
                    </div>
                    <p className="text-sm text-slate-500 mb-2">
                      Sipariş #{ret.orderNumber} · {ret.quantity} adet ·{' '}
                      {new Date(ret.createdAt).toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })}
                    </p>
                    <div className="text-sm text-slate-700 space-y-1">
                      <p><span className="font-medium">Neden:</span> {ret.reason}</p>
                      {ret.description && <p><span className="font-medium">Açıklama:</span> {ret.description}</p>}
                      {ret.returnCargoCode && (
                        <p className="text-blue-700 bg-blue-50 px-3 py-1.5 rounded-lg inline-block">
                          Kargo Kodu: <span className="font-mono font-bold">{ret.returnCargoCode}</span>
                        </p>
                      )}
                      {ret.rejectionReason && (
                        <p className="text-red-600 bg-red-50 px-3 py-1.5 rounded-lg">Red: {ret.rejectionReason}</p>
                      )}
                    </div>
                  </div>

                  {ret.status === 'REQUESTED' && (
                    <div className="flex gap-2 shrink-0">
                      <button
                        onClick={() => handleApprove(ret.id)}
                        disabled={actionLoading === ret.id}
                        className="flex items-center gap-1.5 px-4 py-2 bg-green-500 text-white rounded-xl text-sm font-medium hover:bg-green-600 transition-colors disabled:opacity-50"
                      >
                        <CheckCircle2 className="w-4 h-4" />
                        {actionLoading === ret.id ? '...' : 'Onayla'}
                      </button>
                      <button
                        onClick={() => setRejectTarget(ret.id)}
                        disabled={actionLoading === ret.id}
                        className="flex items-center gap-1.5 px-4 py-2 bg-red-500 text-white rounded-xl text-sm font-medium hover:bg-red-600 transition-colors disabled:opacity-50"
                      >
                        <XCircle className="w-4 h-4" /> Reddet
                      </button>
                    </div>
                  )}
                </div>
              </div>
            )
          })}
        </div>
      )}

      {rejectTarget !== null && (
        <RejectModal
          returnId={rejectTarget}
          onClose={() => setRejectTarget(null)}
          onReject={reason => handleReject(rejectTarget, reason)}
        />
      )}
    </div>
  )
}
