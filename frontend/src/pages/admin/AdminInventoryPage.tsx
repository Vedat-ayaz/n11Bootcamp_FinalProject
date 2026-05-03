import { useQuery } from '@tanstack/react-query'
import { inventoryApi } from '@/api/inventory'
import { useState } from 'react'
import { formatDate } from '@/lib/utils'
import { ArrowDown, ArrowLeftRight, ArrowUp, AlertCircle } from 'lucide-react'
import ProductStockDetailModal from '@/components/product/ProductStockDetailModal'

const TX_LABELS: Record<string, string> = {
  STOCK_IN: 'Stok Girişi',
  STOCK_OUT: 'Stok Çıkışı',
  RESERVATION: 'Rezervasyon',
  RESERVATION_RELEASE: 'Rezervasyon İptal',
  SALE: 'Satış',
  RETURN: 'İade',
  ADJUSTMENT: 'Düzeltme',
  ADMIN_ADJUSTMENT: 'Admin Düzeltmesi',
}

const POSITIVE_TYPES = new Set(['STOCK_IN', 'RETURN', 'RESERVATION_RELEASE'])
const NEGATIVE_TYPES = new Set(['STOCK_OUT', 'RESERVATION', 'SALE'])

function movementTone(type: string, quantity: number) {
  if (POSITIVE_TYPES.has(type)) return 'positive'
  if (NEGATIVE_TYPES.has(type)) return 'negative'
  if (quantity > 0) return 'positive'
  if (quantity < 0) return 'negative'
  return 'neutral'
}

export default function AdminInventoryPage() {
  const [page, setPage] = useState(0)
  const [selectedProduct, setSelectedProduct] = useState<{ id: number, name: string } | null>(null)

  const { data, isLoading, isError } = useQuery({
    queryKey: ['admin-inventory', page],
    queryFn: () => inventoryApi.adminList(page, 20),
  })

  const items      = data?.data.content ?? []
  const totalPages = data?.data.totalPages ?? 1

  if (isError) {
    return (
      <div className="p-6 flex items-center gap-3 text-red-600 bg-red-50 rounded-xl border border-red-100 mt-6 mx-6">
        <AlertCircle className="h-5 w-5 shrink-0" />
        <div>
          <p className="font-semibold">Stok verileri yüklenemedi</p>
          <p className="text-sm text-red-500">Inventory servisinin çalıştığından emin olun.</p>
        </div>
      </div>
    )
  }

  return (
    <div className="p-6 space-y-5">
      <h1 className="text-2xl font-bold text-gray-900">Stok Hareketleri</h1>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <div className="p-8 text-center text-sm text-gray-400">Yükleniyor...</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th className="px-4 py-3 text-left">Ürün</th>
                <th className="px-4 py-3 text-left">İşlem Tipi</th>
                <th className="px-4 py-3 text-right">Miktar</th>
                <th className="px-4 py-3 text-left">Referans</th>
                <th className="px-4 py-3 text-left">Not</th>
                <th className="px-4 py-3 text-left">Tarih</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {items.map(item => {
                const transactionType = item.type ?? item.transactionType
                const tone = movementTone(transactionType, item.quantity)
                const isPositive = tone === 'positive'
                const isNegative = tone === 'negative'
                const productLabel = item.productName || (item.productId > 0 ? `Ürün #${item.productId}` : 'Ürün ilişkisi yok')
                const productMeta = item.sku || (item.productId > 0 ? `ID: ${item.productId}` : 'Genel stok hareketi')
                const note = item.reason ?? item.note
                return (
                  <tr key={item.id} className="hover:bg-gray-50/50">
                    <td className="px-4 py-3">
                      <button 
                        onClick={() => {
                          if (item.productId > 0) {
                            setSelectedProduct({ id: item.productId, name: productLabel })
                          }
                        }}
                        disabled={item.productId <= 0}
                        className={`text-left font-medium line-clamp-1 ${item.productId > 0 ? 'text-vedat-primary hover:underline cursor-pointer' : 'text-gray-900'}`}
                      >
                        {productLabel}
                      </button>
                      <p className="text-xs text-gray-400 font-mono mt-0.5">{productMeta}</p>
                    </td>
                    <td className="px-4 py-3">
                      <span className={`inline-flex items-center gap-1 text-xs px-2 py-0.5 rounded-full font-medium ${
                        isPositive ? 'bg-green-100 text-green-700' : isNegative ? 'bg-red-100 text-red-700' : 'bg-gray-100 text-gray-600'
                      }`}>
                        {isPositive ? <ArrowUp className="h-3 w-3" /> : isNegative ? <ArrowDown className="h-3 w-3" /> : <ArrowLeftRight className="h-3 w-3" />}
                        {TX_LABELS[transactionType] ?? transactionType}
                      </span>
                    </td>
                    <td className={`px-4 py-3 text-right font-semibold ${
                      isPositive ? 'text-green-600' : isNegative ? 'text-red-600' : 'text-gray-500'
                    }`}>
                      {item.quantity > 0 ? '+' : ''}{item.quantity}
                    </td>
                    <td className="px-4 py-3 text-xs text-gray-500">
                      {item.referenceType && item.referenceId ? `${item.referenceType} #${item.referenceId}` : '—'}
                    </td>
                    <td className="px-4 py-3 text-xs text-gray-600">{note ?? '—'}</td>
                    <td className="px-4 py-3 text-xs text-gray-400">{formatDate(item.createdAt)}</td>
                  </tr>
                )
              })}
              {items.length === 0 && (
                <tr><td colSpan={6} className="text-center text-gray-400 py-10">Stok hareketi bulunamadı</td></tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {totalPages > 1 && (
        <div className="flex justify-center gap-1 mt-4">
          {Array.from({ length: totalPages }, (_, i) => (
            <button key={i} onClick={() => setPage(i)}
              className={`px-3 py-1 rounded text-sm ${i === page ? 'bg-vedat-primary text-white' : 'bg-white border text-gray-600 hover:bg-gray-50'}`}>
              {i + 1}
            </button>
          ))}
        </div>
      )}

      {selectedProduct && (
        <ProductStockDetailModal
          productId={selectedProduct.id}
          productName={selectedProduct.name}
          onClose={() => setSelectedProduct(null)}
        />
      )}
    </div>
  )
}
