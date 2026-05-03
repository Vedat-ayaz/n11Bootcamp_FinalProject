import { useQuery } from '@tanstack/react-query'
import { useParams, Link } from 'react-router-dom'
import { sellerApi } from '@/api/seller.api'
import { productsApi } from '@/api/products'
import { analyticsApi } from '@/api/analytics'
import { 
  Store, Mail, Phone, Calendar, ArrowLeft, 
  Package, ShoppingBag, TrendingUp, BarChart3,
  AlertCircle, User, CreditCard, ShoppingCart
} from 'lucide-react'
import { format } from 'date-fns'
import { tr } from 'date-fns/locale'

export default function AdminSellerDetailPage() {
  const { id } = useParams<{ id: string }>()
  const sellerId = Number(id)
  const isSellerIdValid = Number.isFinite(sellerId) && sellerId > 0

  const { data: sellerRes, isLoading: sellerLoading } = useQuery({
    queryKey: ['admin-seller', sellerId],
    queryFn: () => sellerApi.adminGetById(sellerId),
    enabled: isSellerIdValid,
  })

  const seller = sellerRes?.data
  const sellerUserId = seller?.userId ?? null

  const { data: productsRes, isLoading: productsLoading } = useQuery({
    queryKey: ['admin-seller-products', sellerUserId],
    queryFn: () => productsApi.adminList({ sellerId: sellerUserId!, size: 50 }),
    enabled: sellerUserId !== null,
  })

  const { data: statsRes, isLoading: statsLoading, isError: statsError } = useQuery({
    queryKey: ['admin-seller-stats', sellerUserId],
    queryFn: () => analyticsApi.getSellerAnalytics(sellerUserId!),
    retry: 1,
    enabled: sellerUserId !== null,
    throwOnError: false,
  })

  const products = productsRes?.data?.content || []
  const stats = statsRes?.data

  const getStatusColor = (status?: string) => {
    switch (status) {
      case 'ACTIVE': return 'bg-emerald-100 text-emerald-700 border-emerald-200'
      case 'PENDING_APPROVAL': return 'bg-amber-100 text-amber-700 border-amber-200'
      case 'REJECTED': return 'bg-red-100 text-red-700 border-red-200'
      default: return 'bg-slate-100 text-slate-700 border-slate-200'
    }
  }

  if (sellerLoading) {
    return (
      <div className="p-12 text-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-vedat-primary mx-auto mb-4"></div>
        <p className="text-slate-500 font-medium">Satıcı verileri hazırlanıyor...</p>
      </div>
    )
  }

  if (!seller) {
    return (
      <div className="p-12 text-center max-w-md mx-auto">
        <div className="w-20 h-20 bg-red-50 rounded-full flex items-center justify-center mx-auto mb-6 text-red-500">
          <AlertCircle className="w-10 h-10" />
        </div>
        <h2 className="text-2xl font-bold text-slate-900 mb-2">Satıcı Bulunamadı</h2>
        <p className="text-slate-500 mb-8">Aradığınız satıcı profili silinmiş olabilir veya yanlış bir bağlantı takip ettiniz.</p>
        <Link 
          to="/admin/sellers" 
          className="inline-flex items-center gap-2 px-6 py-3 bg-vedat-primary text-white rounded-xl font-bold hover:opacity-90 transition-opacity"
        >
          <ArrowLeft className="w-4 h-4" /> Listeye Geri Dön
        </Link>
      </div>
    )
  }

  return (
    <div className="p-6 space-y-8 max-w-[1400px] mx-auto animate-in fade-in slide-in-from-bottom-4 duration-500">
      {/* Header & Actions */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
        <div className="flex items-start gap-4">
          <Link 
            to="/admin/sellers" 
            className="mt-1 w-10 h-10 rounded-full bg-white shadow-sm border border-slate-200 flex items-center justify-center text-slate-600 hover:bg-slate-50 transition-colors"
          >
            <ArrowLeft className="w-5 h-5" />
          </Link>
          <div>
            <div className="flex items-center gap-3 mb-1">
              <h1 className="text-3xl font-bold text-slate-900">{seller.storeName}</h1>
              <span className={`px-3 py-1 rounded-full text-xs font-bold border ${getStatusColor(seller.status)}`}>
                {seller.status === 'ACTIVE' ? 'AKTİF MAĞAZA' : seller.status}
              </span>
            </div>
            <p className="text-slate-500 flex items-center gap-2 font-medium">
              <Store className="w-4 h-4 text-vedat-primary" />
              {seller.storeSlug} • ID: {seller.id} • User ID: {seller.userId}
            </p>
          </div>
        </div>
      </div>

      {/* Analytics Summary */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {statsLoading ? (
          Array(4).fill(0).map((_, i) => (
            <div key={i} className="h-32 bg-white rounded-3xl border border-slate-100 animate-pulse" />
          ))
        ) : statsError ? (
          <div className="col-span-full bg-amber-50 border border-amber-200 p-6 rounded-3xl flex items-center gap-4 text-amber-800 shadow-sm">
            <AlertCircle className="w-6 h-6 shrink-0" />
            <div>
              <p className="font-bold">İstatistikler Yüklenemedi</p>
              <p className="text-sm opacity-90">Analiz servisine şu an ulaşılamıyor, ancak mağaza bilgilerini yönetmeye devam edebilirsiniz.</p>
            </div>
          </div>
        ) : (
          <>
            <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                <div className="p-3 bg-blue-50 rounded-2xl text-blue-600 group-hover:scale-110 transition-transform">
                  <TrendingUp className="w-6 h-6" />
                </div>
              </div>
              <p className="text-sm font-semibold text-slate-400 mb-1">Toplam Ciro</p>
              <h3 className="text-2xl font-black text-slate-900">
                {stats?.totalRevenue !== undefined ? stats.totalRevenue.toLocaleString('tr-TR') : '0'} ₺
              </h3>
            </div>

            <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                <div className="p-3 bg-emerald-50 rounded-2xl text-emerald-600 group-hover:scale-110 transition-transform">
                  <ShoppingCart className="w-6 h-6" />
                </div>
              </div>
              <p className="text-sm font-semibold text-slate-400 mb-1">Toplam Sipariş</p>
              <h3 className="text-2xl font-black text-slate-900">{stats?.totalOrders || 0}</h3>
            </div>

            <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                <div className="p-3 bg-purple-50 rounded-2xl text-purple-600 group-hover:scale-110 transition-transform">
                  <Package className="w-6 h-6" />
                </div>
              </div>
              <p className="text-sm font-semibold text-slate-400 mb-1">Satılan Ürün</p>
              <h3 className="text-2xl font-black text-slate-900">{stats?.totalItemsSold || 0}</h3>
            </div>

            <div className="bg-white p-6 rounded-3xl border border-slate-100 shadow-sm hover:shadow-xl transition-all group">
              <div className="flex items-center justify-between mb-4">
                <div className="p-3 bg-rose-50 rounded-2xl text-rose-600 group-hover:scale-110 transition-transform">
                  <BarChart3 className="w-6 h-6" />
                </div>
              </div>
              <p className="text-sm font-semibold text-slate-400 mb-1">Ort. Sipariş Tutarı</p>
              <h3 className="text-2xl font-black text-slate-900">
                {stats?.averageOrderValue !== undefined ? stats.averageOrderValue.toLocaleString('tr-TR') : '0'} ₺
              </h3>
            </div>
          </>
        )}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Profile Details */}
        <div className="lg:col-span-1 space-y-8">
          <div className="bg-white rounded-[2rem] border border-slate-100 shadow-sm overflow-hidden">
            <div className="p-8 border-b border-slate-50 bg-slate-50/30">
              <h2 className="font-bold text-slate-900 flex items-center gap-3">
                <User className="w-5 h-5 text-vedat-primary" />
                Mağaza Bilgileri
              </h2>
            </div>
            <div className="p-8 space-y-6">
              <div className="flex items-start gap-4">
                <div className="p-2 bg-slate-50 rounded-xl text-slate-400">
                  <Mail className="w-5 h-5" />
                </div>
                <div>
                  <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-1">İletişim E-posta</p>
                  <p className="text-slate-800 font-semibold">{seller.contactEmail}</p>
                </div>
              </div>
              <div className="flex items-start gap-4">
                <div className="p-2 bg-slate-50 rounded-xl text-slate-400">
                  <Phone className="w-5 h-5" />
                </div>
                <div>
                  <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-1">Telefon</p>
                  <p className="text-slate-800 font-semibold">{seller.contactPhone || '-'}</p>
                </div>
              </div>
              <div className="flex items-start gap-4">
                <div className="p-2 bg-slate-50 rounded-xl text-slate-400">
                  <Calendar className="w-5 h-5" />
                </div>
                <div>
                  <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-1">Onay Tarihi</p>
                  <p className="text-slate-800 font-semibold">
                    {seller.approvedAt ? format(new Date(seller.approvedAt), 'dd MMMM yyyy', { locale: tr }) : 'Bekliyor'}
                  </p>
                </div>
              </div>
              <div className="pt-6 border-t border-slate-50">
                <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-3">Mağaza Açıklaması</p>
                <p className="text-sm text-slate-600 leading-relaxed italic">
                  "{seller.description || 'Açıklama bulunmuyor.'}"
                </p>
              </div>
            </div>
          </div>

          <div className="bg-white rounded-[2rem] border border-slate-100 shadow-sm overflow-hidden">
            <div className="p-8 border-b border-slate-50 bg-slate-50/30">
              <h2 className="font-bold text-slate-900 flex items-center gap-3">
                <CreditCard className="w-5 h-5 text-emerald-500" />
                Finansal Kayıtlar
              </h2>
            </div>
            <div className="p-8 space-y-6">
              <div className="flex justify-between items-center">
                <span className="text-slate-500 font-medium">Komisyon Oranı</span>
                <span className="px-3 py-1 bg-blue-50 text-blue-700 rounded-lg font-black">%{seller.commissionRate}</span>
              </div>
              <div className="flex justify-between items-center">
                <span className="text-slate-500 font-medium">Vergi Numarası</span>
                <span className="font-mono font-bold text-slate-900">{seller.taxNumber || 'Bireysel'}</span>
              </div>
              <div className="pt-4 border-t border-slate-50">
                <p className="text-slate-400 text-xs font-bold uppercase tracking-wider mb-2">IBAN ADRESİ</p>
                <p className="text-sm font-mono text-slate-900 bg-slate-50 p-3 rounded-xl break-all">
                  {seller.iban || 'Tanımlanmamış'}
                </p>
              </div>
            </div>
          </div>
        </div>

        {/* Product List */}
        <div className="lg:col-span-2">
          <div className="bg-white rounded-[2rem] border border-slate-100 shadow-sm overflow-hidden">
            <div className="p-8 border-b border-slate-50 flex items-center justify-between bg-slate-50/10">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-vedat-primary/10 rounded-xl text-vedat-primary">
                  <Package className="w-5 h-5" />
                </div>
                <h2 className="font-bold text-slate-900 text-lg">Envanter Durumu</h2>
              </div>
              <span className="text-xs font-black text-white bg-slate-900 px-3 py-1.5 rounded-full">
                {products.length} ÜRÜN
              </span>
            </div>
            <div className="overflow-x-auto">
              <table className="w-full text-sm text-left">
                <thead className="bg-slate-50/50 text-slate-400 text-[10px] uppercase tracking-widest">
                  <tr>
                    <th className="px-8 py-5 font-black">Ürün Detayı</th>
                    <th className="px-8 py-5 font-black">Birim Fiyat</th>
                    <th className="px-8 py-5 font-black">Stok</th>
                    <th className="px-8 py-5 font-black">Durum</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-slate-50">
                  {productsLoading ? (
                    <tr>
                      <td colSpan={4} className="px-8 py-20 text-center">
                        <div className="flex flex-col items-center gap-2">
                          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-slate-300"></div>
                          <span className="text-slate-400 font-medium italic">Ürünler listeleniyor...</span>
                        </div>
                      </td>
                    </tr>
                  ) : products.length === 0 ? (
                    <tr>
                      <td colSpan={4} className="px-8 py-20 text-center">
                        <div className="flex flex-col items-center gap-4 text-slate-300">
                          <ShoppingBag className="w-12 h-12 opacity-20" />
                          <p className="font-medium">Bu mağazaya ait ürün bulunamadı.</p>
                        </div>
                      </td>
                    </tr>
                  ) : (
                    products.map((p: any) => (
                      <tr key={p.id} className="hover:bg-slate-50/50 transition-colors group">
                        <td className="px-8 py-6">
                          <div className="flex items-center gap-4">
                            <div className="relative">
                              <img 
                                src={p.mainImageUrl || 'https://via.placeholder.com/150'} 
                                className="w-12 h-12 rounded-2xl object-cover bg-slate-50 border border-slate-100 group-hover:scale-110 transition-transform" 
                                alt={p.name} 
                              />
                            </div>
                            <div className="min-w-0">
                              <p className="font-bold text-slate-900 truncate group-hover:text-vedat-primary transition-colors">{p.name}</p>
                              <p className="text-[10px] text-slate-400 font-black tracking-wider uppercase">{p.brand || 'No Brand'}</p>
                            </div>
                          </div>
                        </td>
                        <td className="px-8 py-6">
                          <span className="font-black text-slate-900">{p.price?.toLocaleString('tr-TR')} ₺</span>
                        </td>
                        <td className="px-8 py-6">
                          <div className="flex flex-col gap-1.5">
                            <div className="flex items-center justify-between w-24">
                              <span className="text-[10px] font-black text-slate-400 uppercase">Stok</span>
                              <span className="font-bold text-slate-900">{p.stockQuantity}</span>
                            </div>
                            <div className="w-24 h-1.5 bg-slate-100 rounded-full overflow-hidden">
                              <div 
                                className={`h-full rounded-full transition-all duration-1000 ${
                                  p.stockQuantity > 50 ? 'bg-emerald-500' : 
                                  p.stockQuantity > 10 ? 'bg-amber-500' : 'bg-rose-500'
                                }`}
                                style={{ width: `${Math.min(100, p.stockQuantity)}%` }}
                              />
                            </div>
                          </div>
                        </td>
                        <td className="px-8 py-6 text-right">
                          <span className={`px-3 py-1 rounded-lg text-[10px] font-black tracking-widest ${
                            p.active ? 'bg-emerald-50 text-emerald-600' : 'bg-slate-100 text-slate-500'
                          }`}>
                            {p.active ? 'SATIŞTA' : 'PASİF'}
                          </span>
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
