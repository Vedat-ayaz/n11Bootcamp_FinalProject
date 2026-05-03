/**
 * Vedat: Kamuya açık mağaza sayfası.
 * Mağaza logosu, banner ve ürünleri gösterir.
 */
import { useEffect, useState } from 'react'
import { useParams, Link } from 'react-router-dom'
import { sellerApi, SellerProfile } from '@/api/seller.api'
import { productsApi } from '@/api/products'
import { Store, Mail, Search, ShoppingBag } from 'lucide-react'
import ProductCard from '@/components/product/ProductCard'
import type { Product } from '@/types'

export default function PublicSellerStorePage() {
  const { slug } = useParams()
  const [profile, setProfile] = useState<SellerProfile | null>(null)
  const [products, setProducts] = useState<Product[]>([])
  const [filteredProducts, setFilteredProducts] = useState<Product[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(false)
  const [productLoadError, setProductLoadError] = useState(false)
  const [searchQuery, setSearchQuery] = useState('')
  const [logoError, setLogoError] = useState(false)

  useEffect(() => {
    if (!slug) return

    setLoading(true)
    setError(false)
    setProductLoadError(false)
    setProducts([])
    setFilteredProducts([])

    let storeProfileLoaded = false

    sellerApi.getBySlug(slug)
      .then(res => {
        const storeProfile = res.data
        storeProfileLoaded = true
        setProfile(storeProfile)
        const sellerId = storeProfile.userId ?? storeProfile.id
        if (sellerId == null) {
          throw new Error('Satıcı kullanıcı bilgisi eksik')
        }
        return productsApi.list({ page: 0, size: 40, sellerId })
      })
      .then(res => {
        const productList = res.data.content || []
        setProducts(productList)
        setFilteredProducts(productList)
      })
      .catch(err => {
        console.error('PublicSellerStorePage error', err)
        if (!storeProfileLoaded) {
          setError(true)
        } else {
          setProductLoadError(true)
        }
      })
      .finally(() => setLoading(false))
  }, [slug])

  useEffect(() => {
    if (!searchQuery.trim()) {
      setFilteredProducts(products)
      return
    }
    const lowerQuery = searchQuery.toLowerCase()
    setFilteredProducts(
      products.filter(p =>
        p.name.toLowerCase().includes(lowerQuery) ||
        p.brand?.toLowerCase().includes(lowerQuery)
      )
    )
  }, [searchQuery, products])

  if (loading) {
    return (
      <div className="min-h-[50vh] flex items-center justify-center">
        <div className="text-center">
          <div className="animate-spin rounded-full h-10 w-10 border-b-2 border-blue-600 mx-auto mb-3" />
          <p className="text-slate-500 text-sm">Mağaza yükleniyor...</p>
        </div>
      </div>
    )
  }

  if (error || !profile) {
    return (
      <div className="min-h-[50vh] flex items-center justify-center">
        <div className="text-center">
          <Store className="w-16 h-16 text-slate-200 mx-auto mb-4" />
          <h2 className="text-xl font-semibold text-slate-700 mb-2">Mağaza Bulunamadı</h2>
          <p className="text-slate-500 mb-4">Bu mağaza mevcut değil veya askıya alınmış olabilir.</p>
          <Link to="/products" className="text-blue-600 hover:underline text-sm">Ürünlere Dön</Link>
        </div>
      </div>
    )
  }

  // Logo URL'ini düzelt — backend /uploads/ prefix'i verebilir
  const resolvedLogoUrl = profile.logoUrl
    ? (profile.logoUrl.startsWith('http') ? profile.logoUrl : `${window.location.origin}${profile.logoUrl}`)
    : null

  return (
    <div className="bg-slate-50 min-h-screen pb-20">
      {/* Store Header Banner */}
      <div className="bg-gradient-to-br from-slate-800 via-slate-900 to-gray-900 h-56 relative overflow-hidden">
        <div className="absolute inset-0 opacity-10"
          style={{ backgroundImage: 'url("https://images.unsplash.com/photo-1557683316-973673baf926?q=80&w=2000")', backgroundSize: 'cover', backgroundPosition: 'center' }}
        />
        <div className="absolute inset-0 bg-gradient-to-t from-slate-900/80 via-transparent to-transparent" />
        {/* Store name in banner */}
        <div className="absolute bottom-8 left-1/2 -translate-x-1/2 text-center">
          <p className="text-slate-400 text-xs uppercase tracking-widest font-semibold">Mağaza</p>
          <h1 className="text-3xl font-bold text-white mt-1 drop-shadow-lg">{profile.storeName}</h1>
        </div>
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 -mt-16 relative z-10">
        {/* Store Info Card */}
        <div className="bg-white rounded-3xl shadow-lg border border-slate-100 p-6 mb-10">
          <div className="flex flex-col md:flex-row items-center md:items-start gap-6">
            {/* Logo */}
            <div className="w-24 h-24 rounded-2xl bg-slate-50 border-2 border-slate-100 shadow-md shrink-0 flex items-center justify-center overflow-hidden">
              {resolvedLogoUrl && !logoError ? (
                <img
                  src={resolvedLogoUrl}
                  alt={`${profile.storeName} logosu`}
                  className="w-full h-full object-contain p-1"
                  onError={() => setLogoError(true)}
                />
              ) : (
                <Store className="w-12 h-12 text-slate-300" />
              )}
            </div>

            <div className="flex-1 text-center md:text-left">
              <div className="flex flex-wrap items-center justify-center md:justify-start gap-2 mb-3">
                <h2 className="text-2xl font-bold text-slate-900">{profile.storeName}</h2>
                <span className="bg-emerald-50 text-emerald-700 border border-emerald-100 text-xs font-semibold px-2.5 py-0.5 rounded-full">
                  ✓ Onaylı Satıcı
                </span>
              </div>

              <p className="text-slate-500 mb-4 max-w-2xl text-sm leading-relaxed">
                {profile.description || 'Bu mağaza henüz bir açıklama eklememiş.'}
              </p>

              <div className="flex flex-wrap items-center justify-center md:justify-start gap-4 text-sm text-slate-500">
                <div className="flex items-center gap-2">
                  <Mail className="w-4 h-4 text-blue-500" />
                  <span>{profile.contactEmail}</span>
                </div>
                <div className="flex items-center gap-2">
                  <ShoppingBag className="w-4 h-4 text-blue-500" />
                  <span>{products.length} Ürün</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        {/* Store Products */}
        <div>
          <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 mb-6">
            <h3 className="text-xl font-bold text-slate-900">Tüm Ürünler</h3>
            <div className="relative w-full sm:w-auto">
              <input
                type="text"
                value={searchQuery}
                onChange={e => setSearchQuery(e.target.value)}
                placeholder="Mağazada ara..."
                className="pl-10 pr-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none w-full sm:w-64 text-sm bg-white shadow-sm"
              />
              <Search className="w-4 h-4 text-slate-400 absolute left-3.5 top-1/2 -translate-y-1/2" />
            </div>
          </div>

          {productLoadError && (
            <div className="rounded-3xl border border-amber-200 bg-amber-50 p-6 mb-6 text-amber-900">
              <p className="font-semibold mb-1">Ürünler yüklenirken bir hata oluştu.</p>
              <p className="text-sm text-amber-800">Lütfen sayfayı yenileyin veya daha sonra tekrar deneyin.</p>
            </div>
          )}

          {filteredProducts.length > 0 ? (
            <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-5">
              {filteredProducts.map(product => (
                <ProductCard key={product.id} product={product} />
              ))}
            </div>
          ) : (
            <div className="text-center py-20 bg-white rounded-3xl border border-slate-100 shadow-sm">
              <Store className="w-16 h-16 text-slate-200 mx-auto mb-4" />
              <h3 className="text-xl font-semibold text-slate-700 mb-2">
                {searchQuery ? 'Sonuç Bulunamadı' : 'Henüz Ürün Yok'}
              </h3>
              <p className="text-slate-500 text-sm">
                {searchQuery ? 'Farklı bir arama terimi deneyin.' : 'Bu mağaza henüz bir ürün eklememiş.'}
              </p>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
