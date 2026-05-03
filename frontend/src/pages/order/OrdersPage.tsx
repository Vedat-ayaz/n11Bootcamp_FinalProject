import { useQuery } from '@tanstack/react-query'
import { ordersApi } from '@/api/orders'
import { Link } from 'react-router-dom'
import { formatCurrency, formatDate, orderStatusColor, orderStatusLabel } from '@/lib/utils'
import { Package, ChevronRight } from 'lucide-react'
import { useState } from 'react'

export default function OrdersPage() {
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['orders', page],
    queryFn: () => ordersApi.list(page),
  })

  const paged = data?.data

  return (
    <div className="max-w-3xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Siparişlerim</h1>

      {isLoading ? (
        <div className="space-y-3">
          {[1,2,3].map(i => <div key={i} className="card animate-pulse h-24" />)}
        </div>
      ) : !paged || paged.content.length === 0 ? (
        <div className="text-center py-16 text-gray-400">
          <Package className="h-16 w-16 mx-auto mb-4 opacity-30" />
          <p className="text-lg">Henüz siparişiniz yok</p>
          <Link to="/products" className="btn-primary inline-block mt-4">Alışverişe Başla</Link>
        </div>
      ) : (
        <div className="space-y-3">
          {paged.content.map(order => (
            <Link
              key={order.id}
              to={`/orders/${order.id}`}
              className="card hover:shadow-md transition-shadow flex items-center gap-4"
            >
              <div className="w-12 h-12 bg-orange-50 rounded-xl flex items-center justify-center shrink-0">
                <Package className="h-6 w-6 text-vedat-primary" />
              </div>
              <div className="flex-1 min-w-0">
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <p className="font-semibold text-gray-900 text-sm">{order.orderNumber}</p>
                    <p className="text-xs text-gray-500 mt-0.5">{formatDate(order.createdAt)}</p>
                  </div>
                  <span className={orderStatusColor(order.status)}>{orderStatusLabel(order.status)}</span>
                </div>
                <div className="flex items-center justify-between mt-2">
                  <p className="text-xs text-gray-500">{order.items.length} ürün</p>
                  <p className="font-bold text-vedat-primary">{formatCurrency(order.totalAmount)}</p>
                </div>
              </div>
              <ChevronRight className="h-4 w-4 text-gray-400 shrink-0" />
            </Link>
          ))}

          {paged.totalPages > 1 && (
            <div className="flex justify-center gap-2 pt-4">
              <button disabled={page === 0} onClick={() => setPage(p => p - 1)} className="btn-secondary text-sm px-4 disabled:opacity-40">Önceki</button>
              <span className="px-4 py-2 text-sm text-gray-600">{page + 1} / {paged.totalPages}</span>
              <button disabled={paged.last} onClick={() => setPage(p => p + 1)} className="btn-secondary text-sm px-4 disabled:opacity-40">Sonraki</button>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
