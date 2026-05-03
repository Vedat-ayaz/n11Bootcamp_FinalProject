import React, { useEffect, useState } from 'react'
import { sellerApi, SellerProfile } from '@/api/seller.api'
import { Store, Save } from 'lucide-react'

export default function SellerProfileSettings() {
  const [profile, setProfile] = useState<SellerProfile | null>(null)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [success, setSuccess] = useState(false)

  const [formData, setFormData] = useState({
    storeName: '',
    description: '',
    contactEmail: '',
    contactPhone: '',
    logoUrl: '',
    iban: ''
  })
  
  const [uploadingLogo, setUploadingLogo] = useState(false)

  const handleLogoUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    if (!e.target.files || e.target.files.length === 0) return
    const file = e.target.files[0]
    
    try {
      setUploadingLogo(true)
      const res = await sellerApi.uploadStoreLogo(file)
      // Backend logoyu yukleyip profili donuyor, logoUrl'i alalim
      if (res.data && res.data.logoUrl) {
        setFormData(prev => ({ ...prev, logoUrl: res.data.logoUrl! }))
      }
    } catch (err) {
      console.error("Logo yüklenirken hata:", err)
    } finally {
      setUploadingLogo(false)
    }
  }

  useEffect(() => {
    sellerApi.getMyProfile()
      .then(res => {
        if (res.data) {
          setProfile(res.data)
          setFormData({
            storeName: res.data.storeName || '',
            description: res.data.description || '',
            contactEmail: res.data.contactEmail || '',
            contactPhone: res.data.contactPhone || '',
            logoUrl: res.data.logoUrl || '',
            iban: res.data.iban || ''
          })
        }
      })
      .catch(err => console.error(err))
      .finally(() => setLoading(false))
  }, [])

  async function handleSave(e: React.FormEvent) {
    e.preventDefault()
    setSaving(true)
    setSuccess(false)
    try {
      const res = await sellerApi.updateMyProfile(formData)
      setProfile(res.data)
      setSuccess(true)
      setTimeout(() => setSuccess(false), 3000)
    } catch (err) {
      console.error(err)
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <div className="p-8">Yükleniyor...</div>

  if (!profile || profile.status === 'PENDING_APPROVAL') {
    return <div className="p-8">Profil ayarlarını görüntülemek için hesabınızın onaylanması gerekmektedir.</div>
  }

  return (
    <div className="p-8 max-w-4xl mx-auto">
      <div className="flex items-center gap-3 mb-8">
        <Store className="w-8 h-8 text-blue-600" />
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Mağaza Ayarları</h1>
          <p className="text-slate-500">Müşterilerinize görünen mağaza bilgilerinizi güncelleyin.</p>
        </div>
      </div>

      <form onSubmit={handleSave} className="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
        <div className="p-8 space-y-6">
          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Mağaza Adı</label>
              <input
                type="text"
                required
                className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
                value={formData.storeName}
                onChange={e => setFormData({ ...formData, storeName: e.target.value })}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">İletişim E-posta</label>
              <input
                type="email"
                required
                className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
                value={formData.contactEmail}
                onChange={e => setFormData({ ...formData, contactEmail: e.target.value })}
              />
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Telefon Numarası</label>
              <input
                type="tel"
                className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
                value={formData.contactPhone}
                onChange={e => setFormData({ ...formData, contactPhone: e.target.value })}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Banka IBAN</label>
              <input
                type="text"
                className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
                value={formData.iban}
                onChange={e => setFormData({ ...formData, iban: e.target.value })}
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Vergi Levhası</label>
              {profile.taxDocumentUrl ? (
                <a 
                  href={profile.taxDocumentUrl} 
                  target="_blank" 
                  rel="noopener noreferrer" 
                  className="inline-flex items-center gap-2 px-4 py-3 rounded-xl border border-slate-200 bg-slate-50 text-blue-600 hover:text-blue-700 hover:bg-slate-100 transition-all w-full text-sm font-medium"
                >
                  Belgeyi Görüntüle
                </a>
              ) : (
                <p className="px-4 py-3 rounded-xl border border-slate-200 bg-slate-50 text-slate-400 text-sm italic">Yüklü belge bulunmuyor.</p>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Mağaza Logosu Yükle</label>
              <div className="flex items-center gap-4">
                {formData.logoUrl && (
                  <div className="w-16 h-16 rounded-lg bg-slate-100 overflow-hidden border border-slate-200 shrink-0">
                    <img src={formData.logoUrl} alt="Logo" className="w-full h-full object-cover" />
                  </div>
                )}
                <div className="flex-1">
                  <input
                    type="file"
                    accept="image/*"
                    onChange={handleLogoUpload}
                    disabled={uploadingLogo}
                    className="block w-full text-sm text-slate-500
                      file:mr-4 file:py-2 file:px-4
                      file:rounded-xl file:border-0
                      file:text-sm file:font-semibold
                      file:bg-blue-50 file:text-blue-700
                      hover:file:bg-blue-100 transition-colors
                      disabled:opacity-50"
                  />
                  {uploadingLogo && <p className="text-xs text-blue-600 mt-2">Yükleniyor...</p>}
                </div>
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 mb-2">Veya Logo URL Girin</label>
              <input
                type="text"
                className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
                value={formData.logoUrl}
                onChange={e => setFormData({ ...formData, logoUrl: e.target.value })}
                placeholder="https://example.com/logo.png"
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-2">Hakkımızda / Açıklama</label>
            <textarea
              className="w-full px-4 py-3 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none min-h-[120px]"
              value={formData.description}
              onChange={e => setFormData({ ...formData, description: e.target.value })}
            />
          </div>
        </div>

        <div className="bg-slate-50 px-8 py-5 border-t border-slate-100 flex items-center justify-between">
          <div>
            {success && <span className="text-emerald-600 font-medium">Değişiklikler başarıyla kaydedildi!</span>}
          </div>
          <button
            type="submit"
            disabled={saving}
            className="flex items-center gap-2 bg-blue-600 text-white px-6 py-2.5 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50 transition-colors"
          >
            <Save className="w-5 h-5" />
            {saving ? 'Kaydediliyor...' : 'Kaydet'}
          </button>
        </div>
      </form>
    </div>
  )
}
