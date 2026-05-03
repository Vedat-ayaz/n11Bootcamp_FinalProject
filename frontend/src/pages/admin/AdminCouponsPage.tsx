import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { cartApi } from '@/api/cart'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Edit2, Trash2, X, Check, ToggleLeft, ToggleRight } from 'lucide-react'
import toast from 'react-hot-toast'
import { formatCurrency } from '@/lib/utils'
import type { Coupon } from '@/types'

const couponSchema = z.object({
  code:           z.string().min(3, 'Kod gerekli').transform(s => s.toUpperCase()),
  discountType:   z.enum(['PERCENTAGE', 'FIXED_AMOUNT']),
  discountValue:  z.coerce.number().positive('Değer pozitif olmalı'),
  minOrderAmount: z.coerce.number().min(0),
  usageLimit:     z.coerce.number().optional(),
  expiresAt:      z.string().min(1, 'Son tarih gerekli'),
})

type CouponForm = z.infer<typeof couponSchema>

export default function AdminCouponsPage() {
  const queryClient = useQueryClient()
  const [showForm, setShowForm] = useState(false)
  const [editing, setEditing]   = useState<Coupon | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['admin-coupons'],
    queryFn: () => cartApi.adminListCoupons(),
  })

  const coupons = (data?.data as any) ?? []

  const form = useForm<CouponForm>({
    resolver: zodResolver(couponSchema),
    defaultValues: { discountType: 'PERCENTAGE', minOrderAmount: 0 },
  })

  function openCreate() {
    setEditing(null)
    form.reset({ discountType: 'PERCENTAGE', minOrderAmount: 0 })
    setShowForm(true)
  }

  function openEdit(c: Coupon) {
    setEditing(c)
    
    let localExpiresAt = ''
    if (c.expiresAt) {
      const d = new Date(c.expiresAt)
      d.setMinutes(d.getMinutes() - d.getTimezoneOffset())
      localExpiresAt = d.toISOString().slice(0, 16)
    }

    form.reset({
      code: c.code, discountType: c.discountType, discountValue: c.discountValue,
      minOrderAmount: c.minOrderAmount, usageLimit: c.usageLimit,
      expiresAt: localExpiresAt,
    })
    setShowForm(true)
  }

  const createMutation = useMutation({
    mutationFn: (d: CouponForm) => cartApi.adminCreateCoupon({
      ...d,
      expiresAt: new Date(d.expiresAt).toISOString()
    } as any),
    onSuccess: () => { toast.success('Kupon oluşturuldu'); queryClient.invalidateQueries({ queryKey: ['admin-coupons'] }); setShowForm(false) },
  })

  const updateMutation = useMutation({
    mutationFn: (d: CouponForm) => cartApi.adminUpdateCoupon(editing!.id, {
      ...d,
      expiresAt: new Date(d.expiresAt).toISOString()
    } as any),
    onSuccess: () => { toast.success('Kupon güncellendi'); queryClient.invalidateQueries({ queryKey: ['admin-coupons'] }); setShowForm(false) },
  })

  const deleteMutation = useMutation({
    mutationFn: (id: number) => cartApi.adminDeleteCoupon(id),
    onSuccess: () => { toast.success('Kupon silindi'); queryClient.invalidateQueries({ queryKey: ['admin-coupons'] }) },
  })

  const toggleMutation = useMutation({
    mutationFn: (id: number) => cartApi.adminToggleCoupon(id),
    onSuccess: () => { queryClient.invalidateQueries({ queryKey: ['admin-coupons'] }) },
  })

  const isPending = createMutation.isPending || updateMutation.isPending

  return (
    <div className="p-6 space-y-5">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Kupon Yönetimi</h1>
        <button onClick={openCreate} className="btn-primary flex items-center gap-1.5 text-sm">
          <Plus className="h-4 w-4" /> Yeni Kupon
        </button>
      </div>

      {/* Form Modal */}
      {showForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-md p-6">
            <div className="flex items-center justify-between mb-4">
              <h2 className="font-bold text-lg">{editing ? 'Kupon Düzenle' : 'Yeni Kupon'}</h2>
              <button onClick={() => setShowForm(false)}><X className="h-5 w-5 text-gray-400" /></button>
            </div>
            <form onSubmit={form.handleSubmit(d => editing ? updateMutation.mutate(d) : createMutation.mutate(d))} className="space-y-3">
              <div>
                <label className="label-sm">Kupon Kodu</label>
                <input {...form.register('code')} className="input-field uppercase" placeholder="YILBASI20" />
                {form.formState.errors.code && <p className="text-red-500 text-xs">{form.formState.errors.code.message}</p>}
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="label-sm">İndirim Türü</label>
                  <select {...form.register('discountType')} className="input-field">
                    <option value="PERCENTAGE">Yüzde (%)</option>
                    <option value="FIXED_AMOUNT">Sabit (₺)</option>
                  </select>
                </div>
                <div>
                  <label className="label-sm">Değer</label>
                  <input {...form.register('discountValue')} type="number" step="0.01" className="input-field" />
                </div>
              </div>
              <div className="grid grid-cols-2 gap-3">
                <div>
                  <label className="label-sm">Min. Sepet Tutarı (₺)</label>
                  <input {...form.register('minOrderAmount')} type="number" step="0.01" className="input-field" />
                </div>
                <div>
                  <label className="label-sm">Kullanım Limiti</label>
                  <input {...form.register('usageLimit')} type="number" className="input-field" placeholder="Sınırsız" />
                </div>
              </div>
              <div>
                <label className="label-sm">Son Kullanma Tarihi</label>
                <input {...form.register('expiresAt')} type="datetime-local" className="input-field" />
                {form.formState.errors.expiresAt && <p className="text-red-500 text-xs">{form.formState.errors.expiresAt.message}</p>}
              </div>
              <div className="flex gap-2 pt-2">
                <button type="submit" disabled={isPending} className="btn-primary flex items-center gap-1.5 text-sm">
                  <Check className="h-3.5 w-3.5" /> {isPending ? 'Kaydediliyor...' : 'Kaydet'}
                </button>
                <button type="button" onClick={() => setShowForm(false)} className="btn-secondary text-sm">İptal</button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <div className="p-8 text-center text-sm text-gray-400">Yükleniyor...</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th className="px-4 py-3 text-left">Kod</th>
                <th className="px-4 py-3 text-left">İndirim</th>
                <th className="px-4 py-3 text-right">Min. Tutar</th>
                <th className="px-4 py-3 text-center">Kullanım</th>
                <th className="px-4 py-3 text-left">Son Tarih</th>
                <th className="px-4 py-3 text-center">Aktif</th>
                <th className="px-4 py-3 text-center">İşlem</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {coupons.map((c: Coupon) => (
                <tr key={c.id} className="hover:bg-gray-50/50">
                  <td className="px-4 py-3 font-mono font-bold text-gray-800">{c.code}</td>
                  <td className="px-4 py-3">
                    {c.discountType === 'PERCENTAGE' ? `%${c.discountValue}` : formatCurrency(c.discountValue)}
                  </td>
                  <td className="px-4 py-3 text-right text-gray-500">{formatCurrency(c.minOrderAmount)}</td>
                  <td className="px-4 py-3 text-center text-gray-500">
                    {c.usedCount} / {c.usageLimit ?? '∞'}
                  </td>
                  <td className="px-4 py-3 text-xs text-gray-500">
                    {c.expiresAt ? new Date(c.expiresAt).toLocaleDateString('tr-TR') : '—'}
                  </td>
                  <td className="px-4 py-3 text-center">
                    <button onClick={() => toggleMutation.mutate(c.id)} className="text-gray-400 hover:text-vedat-primary">
                      {c.active ? <ToggleRight className="h-5 w-5 text-green-500" /> : <ToggleLeft className="h-5 w-5" />}
                    </button>
                  </td>
                  <td className="px-4 py-3 text-center">
                    <div className="flex justify-center gap-1">
                      <button onClick={() => openEdit(c)} className="p-1.5 hover:bg-blue-50 rounded text-gray-400 hover:text-blue-500">
                        <Edit2 className="h-3.5 w-3.5" />
                      </button>
                      <button onClick={() => { if (confirm('Kuponu silmek istiyor musunuz?')) deleteMutation.mutate(c.id) }}
                        className="p-1.5 hover:bg-red-50 rounded text-gray-400 hover:text-red-500">
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {coupons.length === 0 && (
                <tr><td colSpan={7} className="text-center text-gray-400 py-10">Kupon bulunamadı</td></tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {/* Pagination - backend artık düz liste döndürüyor */}
    </div>
  )
}
