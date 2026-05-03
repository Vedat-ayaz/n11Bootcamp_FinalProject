import { useQuery } from '@tanstack/react-query'
import { productsApi } from '@/api/products'
import { useSearchParams } from 'react-router-dom'
import { formatCurrency } from '@/lib/utils'
import { Filter, SlidersHorizontal, Star, X } from 'lucide-react'
import { useState } from 'react'

import { useCatalogCategories } from '@/hooks/useCatalogCategories'
import ProductCard from '@/components/product/ProductCard'

const SORT_OPTIONS = [
  { value: 'createdAt,desc', label: 'En Yeni' },
  { value: 'price,asc',      label: 'Fiyat: Düşükten Yükseğe' },
  { value: 'price,desc',     label: 'Fiyat: Yüksekten Düşüğe' },
  { value: 'name,asc',       label: 'İsim: A-Z' },
]

interface FilterDraft {
  minPrice: string
  maxPrice: string
  minRating: string
  inStock: boolean
}

function buildDraftFromParams(params: URLSearchParams): FilterDraft {
  return {
    minPrice:  params.get('minPrice')  ?? '',
    maxPrice:  params.get('maxPrice')  ?? '',
    minRating: params.get('minRating') ?? '',
    inStock:   params.get('inStock') === 'true',
  }
}

export default function ProductListPage() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [page, setPage] = useState(0)
  const [draft, setDraft] = useState<FilterDraft>(() => buildDraftFromParams(searchParams))

  const search     = searchParams.get('search') ?? ''
  const category   = searchParams.get('category') ?? undefined
  const categoryId = searchParams.get('categoryId') ? Number(searchParams.get('categoryId')) : undefined
  const sort       = searchParams.get('sort') ?? 'createdAt,desc'
  const minPrice   = searchParams.get('minPrice') ? Number(searchParams.get('minPrice')) : undefined
  const maxPrice   = searchParams.get('maxPrice') ? Number(searchParams.get('maxPrice')) : undefined
  const minRating  = searchParams.get('minRating') ? Number(searchParams.get('minRating')) : undefined
  const inStock    = searchParams.get('inStock') === 'true' ? true : undefined



  const { data, isLoading } = useQuery({
    queryKey: ['products', { search, category, categoryId, sort, minPrice, maxPrice, minRating, inStock, page }],
    queryFn: () => productsApi.list({ search, category, categoryId, sort, minPrice, maxPrice, minRating, inStock, page, size: 20 }),
  })

  const { catalogCategories } = useCatalogCategories()


  const paged = data?.data

  const updateCategory = (cat?: string, catId?: string) => {
    const p = new URLSearchParams(searchParams)
    p.delete('category')
    p.delete('categoryId')
    if (cat) p.set('category', cat)
    if (catId) p.set('categoryId', catId)
    setSearchParams(p)
    setPage(0)
  }

  const applyFilters = () => {
    const p = new URLSearchParams(searchParams)
    if (draft.minPrice) { p.set('minPrice', draft.minPrice); } else { p.delete('minPrice'); }
    if (draft.maxPrice) { p.set('maxPrice', draft.maxPrice); } else { p.delete('maxPrice'); }
    if (draft.minRating) { p.set('minRating', draft.minRating); } else { p.delete('minRating'); }
    if (draft.inStock) { p.set('inStock', 'true'); } else { p.delete('inStock'); }
    setSearchParams(p)
    setPage(0)
  }

  const clearFilters = () => {
    const p = new URLSearchParams()
    if (search)   p.set('search', search)
    if (category) p.set('category', category)
    if (sort && sort !== 'createdAt,desc') p.set('sort', sort)
    setSearchParams(p)
    setDraft({ minPrice: '', maxPrice: '', minRating: '', inStock: false })
    setPage(0)
  }

  const hasActiveFilters = !!(minPrice || maxPrice || minRating || inStock)

  return (
    <div className="max-w-7xl mx-auto px-4 py-6">
      <div className="flex gap-6">
        {/* Sidebar Filter */}
        <aside className="w-60 shrink-0 hidden md:block">
          <div className="card sticky top-24 space-y-5">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <SlidersHorizontal className="h-4 w-4 text-vedat-primary" />
                <h3 className="font-semibold text-gray-900">Filtreler</h3>
              </div>
              {hasActiveFilters && (
                <button onClick={clearFilters} className="text-xs text-gray-400 hover:text-red-500 flex items-center gap-1 transition-colors">
                  <X className="h-3 w-3" /> Temizle
                </button>
              )}
            </div>

            {/* Categories */}
            <div>
              <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-2">Kategori</p>
              <button
                onClick={() => updateCategory()}
                className={`block w-full text-left text-sm px-2 py-1.5 rounded hover:bg-gray-50 ${!category && !categoryId ? 'text-vedat-primary font-semibold' : 'text-gray-700'}`}
              >
                Tümü
              </button>
              {catalogCategories.map(cat => (
                <button
                  key={cat.slug}
                  onClick={() => updateCategory(cat.slug)}
                  className={`block w-full text-left text-sm px-2 py-1.5 rounded hover:bg-gray-50 ${category === cat.slug ? 'text-vedat-primary font-semibold' : 'text-gray-700'}`}
                >
                  <span className="mr-1">{cat.emoji}</span>
                  {cat.name}
                </button>
              ))}
            </div>

            {/* Divider */}
            <hr className="border-gray-100" />

            {/* Price Range */}
            <div>
              <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-2">Fiyat Aralığı</p>
              <div className="flex gap-2">
                <input
                  type="number"
                  placeholder="Min ₺"
                  value={draft.minPrice}
                  onChange={e => setDraft(d => ({ ...d, minPrice: e.target.value }))}
                  className="input-field text-xs w-full"
                />
                <input
                  type="number"
                  placeholder="Max ₺"
                  value={draft.maxPrice}
                  onChange={e => setDraft(d => ({ ...d, maxPrice: e.target.value }))}
                  className="input-field text-xs w-full"
                />
              </div>
            </div>

            {/* Min Rating */}
            <div>
              <p className="text-xs font-semibold text-gray-500 uppercase tracking-wide mb-2">Minimum Puan</p>
              <div className="flex gap-1">
                {[1, 2, 3, 4, 5].map(star => (
                  <button
                    key={star}
                    onClick={() => setDraft(d => ({ ...d, minRating: d.minRating === String(star) ? '' : String(star) }))}
                    className={`flex-1 flex items-center justify-center py-1.5 rounded-lg border text-xs font-medium transition-all ${
                      draft.minRating === String(star)
                        ? 'bg-amber-400 border-amber-500 text-white'
                        : 'border-gray-200 text-gray-600 hover:border-amber-300 hover:bg-amber-50'
                    }`}
                  >
                    <Star className={`h-3 w-3 ${draft.minRating === String(star) ? 'fill-white text-white' : 'text-amber-400'}`} />
                    <span className="ml-0.5">{star}+</span>
                  </button>
                ))}
              </div>
            </div>

            {/* Checkboxes */}
            <div className="space-y-2">
              <label className="flex items-center gap-2.5 cursor-pointer group">
                <input
                  type="checkbox"
                  checked={draft.inStock}
                  onChange={e => setDraft(d => ({ ...d, inStock: e.target.checked }))}
                  className="w-4 h-4 rounded text-vedat-primary focus:ring-vedat-primary"
                />
                <span className="text-sm text-gray-700 group-hover:text-gray-900">Sadece Stokta Olanlar</span>
              </label>
            </div>

            {/* Apply Button */}
            <button
              onClick={applyFilters}
              className="w-full bg-vedat-primary hover:bg-orange-500 text-white text-sm font-semibold py-2.5 rounded-xl transition-all duration-200 shadow-md shadow-orange-500/20 hover:shadow-orange-500/30 active:scale-95"
            >
              Uygula
            </button>
          </div>
        </aside>

        {/* Main */}
        <div className="flex-1">
          {/* Toolbar */}
          <div className="flex items-center justify-between mb-4 flex-wrap gap-3">
            <div>
              <h1 className="text-xl font-bold text-gray-900">
                {search ? `"${search}" için sonuçlar` : 'Tüm Ürünler'}
              </h1>
              {paged && (
                <p className="text-sm text-gray-500">{paged.totalElements} ürün bulundu</p>
              )}
            </div>
            <select
              value={sort}
              onChange={e => {
                const p = new URLSearchParams(searchParams)
                p.set('sort', e.target.value)
                setSearchParams(p)
              }}
              className="input-field w-auto text-sm"
            >
              {SORT_OPTIONS.map(o => (
                <option key={o.value} value={o.value}>{o.label}</option>
              ))}
            </select>
          </div>

          {/* Active filter chips */}
          {hasActiveFilters && (
            <div className="flex flex-wrap gap-2 mb-4">
              {minPrice && <span className="inline-flex items-center gap-1 text-xs bg-orange-50 text-orange-700 px-2.5 py-1 rounded-full border border-orange-200">Min: {formatCurrency(minPrice)}</span>}
              {maxPrice && <span className="inline-flex items-center gap-1 text-xs bg-orange-50 text-orange-700 px-2.5 py-1 rounded-full border border-orange-200">Max: {formatCurrency(maxPrice)}</span>}
              {minRating && <span className="inline-flex items-center gap-1 text-xs bg-amber-50 text-amber-700 px-2.5 py-1 rounded-full border border-amber-200"><Star className="h-3 w-3 fill-amber-500 text-amber-500" />{minRating}+ yıldız</span>}
              {inStock && <span className="inline-flex items-center gap-1 text-xs bg-emerald-50 text-emerald-700 px-2.5 py-1 rounded-full border border-emerald-200">Stokta</span>}
            </div>
          )}

          {/* Grid */}
          {isLoading ? (
            <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
              {Array.from({ length: 12 }).map((_, i) => (
                <div key={i} className="card animate-pulse">
                  <div className="aspect-square bg-gray-200 rounded-lg mb-3" />
                  <div className="h-3 bg-gray-200 rounded mb-2" />
                  <div className="h-4 bg-gray-200 rounded mb-3 w-3/4" />
                  <div className="h-5 bg-gray-200 rounded w-1/2" />
                </div>
              ))}
            </div>
          ) : !paged || paged.content.length === 0 ? (
            <div className="text-center py-16 text-gray-400">
              <Filter className="h-12 w-12 mx-auto mb-3 opacity-40" />
              <p className="font-medium">Ürün bulunamadı</p>
              <p className="text-sm mt-1">Farklı filtreler deneyin</p>
            </div>
          ) : (
            <>
              <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                {paged.content.map(product => (
                  <ProductCard key={product.id} product={product} />
                ))}
              </div>

              {/* Pagination */}
              {paged.totalPages > 1 && (
                <div className="flex justify-center gap-2 mt-8">
                  <button disabled={page === 0} onClick={() => setPage(p => p - 1)} className="btn-secondary px-3 py-1.5 text-sm disabled:opacity-40">Önceki</button>
                  <span className="px-4 py-1.5 text-sm text-gray-700">{page + 1} / {paged.totalPages}</span>
                  <button disabled={paged.last} onClick={() => setPage(p => p + 1)} className="btn-secondary px-3 py-1.5 text-sm disabled:opacity-40">Sonraki</button>
                </div>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  )
}
