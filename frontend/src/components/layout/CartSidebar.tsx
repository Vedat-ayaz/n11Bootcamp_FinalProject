import { X, Trash2, Plus, Minus, ShoppingBag } from 'lucide-react'
import { Link } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useCartStore } from '@/store/cartStore'
import { cartApi } from '@/api/cart'
import { formatCurrency } from '@/lib/utils'
import { useEffect } from 'react'
import toast from 'react-hot-toast'

export default function CartSidebar() {
  const { cart: storedCart, isOpen, closeCart, setCart } = useCartStore()
  const queryClient = useQueryClient()

  const { data } = useQuery({
    queryKey: ['cart'],
    queryFn: () => cartApi.get(),
    enabled: isOpen,
  })

  useEffect(() => {
    if (data?.data) setCart(data.data)
  }, [data, setCart])

  const cart = data?.data ?? storedCart

  const updateMutation = useMutation({
    mutationFn: ({ cartItemId, quantity }: { cartItemId: string; quantity: number }) =>
      cartApi.updateItem(cartItemId, quantity),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
    },
  })

  const removeMutation = useMutation({
    mutationFn: (cartItemId: string) => cartApi.removeItem(cartItemId),
    onSuccess: (res) => {
      if (res.data) setCart(res.data)
      queryClient.invalidateQueries({ queryKey: ['cart'] })
      toast.success('Ürün sepetten çıkarıldı')
    },
  })

  if (!isOpen) return null

  return (
    <>
      <div className="fixed inset-0 bg-black/50 z-40" onClick={closeCart} />
      <div className="fixed right-0 top-0 h-full w-full max-w-md bg-white shadow-2xl z-50 flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-4 py-4 border-b border-gray-100">
          <div className="flex items-center gap-2">
            <ShoppingBag className="h-5 w-5 text-vedat-primary" />
            <h2 className="font-bold text-gray-900">Sepetim</h2>
            {cart && cart.items.length > 0 && (
              <span className="badge-orange">{cart.items.length} ürün</span>
            )}
          </div>
          <button onClick={closeCart} className="p-1 hover:bg-gray-100 rounded-lg transition-colors">
            <X className="h-5 w-5 text-gray-500" />
          </button>
        </div>

        {/* Items */}
        <div className="flex-1 overflow-y-auto p-4 space-y-3">
          {!cart || cart.items.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-full gap-4 text-gray-400">
              <ShoppingBag className="h-16 w-16 opacity-30" />
              <p className="text-sm">Sepetiniz boş</p>
              <Link to="/products" onClick={closeCart} className="btn-primary text-sm">
                Alışverişe Başla
              </Link>
            </div>
          ) : (
            cart.items.map(item => (
              <div key={item.cartItemId} className="flex gap-3 p-3 bg-gray-50 rounded-lg">
                <div className="w-16 h-16 bg-gray-200 rounded-lg shrink-0 flex items-center justify-center overflow-hidden text-gray-400 text-xs">
                  {item.mainImageUrl ? (
                    <img src={item.mainImageUrl} alt={item.productName} className="h-full w-full object-cover" />
                  ) : (
                    'Ürün'
                  )}
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-900 truncate">{item.productName}</p>
                  <p className="text-xs text-gray-500">{item.productSlug}</p>
                  <p className="text-sm font-bold text-vedat-primary mt-1">
                    {formatCurrency(item.unitPrice)}
                  </p>
                  <div className="flex items-center gap-2 mt-2">
                    <button
                      onClick={() => updateMutation.mutate({ cartItemId: item.cartItemId, quantity: item.quantity - 1 })}
                      disabled={item.quantity <= 1}
                      className="w-6 h-6 rounded border border-gray-300 flex items-center justify-center hover:bg-gray-100 disabled:opacity-40"
                    >
                      <Minus className="h-3 w-3" />
                    </button>
                    <span className="text-sm font-medium w-6 text-center">{item.quantity}</span>
                    <button
                      onClick={() => updateMutation.mutate({ cartItemId: item.cartItemId, quantity: item.quantity + 1 })}
                      className="w-6 h-6 rounded border border-gray-300 flex items-center justify-center hover:bg-gray-100"
                    >
                      <Plus className="h-3 w-3" />
                    </button>
                    <button
                      onClick={() => removeMutation.mutate(item.cartItemId)}
                      className="ml-auto p-1 text-red-400 hover:text-red-600 hover:bg-red-50 rounded"
                    >
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              </div>
            ))
          )}
        </div>

        {/* Footer */}
        {cart && cart.items.length > 0 && (
          <div className="border-t border-gray-100 p-4 space-y-3">
            <div className="space-y-1.5 text-sm">
              <div className="flex justify-between text-gray-600">
                <span>Ara Toplam</span>
                <span>{formatCurrency(cart.subtotal)}</span>
              </div>
              {cart.discountAmount > 0 && (
                <div className="flex justify-between text-green-600">
                  <span>İndirim ({cart.appliedCouponCode})</span>
                  <span>-{formatCurrency(cart.discountAmount)}</span>
                </div>
              )}
              <div className="flex justify-between font-bold text-base border-t border-gray-100 pt-2">
                <span>Toplam</span>
                <span className="text-vedat-primary">{formatCurrency(cart.totalAmount)}</span>
              </div>
            </div>
            <Link
              to="/checkout"
              onClick={closeCart}
              className="btn-primary w-full text-center block"
            >
              Siparişi Tamamla
            </Link>
          </div>
        )}
      </div>
    </>
  )
}
