import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { userApi } from '@/api/user'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Link } from 'react-router-dom'
import { useAuthStore } from '@/store/authStore'
import { Store, User, MapPin, Plus, Trash2, Star, Edit2, Check, ArrowRight } from 'lucide-react'
import { useState } from 'react'
import toast from 'react-hot-toast'
import type { Address } from '@/types'

const profileSchema = z.object({
  firstName: z.string().min(1).optional(),
  lastName:  z.string().min(1).optional(),
  phone:     z.string().optional(),
})

const addressSchema = z.object({
  title:       z.string().min(1, 'Başlık gerekli'),
  fullName:    z.string().min(3, 'Ad soyad gerekli'),
  phone:       z.string().min(10, 'Telefon gerekli'),
  addressLine: z.string().min(5, 'Adres gerekli'),
  city:        z.string().min(2, 'Şehir gerekli'),
  district:    z.string().optional(),
  isDefault:   z.boolean().optional(),
})

type ProfileData = z.infer<typeof profileSchema>
type AddressData = z.infer<typeof addressSchema>

export default function ProfilePage() {
  const { isSeller } = useAuthStore()
  const [editingAddress, setEditingAddress] = useState<Address | null>(null)
  const [showAddressForm, setShowAddressForm] = useState(false)
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['profile'],
    queryFn: () => userApi.getProfile(),
  })

  const profile = data?.data

  const profileForm = useForm<ProfileData>({
    resolver: zodResolver(profileSchema),
    values: { firstName: profile?.firstName ?? '', lastName: profile?.lastName ?? '', phone: profile?.phone ?? '' },
  })

  const addressForm = useForm<AddressData>({
    resolver: zodResolver(addressSchema),
    values: editingAddress ? {
      title: editingAddress.title,
      fullName: editingAddress.fullName,
      phone: editingAddress.phone,
      addressLine: editingAddress.addressLine,
      city: editingAddress.city,
      district: editingAddress.district ?? '',
      isDefault: editingAddress.isDefault,
    } : undefined,
  })

  const updateProfileMutation = useMutation({
    mutationFn: (data: ProfileData) => userApi.updateProfile(data),
    onSuccess: () => {
      toast.success('Profil güncellendi')
      queryClient.invalidateQueries({ queryKey: ['profile'] })
    },
  })

  const addAddressMutation = useMutation({
    mutationFn: (data: AddressData) => userApi.addAddress(data as any),
    onSuccess: () => {
      toast.success('Adres eklendi')
      queryClient.invalidateQueries({ queryKey: ['profile'] })
      setShowAddressForm(false)
      addressForm.reset()
    },
  })

  const updateAddressMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: AddressData }) => userApi.updateAddress(id, data as any),
    onSuccess: () => {
      toast.success('Adres güncellendi')
      queryClient.invalidateQueries({ queryKey: ['profile'] })
      setEditingAddress(null)
    },
  })

  const deleteAddressMutation = useMutation({
    mutationFn: (id: number) => userApi.deleteAddress(id),
    onSuccess: () => {
      toast.success('Adres silindi')
      queryClient.invalidateQueries({ queryKey: ['profile'] })
    },
  })

  const defaultAddressMutation = useMutation({
    mutationFn: (id: number) => userApi.setDefaultAddress(id),
    onSuccess: () => {
      toast.success('Varsayılan adres güncellendi')
      queryClient.invalidateQueries({ queryKey: ['profile'] })
    },
  })

  if (isLoading) return <div className="max-w-2xl mx-auto px-4 py-8 animate-pulse space-y-4"><div className="h-48 bg-gray-200 rounded-xl" /></div>

  const addresses = profile?.adresler ?? []

  return (
    <div className="max-w-2xl mx-auto px-4 py-8 space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Hesabım</h1>
      
      {/* Satıcı Paneli Linki */}
      {isSeller() && (
        <div className="bg-gradient-to-br from-emerald-500 to-teal-600 rounded-3xl p-6 text-white shadow-lg shadow-emerald-200 animate-in fade-in slide-in-from-top-4 duration-500">
          <div className="flex items-center justify-between gap-4">
            <div className="flex items-center gap-4">
              <div className="w-14 h-14 bg-white/20 backdrop-blur-md rounded-2xl flex items-center justify-center">
                <Store className="h-7 w-7 text-white" />
              </div>
              <div>
                <h3 className="text-xl font-bold">Satıcı Paneli</h3>
                <p className="text-white/80 text-sm mt-0.5">Mağazanızı yönetin ve satışlarınızı takip edin.</p>
              </div>
            </div>
            <Link 
              to="/seller"
              className="bg-white text-emerald-600 px-5 py-2.5 rounded-xl font-bold text-sm hover:bg-emerald-50 transition-colors flex items-center gap-2"
            >
              Panele Git <ArrowRight className="h-4 w-4" />
            </Link>
          </div>
        </div>
      )}

      {/* Profile */}
      <div className="card">
        <div className="flex items-center gap-3 mb-4">
          <div className="w-12 h-12 rounded-full bg-vedat-primary flex items-center justify-center text-white font-bold text-lg">
            {profile?.email?.[0]?.toUpperCase() ?? 'U'}
          </div>
          <div>
            <p className="font-semibold text-gray-900">{profile?.firstName} {profile?.lastName}</p>
            <p className="text-sm text-gray-500">{profile?.email}</p>
          </div>
          <User className="h-5 w-5 text-gray-400 ml-auto" />
        </div>

        <form onSubmit={profileForm.handleSubmit(d => updateProfileMutation.mutate(d))} className="space-y-3">
          <div className="grid sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-sm text-gray-600 mb-1">Ad</label>
              <input {...profileForm.register('firstName')} className="input-field" />
            </div>
            <div>
              <label className="block text-sm text-gray-600 mb-1">Soyad</label>
              <input {...profileForm.register('lastName')} className="input-field" />
            </div>
          </div>
          <div>
            <label className="block text-sm text-gray-600 mb-1">Telefon</label>
            <input {...profileForm.register('phone')} className="input-field" placeholder="05xx xxx xx xx" />
          </div>
          <button type="submit" disabled={updateProfileMutation.isPending} className="btn-primary text-sm px-4">
            {updateProfileMutation.isPending ? 'Kaydediliyor...' : 'Kaydet'}
          </button>
        </form>
      </div>

      {/* Addresses */}
      <div className="card">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-bold text-gray-900 flex items-center gap-2">
            <MapPin className="h-4 w-4 text-vedat-primary" /> Adreslerim
          </h2>
          <button onClick={() => { setShowAddressForm(v => !v); setEditingAddress(null) }}
            className="flex items-center gap-1 text-sm text-vedat-primary hover:underline">
            <Plus className="h-4 w-4" /> Yeni Adres
          </button>
        </div>

        <div className="space-y-3">
          {addresses.map(addr => (
            <div key={addr.id} className={`border rounded-lg p-3 ${addr.isDefault ? 'border-vedat-primary bg-orange-50' : 'border-gray-200'}`}>
              {editingAddress?.id === addr.id ? (
                <AddressForm
                  form={addressForm}
                  onSubmit={d => updateAddressMutation.mutate({ id: addr.id, data: d })}
                  onCancel={() => setEditingAddress(null)}
                  isPending={updateAddressMutation.isPending}
                />
              ) : (
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <div className="flex items-center gap-2">
                      <p className="font-medium text-sm text-gray-900">{addr.title}</p>
                      {addr.isDefault && <span className="badge-orange text-xs">Varsayılan</span>}
                    </div>
                    <p className="text-sm text-gray-600 mt-0.5">{addr.fullName} • {addr.phone}</p>
                    <p className="text-xs text-gray-500">{addr.addressLine}, {addr.district} / {addr.city}</p>
                  </div>
                  <div className="flex items-center gap-1 shrink-0">
                    {!addr.isDefault && (
                      <button onClick={() => defaultAddressMutation.mutate(addr.id)} title="Varsayılan yap"
                        className="p-1 hover:bg-gray-100 rounded text-gray-400 hover:text-vedat-primary">
                        <Star className="h-4 w-4" />
                      </button>
                    )}
                    <button onClick={() => { setEditingAddress(addr); setShowAddressForm(false) }}
                      className="p-1 hover:bg-gray-100 rounded text-gray-400 hover:text-blue-500">
                      <Edit2 className="h-4 w-4" />
                    </button>
                    <button onClick={() => deleteAddressMutation.mutate(addr.id)}
                      className="p-1 hover:bg-red-50 rounded text-gray-400 hover:text-red-500">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                </div>
              )}
            </div>
          ))}

          {showAddressForm && (
            <div className="border border-dashed border-gray-300 rounded-lg p-4">
              <AddressForm
                form={addressForm}
                onSubmit={d => addAddressMutation.mutate(d)}
                onCancel={() => setShowAddressForm(false)}
                isPending={addAddressMutation.isPending}
              />
            </div>
          )}

          {addresses.length === 0 && !showAddressForm && (
            <p className="text-sm text-gray-400 text-center py-4">Henüz adres eklenmedi</p>
          )}
        </div>
      </div>
    </div>
  )
}

function AddressForm({ form, onSubmit, onCancel, isPending }: {
  form: any
  onSubmit: (d: any) => void
  onCancel: () => void
  isPending: boolean
}) {
  return (
    <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-2">
      <div className="grid sm:grid-cols-2 gap-2">
        <div>
          <input {...form.register('title')} className="input-field text-sm" placeholder="Adres başlığı (Ev, İş...)" />
          {form.formState.errors.title && <p className="text-red-500 text-xs">{form.formState.errors.title.message}</p>}
        </div>
        <div>
          <input {...form.register('fullName')} className="input-field text-sm" placeholder="Ad Soyad" />
        </div>
        <div>
          <input {...form.register('phone')} className="input-field text-sm" placeholder="Telefon" />
        </div>
        <div>
          <input {...form.register('city')} className="input-field text-sm" placeholder="Şehir" />
        </div>
        <div className="sm:col-span-2">
          <textarea {...form.register('addressLine')} rows={2} className="input-field text-sm resize-none" placeholder="Adres" />
        </div>
        <div>
          <input {...form.register('district')} className="input-field text-sm" placeholder="İlçe" />
        </div>
        <div className="flex items-center gap-2">
          <input type="checkbox" {...form.register('isDefault')} id="isDefault" className="rounded" />
          <label htmlFor="isDefault" className="text-sm text-gray-600">Varsayılan adres</label>
        </div>
      </div>
      <div className="flex gap-2">
        <button type="submit" disabled={isPending} className="btn-primary text-sm px-3 py-1.5 flex items-center gap-1">
          <Check className="h-3.5 w-3.5" /> Kaydet
        </button>
        <button type="button" onClick={onCancel} className="btn-secondary text-sm px-3 py-1.5">İptal</button>
      </div>
    </form>
  )
}
