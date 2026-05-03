import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { sellerApi, SellerProfile } from '@/api/seller.api'
import { Check, X, Store, Mail, Phone, Calendar, UserCheck } from 'lucide-react'
import toast from 'react-hot-toast'
import { format } from 'date-fns'
import { tr } from 'date-fns/locale'
import { useState } from 'react'
import { Link } from 'react-router-dom'

export default function AdminSellersPage() {
  const [activeTab, setActiveTab] = useState<'PENDING' | 'ACTIVE'>('PENDING')
  const queryClient = useQueryClient()

  const { data: pendingData, isLoading: pendingLoading } = useQuery({
    queryKey: ['admin-sellers-pending'],
    queryFn: () => sellerApi.getPendingApplications(),
  })

  const { data: activeData, isLoading: activeLoading } = useQuery({
    queryKey: ['admin-sellers-active'],
    queryFn: () => sellerApi.getActiveSellers(),
    enabled: activeTab === 'ACTIVE'
  })

  const pendingApps = pendingData?.data || []
  const activeSellers = activeData?.data || []

  const reviewMutation = useMutation({
    mutationFn: ({ id, approved, reason }: { id: number, approved: boolean, reason?: string }) => 
      sellerApi.reviewApplication(id, { approved, reason }),
    onSuccess: () => {
      toast.success('Başvuru durumu güncellendi')
      queryClient.invalidateQueries({ queryKey: ['admin-sellers-pending'] })
      queryClient.invalidateQueries({ queryKey: ['admin-sellers-active'] })
    },
    onError: () => toast.error('İşlem sırasında hata oluştu')
  })

  const isLoading = activeTab === 'PENDING' ? pendingLoading : activeLoading

  return (
    <div className="p-6 space-y-6 max-w-7xl mx-auto">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Satıcı Yönetimi</h1>
          <p className="text-slate-500 mt-1 text-sm">Mağaza açılış talepleri ve kayıtlı satıcılar.</p>
        </div>
        
        {/* Tabs */}
        <div className="bg-white p-1 rounded-xl shadow-sm border border-gray-200 flex w-max">
          <button
            onClick={() => setActiveTab('PENDING')}
            className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors flex items-center gap-2 ${
              activeTab === 'PENDING' ? 'bg-vedat-primary text-white shadow' : 'text-gray-600 hover:text-gray-900 hover:bg-gray-50'
            }`}
          >
            Bekleyen
            {pendingApps.length > 0 && (
              <span className={`px-2 py-0.5 rounded-full text-xs ${activeTab === 'PENDING' ? 'bg-white/20' : 'bg-amber-100 text-amber-700'}`}>
                {pendingApps.length}
              </span>
            )}
          </button>
          <button
            onClick={() => setActiveTab('ACTIVE')}
            className={`px-4 py-2 text-sm font-medium rounded-lg transition-colors flex items-center gap-2 ${
              activeTab === 'ACTIVE' ? 'bg-vedat-primary text-white shadow' : 'text-gray-600 hover:text-gray-900 hover:bg-gray-50'
            }`}
          >
            Kayıtlı Satıcılar
          </button>
        </div>
      </div>

      {isLoading ? (
        <div className="p-12 text-center">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-vedat-primary mx-auto mb-4"></div>
          <p className="text-gray-500">Yükleniyor...</p>
        </div>
      ) : activeTab === 'PENDING' ? (
        /* PENDING TAB */
        pendingApps.length === 0 ? (
          <div className="bg-white rounded-2xl shadow-sm border border-slate-100 p-16 text-center">
            <Store className="w-16 h-16 text-slate-200 mx-auto mb-4" />
            <h3 className="text-xl font-semibold text-slate-700 mb-2">Bekleyen Başvuru Yok</h3>
            <p className="text-slate-500">Şu anda incelenmeyi bekleyen yeni bir satıcı başvurusu bulunmuyor.</p>
          </div>
        ) : (
          <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
            {pendingApps.map((app: SellerProfile) => (
              <div key={app.id} className="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden flex flex-col">
                <div className="p-6 flex-1">
                  <div className="flex justify-between items-start mb-6">
                    <div className="flex items-center gap-4">
                      <div className="w-14 h-14 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center shrink-0 border border-blue-100">
                        <Store className="w-7 h-7" />
                      </div>
                      <div>
                        <h3 className="text-lg font-bold text-slate-900">{app.storeName}</h3>
                        <p className="text-sm text-slate-500">#{app.storeSlug}</p>
                      </div>
                    </div>
                    <span className="bg-amber-50 text-amber-600 text-xs font-semibold px-3 py-1.5 rounded-full border border-amber-100">
                      İnceleme Bekliyor
                    </span>
                  </div>

                  <div className="space-y-3 mb-6">
                    <div className="flex items-center gap-3 text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">
                      <Mail className="w-4 h-4 text-slate-400 shrink-0" />
                      <span className="truncate">{app.contactEmail}</span>
                    </div>
                    {app.contactPhone && (
                      <div className="flex items-center gap-3 text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">
                        <Phone className="w-4 h-4 text-slate-400 shrink-0" />
                        <span>{app.contactPhone}</span>
                      </div>
                    )}
                    {app.taxNumber && (
                      <div className="flex items-center justify-between text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">
                        <span className="text-slate-400 font-medium text-xs uppercase tracking-wide">Vergi No</span>
                        <span className="font-mono bg-white px-2 py-1 rounded shadow-sm border border-slate-100">{app.taxNumber}</span>
                      </div>
                    )}
                    {app.iban && (
                      <div className="flex items-center justify-between text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">
                        <span className="text-slate-400 font-medium text-xs uppercase tracking-wide">IBAN</span>
                        <span className="font-mono bg-white px-2 py-1 rounded shadow-sm border border-slate-100">{app.iban}</span>
                      </div>
                    )}
                    {app.taxDocumentUrl && (
                      <div className="flex items-center justify-between text-sm text-slate-600 bg-slate-50 p-3 rounded-xl border border-slate-100">
                        <span className="text-slate-400 font-medium text-xs uppercase tracking-wide">Vergi Levhası</span>
                        <a href={app.taxDocumentUrl} target="_blank" rel="noopener noreferrer" className="text-blue-600 hover:underline bg-white px-2 py-1 rounded shadow-sm border border-slate-100 flex items-center gap-1">
                          Belgeyi Görüntüle
                        </a>
                      </div>
                    )}
                  </div>

                  {app.description && (
                    <div>
                      <h4 className="text-xs font-semibold text-slate-400 uppercase tracking-wide mb-2">Mağaza Açıklaması</h4>
                      <p className="text-sm text-slate-700 bg-slate-50 p-4 rounded-xl border border-slate-100 italic leading-relaxed">
                        "{app.description}"
                      </p>
                    </div>
                  )}
                  
                  <div className="mt-6 flex items-center gap-2 text-xs text-slate-400">
                    <Calendar className="w-4 h-4" />
                    Başvuru Tarihi: {format(new Date(app.createdAt), 'dd MMM yyyy, HH:mm', { locale: tr })}
                  </div>
                </div>

                <div className="bg-slate-50 border-t border-slate-100 p-4 flex items-center gap-3">
                  <button 
                    onClick={() => {
                      if (confirm(`${app.storeName} mağazasını onaylamak istediğinize emin misiniz?`)) {
                        reviewMutation.mutate({ id: app.id, approved: true })
                      }
                    }}
                    disabled={reviewMutation.isPending}
                    className="flex-1 bg-emerald-600 hover:bg-emerald-700 text-white px-4 py-3 rounded-xl font-medium flex items-center justify-center gap-2 transition-colors disabled:opacity-50"
                  >
                    <Check className="w-5 h-5" /> Onayla
                  </button>
                  <button 
                    onClick={() => {
                      const reason = prompt('Reddetme nedenini yazın (isteğe bağlı):')
                      if (reason !== null) {
                        reviewMutation.mutate({ id: app.id, approved: false, reason })
                      }
                    }}
                    disabled={reviewMutation.isPending}
                    className="flex-1 bg-white text-red-600 border border-red-200 hover:bg-red-50 hover:border-red-300 px-4 py-3 rounded-xl font-medium flex items-center justify-center gap-2 transition-colors disabled:opacity-50 shadow-sm"
                  >
                    <X className="w-5 h-5" /> Reddet
                  </button>
                </div>
              </div>
            ))}
          </div>
        )
      ) : (
        /* ACTIVE SELLERS TAB */
        <div className="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
          {activeSellers.length === 0 ? (
            <div className="p-16 text-center">
              <UserCheck className="w-16 h-16 text-slate-200 mx-auto mb-4" />
              <h3 className="text-xl font-semibold text-slate-700 mb-2">Kayıtlı Satıcı Yok</h3>
            </div>
          ) : (
            <table className="w-full text-sm text-left">
              <thead className="bg-gray-50 text-xs text-gray-500 uppercase">
                <tr>
                  <th className="px-6 py-4 font-semibold">Mağaza</th>
                  <th className="px-6 py-4 font-semibold">İletişim</th>
                  <th className="px-6 py-4 font-semibold">Katılım Tarihi</th>
                  <th className="px-6 py-4 font-semibold text-center">Komisyon</th>
                  <th className="px-6 py-4 font-semibold text-right">İşlemler</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {activeSellers.map((seller: SellerProfile) => (
                  <tr key={seller.id} className="hover:bg-gray-50/50 transition-colors group">
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-3">
                        <div className="w-10 h-10 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center">
                          <Store className="w-5 h-5" />
                        </div>
                        <div>
                          <p className="font-bold text-gray-900">{seller.storeName}</p>
                          <p className="text-xs text-gray-400">#{seller.storeSlug}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="text-sm text-gray-600">{seller.contactEmail}</div>
                      <div className="text-xs text-gray-400 mt-0.5">{seller.contactPhone || '-'}</div>
                    </td>
                    <td className="px-6 py-4 text-gray-500">
                      {seller.approvedAt ? format(new Date(seller.approvedAt), 'dd MMM yyyy', { locale: tr }) : '-'}
                    </td>
                    <td className="px-6 py-4 text-center">
                      <span className="bg-gray-100 text-gray-700 px-2.5 py-1 rounded-md font-mono text-xs">
                        %{seller.commissionRate || 10}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-right">
                      <Link 
                        to={`/admin/sellers/${seller.id}`}
                        className="text-vedat-primary hover:text-orange-600 font-medium text-sm"
                      >
                        Detay
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </div>
  )
}
