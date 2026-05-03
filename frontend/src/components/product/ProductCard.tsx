
import { Link } from 'react-router-dom'
import { ShoppingCart } from 'lucide-react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { cartApi } from '@/api/cart'
import { useCartStore } from '@/store/cartStore'
import { formatCurrency } from '@/lib/utils'
import toast from 'react-hot-toast'
import type { Product } from '@/types'

interface ProductCardProps {
  product: Product
}

export default function ProductCard({ product }: ProductCardProps) {
  const queryClient = useQueryClient()
  const { setCart, openCart } = useCartStore()

  const addMutation = useMutation({
    mutationFn: (productId: number) => cartApi.addItem(productId, 1),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      toast.success('Sepete eklendi!')
      openCart()
    },
  })

  const mainImage = product.images?.[0]?.imageUrl || product.mainImageUrl
  // satilabilirStok = stockQuantity - reservedStock, list API sadece bunu döner
  const outOfStock = (product.satilabilirStok ?? product.stockQuantity ?? 0) === 0
  const categoryLabel = product.categoryName || product.categorySlug || ''

  return (
    <div className="card hover:shadow-md transition-shadow group flex flex-col h-full bg-white rounded-2xl overflow-hidden border border-slate-100">
      <Link to={`/products/${product.id}`} className="block relative aspect-square overflow-hidden bg-slate-50">
        {mainImage ? (
          <img 
            src={mainImage} 
            alt={product.name}
            className="object-cover w-full h-full group-hover:scale-105 transition-transform duration-300" 
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center text-4xl">📦</div>
        )}
        
        {outOfStock && (
          <div className="absolute inset-0 bg-black/40 flex items-center justify-center">
            <span className="bg-white text-gray-700 text-xs font-bold px-2 py-1 rounded-full">Stok Yok</span>
          </div>
        )}
      </Link>

      <div className="p-4 flex flex-col flex-1">
        <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest mb-1">{categoryLabel}</p>
        <Link to={`/products/${product.id}`}>
          <h3 className="text-sm font-semibold text-slate-800 line-clamp-2 mb-3 hover:text-blue-600 transition-colors min-h-[2.5rem]">
            {product.name}
          </h3>
        </Link>
        
        <div className="flex items-center justify-between mt-auto pt-3 border-t border-slate-50">
          <div>
            {product.discountedPrice ? (
              <>
                <p className="text-[10px] text-gray-400 line-through leading-none">{formatCurrency(product.price)}</p>
                <p className="text-sm font-bold text-orange-500 leading-none mt-0.5">{formatCurrency(product.discountedPrice)}</p>
              </>
            ) : (
              <p className="text-sm font-bold text-blue-600">{formatCurrency(product.price)}</p>
            )}
          </div>
          <button
            onClick={(e) => {
              e.preventDefault()
              addMutation.mutate(product.id)
            }}
            disabled={addMutation.isPending || outOfStock}
            className="p-2 rounded-lg bg-slate-50 text-slate-600 hover:bg-blue-600 hover:text-white transition-all disabled:opacity-30 disabled:hover:bg-slate-50 disabled:hover:text-slate-600"
            title="Sepete Ekle"
          >
            <ShoppingCart className="h-4 w-4" />
          </button>
        </div>
      </div>
    </div>
  )
}
