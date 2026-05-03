import { useQuery } from '@tanstack/react-query'
import { productsApi } from '@/api/products'
import { buildCatalogCategoryViews } from '@/utils/catalogCategoryViews'

export function useCatalogCategories() {
  const query = useQuery({
    queryKey: ['categories'],
    queryFn: () => productsApi.categories(),
  })

  const categories = query.data?.data ?? []
  const catalogCategories = buildCatalogCategoryViews(categories)

  return {
    ...query,
    categories,
    catalogCategories,
  }
}
