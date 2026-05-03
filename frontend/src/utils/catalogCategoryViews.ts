import { compareCatalogCategorySlug, getCategoryPresentation } from '@/constants/catalogCategories'
import type { Category } from '@/types'

export interface CatalogCategoryView {
  id: number
  name: string
  slug: string
  emoji: string
  navColor: string
  heroColor: string
  heroShadow: string
}

export function buildCatalogCategoryViews(categories: Category[]): CatalogCategoryView[] {
  const categoriesBySlug = new Map(categories.map(category => [category.slug, category]))

  return sortCatalogCategories(CATALOG_CATEGORY_FALLBACKS)
    .map(fallback => {
      const category = categoriesBySlug.get(fallback.slug)
      const presentation = getCategoryPresentation(fallback.slug)
      return {
        id: category?.id ?? fallback.id,
        name: category?.name ?? presentation.name,
        slug: fallback.slug,
        emoji: presentation.emoji,
        navColor: presentation.navColor,
        heroColor: presentation.heroColor,
        heroShadow: presentation.heroShadow,
      }
    })
}

const CATALOG_CATEGORY_FALLBACKS: Category[] = [
  { id: -1, name: 'Elektronik', slug: 'elektronik' },
  { id: -2, name: 'Giyim', slug: 'giyim' },
  { id: -3, name: 'Ev', slug: 'ev' },
  { id: -4, name: 'Spor', slug: 'spor' },
  { id: -5, name: 'Kitap', slug: 'kitap' },
  { id: -6, name: 'Kozmetik', slug: 'kozmetik' },
  { id: -7, name: 'Oyuncak', slug: 'oyuncak' },
  { id: -8, name: 'Otomativ', slug: 'otomativ' },
]

export function sortCatalogCategories(categories: Category[]): Category[] {
  return [...categories].sort((left, right) => {
    const knownOrder = compareCatalogCategorySlug(left.slug, right.slug)
    if (knownOrder !== 0) {
      return knownOrder
    }

    return left.name.localeCompare(right.name, 'tr')
  })
}
