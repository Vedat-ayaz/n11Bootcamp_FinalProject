package tr.com.vedatayaz.ecommerce.product.category;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class VedatCatalogCategorySynchronizer {

    private final VedatCategoryRepository categoryRepository;

    @Transactional
    public void ensureCatalogCategories() {
        for (VedatCatalogCategory catalogCategory : VedatCatalogCategory.values()) {
            VedatCategory category = categoryRepository.findBySlug(catalogCategory.slug())
                    .orElseGet(VedatCategory::new);

            category.setName(catalogCategory.displayName());
            category.setSlug(catalogCategory.slug());
            category.setDescription(catalogCategory.description());
            category.setParent(null);
            category.setActive(true);
            categoryRepository.save(category);
        }
    }
}
