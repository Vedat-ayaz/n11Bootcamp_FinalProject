/**
 * Vedat: Satıcı Dashboard Sayfası.
 * Gerçek satış verileri ile grafik paneli.
 */
import { useEffect, useState } from 'react'
import { sellerApi, SellerProfile } from '@/api/seller.api'
import { analyticsApi } from '@/api/analytics'
import { Store, TrendingUp, Package, AlertCircle, ShoppingBag, DollarSign, BarChart2, RefreshCw } from 'lucide-react'
import { Link } from 'react-router-dom'
import {
  AreaChart,
  Area,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from 'recharts'
import type { SalesByDay, TopProduct, AnalyticsSummary } from '@/types'
import { formatCurrency } from '@/lib/utils'

export default function SellerDashboardPage() {
  const [profile, setProfile] = useState<SellerProfile | null>(null)
  const [profileError, setProfileError] = useState(false)
  const [productCount, setProductCount] = useState(0)
  const [salesByDay, setSalesByDay] = useState<SalesByDay[]>([])
  const [topProducts, setTopProducts] = useState<TopProduct[]>([])
  const [summary, setSummary] = useState<AnalyticsSummary | null>(null)
  const [loading, setLoading] = useState(true)
  const [analyticsLoading, setAnalyticsLoading] = useState(true)
  const [selectedDays, setSelectedDays] = useState(30)

  const loadProfile = async () => {
    setLoading(true)
    setProfileError(false)
    try {
      const res = await sellerApi.getMyProfile()
      setProfile(res.data ?? null)
    } catch {
      setProfileError(true)
    } finally {
      setLoading(false)
    }
    sellerApi.getMyProducts({ size: 1 })
      .then(res => setProductCount(res.data?.totalElements || 0))
      .catch(() => {})
  }

  useEffect(() => { loadProfile() }, [])

  useEffect(() => {
    if (!profile || profile.status !== 'ACTIVE') return

    setAnalyticsLoading(true)
    Promise.all([
      analyticsApi.getSellerSalesByDay(selectedDays).then(res => setSalesByDay(res.data || [])),
      analyticsApi.getSellerTopProducts(5).then(res => setTopProducts(res.data || [])),
      analyticsApi.getSellerSummary().then(res => setSummary(res.data || null)),
    ])
      .catch(err => console.error('Analytics error:', err))
      .finally(() => setAnalyticsLoading(false))
  }, [profile, selectedDays])

  if (loading) return <div className="p-8 text-center">Yükleniyor...</div>

  if (profileError) {
    return (
      <div className="p-8">
        <div className="bg-white p-8 rounded-2xl shadow-sm text-center max-w-lg mx-auto mt-12">
          <AlertCircle className="w-16 h-16 text-red-300 mx-auto mb-4" />
          <h2 className="text-2xl font-semibold text-slate-800 mb-2">Mağaza Bilgileri Yüklenemedi</h2>
          <p className="text-slate-500 mb-6">Sunucuya bağlanırken bir sorun oluştu. Lütfen tekrar deneyin.</p>
          <button
            onClick={loadProfile}
            className="bg-blue-600 text-white px-6 py-3 rounded-xl font-medium hover:bg-blue-700 transition-colors"
          >
            Yeniden Dene
          </button>
        </div>
      </div>
    )
  }

  if (!profile) {
    return (
      <div className="p-8">
        <div className="bg-white p-8 rounded-2xl shadow-sm text-center max-w-lg mx-auto mt-12">
          <Store className="w-16 h-16 text-slate-300 mx-auto mb-4" />
          <h2 className="text-2xl font-semibold text-slate-800 mb-2">Mağaza Profili Bulunamadı</h2>
          <p className="text-slate-500 mb-6">Mağaza profilinize ulaşılamadı. Çıkış yapıp tekrar giriş yapmayı deneyin.</p>
          <button
            onClick={loadProfile}
            className="bg-blue-600 text-white px-6 py-3 rounded-xl font-medium hover:bg-blue-700 transition-colors"
          >
            Yeniden Dene
          </button>
        </div>
      </div>
    )
  }

  if (profile.status === 'PENDING_APPROVAL') {
    return (
      <div className="p-8">
        <div className="bg-amber-50 border border-amber-200 p-8 rounded-2xl text-center max-w-lg mx-auto mt-12">
          <AlertCircle className="w-16 h-16 text-amber-500 mx-auto mb-4" />
          <h2 className="text-2xl font-semibold text-amber-800 mb-2">Başvurunuz İnceleniyor</h2>
          <p className="text-amber-700">Mağaza başvurunuz başarıyla alındı. Yönetici onayının ardından ürün eklemeye başlayabilirsiniz.</p>
        </div>
      </div>
    )
  }

  // Grafik için veri hazırlığı
  const chartData = salesByDay.map(d => ({
    tarih: new Date(d.date).toLocaleDateString('tr-TR', { day: '2-digit', month: 'short' }),
    'Net Ciro': Number(d.netRevenue?.toFixed(2) ?? 0),
    'Sipariş Sayısı': d.orderCount,
  }))

  const totalRevenue = summary?.totalRevenue ?? salesByDay.reduce((sum, d) => sum + (d.revenue ?? 0), 0)
  const totalOrders = summary?.totalOrders ?? salesByDay.reduce((sum, d) => sum + d.orderCount, 0)

  return (
    <div className="p-6 max-w-7xl mx-auto space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Hoş Geldiniz, {profile.storeName}</h1>
          <p className="text-slate-500 mt-1 text-sm">Mağazanızın performansını takip edin.</p>
        </div>
        <Link
          to={`/seller-store/${profile.storeSlug}`}
          target="_blank"
          className="text-sm font-medium text-blue-600 hover:text-blue-700 bg-blue-50 hover:bg-blue-100 px-4 py-2 rounded-lg transition-colors"
        >
          Mağazamı Görüntüle ↗
        </Link>
      </div>

      {/* Stats Cards */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
        <StatCard
          icon={<Package className="w-6 h-6 text-blue-600" />}
          bg="bg-blue-50"
          label="Toplam Ürün"
          value={productCount}
        />
        <StatCard
          icon={<ShoppingBag className="w-6 h-6 text-emerald-600" />}
          bg="bg-emerald-50"
          label="Toplam Sipariş"
          value={analyticsLoading ? '...' : totalOrders}
        />
        <StatCard
          icon={<DollarSign className="w-6 h-6 text-amber-600" />}
          bg="bg-amber-50"
          label={`${selectedDays} Günlük Ciro`}
          value={analyticsLoading ? '...' : formatCurrency(totalRevenue)}
          isText
        />
        <StatCard
          icon={<Store className="w-6 h-6 text-purple-600" />}
          bg="bg-purple-50"
          label="Komisyon Oranı"
          value={`%${profile.commissionRate}`}
          isText
        />
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Satış Grafiği */}
        <div className="lg:col-span-2 bg-white rounded-2xl shadow-sm border border-slate-100 p-6">
          <div className="flex items-center justify-between mb-6">
            <div className="flex items-center gap-2">
              <BarChart2 className="w-5 h-5 text-blue-600" />
              <h3 className="font-bold text-slate-900">Satış Grafiği</h3>
            </div>
            <div className="flex items-center gap-2">
              {analyticsLoading && <RefreshCw className="w-4 h-4 text-slate-400 animate-spin" />}
              <select
                value={selectedDays}
                onChange={e => setSelectedDays(Number(e.target.value))}
                className="text-xs border border-slate-200 rounded-lg px-2 py-1.5 text-slate-600 bg-white focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <option value={7}>Son 7 gün</option>
                <option value={30}>Son 30 gün</option>
                <option value={90}>Son 90 gün</option>
              </select>
            </div>
          </div>

          {analyticsLoading ? (
            <div className="h-48 flex items-center justify-center">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600" />
            </div>
          ) : chartData.length === 0 ? (
            <EmptyChart message="Henüz satış verisi bulunmuyor." />
          ) : (
            <ResponsiveContainer width="100%" height={240}>
              <AreaChart data={chartData} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
                <defs>
                  <linearGradient id="colorCiro" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="5%" stopColor="#3b82f6" stopOpacity={0.2} />
                    <stop offset="95%" stopColor="#3b82f6" stopOpacity={0} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="tarih" tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} axisLine={false} />
                <YAxis tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} axisLine={false} width={60} tickFormatter={v => `₺${v}`} />
                <Tooltip
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e2e8f0', fontSize: 12 }}
                  formatter={(value: unknown) => [`₺${(value as number).toLocaleString('tr-TR')}`, 'Net Ciro']}
                />
                <Area type="monotone" dataKey="Net Ciro" stroke="#3b82f6" strokeWidth={2} fill="url(#colorCiro)" dot={false} activeDot={{ r: 4 }} />
              </AreaChart>
            </ResponsiveContainer>
          )}
        </div>

        {/* En Çok Satan Ürünler */}
        <div className="bg-white rounded-2xl shadow-sm border border-slate-100 p-6">
          <div className="flex items-center gap-2 mb-6">
            <TrendingUp className="w-5 h-5 text-emerald-600" />
            <h3 className="font-bold text-slate-900">En Çok Satanlar</h3>
          </div>

          {analyticsLoading ? (
            <div className="h-48 flex items-center justify-center">
              <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-emerald-600" />
            </div>
          ) : topProducts.length === 0 ? (
            <EmptyChart message="Henüz satış verisi yok." />
          ) : (
            <ResponsiveContainer width="100%" height={240}>
              <BarChart data={topProducts.slice(0, 5)} layout="vertical" margin={{ left: 0, right: 10 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                <XAxis type="number" tick={{ fontSize: 10, fill: '#94a3b8' }} tickLine={false} axisLine={false} tickFormatter={v => `${v}`} />
                <YAxis
                  type="category"
                  dataKey="productName"
                  tick={{ fontSize: 10, fill: '#64748b' }}
                  tickLine={false}
                  axisLine={false}
                  width={90}
                  tickFormatter={(v: string) => v.length > 14 ? v.slice(0, 14) + '…' : v}
                />
                <Tooltip
                  contentStyle={{ borderRadius: '12px', border: '1px solid #e2e8f0', fontSize: 12 }}
                  formatter={(value: unknown) => [value as number, 'Adet Satıldı'] as [number, string]}
                />
                <Bar dataKey="soldQuantity" name="Satılan" fill="#10b981" radius={[0, 6, 6, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </div>
      </div>

      {/* Sipariş Sayısı Grafiği */}
      {chartData.length > 0 && (
        <div className="bg-white rounded-2xl shadow-sm border border-slate-100 p-6">
          <div className="flex items-center gap-2 mb-6">
            <ShoppingBag className="w-5 h-5 text-amber-600" />
            <h3 className="font-bold text-slate-900">Günlük Sipariş Sayısı</h3>
          </div>
          <ResponsiveContainer width="100%" height={180}>
            <BarChart data={chartData} margin={{ top: 5, right: 10, left: 0, bottom: 5 }}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
              <XAxis dataKey="tarih" tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} axisLine={false} />
              <YAxis tick={{ fontSize: 11, fill: '#94a3b8' }} tickLine={false} axisLine={false} allowDecimals={false} />
              <Tooltip
                contentStyle={{ borderRadius: '12px', border: '1px solid #e2e8f0', fontSize: 12 }}
                formatter={(value: unknown) => [value as number, 'Sipariş'] as [number, string]}
              />
              <Bar dataKey="Sipariş Sayısı" fill="#f59e0b" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  )
}

function StatCard({
  icon, bg, label, value,
}: {
  icon: React.ReactNode
  bg: string
  label: string
  value: string | number
  isText?: boolean
}) {
  return (
    <div className="bg-white p-5 rounded-2xl shadow-sm border border-slate-100 flex items-center gap-4">
      <div className={`${bg} w-12 h-12 rounded-xl flex items-center justify-center shrink-0`}>{icon}</div>
      <div>
        <p className="text-sm font-medium text-slate-500">{label}</p>
        <p className="text-xl font-bold text-slate-900 mt-0.5">{value}</p>
      </div>
    </div>
  )
}

function EmptyChart({ message }: { message: string }) {
  return (
    <div className="h-48 flex flex-col items-center justify-center text-slate-400">
      <BarChart2 className="w-10 h-10 mb-2 opacity-30" />
      <p className="text-sm">{message}</p>
    </div>
  )
}
