package tr.com.vedatayaz.ecommerce.product.category;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VedatCatalogCategoryInitializer implements ApplicationRunner {

    private final VedatCatalogCategorySynchronizer catalogCategorySynchronizer;

    @Override
    public void run(ApplicationArguments args) {
        catalogCategorySynchronizer.ensureCatalogCategories();
    }
}
