import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { productsApi } from '@/api/products'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Edit2, Trash2, X, Check, ToggleLeft, ToggleRight, Upload, Star } from 'lucide-react'
import toast from 'react-hot-toast'
import { formatCurrency } from '@/lib/utils'
import type { Product } from '@/types'
import { useCatalogCategories } from '@/hooks/useCatalogCategories'

const productSchema = z.object({
  name:          z.string().min(2, 'Ürün adı gerekli'),
  description:   z.string().min(5, 'Açıklama gerekli'),
  price:         z.coerce.number().positive('Fiyat pozitif olmalı'),
  stockQuantity: z.coerce.number().int().min(0),
  brand:         z.string().min(2, 'Marka gerekli'),
  active:        z.boolean().default(true),
  categorySlug:  z.string().min(1, 'Kategori seçin'),
  imageUrls:     z.string().optional(),
})

type ProductForm = z.infer<typeof productSchema>

export default function AdminProductsPage() {
  const queryClient = useQueryClient()
  const [page, setPage]             = useState(0)
  const [search, setSearch]         = useState('')
  const [showForm, setShowForm]     = useState(false)
  const [editing, setEditing]       = useState<Product | null>(null)
  const [selectedFiles, setSelectedFiles] = useState<File[]>([])

  const { data, isLoading } = useQuery({
    queryKey: ['admin-products', page, search],
    queryFn: () => productsApi.adminList({ page, size: 15, search: search || undefined }),
  })

  const { catalogCategories } = useCatalogCategories()

  const products   = data?.data.content ?? []
  const totalPages = data?.data.totalPages ?? 1

  const form = useForm<ProductForm>({
    resolver: zodResolver(productSchema),
    defaultValues: { active: true, stockQuantity: 0, imageUrls: '' },
  })

  function openCreate() {
    setEditing(null)
    setSelectedFiles([])
    form.reset({ active: true, stockQuantity: 0, imageUrls: '' })
    setShowForm(true)
  }

  function openEdit(p: Product) {
    setEditing(p)
    setSelectedFiles([])
    form.reset({
      name: p.name, description: p.description, price: p.price,
      stockQuantity: p.stockQuantity, brand: p.brand,
      active: p.active, categorySlug: p.categorySlug,
      imageUrls: '',
    })
    setShowForm(true)
  }

  const createMutation = useMutation({
    mutationFn: (d: any) => productsApi.adminCreate(d),
    onSuccess: () => {
      toast.success('Ürün oluşturuldu')
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const updateMutation = useMutation({
    mutationFn: (d: any) => productsApi.adminUpdate(editing!.id, d),
    onSuccess: () => {
      toast.success('Ürün güncellendi')
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const uploadImagesMutation = useMutation({
    mutationFn: ({ id, files }: { id: number; files: File[] }) => productsApi.adminUploadImages(id, files),
    onSuccess: (response) => {
      toast.success('Fotoğraf yüklendi')
      setEditing(response.data)
      setSelectedFiles([])
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const deleteImageMutation = useMutation({
    mutationFn: ({ productId, imageId }: { productId: number; imageId: number }) =>
      productsApi.adminDeleteImage(productId, imageId),
    onSuccess: (response) => {
      toast.success('Fotoğraf silindi')
      setEditing(response.data)
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const mainImageMutation = useMutation({
    mutationFn: ({ productId, imageId }: { productId: number; imageId: number }) =>
      productsApi.adminMakeMainImage(productId, imageId),
    onSuccess: (response) => {
      toast.success('Ana fotoğraf güncellendi')
      setEditing(response.data)
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const deleteMutation = useMutation({
    mutationFn: (id: number) => productsApi.adminDelete(id),
    onSuccess: () => {
      toast.success('Ürün silindi')
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  const toggleMutation = useMutation({
    mutationFn: ({ id, active }: { id: number; active: boolean }) =>
      productsApi.adminUpdateStatus(id, active ? 'true' : 'false'),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['admin-products'] })
    },
  })

  async function handleSubmit(d: ProductForm) {
    const slug = d.name.toLowerCase().replace(/[^a-z0-9ğüşıöç]/g, '-').replace(/-+/g, '-').replace(/^-|-$/g, '')
    const images = (d.imageUrls ?? '')
      .split(/\r?\n/)
      .map(url => url.trim())
      .filter(Boolean)
      .map((imageUrl, index) => ({ imageUrl, main: index === 0 }))
    const selectedCategory = catalogCategories.find(category => category.slug === d.categorySlug)
    const categoryId = selectedCategory && selectedCategory.id > 0 ? selectedCategory.id : undefined
    const { imageUrls, ...productData } = d
    const productPayload = categoryId ? { ...productData, categoryId } : productData
    const payload = images.length > 0 ? { ...productPayload, slug, images } : { ...productPayload, slug }
    const response = editing
      ? await updateMutation.mutateAsync(payload)
      : await createMutation.mutateAsync(payload)

    if (selectedFiles.length > 0) {
      await uploadImagesMutation.mutateAsync({ id: response.data.id, files: selectedFiles })
    }

    setShowForm(false)
  }

  const isPending = createMutation.isPending || updateMutation.isPending || uploadImagesMutation.isPending

  return (
    <div className="p-6 space-y-5">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Ürün Yönetimi</h1>
        <button onClick={openCreate} className="btn-primary flex items-center gap-1.5 text-sm">
          <Plus className="h-4 w-4" /> Yeni Ürün
        </button>
      </div>

      {/* Search */}
      <input
        value={search}
        onChange={e => { setSearch(e.target.value); setPage(0) }}
        className="input-field max-w-sm"
        placeholder="Ürün ara..."
      />

      {/* Form Modal */}
      {showForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-lg max-h-[90vh] overflow-y-auto p-6">
            <div className="flex items-center justify-between mb-4">
              <h2 className="font-bold text-lg">{editing ? 'Ürünü Düzenle' : 'Yeni Ürün'}</h2>
              <button onClick={() => setShowForm(false)}><X className="h-5 w-5 text-gray-400" /></button>
            </div>
            <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-3">
              <div className="grid sm:grid-cols-2 gap-3">
                <div className="sm:col-span-2">
                  <label className="label-sm">Ürün Adı</label>
                  <input {...form.register('name')} className="input-field" />
                  {form.formState.errors.name && <p className="text-red-500 text-xs">{form.formState.errors.name.message}</p>}
                </div>
                <div className="sm:col-span-2">
                  <label className="label-sm">Açıklama</label>
                  <textarea {...form.register('description')} rows={3} className="input-field resize-none" />
                </div>
                <div>
                  <label className="label-sm">Fiyat (₺)</label>
                  <input {...form.register('price')} type="number" step="0.01" className="input-field" />
                  {form.formState.errors.price && <p className="text-red-500 text-xs">{form.formState.errors.price.message}</p>}
                </div>
                <div>
                  <label className="label-sm">Stok</label>
                  <input {...form.register('stockQuantity')} type="number" className="input-field" />
                </div>
                <div>
                  <label className="label-sm">Marka</label>
                  <input {...form.register('brand')} className="input-field" />
                  {form.formState.errors.brand && <p className="text-red-500 text-xs">{form.formState.errors.brand.message}</p>}
                </div>
                <div>
                  <label className="label-sm">Kategori</label>
                  <select {...form.register('categorySlug')} className="input-field">
                    <option value="">Seçin</option>
                    {catalogCategories.map(c => <option key={c.slug} value={c.slug}>{c.name}</option>)}
                  </select>
                  {form.formState.errors.categorySlug && <p className="text-red-500 text-xs">{form.formState.errors.categorySlug.message}</p>}
                </div>
                <div className="sm:col-span-2">
                  <label className="label-sm">Fotoğraf URL'leri</label>
                  <textarea
                    {...form.register('imageUrls')}
                    rows={4}
                    className="input-field resize-none font-mono text-xs"
                    placeholder="https://.../urun-ana.jpg&#10;https://.../urun-detay.jpg"
                  />
                  <p className="text-xs text-gray-400 mt-1">Dış CDN URL'si kullanacaksanız her satıra bir URL girin. Dosya yükleme için alttaki alanı kullanın.</p>
                </div>
                <div className="sm:col-span-2 rounded-lg border border-dashed border-gray-200 p-4">
                  <div className="flex items-center justify-between gap-3">
                    <div>
                      <label className="label-sm mb-1 block">Dosyadan Fotoğraf Yükle</label>
                      <p className="text-xs text-gray-400">JPG, PNG, WEBP veya GIF. En fazla 5 MB.</p>
                    </div>
                    <label className="inline-flex cursor-pointer items-center gap-1.5 rounded-lg bg-gray-900 px-3 py-2 text-xs font-semibold text-white hover:bg-gray-800">
                      <Upload className="h-3.5 w-3.5" />
                      Seç
                      <input
                        type="file"
                        accept="image/jpeg,image/png,image/webp,image/gif"
                        multiple
                        className="hidden"
                        onChange={(event) => setSelectedFiles(Array.from(event.target.files ?? []))}
                      />
                    </label>
                  </div>
                  {selectedFiles.length > 0 && (
                    <div className="mt-3 flex flex-wrap gap-2">
                      {selectedFiles.map(file => (
                        <span key={`${file.name}-${file.size}`} className="rounded-full bg-gray-100 px-2.5 py-1 text-xs text-gray-600">
                          {file.name}
                        </span>
                      ))}
                    </div>
                  )}
                </div>
                {editing && editing.images?.length > 0 && (
                  <div className="sm:col-span-2">
                    <label className="label-sm mb-2 block">Mevcut Fotoğraflar</label>
                    <div className="grid grid-cols-3 gap-3">
                      {editing.images.map(image => (
                        <div key={image.id} className="group relative aspect-square overflow-hidden rounded-lg border border-gray-100 bg-gray-50">
                          <img src={image.imageUrl} alt={editing.name} className="h-full w-full object-cover" />
                          {image.main && (
                            <span className="absolute left-2 top-2 rounded-full bg-yellow-400 px-2 py-0.5 text-[10px] font-bold text-gray-900">
                              Ana
                            </span>
                          )}
                          <div className="absolute inset-x-1 bottom-1 flex justify-center gap-1 opacity-0 transition-opacity group-hover:opacity-100">
                            <button
                              type="button"
                              onClick={() => mainImageMutation.mutate({ productId: editing.id, imageId: image.id })}
                              className="rounded bg-white/95 p-1.5 text-gray-600 shadow hover:text-yellow-600"
                              title="Ana fotoğraf yap"
                            >
                              <Star className="h-3.5 w-3.5" />
                            </button>
                            <button
                              type="button"
                              onClick={() => deleteImageMutation.mutate({ productId: editing.id, imageId: image.id })}
                              className="rounded bg-white/95 p-1.5 text-gray-600 shadow hover:text-red-600"
                              title="Fotoğrafı sil"
                            >
                              <Trash2 className="h-3.5 w-3.5" />
                            </button>
                          </div>
                        </div>
                      ))}
                    </div>
                  </div>
                )}
                <div className="flex items-center gap-2 sm:col-span-2 pt-2">
                  <input type="checkbox" {...form.register('active')} id="active" className="w-4 h-4 text-vedat-primary rounded border-gray-300 focus:ring-vedat-primary" />
                  <label htmlFor="active" className="text-sm font-medium text-gray-700">Aktif Satışta</label>
                </div>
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

      {/* Table */}
      <div className="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
        {isLoading ? (
          <div className="p-8 text-center text-sm text-gray-400">Yükleniyor...</div>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-xs text-gray-500 uppercase">
              <tr>
                <th className="px-4 py-3 text-left">Ürün</th>
                <th className="px-4 py-3 text-left">Marka</th>
                <th className="px-4 py-3 text-right">Fiyat</th>
                <th className="px-4 py-3 text-center">Stok</th>
                <th className="px-4 py-3 text-center">Durum</th>
                <th className="px-4 py-3 text-center">İşlem</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-gray-50">
              {products.map(p => (
                <tr key={p.id} className="hover:bg-gray-50/50">
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-3">
                      <div className="h-11 w-11 shrink-0 overflow-hidden rounded-lg bg-gray-100 flex items-center justify-center">
                        {(p.images?.[0]?.imageUrl || p.mainImageUrl) ? (
                          <img src={p.images?.[0]?.imageUrl || p.mainImageUrl || ''} alt={p.name} className="h-full w-full object-cover" />
                        ) : (
                          <span className="text-lg">📦</span>
                        )}
                      </div>
                      <div className="min-w-0">
                        <p className="font-medium text-gray-900 line-clamp-1">{p.name}</p>
                        <p className="text-xs text-gray-400">{p.categoryName}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-4 py-3 text-gray-500 font-medium text-xs">{p.brand}</td>
                  <td className="px-4 py-3 text-right">
                    <p className="font-semibold">{formatCurrency(p.price)}</p>
                  </td>
                  <td className="px-4 py-3 text-center">
                    <div className="flex flex-col items-center">
                      <span className="font-bold text-gray-900">{p.satilabilirStok ?? p.stockQuantity}</span>
                      {p.reservedStock > 0 && (
                        <span className="text-[10px] text-gray-500" title={`Toplam: ${p.stockQuantity}, Rezerve: ${p.reservedStock}`}>
                          Top: {p.stockQuantity}
                        </span>
                      )}
                    </div>
                  </td>
                  <td className="px-4 py-3 text-center">
                    <button onClick={() => toggleMutation.mutate({ id: p.id, active: !p.active })} className="text-gray-400 hover:text-vedat-primary">
                      {p.active ? <ToggleRight className="h-5 w-5 text-green-500 mx-auto" /> : <ToggleLeft className="h-5 w-5 mx-auto" />}
                    </button>
                  </td>
                  <td className="px-4 py-3 text-center">
                    <div className="flex items-center justify-center gap-1">
                      <button onClick={() => openEdit(p)} className="p-1.5 hover:bg-blue-50 rounded text-gray-400 hover:text-blue-500">
                        <Edit2 className="h-3.5 w-3.5" />
                      </button>
                      <button onClick={() => { if (confirm('Ürünü silmek istiyor musunuz?')) deleteMutation.mutate(p.id) }}
                        className="p-1.5 hover:bg-red-50 rounded text-gray-400 hover:text-red-500">
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {products.length === 0 && (
                <tr><td colSpan={6} className="text-center text-gray-400 py-10">Ürün bulunamadı</td></tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-1">
          {Array.from({ length: totalPages }, (_, i) => (
            <button key={i} onClick={() => setPage(i)}
              className={`px-3 py-1 rounded text-sm ${i === page ? 'bg-vedat-primary text-white' : 'bg-white border text-gray-600 hover:bg-gray-50'}`}>
              {i + 1}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
