import { useQuery } from '@tanstack/react-query'
import { analyticsApi } from '@/api/analytics'
import { ShoppingBag, TrendingUp, CreditCard, RotateCcw } from 'lucide-react'
import { formatCurrency, orderStatusLabel } from '@/lib/utils'
import { 
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip as RechartsTooltip, ResponsiveContainer,
  BarChart, Bar, PieChart, Pie, Cell
} from 'recharts'

const COLORS = ['#0ea5e9', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#64748b']

export default function AdminDashboard() {
  // Verileri çek
  const { data: summaryData, isLoading: summaryLoading, isError: summaryError } = useQuery({
    queryKey: ['admin-analytics-summary'],
    queryFn: () => analyticsApi.getSummary(30),
    retry: 1,
  })

  const { data: salesData } = useQuery({
    queryKey: ['admin-analytics-sales'],
    queryFn: () => analyticsApi.getSalesByDay(30),
  })

  const { data: topProductsData } = useQuery({
    queryKey: ['admin-analytics-top-products'],
    queryFn: () => analyticsApi.getTopProducts(30, 5),
  })

  const { data: statusData } = useQuery({
    queryKey: ['admin-analytics-status'],
    queryFn: () => analyticsApi.getOrderStatusDistribution(30),
  })

  const { data: platformStatsData } = useQuery({
    queryKey: ['admin-platform-stats'],
    queryFn: () => analyticsApi.getPlatformStats(),
  })

  const summary = summaryData?.data
  const sales = salesData?.data || []
  const topProducts = topProductsData?.data || []
  const statuses = statusData?.data || []
  const platformStats = platformStatsData

  // Custom Tooltip formatters
  const formatYAxis = (tickItem: any) => formatCurrency(tickItem)
  
  if (summaryError || (!summary && !summaryLoading)) return (
    <div className="p-6 flex flex-col items-center justify-center h-64 gap-4">
      <div className="text-red-400 text-5xl">⚠️</div>
      <p className="text-gray-700 font-semibold">Analitik verileri yüklenemedi</p>
      <p className="text-gray-400 text-sm">Order-service veya analytics servisinin çalıştığından emin olun.</p>
    </div>
  )
  if (summaryLoading) return <div className="p-6 flex items-center justify-center h-64"><p className="text-gray-500 animate-pulse">Analitik verileri yükleniyor...</p></div>

  const stats = [
    { label: 'Son 30 Gün Ciro', value: formatCurrency(summary?.totalRevenue || 0), icon: TrendingUp, color: 'text-emerald-600', bg: 'bg-emerald-50' },
    { label: 'Toplam Sipariş',  value: summary?.totalOrders || 0,             icon: ShoppingBag, color: 'text-blue-600',   bg: 'bg-blue-50' },
    { label: 'Ortalama Sepet',  value: formatCurrency(summary?.averageOrderValue || 0), icon: CreditCard, color: 'text-indigo-600', bg: 'bg-indigo-50' },
    { label: 'İade Bekleyen',   value: summary?.pendingRefundCount || 0,      icon: RotateCcw,   color: 'text-rose-600',   bg: 'bg-rose-50' },
  ]

  return (
    <div className="p-6 space-y-6 bg-gray-50/50 min-h-screen pb-12">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-2xl font-bold text-gray-900 tracking-tight">Performans Özeti</h1>
          <p className="text-sm text-gray-500 mt-1">Platform genel istatistikleri ve son 30 günlük satış metrikleri</p>
        </div>
      </div>

      {/* Platform Stats Row (New) */}
      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {[
          { label: 'Kayıtlı Kullanıcı', value: platformStats?.totalUsers || 0,     icon: ShoppingBag, color: 'text-indigo-600', bg: 'bg-indigo-50' },
          { label: 'Kayıtlı Satıcı',    value: platformStats?.totalSellers || 0,   icon: TrendingUp,  color: 'text-emerald-600', bg: 'bg-emerald-50' },
          { label: 'Toplam Ürün',       value: platformStats?.totalProducts || 0,  icon: ShoppingBag, color: 'text-blue-600',   bg: 'bg-blue-50' },
          { label: 'Aktif Ürün',        value: platformStats?.activeProducts || 0, icon: RotateCcw,   color: 'text-amber-600',  bg: 'bg-amber-50' },
        ].map(s => (
          <div key={s.label} className="bg-white/80 backdrop-blur-xl rounded-2xl p-5 shadow-sm border border-gray-100 flex items-center gap-4 transition-all hover:shadow-md">
            <div className={`${s.bg} rounded-xl p-3 shadow-inner`}>
              <s.icon className={`h-6 w-6 ${s.color}`} />
            </div>
            <div>
              <p className="text-xs font-medium text-gray-500 uppercase tracking-wider mb-1">{s.label}</p>
              <p className="text-2xl font-bold text-gray-900">{s.value}</p>
            </div>
          </div>
        ))}
      </div>

      {/* Sales KPI Cards */}
      <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {stats.map(s => (
          <div key={s.label} className="bg-white/80 backdrop-blur-xl rounded-2xl p-5 shadow-sm border border-gray-100 flex items-center gap-4 transition-all hover:shadow-md">
            <div className={`${s.bg} rounded-xl p-3 shadow-inner`}>
              <s.icon className={`h-6 w-6 ${s.color}`} />
            </div>
            <div>
              <p className="text-xs font-medium text-gray-500 uppercase tracking-wider mb-1">{s.label}</p>
              <p className="text-2xl font-bold text-gray-900">{s.value}</p>
            </div>
          </div>
        ))}
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        {/* Sales Line Chart */}
        <div className="lg:col-span-2 bg-white/80 backdrop-blur-xl rounded-2xl p-6 shadow-sm border border-gray-100">
          <h2 className="font-semibold text-gray-900 mb-6">Günlük Ciro Eğilimi</h2>
          <div className="h-[300px] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <LineChart data={sales} margin={{ top: 5, right: 20, bottom: 5, left: 0 }}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                <XAxis dataKey="date" tick={{fontSize: 12, fill: '#64748b'}} tickLine={false} axisLine={false} tickFormatter={(val) => val.substring(5)} />
                <YAxis tickFormatter={formatYAxis} tick={{fontSize: 12, fill: '#64748b'}} tickLine={false} axisLine={false} width={80} />
                <RechartsTooltip 
                  formatter={(value: any) => [formatCurrency(Number(value)), 'Ciro']}
                  labelStyle={{color: '#0f172a', fontWeight: 'bold'}}
                  contentStyle={{borderRadius: '12px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)'}}
                />
                <Line type="monotone" dataKey="revenue" stroke="#0ea5e9" strokeWidth={3} dot={false} activeDot={{ r: 6, strokeWidth: 0 }} />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>

        {/* Status Pie Chart */}
        <div className="bg-white/80 backdrop-blur-xl rounded-2xl p-6 shadow-sm border border-gray-100 flex flex-col">
          <h2 className="font-semibold text-gray-900 mb-6">Sipariş Durum Dağılımı</h2>
          <div className="flex-1 min-h-[250px] relative">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={statuses}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={80}
                  paddingAngle={5}
                  dataKey="count"
                  nameKey="status"
                >
                  {statuses.map((_, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <RechartsTooltip 
                  formatter={(value: any, name: any) => [value, orderStatusLabel(name as any)]}
                  contentStyle={{borderRadius: '8px', border: 'none', boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)'}}
                />
              </PieChart>
            </ResponsiveContainer>
          </div>
          <div className="grid grid-cols-2 gap-2 mt-4">
            {statuses.slice(0,4).map((s, idx) => (
              <div key={s.status} className="flex items-center gap-2 text-xs">
                <div className="w-3 h-3 rounded-full" style={{backgroundColor: COLORS[idx % COLORS.length]}}></div>
                <span className="text-gray-600 truncate">{orderStatusLabel(s.status as any)}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Top Products */}
      <div className="bg-white/80 backdrop-blur-xl rounded-2xl shadow-sm border border-gray-100">
        <div className="px-6 py-5 border-b border-gray-100">
          <h2 className="font-semibold text-gray-900">En Çok Satan 5 Ürün</h2>
        </div>
        <div className="p-6">
          <div className="h-[250px] w-full">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={topProducts} layout="vertical" margin={{ top: 5, right: 30, left: 20, bottom: 5 }}>
                <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                <XAxis type="number" hide />
                <YAxis dataKey="productName" type="category" width={150} tick={{fontSize: 12, fill: '#334155'}} tickLine={false} axisLine={false} />
                <RechartsTooltip 
                  formatter={(value: any) => [value, 'Adet']}
                  cursor={{fill: '#f8fafc'}}
                  contentStyle={{borderRadius: '8px', border: 'none', boxShadow: '0 4px 6px -1px rgb(0 0 0 / 0.1)'}}
                />
                <Bar dataKey="soldQuantity" fill="#8b5cf6" radius={[0, 4, 4, 0]} barSize={24} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>
      </div>
    </div>
  )
}

