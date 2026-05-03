/**
 * Vedat: Satıcı Kayıt Sayfası.
 * Normal kullanıcı kaydından bağımsız, satıcıya özel kayıt akışı.
 * Adım 1: Hesap bilgileri (email, şifre, ad, soyad)
 * Adım 2: Mağaza bilgileri (mağaza adı, açıklama, iletişim)
 */
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { authApi } from '@/api/auth'
import { sellerApi } from '@/api/seller.api'
import { useAuthStore } from '@/store/authStore'
import { Store, User, Mail, Lock, Phone, FileText, CreditCard, CheckCircle, ArrowRight, Package } from 'lucide-react'
import toast from 'react-hot-toast'

type RegistrationStep = 'account' | 'store' | 'success'

interface AccountFormData {
  firstName: string
  lastName: string
  email: string
  password: string
  confirmPassword: string
}

interface StoreFormData {
  storeName: string
  description: string
  contactEmail: string
  contactPhone: string
  taxNumber: string
  iban: string
}

export default function SellerRegisterPage() {
  const { setAuth } = useAuthStore()
  const [currentStep, setCurrentStep] = useState<RegistrationStep>('account')
  const [isLoading, setIsLoading] = useState(false)

  const [accountData, setAccountData] = useState<AccountFormData>({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
  })

  const [storeData, setStoreData] = useState<StoreFormData>({
    storeName: '',
    description: '',
    contactEmail: '',
    contactPhone: '',
    taxNumber: '',
    iban: '',
  })

  async function handleAccountSubmit(e: React.FormEvent) {
    e.preventDefault()

    if (accountData.password !== accountData.confirmPassword) {
      toast.error('Şifreler eşleşmiyor')
      return
    }
    if (accountData.password.length < 6) {
      toast.error('Şifre en az 6 karakter olmalı')
      return
    }

    setIsLoading(true)
    try {
      const res = await authApi.register({
        firstName: accountData.firstName,
        lastName: accountData.lastName,
        email: accountData.email,
        password: accountData.password,
      })

      const authData = res.data
      setAuth(authData.accessToken, authData.refreshToken, authData.userId, authData.email, authData.roles)

      // Mağaza email'ini otomatik doldur
      setStoreData(prev => ({ ...prev, contactEmail: accountData.email }))
      setCurrentStep('store')
      toast.success('Hesabınız oluşturuldu! Şimdi mağaza bilgilerini girin.')
    } catch {
      // Error handled by apiClient interceptor
    } finally {
      setIsLoading(false)
    }
  }

  async function handleStoreSubmit(e: React.FormEvent) {
    e.preventDefault()

    if (!storeData.storeName.trim()) {
      toast.error('Mağaza adı zorunludur')
      return
    }

    setIsLoading(true)
    try {
      await sellerApi.apply({
        storeName: storeData.storeName,
        description: storeData.description || undefined,
        contactEmail: storeData.contactEmail,
        contactPhone: storeData.contactPhone || undefined,
        taxNumber: storeData.taxNumber || undefined,
        iban: storeData.iban || undefined,
      })

      setCurrentStep('success')
    } catch {
      // Error handled by apiClient interceptor
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900 flex items-center justify-center px-4 py-12 relative overflow-hidden">
      {/* Background decorations */}
      <div className="absolute top-0 left-1/4 w-96 h-96 bg-vedat-primary/10 rounded-full blur-3xl pointer-events-none" />
      <div className="absolute bottom-0 right-1/4 w-72 h-72 bg-orange-600/8 rounded-full blur-3xl pointer-events-none" />

      <div className="w-full max-w-lg relative">
        {/* Logo */}
        <div className="text-center mb-8">
          <Link to="/" className="inline-flex items-center gap-2.5 group">
            <div className="w-11 h-11 rounded-xl bg-gradient-to-br from-vedat-primary to-orange-600 flex items-center justify-center shadow-lg shadow-orange-500/30">
              <Package className="h-6 w-6 text-white" />
            </div>
            <div className="text-left">
              <span className="text-white font-bold text-2xl font-['Outfit'] leading-none block">Vedat</span>
              <span className="text-orange-400 text-[10px] font-semibold tracking-[0.15em] uppercase">E-TİCARET</span>
            </div>
          </Link>
        </div>

        {/* Step indicator */}
        <div className="flex items-center justify-center gap-3 mb-8">
          {(['account', 'store', 'success'] as const).map((step, index) => {
            const stepLabels = { account: 'Hesap', store: 'Mağaza', success: 'Tamamlandı' }
            const stepIcons = { account: User, store: Store, success: CheckCircle }
            const StepIcon = stepIcons[step]
            const isActive = currentStep === step
            const isDone = (currentStep === 'store' && step === 'account') ||
                           (currentStep === 'success' && (step === 'account' || step === 'store'))
            return (
              <div key={step} className="flex items-center gap-2">
                <div className={`flex items-center gap-2 px-3 py-1.5 rounded-full text-xs font-semibold transition-all ${
                  isActive ? 'bg-vedat-primary text-white shadow-lg shadow-orange-500/30' :
                  isDone ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/30' :
                  'bg-white/10 text-gray-500 border border-white/10'
                }`}>
                  <StepIcon className="h-3.5 w-3.5" />
                  {stepLabels[step]}
                </div>
                {index < 2 && <div className={`w-6 h-px ${isDone ? 'bg-emerald-500/50' : 'bg-white/10'}`} />}
              </div>
            )
          })}
        </div>

        {/* Forms */}
        <div className="bg-white/5 backdrop-blur-xl border border-white/10 rounded-3xl p-8 shadow-2xl">
          {currentStep === 'account' && (
            <>
              <div className="mb-6">
                <h1 className="text-2xl font-bold text-white">Satıcı Hesabı Oluştur</h1>
                <p className="text-gray-400 text-sm mt-1">
                  Mağazanızı açmak için önce bir hesap oluşturun.
                </p>
              </div>

              <form onSubmit={handleAccountSubmit} className="space-y-4">
                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">Ad</label>
                    <input
                      required
                      value={accountData.firstName}
                      onChange={e => setAccountData(p => ({ ...p, firstName: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="Adınız"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">Soyad</label>
                    <input
                      required
                      value={accountData.lastName}
                      onChange={e => setAccountData(p => ({ ...p, lastName: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="Soyadınız"
                    />
                  </div>
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-400 mb-1.5">
                    <Mail className="inline h-3 w-3 mr-1" />E-posta
                  </label>
                  <input
                    type="email"
                    required
                    value={accountData.email}
                    onChange={e => setAccountData(p => ({ ...p, email: e.target.value }))}
                    className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                    placeholder="ornek@email.com"
                  />
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-400 mb-1.5">
                    <Lock className="inline h-3 w-3 mr-1" />Şifre
                  </label>
                  <input
                    type="password"
                    required
                    minLength={6}
                    value={accountData.password}
                    onChange={e => setAccountData(p => ({ ...p, password: e.target.value }))}
                    className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                    placeholder="En az 6 karakter"
                  />
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-400 mb-1.5">
                    <Lock className="inline h-3 w-3 mr-1" />Şifre Tekrar
                  </label>
                  <input
                    type="password"
                    required
                    value={accountData.confirmPassword}
                    onChange={e => setAccountData(p => ({ ...p, confirmPassword: e.target.value }))}
                    className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                    placeholder="Şifrenizi tekrar girin"
                  />
                </div>

                <button
                  type="submit"
                  disabled={isLoading}
                  className="w-full bg-vedat-primary hover:bg-orange-500 text-white font-bold py-3 rounded-xl transition-all duration-200 shadow-lg shadow-orange-500/25 hover:scale-[1.02] active:scale-[0.98] disabled:opacity-50 flex items-center justify-center gap-2 mt-2"
                >
                  {isLoading ? 'Hesap Oluşturuluyor...' : (
                    <>Devam Et <ArrowRight className="h-4 w-4" /></>
                  )}
                </button>
              </form>
            </>
          )}

          {currentStep === 'store' && (
            <>
              <div className="mb-6">
                <div className="flex items-center gap-2 mb-1">
                  <Store className="h-5 w-5 text-vedat-primary" />
                  <h1 className="text-2xl font-bold text-white">Mağaza Bilgileri</h1>
                </div>
                <p className="text-gray-400 text-sm">
                  Mağazanız admin onayından sonra aktif hale gelecektir.
                </p>
              </div>

              <form onSubmit={handleStoreSubmit} className="space-y-4">
                <div>
                  <label className="block text-xs font-medium text-gray-400 mb-1.5">
                    <Store className="inline h-3 w-3 mr-1" />Mağaza Adı *
                  </label>
                  <input
                    required
                    value={storeData.storeName}
                    onChange={e => setStoreData(p => ({ ...p, storeName: e.target.value }))}
                    className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                    placeholder="Örn: Ayaz Mağazası"
                  />
                </div>

                <div>
                  <label className="block text-xs font-medium text-gray-400 mb-1.5">
                    <FileText className="inline h-3 w-3 mr-1" />Mağaza Açıklaması
                  </label>
                  <textarea
                    rows={3}
                    value={storeData.description}
                    onChange={e => setStoreData(p => ({ ...p, description: e.target.value }))}
                    className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all resize-none"
                    placeholder="Mağazanız hakkında kısa bir açıklama yazın..."
                  />
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">
                      <Mail className="inline h-3 w-3 mr-1" />İletişim E-posta *
                    </label>
                    <input
                      type="email"
                      required
                      value={storeData.contactEmail}
                      onChange={e => setStoreData(p => ({ ...p, contactEmail: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="magaza@email.com"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">
                      <Phone className="inline h-3 w-3 mr-1" />Telefon
                    </label>
                    <input
                      value={storeData.contactPhone}
                      onChange={e => setStoreData(p => ({ ...p, contactPhone: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="0532 xxx xx xx"
                    />
                  </div>
                </div>

                <div className="grid grid-cols-2 gap-3">
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">
                      <FileText className="inline h-3 w-3 mr-1" />Vergi No
                    </label>
                    <input
                      value={storeData.taxNumber}
                      onChange={e => setStoreData(p => ({ ...p, taxNumber: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="1234567890"
                    />
                  </div>
                  <div>
                    <label className="block text-xs font-medium text-gray-400 mb-1.5">
                      <CreditCard className="inline h-3 w-3 mr-1" />IBAN
                    </label>
                    <input
                      value={storeData.iban}
                      onChange={e => setStoreData(p => ({ ...p, iban: e.target.value }))}
                      className="w-full bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/50 focus:border-vedat-primary/50 transition-all"
                      placeholder="TR00 0000 0000 0000 0000 00"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  disabled={isLoading}
                  className="w-full bg-vedat-primary hover:bg-orange-500 text-white font-bold py-3 rounded-xl transition-all duration-200 shadow-lg shadow-orange-500/25 hover:scale-[1.02] active:scale-[0.98] disabled:opacity-50 flex items-center justify-center gap-2 mt-2"
                >
                  {isLoading ? 'Başvuru Gönderiliyor...' : (
                    <>Başvuruyu Tamamla <ArrowRight className="h-4 w-4" /></>
                  )}
                </button>
              </form>
            </>
          )}

          {currentStep === 'success' && (
            <div className="text-center py-4">
              <div className="w-20 h-20 bg-emerald-500/20 rounded-full flex items-center justify-center mx-auto mb-6 border border-emerald-500/30">
                <CheckCircle className="h-10 w-10 text-emerald-400" />
              </div>
              <h1 className="text-2xl font-bold text-white mb-3">Başvurunuz Alındı!</h1>
              <p className="text-gray-400 text-sm mb-2">
                Mağaza başvurunuz başarıyla oluşturuldu.
              </p>
              <p className="text-gray-500 text-xs mb-8 leading-relaxed">
                Ekibimiz başvurunuzu inceleyecek ve en kısa sürede size geri dönecektir.
                Onay sonrasında mağazanızı yönetebilir ve ürün ekleyebilirsiniz.
              </p>
              <div className="flex flex-col gap-3">
                <Link
                  to="/seller"
                  className="w-full bg-vedat-primary hover:bg-orange-500 text-white font-bold py-3 rounded-xl transition-all duration-200 shadow-lg hover:scale-[1.02] flex items-center justify-center gap-2"
                >
                  <Store className="h-4 w-4" />
                  Satıcı Paneline Git
                </Link>
                <Link
                  to="/"
                  className="w-full bg-white/10 hover:bg-white/15 text-gray-300 font-medium py-2.5 rounded-xl transition-all text-sm"
                >
                  Ana Sayfaya Dön
                </Link>
              </div>
            </div>
          )}
        </div>

        {/* Already have an account */}
        {currentStep === 'account' && (
          <div className="text-center mt-6 space-y-2">
            <p className="text-gray-500 text-sm">
              Zaten hesabınız var mı?{' '}
              <Link to="/login" className="text-vedat-primary hover:text-orange-400 font-semibold transition-colors">
                Giriş Yap
              </Link>
            </p>
            <p className="text-gray-600 text-sm">
              Normal kullanıcı olarak kayıt olmak için{' '}
              <Link to="/register" className="text-gray-400 hover:text-gray-300 transition-colors underline">
                buraya tıklayın
              </Link>
            </p>
          </div>
        )}
      </div>
    </div>
  )
}
