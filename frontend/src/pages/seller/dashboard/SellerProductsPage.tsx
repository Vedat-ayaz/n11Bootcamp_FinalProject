import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { sellerApi } from '@/api/seller.api'
import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Edit2, Trash2, X, Check, Package, Upload, Bot } from 'lucide-react'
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
  availableColors: z.string().optional(),
  availableSizes: z.string().optional(),
})

type ProductForm = z.infer<typeof productSchema>

export default function SellerProductsPage() {
  const queryClient = useQueryClient()
  const [page, setPage]             = useState(0)
  const [search, setSearch]         = useState('')
  const [showForm, setShowForm]     = useState(false)
  const [editing, setEditing]       = useState<Product | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['seller-products', page, search],
    queryFn: () => sellerApi.getMyProducts({ page, size: 15, q: search || undefined }),
  })

  const { catalogCategories } = useCatalogCategories()

  const products   = data?.data?.content ?? []
  const totalPages = data?.data?.totalPages ?? 1

  const form = useForm<ProductForm>({
    resolver: zodResolver(productSchema),
    defaultValues: { active: true, stockQuantity: 0, imageUrls: '' },
  })

  const [imageFiles, setImageFiles] = useState<File[]>([])
  const [uploading, setUploading]   = useState(false)
  const [generatingDesc, setGeneratingDesc] = useState(false)

  function openCreate() {
    setEditing(null)
    form.reset({ active: true, stockQuantity: 0, imageUrls: '', availableColors: '', availableSizes: '' })
    setImageFiles([])
    setShowForm(true)
  }

  function openEdit(p: Product) {
    setEditing(p)
    form.reset({
      name: p.name, description: p.description, price: p.price,
      stockQuantity: p.stockQuantity, brand: p.brand,
      active: p.active, categorySlug: p.categorySlug,
      imageUrls: p.images?.map(i => i.imageUrl).join('\n') || '',
      availableColors: p.availableColors?.join(', ') || '',
      availableSizes: p.availableSizes?.join(', ') || '',
    })
    setImageFiles([])
    setShowForm(true)
  }

  const handleGenerateDescription = async () => {
    const name = form.getValues('name');
    const brand = form.getValues('brand');
    const categorySlug = form.getValues('categorySlug');
    
    if (!name || name.length < 2) {
      toast.error('Şablon için önce ürün adını girmelisiniz');
      return;
    }
    
    setGeneratingDesc(true);
    
    // Simulate AI generation delay
    await new Promise(resolve => setTimeout(resolve, 1500));
    
    const categoryName = catalogCategories.find(c => c.slug === categorySlug)?.name || 'ürün';
    
    const template = `${brand ? brand + ' kalitesiyle ' : ''}özenle tasarlanan ${name}, tarzınızı ve ihtiyaçlarınızı en iyi şekilde karşılar. Özel ${categoryName} koleksiyonumuzun öne çıkan parçası, dayanıklı malzemesi ve şık tasarımıyla dikkat çekiyor. Günlük kullanıma uygun, pratik ve estetik bir çözüm arayanlar için mükemmel bir tercih.

Özellikler:
- Birinci sınıf malzeme kalitesi
- Modern ve şık tasarım
- Uzun ömürlü kullanım garantisi`;
    
    form.setValue('description', template);
    toast.success('Yapay zeka şablonu uygulandı!');
    setGeneratingDesc(false);
  }

  const createMutation = useMutation({
    mutationFn: (d: any) => sellerApi.createProduct(d),
  })

  const updateMutation = useMutation({
    mutationFn: (d: any) => sellerApi.updateProduct(editing!.id, d),
  })

  const deleteMutation = useMutation({
    mutationFn: (id: number) => sellerApi.deleteProduct(id),
    onSuccess: () => {
      toast.success('Ürün silindi')
      queryClient.invalidateQueries({ queryKey: ['seller-products'] })
    },
  })

  async function handleSubmit(d: ProductForm) {
    const slug = d.name.toLowerCase().replace(/[^a-z0-9ğüşıöç]/g, '-').replace(/-+/g, '-').replace(/^-|-$/g, '')
    const images = (d.imageUrls ?? '')
      .split(/\r?\n/)
      .map(url => url.trim())
      .filter(Boolean)
      .map((imageUrl, index) => ({ imageUrl, main: index === 0 }))
    
    const availableColors = d.availableColors ? d.availableColors.split(',').map(s => s.trim()).filter(Boolean) : []
    const availableSizes = d.availableSizes ? d.availableSizes.split(',').map(s => s.trim()).filter(Boolean) : []

    const selectedCategory = catalogCategories.find(category => category.slug === d.categorySlug)
    const categoryId = selectedCategory && selectedCategory.id > 0 ? selectedCategory.id : undefined
    const { imageUrls, ...productData } = d
    const productPayload = categoryId ? { ...productData, categoryId, availableColors, availableSizes } : { ...productData, availableColors, availableSizes }
    const payload = images.length > 0 ? { ...productPayload, slug, images } : { ...productPayload, slug }
    
    try {
      setUploading(true)
      let productId = editing?.id
      
      if (editing) {
        await updateMutation.mutateAsync(payload)
      } else {
        const res = await createMutation.mutateAsync(payload)
        productId = res.data?.id
      }
      
      // Lokal dosyalar varsa yükle
      if (productId && imageFiles.length > 0) {
        await sellerApi.uploadProductImages(productId, imageFiles)
      }
      
      toast.success(editing ? 'Ürün başarıyla güncellendi' : 'Ürün başarıyla eklendi')
      queryClient.invalidateQueries({ queryKey: ['seller-products'] })
      setShowForm(false)
    } catch (error) {
      toast.error('İşlem sırasında hata oluştu')
    } finally {
      setUploading(false)
    }
  }

  const isPending = createMutation.isPending || updateMutation.isPending || uploading

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files) {
      setImageFiles(Array.from(e.target.files))
    }
  }

  return (
    <div className="p-8 max-w-6xl mx-auto space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-6">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 flex items-center gap-2">
            <Package className="w-6 h-6 text-blue-600" /> Ürünlerim
          </h1>
          <p className="text-slate-500 text-sm mt-1">Mağazanızda satılan ürünleri yönetin</p>
        </div>
        <button onClick={openCreate} className="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2.5 rounded-xl font-medium flex items-center gap-2 transition-colors">
          <Plus className="h-5 w-5" /> Yeni Ürün Ekle
        </button>
      </div>

      <div className="flex items-center gap-4 mb-6">
        <input
          value={search}
          onChange={e => { setSearch(e.target.value); setPage(0) }}
          className="w-full max-w-md px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none"
          placeholder="Ürün adı veya marka ara..."
        />
      </div>

      {showForm && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 backdrop-blur-sm p-4">
          <div className="bg-white rounded-2xl shadow-xl w-full max-w-2xl max-h-[90vh] overflow-y-auto">
            <div className="sticky top-0 bg-white border-b border-slate-100 px-6 py-4 flex items-center justify-between z-10">
              <h2 className="font-bold text-xl text-slate-800">{editing ? 'Ürünü Düzenle' : 'Yeni Ürün Ekle'}</h2>
              <button onClick={() => setShowForm(false)} className="p-2 hover:bg-slate-100 rounded-full transition-colors"><X className="h-5 w-5 text-slate-500" /></button>
            </div>
            <form onSubmit={form.handleSubmit(handleSubmit)} className="p-6 space-y-5">
              <div className="grid sm:grid-cols-2 gap-5">
                <div className="sm:col-span-2">
                  <label className="block text-sm font-medium text-slate-700 mb-1">Ürün Adı</label>
                  <input {...form.register('name')} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" />
                  {form.formState.errors.name && <p className="text-red-500 text-xs mt-1">{form.formState.errors.name.message}</p>}
                </div>
                <div className="sm:col-span-2">
                  <div className="flex items-center justify-between mb-1">
                    <label className="block text-sm font-medium text-slate-700">Açıklama</label>
                    <button 
                      type="button" 
                      onClick={handleGenerateDescription}
                      disabled={generatingDesc}
                      className="text-xs font-medium text-indigo-600 bg-indigo-50 px-2 py-1 rounded hover:bg-indigo-100 flex items-center gap-1 disabled:opacity-50"
                    >
                      <Bot className="w-3 h-3" />
                      {generatingDesc ? 'Oluşturuluyor...' : 'AI Şablon Kullan'}
                    </button>
                  </div>
                  <textarea {...form.register('description')} rows={4} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none resize-none" />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Fiyat (₺)</label>
                  <input {...form.register('price')} type="number" step="0.01" className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Stok Miktarı</label>
                  <input {...form.register('stockQuantity')} type="number" className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Marka</label>
                  <input {...form.register('brand')} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Kategori</label>
                  <select {...form.register('categorySlug')} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none">
                    <option value="">Seçin</option>
                    {catalogCategories.map(c => <option key={c.slug} value={c.slug}>{c.name}</option>)}
                  </select>
                </div>

                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Mevcut Renkler (Virgülle ayırın)</label>
                  <input {...form.register('availableColors')} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" placeholder="Siyah, Beyaz, Mavi..." />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Mevcut Bedenler (Virgülle ayırın)</label>
                  <input {...form.register('availableSizes')} className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none" placeholder="S, M, L, XL..." />
                </div>
                
                {/* Local Fotoğraf Yükleme */}
                <div className="sm:col-span-2">
                  <label className="block text-sm font-medium text-slate-700 mb-1">Bilgisayardan Fotoğraf Yükle</label>
                  <div className="flex items-center justify-center w-full">
                    <label className="flex flex-col items-center justify-center w-full h-32 border-2 border-slate-300 border-dashed rounded-xl cursor-pointer bg-slate-50 hover:bg-slate-100 transition-colors">
                      <div className="flex flex-col items-center justify-center pt-5 pb-6">
                        <Upload className="w-8 h-8 mb-2 text-slate-400" />
                        <p className="mb-2 text-sm text-slate-500"><span className="font-semibold">Tıklayın</span> veya sürükleyip bırakın</p>
                        <p className="text-xs text-slate-400">PNG, JPG, WEBP (Maks 5MB)</p>
                      </div>
                      <input type="file" className="hidden" multiple accept="image/*" onChange={handleFileChange} />
                    </label>
                  </div>
                  {imageFiles.length > 0 && (
                    <div className="mt-3 flex gap-2 flex-wrap">
                      {imageFiles.map((file, i) => (
                        <div key={i} className="px-3 py-1 bg-blue-50 text-blue-700 rounded-md text-xs font-medium border border-blue-100">
                          {file.name}
                        </div>
                      ))}
                    </div>
                  )}
                </div>

                <div className="sm:col-span-2">
                  <label className="block text-sm font-medium text-slate-700 mb-1">Veya İnternetten URL Ekle (Her satıra bir adet)</label>
                  <textarea
                    {...form.register('imageUrls')}
                    rows={2}
                    className="w-full px-4 py-2.5 rounded-xl border border-slate-200 focus:ring-2 focus:ring-blue-500 outline-none resize-none font-mono text-sm"
                    placeholder="https://..."
                  />
                </div>
                <div className="flex items-center gap-3 sm:col-span-2 pt-2">
                  <input type="checkbox" {...form.register('active')} id="active" className="w-5 h-5 text-blue-600 rounded focus:ring-blue-500" />
                  <label htmlFor="active" className="font-medium text-slate-700">Ürünü Satışa Aç</label>
                </div>
              </div>
              <div className="flex gap-3 pt-6 border-t border-slate-100">
                <button type="submit" disabled={isPending} className="flex-1 bg-blue-600 text-white px-4 py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50 flex items-center justify-center gap-2">
                  <Check className="h-5 w-5" /> {isPending ? 'Kaydediliyor...' : 'Kaydet'}
                </button>
                <button type="button" onClick={() => setShowForm(false)} className="flex-1 bg-slate-100 text-slate-700 px-4 py-3 rounded-xl font-medium hover:bg-slate-200">İptal</button>
              </div>
            </form>
          </div>
        </div>
      )}

      <div className="bg-white rounded-2xl shadow-sm border border-slate-100 overflow-hidden">
        {isLoading ? (
          <div className="p-12 text-center text-slate-500">Yükleniyor...</div>
        ) : (
          <table className="w-full text-sm text-left">
            <thead className="bg-slate-50 text-slate-600 font-medium border-b border-slate-100">
              <tr>
                <th className="px-6 py-4">Ürün</th>
                <th className="px-6 py-4">Marka</th>
                <th className="px-6 py-4 text-right">Fiyat</th>
                <th className="px-6 py-4 text-center">Stok</th>
                <th className="px-6 py-4 text-center">Durum</th>
                <th className="px-6 py-4 text-center">İşlem</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {products.map((p: any) => (
                <tr key={p.id} className="hover:bg-slate-50 transition-colors">
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-4">
                      <div className="w-12 h-12 rounded-lg bg-slate-100 flex items-center justify-center overflow-hidden shrink-0">
                        {p.images?.[0]?.imageUrl || p.mainImageUrl ? (
                          <img src={p.images?.[0]?.imageUrl || p.mainImageUrl} alt={p.name} className="w-full h-full object-cover" />
                        ) : (
                          <Package className="w-6 h-6 text-slate-400" />
                        )}
                      </div>
                      <div>
                        <p className="font-medium text-slate-900 line-clamp-1">{p.name}</p>
                        <p className="text-xs text-slate-500 mt-0.5">{p.categoryName}</p>
                      </div>
                    </div>
                  </td>
                  <td className="px-6 py-4 text-slate-600">{p.brand}</td>
                  <td className="px-6 py-4 text-right font-medium text-slate-900">{formatCurrency(p.price)}</td>
                  <td className="px-6 py-4 text-center">
                    <div className="flex flex-col items-center">
                      <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${(p.satilabilirStok ?? p.stockQuantity) > 10 ? 'bg-emerald-100 text-emerald-700' : (p.satilabilirStok ?? p.stockQuantity) > 0 ? 'bg-amber-100 text-amber-700' : 'bg-red-100 text-red-700'}`}>
                        {p.satilabilirStok ?? p.stockQuantity}
                      </span>
                      {p.reservedStock > 0 && (
                        <span className="text-[10px] text-slate-500 mt-1" title={`Toplam: ${p.stockQuantity}, Rezerve: ${p.reservedStock}`}>
                          Top: {p.stockQuantity}
                        </span>
                      )}
                    </div>
                  </td>
                  <td className="px-6 py-4 text-center">
                    <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${p.active ? 'bg-blue-100 text-blue-700' : 'bg-slate-100 text-slate-600'}`}>
                      {p.active ? 'Aktif' : 'Pasif'}
                    </span>
                  </td>
                  <td className="px-6 py-4">
                    <div className="flex items-center justify-center gap-2">
                      <button onClick={() => openEdit(p)} className="p-2 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors" title="Düzenle">
                        <Edit2 className="w-4 h-4" />
                      </button>
                      <button onClick={() => { if (confirm('Silmek istediğinize emin misiniz?')) deleteMutation.mutate(p.id) }} className="p-2 text-red-600 hover:bg-red-50 rounded-lg transition-colors" title="Sil">
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {products.length === 0 && (
                <tr><td colSpan={6} className="text-center text-slate-500 py-12">Henüz ürün eklemediniz.</td></tr>
              )}
            </tbody>
          </table>
        )}
      </div>
      
      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-2 mt-6">
          {Array.from({ length: totalPages }, (_, i) => (
            <button key={i} onClick={() => setPage(i)}
              className={`w-10 h-10 rounded-xl text-sm font-medium transition-colors ${i === page ? 'bg-blue-600 text-white shadow-sm' : 'bg-white text-slate-600 border border-slate-200 hover:bg-slate-50'}`}>
              {i + 1}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}
