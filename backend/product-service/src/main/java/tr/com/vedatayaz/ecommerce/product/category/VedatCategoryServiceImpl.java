package tr.com.vedatayaz.ecommerce.product.category;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryRequest;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryResponse;
import tr.com.vedatayaz.ecommerce.product.config.VedatRedisCacheConfig;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatCategoryServiceImpl implements VedatCategoryService {

    private final VedatCategoryRepository categoryRepository;
    private final VedatCategoryMapper categoryMapper;
    private final VedatCatalogCategorySynchronizer catalogCategorySynchronizer;

    @Override
    @Cacheable(VedatRedisCacheConfig.CACHE_CATEGORY_TREE)
    @Transactional
    public List<VedatCategoryResponse> rootKategorileriListele() {
        catalogCategorySynchronizer.ensureCatalogCategories();
        List<VedatCategory> katalogKategorileri = categoryRepository.findByParentIsNullAndActiveTrue().stream()
                .filter(VedatCatalogCategory::isCatalogRoot)
                .sorted(VedatCatalogCategory.orderByCatalog())
                .toList();
        return katalogKategorileri.stream()
                .map(this::katalogKategoriResponseOlustur)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VedatCategoryResponse detayGetir(Long id) {
        return categoryMapper.toResponse(kategoriBulVeyaHataFirlat(id));
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_CATEGORY_TREE, allEntries = true)
    @Transactional
    public VedatCategoryResponse olustur(VedatCategoryRequest request) {
        if (categoryRepository.existsBySlug(request.slug())) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda: " + request.slug());
        }

        VedatCategory parent = request.parentId() == null ? null : kategoriBulVeyaHataFirlat(request.parentId());

        VedatCategory yeni = VedatCategory.builder()
                .name(request.name())
                .slug(request.slug())
                .description(request.description())
                .parent(parent)
                .active(request.active() == null ? true : request.active())
                .build();

        VedatCategory kayitli = categoryRepository.save(yeni);
        log.info("Vedat: yeni kategori olusturuldu - id={}, slug={}", kayitli.getId(), kayitli.getSlug());
        return categoryMapper.toResponse(kayitli);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_CATEGORY_TREE, allEntries = true)
    @Transactional
    public VedatCategoryResponse guncelle(Long id, VedatCategoryRequest request) {
        VedatCategory mevcut = kategoriBulVeyaHataFirlat(id);
        if (!mevcut.getSlug().equals(request.slug()) && categoryRepository.existsBySlug(request.slug())) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda: " + request.slug());
        }

        mevcut.setName(request.name());
        mevcut.setSlug(request.slug());
        mevcut.setDescription(request.description());
        mevcut.setActive(request.active() == null ? mevcut.isActive() : request.active());
        if (request.parentId() != null && !request.parentId().equals(id)) {
            mevcut.setParent(kategoriBulVeyaHataFirlat(request.parentId()));
        }
        return categoryMapper.toResponse(categoryRepository.save(mevcut));
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_CATEGORY_TREE, allEntries = true)
    @Transactional
    public void sil(Long id) {
        VedatCategory mevcut = kategoriBulVeyaHataFirlat(id);
        // Soft-disable: gercek silme yerine pasiflestiriyoruz (hizmet alti urunler bozulmasin).
        mevcut.setActive(false);
        categoryRepository.save(mevcut);
    }

    private VedatCategory kategoriBulVeyaHataFirlat(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CATEGORY_NOT_FOUND,
                        "Kategori bulunamadi: id=" + id));
    }

    private VedatCategoryResponse katalogKategoriResponseOlustur(VedatCategory kategori) {
        return new VedatCategoryResponse(
                kategori.getId(),
                kategori.getName(),
                kategori.getSlug(),
                kategori.getDescription(),
                null,
                kategori.isActive(),
                List.of()
        );
    }
}
