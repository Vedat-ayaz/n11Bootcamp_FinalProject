package tr.com.vedatayaz.ecommerce.product.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.product.category.VedatCategory;
import tr.com.vedatayaz.ecommerce.product.category.VedatCatalogCategory;
import tr.com.vedatayaz.ecommerce.product.category.VedatCategoryRepository;
import tr.com.vedatayaz.ecommerce.product.config.VedatRedisCacheConfig;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductRequest;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductReviewDto;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications.VedatProductFilter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import tr.com.vedatayaz.ecommerce.product.client.VedatInventoryClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatProductServiceImpl implements VedatProductService {

    private final VedatProductRepository productRepository;
    private final VedatCategoryRepository categoryRepository;
    private final VedatProductMapper productMapper;
    private final VedatProductReviewRepository reviewRepository;
    private final VedatInventoryClient inventoryClient;

    @Override
    @Transactional(readOnly = true)
    public VedatPagedResponse<VedatProductResponse> ara(VedatProductFilter filtre, Pageable pageable) {
        // Vedat: list cache key parametre kombinasyonuna gore degisecegi icin
        // Spring Cache @Cacheable disinda manuel Redis cache mantigi gereklidir.
        // Burada listeyi cache'lememeyi tercih ediyorum cunku filter kombinasyonu
        // patlama riskine sahip; yerine tekil ProductDetail cache'liyoruz.
        Page<VedatProduct> page = productRepository.findAll(VedatProductSpecifications.filtreyle(filtre), pageable);
        return new VedatPagedResponse<>(
                // Vedat: toListResponseWithStats ile her urune gercek puan/yorum sayisi ekleniyor
                page.getContent().stream().map(productMapper::toListResponseWithStats).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public VedatPagedResponse<VedatProductDetailResponse> araAdmin(VedatProductFilter filtre, Pageable pageable) {
        Page<VedatProduct> page = productRepository.findAll(VedatProductSpecifications.filtreyle(filtre), pageable);
        return new VedatPagedResponse<>(
                page.getContent().stream().map(productMapper::toDetailResponse).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    @Cacheable(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional(readOnly = true)
    public VedatProductDetailResponse detayGetir(Long id) {
        return productMapper.toDetailResponse(urunBulVeyaHataFirlat(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VedatProductReviewDto> urunYorumlariniGetir(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(r -> new VedatProductReviewDto(
                        r.getId(),
                        r.getProduct().getId(),
                        r.getUserId(),
                        r.getUserName(),
                        r.getRating(),
                        r.getComment(),
                        r.getCreatedAt()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VedatProductDetailResponse> getByIds(List<Long> ids) {
        return productRepository.findAllById(ids).stream()
                .map(productMapper::toDetailResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VedatProductDetailResponse detayGetirSlug(String slug) {
        VedatProduct urun = productRepository.findBySlug(slug)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND,
                        "Urun bulunamadi: slug=" + slug));
        return productMapper.toDetailResponse(urun);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, allEntries = true)
    @Transactional
    public VedatProductDetailResponse olustur(VedatProductRequest request) {
        if (productRepository.findBySlug(request.slug()).isPresent()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda: " + request.slug());
        }

        VedatCategory kategori = kategoriBulVeyaHataFirlat(request.categoryId(), request.categorySlug());

        VedatProduct urun = VedatProduct.builder()
                .name(request.name())
                .slug(request.slug())
                .description(request.description())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .reservedStock(0)
                .brand(request.brand())
                .category(kategori)
                .availableColors(listToCommaString(request.availableColors()))
                .availableSizes(listToCommaString(request.availableSizes()))
                .active(request.active() == null ? true : request.active())
                .deleted(false)
                .build();
        syncImages(urun, request.images());

        VedatProduct kayitli = productRepository.save(urun);
        log.info("Vedat: yeni urun olusturuldu - id={}, slug={}", kayitli.getId(), kayitli.getSlug());
        return productMapper.toDetailResponse(kayitli);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, allEntries = true)
    @Transactional
    public VedatProductDetailResponse olusturSatici(Long sellerId, VedatProductRequest request) {
        if (productRepository.findBySlug(request.slug()).isPresent()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda: " + request.slug());
        }

        VedatCategory kategori = kategoriBulVeyaHataFirlat(request.categoryId(), request.categorySlug());

        VedatProduct urun = VedatProduct.builder()
                .name(request.name())
                .slug(request.slug())
                .description(request.description())
                .price(request.price())
                .stockQuantity(request.stockQuantity())
                .reservedStock(0)
                .brand(request.brand())
                .category(kategori)
                .availableColors(listToCommaString(request.availableColors()))
                .availableSizes(listToCommaString(request.availableSizes()))
                .active(request.active() == null ? true : request.active())
                .deleted(false)
                .sellerId(sellerId)
                .build();
        syncImages(urun, request.images());

        VedatProduct kayitli = productRepository.save(urun);
        
        try {
            inventoryClient.adminAdjust(kayitli.getId(), java.util.Map.of("delta", request.stockQuantity(), "reason", "Satici urun olusturma - ilk stok"));
        } catch (Exception e) {
            log.warn("Vedat: Inventory senkronizasyon hatasi (olusturSatici): {}", e.getMessage());
        }
        
        log.info("Vedat: yeni satici urunu olusturuldu - id={}, sellerId={}, slug={}", kayitli.getId(), sellerId, kayitli.getSlug());
        return productMapper.toDetailResponse(kayitli);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional
    public VedatProductDetailResponse guncelle(Long id, VedatProductRequest request) {
        VedatProduct mevcut = urunBulVeyaHataFirlat(id);
        if (!mevcut.getSlug().equals(request.slug())
                && productRepository.findBySlug(request.slug()).isPresent()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda");
        }

        mevcut.setName(request.name());
        mevcut.setSlug(request.slug());
        mevcut.setDescription(request.description());
        mevcut.setPrice(request.price());
        mevcut.setBrand(request.brand());
        mevcut.setStockQuantity(request.stockQuantity());
        mevcut.setAvailableColors(listToCommaString(request.availableColors()));
        mevcut.setAvailableSizes(listToCommaString(request.availableSizes()));
        if (request.active() != null) mevcut.setActive(request.active());
        if (request.categoryId() != null || kategoriSlugVarMi(request)) {
            VedatCategory kategori = kategoriBulVeyaHataFirlat(request.categoryId(), request.categorySlug());
            if (!kategori.getId().equals(mevcut.getCategory().getId())) {
                mevcut.setCategory(kategori);
            }
        }
        if (request.images() != null) {
            syncImages(mevcut, request.images());
        }
        return productMapper.toDetailResponse(productRepository.save(mevcut));
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional
    public VedatProductDetailResponse guncelleSatici(Long id, Long sellerId, VedatProductRequest request) {
        VedatProduct mevcut = urunBulVeyaHataFirlat(id);
        if (mevcut.getSellerId() == null || !mevcut.getSellerId().equals(sellerId)) {
            throw new VedatBusinessException(VedatErrorCode.UNAUTHORIZED_OPERATION, "Bu urunu guncelleme yetkiniz yok.");
        }

        if (!mevcut.getSlug().equals(request.slug())
                && productRepository.findBySlug(request.slug()).isPresent()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bu slug zaten kullanimda");
        }

        mevcut.setName(request.name());
        mevcut.setSlug(request.slug());
        mevcut.setDescription(request.description());
        mevcut.setPrice(request.price());
        mevcut.setBrand(request.brand());
        
        int oldStock = mevcut.getStockQuantity();
        mevcut.setStockQuantity(request.stockQuantity());
        
        mevcut.setAvailableColors(listToCommaString(request.availableColors()));
        mevcut.setAvailableSizes(listToCommaString(request.availableSizes()));
        if (request.active() != null) mevcut.setActive(request.active());
        if (request.categoryId() != null || kategoriSlugVarMi(request)) {
            VedatCategory kategori = kategoriBulVeyaHataFirlat(request.categoryId(), request.categorySlug());
            if (!kategori.getId().equals(mevcut.getCategory().getId())) {
                mevcut.setCategory(kategori);
            }
        }
        if (request.images() != null) {
            syncImages(mevcut, request.images());
        }
        VedatProduct saved = productRepository.save(mevcut);
        
        if (oldStock != request.stockQuantity()) {
            try {
                int delta = request.stockQuantity() - oldStock;
                inventoryClient.adminAdjust(saved.getId(), java.util.Map.of("delta", delta, "reason", "Satici stok guncelleme"));
            } catch (Exception e) {
                log.warn("Vedat: Inventory senkronizasyon hatasi (guncelleSatici): {}", e.getMessage());
            }
        }
        
        return productMapper.toDetailResponse(saved);
    }

    private String listToCommaString(List<String> list) {
        if (list == null || list.isEmpty()) return null;
        return String.join(",", list);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional
    public void softDelete(Long id) {
        VedatProduct mevcut = urunBulVeyaHataFirlat(id);
        mevcut.setDeleted(true);
        mevcut.setDeletedAt(Instant.now());
        mevcut.setActive(false);
        productRepository.save(mevcut);
        log.info("Vedat: urun soft delete edildi - id={}", id);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional
    public void softDeleteSatici(Long id, Long sellerId) {
        VedatProduct mevcut = urunBulVeyaHataFirlat(id);
        
        if (mevcut.getSellerId() == null || !mevcut.getSellerId().equals(sellerId)) {
            throw new VedatBusinessException(VedatErrorCode.UNAUTHORIZED_OPERATION, "Bu urun size ait degil");
        }
        
        mevcut.setDeleted(true);
        mevcut.setDeletedAt(Instant.now());
        mevcut.setActive(false);
        productRepository.save(mevcut);
        log.info("Vedat: satici urun soft delete edildi - id={}, sellerId={}", id, sellerId);
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#id")
    @Transactional
    public void durumDegistir(Long id, boolean aktif) {
        VedatProduct urun = urunBulVeyaHataFirlat(id);
        urun.setActive(aktif);
        productRepository.save(urun);
    }

    @Override
    @Transactional
    public void yorumEkle(Long productId, Long userId, String userName, VedatProductReviewDto request) {
        VedatProduct urun = urunBulVeyaHataFirlat(productId);
        
        VedatProductReview yorum = VedatProductReview.builder()
                .product(urun)
                .userId(userId)
                .userName(userName)
                .rating(request.rating())
                .comment(request.comment())
                .build();
        
        reviewRepository.save(yorum);
        log.info("Vedat: yeni yorum eklendi - productId={}, userId={}", productId, userId);
    }

    @Override
    @Transactional
    public void yorumSil(Long reviewId) {
        if (!reviewRepository.existsById(reviewId)) {
            throw new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Yorum bulunamadi: " + reviewId);
        }
        reviewRepository.deleteById(reviewId);
        log.info("Vedat: yorum silindi - reviewId={}", reviewId);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "'sim-' + #productId")
    public List<VedatProductResponse> benzerUrunler(Long productId, int limit) {
        VedatProduct urun = urunBulVeyaHataFirlat(productId);
        
        return productRepository.findSimilarProducts(
                productId, 
                urun.getCategory().getId(), 
                urun.getBrand(), 
                PageRequest.of(0, limit)
        ).stream()
                .map(productMapper::toListResponse)
                .toList();
    }

    private VedatProduct urunBulVeyaHataFirlat(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND,
                        "Urun bulunamadi: id=" + id));
    }

    private VedatCategory kategoriBulVeyaHataFirlat(Long id, String slug) {
        VedatCategory kategori;
        if (slug != null && !slug.isBlank()) {
            kategori = categoryRepository.findBySlug(slug)
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CATEGORY_NOT_FOUND,
                            "Kategori bulunamadi: slug=" + slug));
        } else if (id != null) {
            kategori = categoryRepository.findById(id)
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.CATEGORY_NOT_FOUND,
                            "Kategori bulunamadi: id=" + id));
        } else {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Kategori secimi zorunludur");
        }

        if (!VedatCatalogCategory.isCatalogRoot(kategori)) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR,
                    "Urun kategorisi yalnizca ana katalog kategorilerinden biri olabilir");
        }
        return kategori;
    }

    private boolean kategoriSlugVarMi(VedatProductRequest request) {
        return request.categorySlug() != null && !request.categorySlug().isBlank();
    }

    private void syncImages(VedatProduct product, List<VedatProductRequest.VedatProductImageRequest> images) {
        product.getImages().clear();
        if (images == null || images.isEmpty()) {
            return;
        }

        List<VedatProductImage> normalized = new ArrayList<>();
        boolean mainSelected = false;
        for (VedatProductRequest.VedatProductImageRequest image : images) {
            if (image == null || image.imageUrl() == null || image.imageUrl().isBlank()) {
                continue;
            }

            boolean main = Boolean.TRUE.equals(image.main()) && !mainSelected;
            if (main) {
                mainSelected = true;
            }

            normalized.add(VedatProductImage.builder()
                    .product(product)
                    .imageUrl(image.imageUrl().trim())
                    .main(main)
                    .build());
        }

        if (!normalized.isEmpty() && !mainSelected) {
            normalized.get(0).setMain(true);
        }
        product.getImages().addAll(normalized);
    }
}
