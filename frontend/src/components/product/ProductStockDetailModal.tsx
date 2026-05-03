import { useQuery } from '@tanstack/react-query'
import { inventoryApi } from '@/api/inventory'
import { productsApi } from '@/api/products'
import { X, Package, ArrowUpRight, TrendingUp } from 'lucide-react'
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts'
import { formatDate } from '@/lib/utils'

interface ProductStockDetailModalProps {
  productId: number
  productName: string
  onClose: () => void
}

export default function ProductStockDetailModal({ productId, productName, onClose }: ProductStockDetailModalProps) {
  const { data: productData, isLoading: productLoading } = useQuery({
    queryKey: ['product-detail', String(productId)],
    queryFn: () => productsApi.detail(productId),
  })

  const { data: txData, isLoading: txLoading } = useQuery({
    queryKey: ['inventory-tx', productId],
    queryFn: () => inventoryApi.transactionsByProduct(productId, 0, 30),
  })

  const product = productData?.data
  const transactions = txData?.data.content || []

  // Recharts için veriyi hazırla: işlemi tersine (eskiden yeniye) çeviriyoruz
  const chartData = [...transactions].reverse().map(tx => ({
    date: formatDate(tx.createdAt).split(' ')[0],
    shortDate: new Date(tx.createdAt).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short' }),
    type: tx.type || tx.transactionType,
    quantity: tx.quantity,
    note: tx.reason || tx.note || '-',
  }))

  const isLoading = productLoading || txLoading

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm p-4">
      <div className="bg-white rounded-2xl shadow-xl w-full max-w-4xl max-h-[90vh] overflow-y-auto">
        <div className="sticky top-0 z-10 bg-white px-6 py-4 border-b border-gray-100 flex justify-between items-center">
          <div>
            <h2 className="text-lg font-bold text-gray-900 line-clamp-1">{productName}</h2>
            <p className="text-xs text-gray-500">Stok Hareketleri ve Detay</p>
          </div>
          <button onClick={onClose} className="p-2 text-gray-400 hover:text-gray-700 hover:bg-gray-100 rounded-full transition-colors">
            <X className="h-5 w-5" />
          </button>
        </div>

        <div className="p-6">
          {isLoading ? (
            <div className="flex flex-col items-center justify-center py-12 text-gray-400">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-vedat-primary mb-4"></div>
              <p>Stok verileri yükleniyor...</p>
            </div>
          ) : (
            <div className="space-y-8">
              {/* Stok Özet Kartları */}
              {product && (
                <div className="grid grid-cols-3 gap-4">
                  <div className="bg-blue-50 border border-blue-100 rounded-xl p-4 flex items-center gap-4">
                    <div className="bg-blue-100 text-blue-600 p-2.5 rounded-lg"><Package className="h-5 w-5" /></div>
                    <div>
                      <p className="text-xs text-blue-600 font-semibold uppercase">Toplam Stok</p>
                      <p className="text-2xl font-bold text-gray-900">{product.stockQuantity}</p>
                    </div>
                  </div>
                  <div className="bg-amber-50 border border-amber-100 rounded-xl p-4 flex items-center gap-4">
                    <div className="bg-amber-100 text-amber-600 p-2.5 rounded-lg"><ArrowUpRight className="h-5 w-5" /></div>
                    <div>
                      <p className="text-xs text-amber-600 font-semibold uppercase">Rezerve (Bekleyen)</p>
                      <p className="text-2xl font-bold text-gray-900">{product.reservedStock}</p>
                    </div>
                  </div>
                  <div className="bg-emerald-50 border border-emerald-100 rounded-xl p-4 flex items-center gap-4">
                    <div className="bg-emerald-100 text-emerald-600 p-2.5 rounded-lg"><TrendingUp className="h-5 w-5" /></div>
                    <div>
                      <p className="text-xs text-emerald-600 font-semibold uppercase">Satılabilir Stok</p>
                      <p className="text-2xl font-bold text-gray-900">{product.satilabilirStok}</p>
                    </div>
                  </div>
                </div>
              )}

              {/* Grafik */}
              <div className="bg-white border border-gray-100 rounded-xl p-5 shadow-sm">
                <h3 className="text-sm font-bold text-gray-900 mb-4">Son 30 İşlem (Miktar Değişimi)</h3>
                {chartData.length > 0 ? (
                  <div className="h-64 w-full">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={chartData} margin={{ top: 5, right: 5, left: -20, bottom: 5 }}>
                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                        <XAxis dataKey="shortDate" tick={{fontSize: 10, fill: '#94a3b8'}} tickLine={false} axisLine={false} />
                        <YAxis tick={{fontSize: 10, fill: '#94a3b8'}} tickLine={false} axisLine={false} />
                        <Tooltip 
                          formatter={(val: any, _name: any, props: any) => [val, props.payload.type]}
                          labelFormatter={(label, payload) => payload.length > 0 ? payload[0].payload.date : label}
                          contentStyle={{borderRadius: '8px', border: 'none', boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)', fontSize: '12px'}}
                        />
                        <Bar dataKey="quantity" radius={[4, 4, 0, 0]} maxBarSize={40}>
                          {chartData.map((entry, index) => (
                            <Cell key={`cell-${index}`} fill={entry.quantity > 0 ? '#10b981' : '#ef4444'} />
                          ))}
                        </Bar>
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                ) : (
                  <div className="h-64 flex items-center justify-center text-sm text-gray-400 bg-gray-50 rounded-lg">
                    Bu ürün için işlem geçmişi bulunamadı.
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
