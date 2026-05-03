import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { useQuery, useMutation } from '@tanstack/react-query'
import { cartApi } from '@/api/cart'
import { ordersApi } from '@/api/orders'
import { paymentApi } from '@/api/payment'
import { formatCurrency } from '@/lib/utils'
import { useNavigate } from 'react-router-dom'
import { useEffect, useState } from 'react'
import { CreditCard, Lock, MapPin, Plus, ShoppingBag, Trash2 } from 'lucide-react'
import toast from 'react-hot-toast'

const addressSchema = z.object({
  fullName:    z.string().min(3),
  phone:       z.string().min(10),
  addressLine: z.string().min(10),
  city:        z.string().min(2),
  district:    z.string().optional(),
  zipCode:     z.string().optional(),
})

const cardSchema = z.object({
  cardHolderName: z.string().optional(),
  cardNumber:     z.string().optional(),
  expireMonth:    z.string().optional(),
  expireYear:     z.string().optional(),
  cvc:            z.string().regex(/^\d{3,4}$/, 'Geçerli CVC'),
  cardAlias:      z.string().optional(),
})

const schema = addressSchema.merge(cardSchema)
type FormData = z.infer<typeof schema>

export default function CheckoutPage() {
  const navigate = useNavigate()
  const [iframeHtml, setIframeHtml] = useState<string | null>(null)
  const [iframeSrc, setIframeSrc] = useState<string | null>(null)
  const [pendingOrderId, setPendingOrderId] = useState<number | null>(null)
  const [pendingOrderNumber, setPendingOrderNumber] = useState<string | null>(null)
  const [paymentMode, setPaymentMode] = useState<'saved' | 'new'>('new')
  const [selectedCardId, setSelectedCardId] = useState<number | null>(null)
  const [saveCard, setSaveCard] = useState(false)
  const [couponInput, setCouponInput] = useState('')

  const { data: cartData } = useQuery({
    queryKey: ['cart'],
    queryFn: () => cartApi.get(),
  })

  const { data: savedCardsData, refetch: refetchSavedCards } = useQuery({
    queryKey: ['payment-cards'],
    queryFn: () => paymentApi.savedCards(),
  })

  const { register, handleSubmit, setError, formState: { errors } } = useForm<FormData>({
    resolver: zodResolver(schema),
  })

  const savedCards = savedCardsData?.data ?? []

  useEffect(() => {
    if (savedCards.length > 0 && !selectedCardId) {
      setPaymentMode('saved')
      setSelectedCardId(savedCards[0].id)
    }
  }, [savedCards, selectedCardId])

  const applyCouponMutation = useMutation({
    mutationFn: () => cartApi.applyCoupon(couponInput),
    onSuccess: () => toast.success('Kupon uygulandı!'),
  })

  const removeCouponMutation = useMutation({
    mutationFn: () => cartApi.removeCoupon(),
    onSuccess: () => toast.success('Kupon kaldırıldı'),
  })

  const deleteCardMutation = useMutation({
    mutationFn: (cardId: number) => paymentApi.deleteSavedCard(cardId),
    onSuccess: () => {
      toast.success('Kart silindi')
      setSelectedCardId(null)
      refetchSavedCards()
    },
  })

  const checkoutMutation = useMutation({
    mutationFn: async (data: FormData) => {
      const order = await ordersApi.create({
        shippingAddress: {
          fullName:    data.fullName,
          phone:       data.phone,
          addressLine: data.addressLine,
          city:        data.city,
          district:    data.district,
          zipCode:     data.zipCode,
        },
      })

      const payment = await paymentApi.initiate({
        orderNumber:    order.data.orderNumber,
        savedCardId:    paymentMode === 'saved' ? selectedCardId ?? undefined : undefined,
        cardHolderName: paymentMode === 'new' ? data.cardHolderName : undefined,
        cardNumber:     paymentMode === 'new' ? data.cardNumber?.replace(/\s/g, '') : undefined,
        expireMonth:    paymentMode === 'new' ? data.expireMonth : undefined,
        expireYear:     paymentMode === 'new' ? data.expireYear : undefined,
        cvc:            data.cvc,
        saveCard:       paymentMode === 'new' ? saveCard : false,
        cardAlias:      paymentMode === 'new' && saveCard ? data.cardAlias : undefined,
      })

      return { order: order.data, payment: payment.data }
    },
    onSuccess: ({ order, payment }) => {
      if (payment.htmlContent && payment.callbackToken) {
        setPendingOrderId(order.id)
        setPendingOrderNumber(order.orderNumber)
        setIframeSrc(`/api/payment/3ds/${payment.callbackToken}`)
        setIframeHtml(null)
      } else if (payment.htmlContent) {
        setPendingOrderId(order.id)
        setPendingOrderNumber(order.orderNumber)
        setIframeHtml(payment.htmlContent)
      } else if (payment.status === 'SUCCESS') {
        toast.success('Ödeme başarılı!')
        navigate(`/orders/${order.id}`)
      } else {
        toast.error('Ödeme başarısız: ' + (payment.failureReason ?? 'Bilinmeyen hata'))
        navigate(`/orders/${order.id}`)
      }
    },
  })

  const submitCheckout = (data: FormData) => {
    if (paymentMode === 'saved') {
      if (!selectedCardId) {
        toast.error('Lütfen kayıtlı bir kart seçin')
        return
      }
      checkoutMutation.mutate(data)
      return
    }

    if (!data.cardHolderName || data.cardHolderName.trim().length < 3) {
      setError('cardHolderName', { message: 'Kart sahibi adı gerekli' })
      return
    }
    if (!data.cardNumber || !/^\d{16}$/.test(data.cardNumber.replace(/\s/g, ''))) {
      setError('cardNumber', { message: '16 haneli kart numarası' })
      return
    }
    if (!data.expireMonth || !/^(0[1-9]|1[0-2])$/.test(data.expireMonth)) {
      setError('expireMonth', { message: 'Geçerli ay (01-12)' })
      return
    }
    if (!data.expireYear || !/^\d{2}$/.test(data.expireYear)) {
      setError('expireYear', { message: '2 haneli yıl' })
      return
    }
    if (saveCard && (!data.cardAlias || data.cardAlias.trim().length < 2)) {
      setError('cardAlias', { message: 'Kart için bir isim girin' })
      return
    }

    checkoutMutation.mutate(data)
  }

  useEffect(() => {
    const handlePaymentMessage = (event: MessageEvent) => {
      if (event.data?.type !== 'VEDAT_PAYMENT_3DS_RESULT') {
        return
      }

      if (event.data.status === 'SUCCESS') {
        toast.success('Ödeme başarılı!')
      } else {
        toast.error('Ödeme başarısız: ' + (event.data.failureReason || 'Bilinmeyen hata'))
      }

      navigate(pendingOrderId ? `/orders/${pendingOrderId}` : '/orders')
    }

    window.addEventListener('message', handlePaymentMessage)
    return () => window.removeEventListener('message', handlePaymentMessage)
  }, [navigate, pendingOrderId])

  useEffect(() => {
    if (!(iframeSrc || iframeHtml) || !pendingOrderNumber) {
      return
    }

    const intervalId = window.setInterval(async () => {
      try {
        const payment = await paymentApi.getByOrder(pendingOrderNumber)

        if (payment.data.status === 'SUCCESS') {
          window.clearInterval(intervalId)
          toast.success('Ödeme başarılı!')
          navigate(pendingOrderId ? `/orders/${pendingOrderId}` : '/orders')
        } else if (payment.data.status === 'FAILED' || payment.data.status === 'CANCELLED') {
          window.clearInterval(intervalId)
          toast.error('Ödeme başarısız: ' + (payment.data.failureReason || 'Bilinmeyen hata'))
          navigate(pendingOrderId ? `/orders/${pendingOrderId}` : '/orders')
        }
      } catch {
        // 3D Secure iframe'i acikken gecici network hatalarini sessizce tekrar dene.
      }
    }, 2000)

    return () => window.clearInterval(intervalId)
  }, [iframeHtml, navigate, pendingOrderId, pendingOrderNumber])

  const cart = cartData?.data

  if (!cart || cart.items.length === 0) {
    return (
      <div className="max-w-2xl mx-auto px-4 py-20 text-center">
        <ShoppingBag className="h-16 w-16 mx-auto text-gray-300 mb-4" />
        <h2 className="text-xl font-bold text-gray-700 mb-2">Sepetiniz boş</h2>
        <a href="/products" className="btn-primary inline-block mt-3">Alışverişe Başla</a>
      </div>
    )
  }

  if (iframeSrc || iframeHtml) {
    return (
      <div className="max-w-3xl mx-auto px-4 py-8">
        <h2 className="text-xl font-bold text-gray-900 mb-4 flex items-center gap-2">
          <Lock className="h-5 w-5 text-vedat-primary" /> 3D Güvenli Ödeme
        </h2>
        <iframe
          title="Iyzico 3D Secure"
          src={iframeSrc ?? undefined}
          srcDoc={iframeSrc ? undefined : iframeHtml ?? undefined}
          className="w-full min-h-[560px] rounded-xl border border-gray-200 bg-white"
          sandbox="allow-forms allow-scripts allow-same-origin allow-popups allow-top-navigation allow-top-navigation-by-user-activation allow-modals allow-popups-to-escape-sandbox"
        />
      </div>
    )
  }

  return (
    <div className="max-w-5xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold text-gray-900 mb-6">Siparişi Tamamla</h1>

      <form onSubmit={handleSubmit(submitCheckout)}>
        <div className="grid lg:grid-cols-3 gap-6">
          <div className="lg:col-span-2 space-y-4">
            {/* Shipping */}
            <div className="card">
              <div className="flex items-center gap-2 mb-4">
                <MapPin className="h-5 w-5 text-vedat-primary" />
                <h2 className="font-bold text-gray-900">Teslimat Adresi</h2>
              </div>
              <div className="grid sm:grid-cols-2 gap-3">
                <div>
                  <label className="block text-sm text-gray-600 mb-1">Ad Soyad</label>
                  <input {...register('fullName')} className="input-field" placeholder="Ad Soyad" />
                  {errors.fullName && <p className="text-red-500 text-xs mt-1">{errors.fullName.message}</p>}
                </div>
                <div>
                  <label className="block text-sm text-gray-600 mb-1">Telefon</label>
                  <input {...register('phone')} className="input-field" placeholder="05xx xxx xx xx" />
                  {errors.phone && <p className="text-red-500 text-xs mt-1">{errors.phone.message}</p>}
                </div>
                <div className="sm:col-span-2">
                  <label className="block text-sm text-gray-600 mb-1">Adres</label>
                  <textarea {...register('addressLine')} rows={2} className="input-field resize-none" placeholder="Mahalle, sokak, no..." />
                  {errors.addressLine && <p className="text-red-500 text-xs mt-1">{errors.addressLine.message}</p>}
                </div>
                <div>
                  <label className="block text-sm text-gray-600 mb-1">Şehir</label>
                  <input {...register('city')} className="input-field" placeholder="İstanbul" />
                  {errors.city && <p className="text-red-500 text-xs mt-1">{errors.city.message}</p>}
                </div>
                <div>
                  <label className="block text-sm text-gray-600 mb-1">İlçe</label>
                  <input {...register('district')} className="input-field" placeholder="İlçe" />
                </div>
              </div>
            </div>

            {/* Payment */}
            <div className="card">
              <div className="flex items-center gap-2 mb-4">
                <CreditCard className="h-5 w-5 text-vedat-primary" />
                <h2 className="font-bold text-gray-900">Ödeme Bilgileri</h2>
                <div className="ml-auto flex items-center gap-1 text-xs text-gray-400">
                  <Lock className="h-3 w-3" /> SSL Güvenli
                </div>
              </div>

              <div className="space-y-3">
                {savedCards.length > 0 && (
                  <div className="grid sm:grid-cols-2 gap-2">
                    <button
                      type="button"
                      onClick={() => setPaymentMode('saved')}
                      className={`rounded-lg border px-3 py-2 text-sm font-medium transition-colors ${
                        paymentMode === 'saved'
                          ? 'border-vedat-primary bg-orange-50 text-vedat-primary'
                          : 'border-gray-200 text-gray-600 hover:border-gray-300'
                      }`}
                    >
                      Kayıtlı Kartlar
                    </button>
                    <button
                      type="button"
                      onClick={() => setPaymentMode('new')}
                      className={`rounded-lg border px-3 py-2 text-sm font-medium transition-colors ${
                        paymentMode === 'new'
                          ? 'border-vedat-primary bg-orange-50 text-vedat-primary'
                          : 'border-gray-200 text-gray-600 hover:border-gray-300'
                      }`}
                    >
                      Yeni Kart
                    </button>
                  </div>
                )}

                {paymentMode === 'saved' && savedCards.length > 0 ? (
                  <div className="space-y-2">
                    {savedCards.map(card => (
                      <label
                        key={card.id}
                        className={`flex items-center gap-3 rounded-lg border p-3 cursor-pointer transition-colors ${
                          selectedCardId === card.id
                            ? 'border-vedat-primary bg-orange-50'
                            : 'border-gray-200 hover:border-gray-300'
                        }`}
                      >
                        <input
                          type="radio"
                          className="h-4 w-4 accent-vedat-primary"
                          checked={selectedCardId === card.id}
                          onChange={() => setSelectedCardId(card.id)}
                        />
                        <CreditCard className="h-5 w-5 text-gray-400" />
                        <div className="min-w-0 flex-1">
                          <p className="text-sm font-semibold text-gray-900 truncate">{card.alias}</p>
                          <p className="text-xs text-gray-500">
                            {card.cardBrand} {card.maskedCardNumber} • {card.expireMonth}/{card.expireYear}
                          </p>
                        </div>
                        <button
                          type="button"
                          onClick={(event) => {
                            event.preventDefault()
                            deleteCardMutation.mutate(card.id)
                          }}
                          className="rounded-md p-2 text-gray-400 hover:bg-white hover:text-red-500"
                          aria-label="Kayıtlı kartı sil"
                        >
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </label>
                    ))}
                  </div>
                ) : (
                  <>
                    <div>
                      <label className="block text-sm text-gray-600 mb-1">Kart Üzerindeki İsim</label>
                      <input {...register('cardHolderName')} className="input-field" placeholder="VEDAT AYAZ" />
                      {errors.cardHolderName && <p className="text-red-500 text-xs mt-1">{errors.cardHolderName.message}</p>}
                    </div>
                    <div>
                      <label className="block text-sm text-gray-600 mb-1">Kart Numarası</label>
                      <input {...register('cardNumber')} className="input-field font-mono" placeholder="0000 0000 0000 0000" maxLength={16} />
                      {errors.cardNumber && <p className="text-red-500 text-xs mt-1">{errors.cardNumber.message}</p>}
                    </div>
                    <div className="grid grid-cols-2 gap-3">
                      <div>
                        <label className="block text-sm text-gray-600 mb-1">Ay</label>
                        <input {...register('expireMonth')} className="input-field" placeholder="01" maxLength={2} />
                        {errors.expireMonth && <p className="text-red-500 text-xs mt-1">{errors.expireMonth.message}</p>}
                      </div>
                      <div>
                        <label className="block text-sm text-gray-600 mb-1">Yıl</label>
                        <input {...register('expireYear')} className="input-field" placeholder="26" maxLength={2} />
                        {errors.expireYear && <p className="text-red-500 text-xs mt-1">{errors.expireYear.message}</p>}
                      </div>
                    </div>
                    <label className="flex items-start gap-3 rounded-lg border border-gray-200 p-3 text-sm text-gray-700">
                      <input
                        type="checkbox"
                        checked={saveCard}
                        onChange={e => setSaveCard(e.target.checked)}
                        className="mt-1 h-4 w-4 accent-vedat-primary"
                      />
                      <span className="flex-1">
                        <span className="font-medium text-gray-900">Bu kartı kaydet</span>
                        <span className="block text-xs text-gray-500">Kart numarası şifreli saklanır, CVC kaydedilmez.</span>
                      </span>
                    </label>
                    {saveCard && (
                      <div>
                        <label className="block text-sm text-gray-600 mb-1">Kart İsmi</label>
                        <input {...register('cardAlias')} className="input-field" placeholder="Kişisel kartım" maxLength={80} />
                        {errors.cardAlias && <p className="text-red-500 text-xs mt-1">{errors.cardAlias.message}</p>}
                      </div>
                    )}
                  </>
                )}

                <div>
                  <label className="block text-sm text-gray-600 mb-1">CVC</label>
                  <input {...register('cvc')} className="input-field" placeholder="123" maxLength={4} />
                  {errors.cvc && <p className="text-red-500 text-xs mt-1">{errors.cvc.message}</p>}
                </div>

                {paymentMode === 'saved' && (
                  <button
                    type="button"
                    onClick={() => setPaymentMode('new')}
                    className="inline-flex items-center gap-1 text-sm font-medium text-vedat-primary hover:underline"
                  >
                    <Plus className="h-4 w-4" /> Yeni kartla öde
                  </button>
                )}

                {/* Test card info */}
                <div className="bg-blue-50 rounded-lg p-3 text-xs text-blue-700">
                  <p className="font-semibold mb-1">Test Kart Bilgileri (Sandbox):</p>
                  <p>Kart No: 5528790000000008 • Son Kullanma: 12/30 • CVC: 123</p>
                </div>
              </div>
            </div>
          </div>

          {/* Order Summary */}
          <div>
            <div className="card sticky top-24">
              <h2 className="font-bold text-gray-900 mb-4">Sipariş Özeti</h2>

              <div className="space-y-2 mb-4 max-h-48 overflow-y-auto">
                {cart.items.map(item => (
                  <div key={item.cartItemId} className="flex justify-between text-sm">
                    <span className="text-gray-600 truncate mr-2">{item.productName} x{item.quantity}</span>
                    <span className="font-medium shrink-0">{formatCurrency(item.totalPrice)}</span>
                  </div>
                ))}
              </div>

              {/* Coupon */}
              {!cart.appliedCouponCode ? (
                <div className="flex gap-2 mb-4">
                  <input
                    value={couponInput}
                    onChange={e => setCouponInput(e.target.value.toUpperCase())}
                    className="input-field text-sm"
                    placeholder="Kupon kodu"
                  />
                  <button type="button" onClick={() => applyCouponMutation.mutate()} className="btn-secondary text-sm px-3 whitespace-nowrap">
                    Uygula
                  </button>
                </div>
              ) : (
                <div className="flex items-center justify-between bg-green-50 rounded-lg px-3 py-2 mb-4 text-sm">
                  <span className="text-green-700 font-medium">{cart.appliedCouponCode}</span>
                  <button type="button" onClick={() => removeCouponMutation.mutate()} className="text-red-500 text-xs hover:underline">Kaldır</button>
                </div>
              )}

              <div className="space-y-2 text-sm border-t border-gray-100 pt-3">
                <div className="flex justify-between text-gray-600">
                  <span>Ara Toplam</span>
                  <span>{formatCurrency(cart.subtotal)}</span>
                </div>
                {cart.discountAmount > 0 && (
                  <div className="flex justify-between text-green-600">
                    <span>İndirim</span>
                    <span>-{formatCurrency(cart.discountAmount)}</span>
                  </div>
                )}
                <div className="flex justify-between text-gray-600">
                  <span>Kargo</span>
                  <span className="text-green-600">Ücretsiz</span>
                </div>
                <div className="flex justify-between font-bold text-base border-t border-gray-100 pt-2">
                  <span>Toplam</span>
                  <span className="text-vedat-primary">{formatCurrency(cart.totalAmount)}</span>
                </div>
              </div>

              <button
                type="submit"
                disabled={checkoutMutation.isPending}
                className="btn-primary w-full mt-4 py-3 flex items-center justify-center gap-2"
              >
                <Lock className="h-4 w-4" />
                {checkoutMutation.isPending ? 'İşleniyor...' : `${formatCurrency(cart.totalAmount)} Öde`}
              </button>

              <p className="text-center text-xs text-gray-400 mt-2">
                Güvenli ödeme — iyzico ile korunuyor
              </p>
            </div>
          </div>
        </div>
      </form>
    </div>
  )
}
