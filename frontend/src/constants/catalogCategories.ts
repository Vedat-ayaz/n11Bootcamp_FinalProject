export interface CatalogCategory {
  name: string
  slug: string
  emoji: string
  navColor: string
  heroColor: string
  heroShadow: string
}

export const CATALOG_CATEGORIES: CatalogCategory[] = [
  {
    name: 'Elektronik',
    slug: 'elektronik',
    emoji: '📱',
    navColor: 'text-blue-400',
    heroColor: 'from-blue-500 to-indigo-600',
    heroShadow: 'shadow-blue-500/30',
  },
  {
    name: 'Giyim',
    slug: 'giyim',
    emoji: '👕',
    navColor: 'text-pink-400',
    heroColor: 'from-pink-500 to-rose-600',
    heroShadow: 'shadow-pink-500/30',
  },
  {
    name: 'Ev',
    slug: 'ev',
    emoji: '🏠',
    navColor: 'text-emerald-400',
    heroColor: 'from-emerald-500 to-teal-600',
    heroShadow: 'shadow-emerald-500/30',
  },
  {
    name: 'Spor',
    slug: 'spor',
    emoji: '⚽',
    navColor: 'text-yellow-400',
    heroColor: 'from-yellow-500 to-orange-500',
    heroShadow: 'shadow-yellow-500/30',
  },
  {
    name: 'Kitap',
    slug: 'kitap',
    emoji: '📚',
    navColor: 'text-purple-400',
    heroColor: 'from-purple-500 to-violet-600',
    heroShadow: 'shadow-purple-500/30',
  },
  {
    name: 'Kozmetik',
    slug: 'kozmetik',
    emoji: '💄',
    navColor: 'text-rose-400',
    heroColor: 'from-red-500 to-pink-600',
    heroShadow: 'shadow-red-500/30',
  },
  {
    name: 'Oyuncak',
    slug: 'oyuncak',
    emoji: '🧸',
    navColor: 'text-amber-400',
    heroColor: 'from-amber-500 to-orange-600',
    heroShadow: 'shadow-amber-500/30',
  },
  {
    name: 'Otomativ',
    slug: 'otomativ',
    emoji: '🚗',
    navColor: 'text-sky-400',
    heroColor: 'from-sky-500 to-cyan-600',
    heroShadow: 'shadow-sky-500/30',
  },
]

export const DEFAULT_CATEGORY_PRESENTATION: CatalogCategory = {
  name: 'Kategori',
  slug: '',
  emoji: '📦',
  navColor: 'text-gray-400',
  heroColor: 'from-gray-500 to-slate-600',
  heroShadow: 'shadow-gray-500/20',
}

const catalogCategoryOrder = new Map(CATALOG_CATEGORIES.map((category, index) => [category.slug, index]))
const catalogCategoryPresentation = new Map(CATALOG_CATEGORIES.map(category => [category.slug, category]))

export function isCatalogCategorySlug(slug: string): boolean {
  return catalogCategoryPresentation.has(slug)
}

export function getCategoryPresentation(slug: string): CatalogCategory {
  return catalogCategoryPresentation.get(slug) ?? { ...DEFAULT_CATEGORY_PRESENTATION, slug }
}

export function compareCatalogCategorySlug(leftSlug: string, rightSlug: string): number {
  const leftOrder = catalogCategoryOrder.get(leftSlug) ?? Number.MAX_SAFE_INTEGER
  const rightOrder = catalogCategoryOrder.get(rightSlug) ?? Number.MAX_SAFE_INTEGER
  return leftOrder - rightOrder
}
