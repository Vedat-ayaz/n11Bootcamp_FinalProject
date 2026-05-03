import type { Category } from '@/types'
import { sortCatalogCategories } from '@/utils/catalogCategoryViews'
import { isCatalogCategorySlug } from '@/constants/catalogCategories'

export interface CategorySelectOption {
  id: number
  label: string
}

export function buildCategorySelectOptions(categories: Category[]): CategorySelectOption[] {
  return sortCatalogCategories(categories)
    .filter(category => isCatalogCategorySlug(category.slug))
    .map(category => ({
      id: category.id,
      label: category.name,
    }))
}
