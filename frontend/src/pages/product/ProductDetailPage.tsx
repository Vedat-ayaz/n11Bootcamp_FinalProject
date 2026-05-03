import { useParams, Link } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { productsApi } from '@/api/products'
import { sellerApi } from '@/api/seller.api'
import { cartApi } from '@/api/cart'
import { useCartStore } from '@/store/cartStore'
import { useWishlistStore } from '@/store/wishlistStore'
import { formatCurrency } from '@/lib/utils'
import { ShoppingCart, Star, Shield, Truck, ChevronRight, Plus, Minus, AlertCircle, Store, Heart } from 'lucide-react'
import { useState } from 'react'
import toast from 'react-hot-toast'

export default function ProductDetailPage() {
  const { id } = useParams<{ id: string }>()
  const [qty, setQty] = useState(1)
  const [selectedColor, setSelectedColor] = useState<string | null>(null)
  const [selectedSize, setSelectedSize] = useState<string | null>(null)
  const queryClient = useQueryClient()
  const { setCart, openCart } = useCartStore()

  // Vedat: BFF yerine dogrudan servis cagrisi — API Gateway BFF route'u tanimli degil
  const { data: productData, isLoading, isError } = useQuery({
    queryKey: ['product-detail', id],
    queryFn: () => productsApi.detail(Number(id)),
    enabled: !!id,
  })

  const { data: reviewsData } = useQuery({
    queryKey: ['product-reviews', id],
    queryFn: () => productsApi.reviews(Number(id)),
    enabled: !!id,
  })

  const { data: similarData } = useQuery({
    queryKey: ['product-similar', id],
    queryFn: () => productsApi.benzerUrunler(Number(id), 4),
    enabled: !!id,
  })

  const product         = productData?.data
  const reviews         = reviewsData?.data ?? []
  const similarProducts = similarData?.data ?? []

  // Satıcı mağaza profili — sellerId varsa slug bilgisi için çek
  const { data: sellerRes } = useQuery({
    queryKey: ['seller-public-profile-by-userId', product?.sellerId],
    queryFn: () => sellerApi.getByUserId(product!.sellerId!),
    enabled: !!product?.sellerId,
  })

  const sellerProfile = sellerRes?.data

  const { addToWishlist, removeFromWishlist, isInWishlist } = useWishlistStore()
  const wished = product ? isInWishlist(product.id) : false

  function handleWishlistToggle() {
    if (!product) return
    if (wished) {
      removeFromWishlist(product.id)
      toast('Favorilerden kaldırıldı', { icon: '💔' })
    } else {
      addToWishlist({
        id: product.id,
        name: product.name,
        price: product.price,
        mainImageUrl: product.images?.[0]?.imageUrl || product.mainImageUrl || null,
        brand: product.brand,
        categorySlug: product.categorySlug,
        addedAt: new Date().toISOString(),
      })
      toast.success('Favorilere eklendi!')
    }
  }

  const reviewCount = reviews.length
  const avgRating   = reviewCount > 0
    ? (reviews.reduce((acc, r) => acc + r.rating, 0) / reviewCount).toFixed(1)
    : '0.0'

  const addMutation = useMutation({
    mutationFn: () => cartApi.addItem(Number(id), qty),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      toast.success(`${qty} ürün sepete eklendi!`)
      openCart()
    },
    onError: () => toast.error('Sepete eklenirken bir hata oluştu.')
  })

  if (isLoading) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-8">
        <div className="grid md:grid-cols-2 gap-8 animate-pulse">
          <div className="aspect-square bg-gray-200 rounded-2xl" />
          <div className="space-y-4">
            <div className="h-6 bg-gray-200 rounded w-1/3" />
            <div className="h-8 bg-gray-200 rounded w-3/4" />
            <div className="h-10 bg-gray-200 rounded w-1/3" />
          </div>
        </div>
      </div>
    )
  }

  if (isError || !product) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-20 text-center">
        <AlertCircle className="h-16 w-16 text-red-400 mx-auto mb-4 opacity-60" />
        <h2 className="text-2xl font-bold text-gray-800 mb-2">Ürün Bulunamadı</h2>
        <p className="text-gray-500 mb-6">Bu ürün mevcut değil veya kaldırılmış olabilir.</p>
        <Link to="/products" className="btn-primary inline-flex items-center gap-2">
          <ChevronRight className="h-4 w-4 rotate-180" /> Ürünlere Dön
        </Link>
      </div>
    )
  }

  const inStock = product.satilabilirStok > 0

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-1.5 text-sm text-gray-500 mb-6">
        <Link to="/" className="hover:text-vedat-primary transition-colors">Ana Sayfa</Link>
        <ChevronRight className="h-3 w-3" />
        <Link to="/products" className="hover:text-vedat-primary transition-colors">Ürünler</Link>
        <ChevronRight className="h-3 w-3" />
        <span className="text-gray-700">{product.categoryName}</span>
        <ChevronRight className="h-3 w-3" />
        <span className="text-gray-900 font-medium truncate max-w-[200px]">{product.name}</span>
      </nav>

      <div className="grid md:grid-cols-2 gap-10 mb-16">
        {/* Image */}
        <div className="space-y-4">
          <div className="aspect-square bg-gray-50 rounded-3xl overflow-hidden flex items-center justify-center shadow-inner relative group">
            {(product.images?.[0]?.imageUrl || product.mainImageUrl) ? (
              <img
                src={product.images?.[0]?.imageUrl || product.mainImageUrl || ''}
                alt={product.name}
                className="object-cover w-full h-full transition-transform duration-500 group-hover:scale-105"
              />
            ) : (
              <span className="text-6xl opacity-30">📦</span>
            )}
          </div>
          {product.images && product.images.length > 1 && (
            <div className="flex gap-3">
              {product.images.slice(0, 5).map(img => (
                <div key={img.id} className="w-20 h-20 bg-gray-50 rounded-xl overflow-hidden cursor-pointer border-2 border-transparent hover:border-vedat-primary transition-all">
                  <img src={img.imageUrl} alt="" className="object-cover w-full h-full" />
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Info */}
        <div className="flex flex-col justify-center">
          <p className="text-sm font-semibold text-vedat-primary uppercase tracking-widest mb-2">{product.brand || product.categoryName}</p>
          <h1 className="text-3xl sm:text-4xl font-extrabold text-gray-900 tracking-tight leading-tight mb-4">{product.name}</h1>

          {/* Rating */}
          <div className="flex items-center gap-3 mb-6">
            <div className="flex items-center gap-1">
              {[1,2,3,4,5].map(s => (
                <Star key={s} className={`h-5 w-5 ${s <= Math.round(Number(avgRating)) ? 'fill-yellow-400 text-yellow-400' : 'fill-gray-200 text-gray-200'}`} />
              ))}
            </div>
            <span
              className="text-sm font-medium text-gray-500 cursor-pointer hover:text-vedat-primary transition-colors"
              onClick={() => document.getElementById('reviews-section')?.scrollIntoView({ behavior: 'smooth' })}
            >
              {avgRating} ({reviewCount} Değerlendirme)
            </span>
          </div>

          {/* Price */}
          <div className="mb-6">
            <p className="text-4xl font-extrabold text-gray-900 tracking-tight">{formatCurrency(product.price)}</p>
          </div>

          {/* Colors */}
          {product.availableColors && product.availableColors.length > 0 && (
            <div className="mb-6">
              <p className="text-sm font-bold text-gray-900 mb-3 uppercase tracking-wider">Renk Seçeneği</p>
              <div className="flex flex-wrap gap-2">
                {product.availableColors.map(color => (
                  <button
                    key={color}
                    onClick={() => setSelectedColor(color)}
                    className={`px-4 py-2 rounded-xl border-2 transition-all font-medium text-sm ${
                      selectedColor === color 
                        ? 'border-vedat-primary bg-vedat-primary/5 text-vedat-primary shadow-sm' 
                        : 'border-gray-100 bg-gray-50 text-gray-600 hover:border-gray-200'
                    }`}
                  >
                    {color}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Sizes */}
          {product.availableSizes && product.availableSizes.length > 0 && (
            <div className="mb-8">
              <p className="text-sm font-bold text-gray-900 mb-3 uppercase tracking-wider">Beden / Ölçü</p>
              <div className="flex flex-wrap gap-2">
                {product.availableSizes.map(size => (
                  <button
                    key={size}
                    onClick={() => setSelectedSize(size)}
                    className={`w-12 h-12 flex items-center justify-center rounded-xl border-2 transition-all font-bold text-sm ${
                      selectedSize === size 
                        ? 'border-vedat-primary bg-vedat-primary/5 text-vedat-primary shadow-sm' 
                        : 'border-gray-100 bg-gray-50 text-gray-600 hover:border-gray-200'
                    }`}
                  >
                    {size}
                  </button>
                ))}
              </div>
            </div>
          )}

          {/* Stock */}
          <div className={`inline-flex items-center gap-2 px-4 py-2 rounded-xl text-sm font-semibold mb-8 w-max ${inStock ? 'bg-emerald-50 text-emerald-700 border border-emerald-100' : 'bg-rose-50 text-rose-700 border border-rose-100'}`}>
            <div className={`w-2.5 h-2.5 rounded-full animate-pulse ${inStock ? 'bg-emerald-500' : 'bg-rose-500'}`} />
            {inStock ? `Stokta var (${product.satilabilirStok} adet)` : 'Stok tükendi'}
          </div>

          {/* Quantity + Add to cart */}
          {inStock && (
            <div className="flex items-stretch gap-4 mb-8">
              <div className="flex items-center bg-gray-50 border border-gray-200 rounded-2xl p-1">
                <button onClick={() => setQty(q => Math.max(1, q - 1))}
                  className="p-3 hover:bg-white rounded-xl transition-colors text-gray-600 shadow-sm">
                  <Minus className="h-5 w-5" />
                </button>
                <span className="w-12 text-center font-bold text-gray-900">{qty}</span>
                <button onClick={() => setQty(q => Math.min(product.satilabilirStok, q + 1))}
                  className="p-3 hover:bg-white rounded-xl transition-colors text-gray-600 shadow-sm">
                  <Plus className="h-5 w-5" />
                </button>
              </div>
              <button
                onClick={() => addMutation.mutate()}
                disabled={addMutation.isPending}
                className="btn-primary flex-1 flex items-center justify-center gap-3 text-lg font-semibold rounded-2xl shadow-xl shadow-vedat-primary/30 transition-all hover:-translate-y-0.5 hover:shadow-2xl hover:shadow-vedat-primary/40 active:translate-y-0"
              >
                <ShoppingCart className="h-6 w-6" />
                {addMutation.isPending ? 'Ekleniyor...' : 'Sepete Ekle'}
              </button>
            </div>
          )}

          {/* Satıcı Mağaza Bilgisi */}
          {product.sellerId && (
            <div className="mb-6 p-4 bg-gray-50 rounded-2xl border border-gray-100">
              <p className="text-xs text-gray-400 mb-1 uppercase tracking-wider font-semibold">Satıcı</p>
              <Link
                to={sellerProfile?.storeSlug ? `/seller-store/${sellerProfile.storeSlug}` : '#'}
                className={`flex items-center gap-2 font-semibold transition-colors group ${
                  sellerProfile?.storeSlug ? 'text-vedat-primary hover:text-orange-600' : 'text-gray-400 cursor-not-allowed'
                }`}
              >
                <Store className="h-4 w-4 group-hover:scale-110 transition-transform" />
                <span className="text-sm hover:underline">
                  {sellerProfile?.storeName || product.storeName || `Mağaza #${product.sellerId}`}
                </span>
                <ChevronRight className="h-3 w-3 ml-auto" />
              </Link>
            </div>
          )}

          {/* Favori butonu */}
          <button
            onClick={handleWishlistToggle}
            className={`flex items-center gap-2 text-sm font-medium mb-6 px-4 py-2 rounded-xl border transition-all ${
              wished
                ? 'bg-red-50 text-red-500 border-red-200 hover:bg-red-100'
                : 'bg-gray-50 text-gray-500 border-gray-200 hover:bg-gray-100 hover:text-red-500'
            }`}
          >
            <Heart className={`h-4 w-4 ${wished ? 'fill-red-500 text-red-500' : ''}`} />
            {wished ? 'Favorilerden Kaldır' : 'Favorilere Ekle'}
          </button>

          {/* Trust badges */}
          <div className="grid grid-cols-2 gap-4 pt-6 border-t border-gray-100">
            {[
              { icon: Shield, title: 'Güvenli Ödeme', desc: 'SSL Korumalı' },
              { icon: Truck,  title: 'Hızlı Teslimat', desc: 'Aynı gün kargo' },
            ].map(b => (
              <div key={b.title} className="flex items-center gap-3">
                <div className="bg-blue-50 text-blue-600 p-2.5 rounded-xl">
                  <b.icon className="h-5 w-5" />
                </div>
                <div>
                  <p className="font-semibold text-gray-900 text-sm">{b.title}</p>
                  <p className="text-xs text-gray-500">{b.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Description */}
      <div className="bg-white rounded-3xl p-8 sm:p-10 shadow-sm border border-gray-100 mb-12">
        <h2 className="text-2xl font-bold text-gray-900 mb-6">Ürün Detayları</h2>
        <div className="prose max-w-none text-gray-600 leading-relaxed">
          {product.description?.split('\n').map((line, i) => <p key={i}>{line}</p>) || 'Ürün açıklaması mevcut değil.'}
        </div>
      </div>

      {/* Reviews */}
      <div id="reviews-section" className="bg-white rounded-3xl p-8 sm:p-10 shadow-sm border border-gray-100 mb-12">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-6 mb-10 pb-8 border-b border-gray-100">
          <div>
            <h2 className="text-2xl font-bold text-gray-900">Kullanıcı Değerlendirmeleri</h2>
            <p className="text-gray-500 mt-1 text-sm">Gerçek müşterilerimizin ürün hakkındaki görüşleri</p>
          </div>
          <div className="flex items-center gap-6 bg-gray-50 p-6 rounded-2xl">
            <div className="text-center">
              <p className="text-5xl font-black text-gray-900 tracking-tighter">{avgRating}</p>
              <p className="text-sm font-medium text-gray-500 mt-1">5 üzerinden</p>
            </div>
            <div className="w-px h-16 bg-gray-200"></div>
            <div>
              <div className="flex items-center gap-1 text-yellow-400 mb-2">
                {[1,2,3,4,5].map(s => (
                  <Star key={s} className={`h-5 w-5 ${s <= Math.round(Number(avgRating)) ? 'fill-current' : 'fill-gray-200 text-gray-200'}`} />
                ))}
              </div>
              <p className="text-sm font-medium text-gray-600">{reviewCount} Toplam Değerlendirme</p>
            </div>
          </div>
        </div>

        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {reviews.length === 0 ? (
            <div className="col-span-full text-center py-12 bg-gray-50 rounded-2xl">
              <p className="text-gray-500 font-medium">Bu ürün için henüz değerlendirme yapılmamış.</p>
              <p className="text-sm text-gray-400 mt-1">İlk değerlendiren siz olun!</p>
            </div>
          ) : (
            reviews.map(review => (
              <div key={review.id} className="bg-white border border-gray-100 p-6 rounded-2xl shadow-sm hover:shadow-md transition-shadow">
                <div className="flex justify-between items-start mb-4">
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-full bg-gradient-to-br from-vedat-primary to-blue-600 flex items-center justify-center font-bold text-white shadow-inner">
                      {review.userName.charAt(0).toUpperCase()}
                    </div>
                    <div>
                      <span className="block font-bold text-gray-900 text-sm">{review.userName}</span>
                      <span className="flex items-center gap-1 text-[10px] text-emerald-600 font-semibold mt-0.5">
                        <Shield className="w-3 h-3" /> Doğrulanmış
                      </span>
                    </div>
                  </div>
                  <span className="text-xs font-medium text-gray-400 bg-gray-50 px-2 py-1 rounded-md">
                    {new Date(review.createdAt).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short', year: 'numeric' })}
                  </span>
                </div>
                <div className="flex items-center gap-0.5 mb-3">
                  {[1,2,3,4,5].map(s => (
                    <Star key={s} className={`h-4 w-4 ${s <= review.rating ? 'fill-yellow-400 text-yellow-400' : 'fill-gray-100 text-gray-100'}`} />
                  ))}
                </div>
                <p className="text-sm text-gray-600 leading-relaxed italic">"{review.comment}"</p>
              </div>
            ))
          )}
        </div>
      </div>

      {/* Similar Products */}
      {similarProducts.length > 0 && (
        <div className="pt-8">
          <div className="flex items-center justify-between mb-8">
            <h2 className="text-2xl font-bold text-gray-900">Bunlar da İlgini Çekebilir</h2>
          </div>
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            {similarProducts.slice(0, 4).map(simProduct => (
              <Link key={simProduct.id} to={`/products/${simProduct.id}`} className="group bg-white rounded-2xl p-4 border border-gray-100 hover:shadow-xl hover:border-vedat-primary/30 transition-all block">
                <div className="aspect-square bg-gray-50 rounded-xl mb-4 overflow-hidden relative">
                  {(simProduct.images?.[0]?.imageUrl || simProduct.mainImageUrl) ? (
                    <img src={simProduct.images?.[0]?.imageUrl || simProduct.mainImageUrl || ''} alt={simProduct.name} className="object-cover w-full h-full group-hover:scale-105 transition-transform duration-500" />
                  ) : (
                    <div className="w-full h-full flex items-center justify-center opacity-30 text-4xl">📦</div>
                  )}
                </div>
                <p className="text-xs font-semibold text-vedat-primary uppercase tracking-wider mb-1">{simProduct.brand || simProduct.categoryName}</p>
                <h3 className="font-bold text-gray-900 text-sm mb-2 line-clamp-2 leading-snug group-hover:text-vedat-primary transition-colors">{simProduct.name}</h3>
                <p className="font-extrabold text-gray-900">{formatCurrency(simProduct.price)}</p>
              </Link>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
