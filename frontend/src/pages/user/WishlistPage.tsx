/**
 * Vedat: Favorilerim sayfası.
 * Zustand wishlistStore'dan ürünleri gösterir.
 */
import { Link } from 'react-router-dom'
import { Heart, ShoppingCart, Trash2, ArrowLeft, Package } from 'lucide-react'
import { useWishlistStore } from '@/store/wishlistStore'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { cartApi } from '@/api/cart'
import { useCartStore } from '@/store/cartStore'
import { formatCurrency } from '@/lib/utils'
import toast from 'react-hot-toast'

export default function WishlistPage() {
  const { items, removeFromWishlist, clearWishlist } = useWishlistStore()
  const queryClient = useQueryClient()
  const { setCart, openCart } = useCartStore()

  const addToCartMutation = useMutation({
    mutationFn: (productId: number) => cartApi.addItem(productId, 1),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      toast.success('Sepete eklendi!')
      openCart()
    },
    onError: () => toast.error('Sepete eklenirken hata oluştu.'),
  })

  if (items.length === 0) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center">
        <div className="w-20 h-20 bg-red-50 rounded-full flex items-center justify-center mx-auto mb-6">
          <Heart className="h-10 w-10 text-red-300" />
        </div>
        <h1 className="text-2xl font-bold text-gray-900 mb-3">Favorileriniz Boş</h1>
        <p className="text-gray-500 mb-8">
          Beğendiğiniz ürünleri favorilere ekleyerek burada takip edin.
        </p>
        <Link
          to="/products"
          className="inline-flex items-center gap-2 bg-vedat-primary hover:bg-orange-500 text-white font-bold px-6 py-3 rounded-xl transition-all duration-200 shadow-lg shadow-orange-500/25 hover:scale-105"
        >
          <Package className="h-4 w-4" />
          Ürünleri Keşfet
        </Link>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      {/* Header */}
      <div className="flex items-center justify-between mb-8">
        <div className="flex items-center gap-3">
          <Link
            to="/"
            className="w-10 h-10 rounded-full bg-white shadow-sm border border-gray-200 flex items-center justify-center text-gray-600 hover:bg-gray-50 transition-colors"
          >
            <ArrowLeft className="h-4 w-4" />
          </Link>
          <div>
            <h1 className="text-2xl font-bold text-gray-900 flex items-center gap-2">
              <Heart className="h-6 w-6 text-red-500 fill-red-500" />
              Favorilerim
            </h1>
            <p className="text-sm text-gray-500 mt-0.5">{items.length} ürün</p>
          </div>
        </div>
        {items.length > 0 && (
          <button
            onClick={() => {
              if (confirm('Tüm favorileri silmek istediğinizden emin misiniz?')) {
                clearWishlist()
                toast('Tüm favoriler temizlendi', { icon: '🗑️' })
              }
            }}
            className="text-sm text-red-500 hover:text-red-600 hover:bg-red-50 px-3 py-1.5 rounded-lg transition-colors flex items-center gap-1.5"
          >
            <Trash2 className="h-4 w-4" />
            Tümünü Temizle
          </button>
        )}
      </div>

      {/* Product Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {items.map((item) => (
          <WishlistItemCard
            key={item.id}
            item={item}
            onRemove={() => {
              removeFromWishlist(item.id)
              toast('Favorilerden kaldırıldı', { icon: '💔' })
            }}
            onAddToCart={() => addToCartMutation.mutate(item.id)}
            isAddingToCart={addToCartMutation.isPending}
          />
        ))}
      </div>
    </div>
  )
}

interface WishlistItemCardProps {
  item: import('@/store/wishlistStore').WishlistItem
  onRemove: () => void
  onAddToCart: () => void
  isAddingToCart: boolean
}

function WishlistItemCard({ item, onRemove, onAddToCart, isAddingToCart }: WishlistItemCardProps) {
  return (
    <div className="bg-white rounded-2xl border border-gray-100 shadow-sm hover:shadow-lg transition-all duration-300 hover:-translate-y-0.5 overflow-hidden group flex flex-col">
      {/* Image */}
      <Link to={`/products/${item.id}`} className="block relative aspect-square overflow-hidden bg-gray-50">
        {item.mainImageUrl ? (
          <img
            src={item.mainImageUrl}
            alt={item.name}
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500"
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center text-5xl opacity-30">📦</div>
        )}
        {/* Remove button */}
        <button
          onClick={(e) => { e.preventDefault(); onRemove() }}
          className="absolute top-2.5 right-2.5 w-8 h-8 rounded-full bg-white shadow-md flex items-center justify-center text-red-400 hover:text-red-600 hover:bg-red-50 transition-all opacity-0 group-hover:opacity-100"
          title="Favorilerden kaldır"
        >
          <Heart className="h-4 w-4 fill-current" />
        </button>
      </Link>

      {/* Info */}
      <div className="p-4 flex flex-col gap-3 flex-1">
        <div>
          <p className="text-[10px] text-gray-400 uppercase tracking-wider font-semibold">{item.brand}</p>
          <Link to={`/products/${item.id}`}>
            <h3 className="font-semibold text-gray-900 text-sm line-clamp-2 leading-snug hover:text-vedat-primary transition-colors mt-0.5">
              {item.name}
            </h3>
          </Link>
        </div>

        <div className="flex items-center justify-between mt-auto">
          <p className="text-lg font-bold text-gray-900">{formatCurrency(item.price)}</p>
          <button
            onClick={onAddToCart}
            disabled={isAddingToCart}
            className="flex items-center gap-1.5 bg-vedat-primary hover:bg-orange-500 text-white text-xs font-semibold px-3 py-2 rounded-xl transition-all duration-200 shadow-sm hover:shadow-md disabled:opacity-50"
          >
            <ShoppingCart className="h-3.5 w-3.5" />
            Sepete Ekle
          </button>
        </div>
      </div>
    </div>
  )
}
