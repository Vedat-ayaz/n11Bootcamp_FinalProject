import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { productsApi } from '@/api/products'
import { formatCurrency } from '@/lib/utils'
import { ShoppingCart, Star, ChevronRight, Zap, Shield, Truck, RefreshCw, Sparkles, TrendingUp, ArrowRight, Heart, Store } from 'lucide-react'
import { cartApi } from '@/api/cart'
import { useCartStore } from '@/store/cartStore'
import { useState } from 'react'
import toast from 'react-hot-toast'
import { useCatalogCategories } from '@/hooks/useCatalogCategories'
import { useAuthStore } from '@/store/authStore'

const FEATURES = [
  { icon: Truck,     label: 'Ücretsiz Kargo',  sub: '500₺ üzeri siparişler',  color: 'text-blue-500',    bg: 'bg-blue-50' },
  { icon: Shield,    label: 'Güvenli Ödeme',   sub: 'SSL & iyzico güvencesi', color: 'text-emerald-500', bg: 'bg-emerald-50' },
  { icon: RefreshCw, label: '30 Gün İade',     sub: 'Koşulsuz iade hakkı',    color: 'text-purple-500',  bg: 'bg-purple-50' },
  { icon: Zap,       label: 'Hızlı Teslimat',  sub: '1-3 iş günü teslimat',   color: 'text-amber-500',   bg: 'bg-amber-50' },
]

function ProductCard({ product }: { product: any }) {
  const queryClient = useQueryClient()
  const { setCart, openCart } = useCartStore()
  const [isWished, setIsWished] = useState(false)

  const addMutation = useMutation({
    mutationFn: () => cartApi.addItem(product.id, 1),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      toast.success('Sepete eklendi!')
      openCart()
    },
  })

  const discount = product.discountedPrice
    ? Math.round(((product.price - product.discountedPrice) / product.price) * 100)
    : 0

  const outOfStock = product.satilabilirStok === 0

  return (
    <div className="group bg-white rounded-2xl border border-gray-100 hover:border-gray-200 shadow-sm hover:shadow-xl hover:shadow-gray-200/60 transition-all duration-300 hover:-translate-y-1 overflow-hidden flex flex-col">
      <Link to={`/products/${product.id}`} className="block relative">
        {/* Image container */}
        <div className="aspect-square bg-gradient-to-br from-gray-50 to-gray-100 relative overflow-hidden">
          {(product.images?.[0]?.imageUrl || product.mainImageUrl) ? (
            <img
              src={product.images?.[0]?.imageUrl || product.mainImageUrl || ''}
              alt={product.name}
              className="object-cover w-full h-full group-hover:scale-110 transition-transform duration-500"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center">
              <span className="text-5xl opacity-40">📦</span>
            </div>
          )}

          {/* Overlays */}
          {discount > 0 && (
            <div className="absolute top-2.5 left-2.5 bg-red-500 text-white text-[11px] font-bold px-2 py-0.5 rounded-full shadow-lg">
              -{discount}%
            </div>
          )}
          {outOfStock && (
            <div className="absolute inset-0 bg-black/50 backdrop-blur-[1px] flex items-center justify-center">
              <span className="bg-white/90 text-gray-700 text-xs font-bold px-4 py-1.5 rounded-full shadow-lg">
                Stok Yok
              </span>
            </div>
          )}

          {/* Wishlist button */}
          <button
            onClick={e => { e.preventDefault(); setIsWished(v => !v) }}
            className="absolute top-2.5 right-2.5 w-7 h-7 rounded-full bg-white/90 backdrop-blur-sm shadow-md flex items-center justify-center opacity-0 group-hover:opacity-100 transition-all duration-200 hover:scale-110 active:scale-95"
          >
            <Heart className={`h-3.5 w-3.5 transition-colors ${isWished ? 'fill-red-500 text-red-500' : 'text-gray-400'}`} />
          </button>

          {/* Hover overlay */}
          <div className="absolute inset-x-0 bottom-0 h-16 bg-gradient-to-t from-black/20 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300" />
        </div>

        {/* Info */}
        <div className="p-3 pb-0">
          <p className="text-[10px] font-semibold text-gray-400 uppercase tracking-wider mb-1 truncate">{product.categorySlug}</p>
          <h3 className="text-sm font-semibold text-gray-800 line-clamp-2 min-h-[2.5rem] leading-snug group-hover:text-gray-900 transition-colors">
            {product.name}
          </h3>
        </div>
      </Link>

      <div className="p-3 pt-2 flex flex-col gap-2 mt-auto">
        {/* Stars — gerçek rating */}
        <div className="flex items-center gap-1">
          {[1,2,3,4,5].map(s => (
            <Star key={s} className={`h-3 w-3 ${s <= Math.round(product.averageRating ?? 0) ? 'fill-amber-400 text-amber-400' : 'text-gray-200'}`} />
          ))}
          <span className="text-[10px] text-gray-400 ml-0.5">({product.reviewCount ?? 0})</span>
        </div>

        {/* Price + CTA */}
        <div className="flex items-end justify-between gap-2">
          <div>
            {product.discountedPrice ? (
              <>
                <p className="text-[11px] text-gray-400 line-through leading-none">{formatCurrency(product.price)}</p>
                <p className="text-lg font-bold text-vedat-primary leading-none mt-0.5">{formatCurrency(product.discountedPrice)}</p>
              </>
            ) : (
              <p className="text-lg font-bold text-gray-900 leading-none">{formatCurrency(product.price)}</p>
            )}
          </div>
          <button
            onClick={() => addMutation.mutate()}
            disabled={addMutation.isPending || outOfStock}
            className="flex items-center gap-1.5 bg-vedat-primary hover:bg-orange-500 text-white text-xs font-semibold px-3 py-2 rounded-xl transition-all duration-200 shadow-sm hover:shadow-md hover:shadow-orange-500/30 active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed shrink-0"
          >
            <ShoppingCart className="h-3.5 w-3.5" />
            {addMutation.isPending ? '...' : 'Ekle'}
          </button>
        </div>
      </div>
    </div>
  )
}

function SkeletonCard() {
  return (
    <div className="bg-white rounded-2xl border border-gray-100 overflow-hidden">
      <div className="aspect-square skeleton" />
      <div className="p-3 space-y-2">
        <div className="h-2.5 skeleton rounded-full w-1/3" />
        <div className="h-4 skeleton rounded w-3/4" />
        <div className="h-4 skeleton rounded w-1/2" />
        <div className="h-8 skeleton rounded-xl" />
      </div>
    </div>
  )
}

export default function HomePage() {
  const { data: productsData, isLoading } = useQuery({
    queryKey: ['products', 'home'],
    queryFn: () => productsApi.list({ size: 12 }),
  })
  const { catalogCategories } = useCatalogCategories()
  const { isAuthenticated, isSeller } = useAuthStore()

  const products = productsData?.data?.content ?? []

  return (
    <div className="min-h-screen">

      {/* ── Hero ─────────────────────────────────────────────── */}
      <section className="relative bg-gray-900 overflow-hidden">
        {/* Background decorations */}
        <div className="absolute inset-0 bg-dot-pattern opacity-40" />
        <div className="absolute top-0 left-1/4 w-96 h-96 bg-vedat-primary/15 rounded-full blur-3xl" />
        <div className="absolute bottom-0 right-1/4 w-72 h-72 bg-orange-600/10 rounded-full blur-3xl" />

        <div className="relative max-w-7xl mx-auto px-4 py-16 sm:py-20 flex flex-col md:flex-row items-center gap-10">
          {/* Text */}
          <div className="flex-1 animate-fade-in-up">
            <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-vedat-primary/15 border border-vedat-primary/25 text-orange-400 text-xs font-semibold mb-5">
              <Sparkles className="h-3.5 w-3.5" />
              Yeni Sezon Koleksiyonu Geldi
            </div>

            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold text-white leading-tight mb-5 font-['Outfit']">
              Milyonlarca Ürün,{' '}
              <span className="text-gradient">Tek Adreste</span>
            </h1>

            <p className="text-gray-400 text-base sm:text-lg mb-8 leading-relaxed max-w-lg">
              En uygun fiyatlar, hızlı teslimat ve güvenli ödeme ile alışverişin keyfini çıkarın.
            </p>

            <div className="flex flex-wrap gap-3">
              <Link
                to="/products"
                className="inline-flex items-center gap-2 bg-vedat-primary hover:bg-orange-500 text-white font-bold px-6 py-3 rounded-xl transition-all duration-200 shadow-xl shadow-orange-500/30 hover:shadow-orange-500/50 hover:scale-105 active:scale-95 btn-shine"
              >
                <TrendingUp className="h-4 w-4" />
                Alışverişe Başla
                <ArrowRight className="h-4 w-4" />
              </Link>
              {!isAuthenticated && (
                <Link
                  to="/register"
                  className="inline-flex items-center gap-2 bg-white/10 hover:bg-white/15 text-white font-semibold px-6 py-3 rounded-xl border border-white/20 hover:border-white/30 transition-all duration-200 backdrop-blur-sm"
                >
                  Üye Ol, Kazan
                </Link>
              )}
              {!isSeller() && (
                <Link
                  to="/seller-register"
                  className="inline-flex items-center gap-2 bg-white/10 hover:bg-white/15 text-white font-semibold px-6 py-3 rounded-xl border border-white/20 hover:border-white/30 transition-all duration-200 backdrop-blur-sm"
                >
                  <Store className="h-4 w-4" />
                  Satıcı Ol
                </Link>
              )}
            </div>

            {/* Stats row */}
            <div className="flex items-center gap-6 mt-8 pt-8 border-t border-white/10">
              {[
                { value: '2M+', label: 'Ürün' },
                { value: '500K+', label: 'Müşteri' },
                { value: '4.9★', label: 'Puan' },
              ].map(stat => (
                <div key={stat.label}>
                  <p className="text-xl font-bold text-white font-['Outfit']">{stat.value}</p>
                  <p className="text-xs text-gray-500">{stat.label}</p>
                </div>
              ))}
            </div>
          </div>

          {/* Category grid */}
          <div className="flex-1 grid grid-cols-3 gap-3 max-w-xs w-full animate-fade-in-up" style={{ animationDelay: '0.1s' }}>
            {catalogCategories.map((cat) => (
              <Link
                key={cat.slug}
                to={`/products?category=${cat.slug}`}
                className={`relative bg-gradient-to-br ${cat.heroColor} rounded-2xl p-4 text-center
                  hover:scale-110 hover:-translate-y-1 transition-all duration-300 cursor-pointer
                  shadow-lg ${cat.heroShadow} group overflow-hidden`}
              >
                <div className="absolute inset-0 bg-white/0 group-hover:bg-white/10 transition-colors duration-300 rounded-2xl" />
                <div className="text-2xl mb-1.5 group-hover:scale-110 transition-transform duration-300">
                  {cat.emoji}
                </div>
                <p className="text-white text-[11px] font-semibold leading-tight">{cat.name}</p>
              </Link>
            ))}
          </div>
        </div>
      </section>

      {/* ── Features bar ─────────────────────────────────────── */}
      <section className="bg-white border-b border-gray-100 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-5 grid grid-cols-2 md:grid-cols-4 gap-1">
          {FEATURES.map((f) => (
            <div key={f.label} className="flex items-center gap-3 px-4 py-3 rounded-xl hover:bg-gray-50 transition-colors group cursor-default">
              <div className={`w-10 h-10 ${f.bg} rounded-xl flex items-center justify-center shrink-0 group-hover:scale-110 transition-transform duration-200`}>
                <f.icon className={`h-5 w-5 ${f.color}`} />
              </div>
              <div>
                <p className="text-sm font-bold text-gray-900">{f.label}</p>
                <p className="text-[11px] text-gray-500 leading-snug">{f.sub}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* ── Products ─────────────────────────────────────────── */}
      <section className="max-w-7xl mx-auto px-4 py-12">
        <div className="flex items-end justify-between mb-8">
          <div>
            <div className="flex items-center gap-2 mb-2">
              <div className="w-1 h-6 bg-gradient-to-b from-vedat-primary to-orange-400 rounded-full" />
              <h2 className="text-2xl sm:text-3xl font-bold text-gray-900">Öne Çıkan Ürünler</h2>
            </div>
            <p className="text-gray-500 text-sm ml-4">En popüler ve indirimli ürünleri keşfet</p>
          </div>
          <Link
            to="/products"
            className="hidden sm:flex items-center gap-1.5 text-vedat-primary hover:text-orange-600 text-sm font-semibold transition-colors group"
          >
            Tümünü Gör
            <ChevronRight className="h-4 w-4 group-hover:translate-x-1 transition-transform" />
          </Link>
        </div>

        <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          {isLoading
            ? Array.from({ length: 8 }).map((_, i) => <SkeletonCard key={i} />)
            : products.map(product => <ProductCard key={product.id} product={product} />)
          }
        </div>

        <div className="text-center mt-8 sm:hidden">
          <Link to="/products" className="btn-primary inline-flex items-center gap-2">
            Tüm Ürünleri Gör <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </section>

      {/* ── CTA Banner ───────────────────────────────────────── */}
      <section className="max-w-7xl mx-auto px-4 pb-14">
        <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-gray-900 via-gray-800 to-gray-900 p-10 text-center">
          {/* Decorations */}
          <div className="absolute top-0 left-1/2 -translate-x-1/2 w-64 h-64 bg-vedat-primary/20 rounded-full blur-3xl" />
          <div className="absolute -top-6 -right-6 w-32 h-32 bg-orange-500/10 rounded-full blur-2xl" />
          <div className="absolute -bottom-6 -left-6 w-24 h-24 bg-amber-500/10 rounded-full blur-2xl" />

          <div className="relative">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-vedat-primary/20 border border-vedat-primary/30 text-orange-400 text-xs font-bold mb-4">
              <Sparkles className="h-3.5 w-3.5" />
              ÖZEL TEKLİF
            </div>
            <h3 className="text-3xl font-bold text-white mb-2 font-['Outfit']">
              İlk Alışverişinizde{' '}
              <span className="text-gradient">%20 İndirim!</span>
            </h3>
            <p className="text-gray-400 mb-6 text-sm">
              <span className="bg-white/10 px-3 py-1 rounded-lg font-mono font-bold text-white">VEDAT20</span>
              {' '}kupon kodunu kullanın
            </p>
            {!isAuthenticated ? (
              <Link
                to="/register"
                className="inline-flex items-center gap-2 bg-vedat-primary hover:bg-orange-500 text-white font-bold px-8 py-3 rounded-xl transition-all duration-200 shadow-xl shadow-orange-500/30 hover:scale-105 active:scale-95 btn-shine"
              >
                Hemen Üye Ol
                <ArrowRight className="h-4 w-4" />
              </Link>
            ) : (
              <Link
                to="/products"
                className="inline-flex items-center gap-2 bg-vedat-primary hover:bg-orange-500 text-white font-bold px-8 py-3 rounded-xl transition-all duration-200 shadow-xl shadow-orange-500/30 hover:scale-105 active:scale-95 btn-shine"
              >
                <TrendingUp className="h-4 w-4" />
                Alışverişe Devam Et
                <ArrowRight className="h-4 w-4" />
              </Link>
            )}
          </div>
        </div>
      </section>
    </div>
  )
}
