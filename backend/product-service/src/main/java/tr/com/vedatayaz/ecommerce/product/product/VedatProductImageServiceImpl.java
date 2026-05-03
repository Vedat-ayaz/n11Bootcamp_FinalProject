package tr.com.vedatayaz.ecommerce.product.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.product.config.VedatRedisCacheConfig;
import tr.com.vedatayaz.ecommerce.product.media.VedatImageFileValidator;
import tr.com.vedatayaz.ecommerce.product.media.VedatStorageService;
import tr.com.vedatayaz.ecommerce.product.media.VedatStoredFile;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatProductImageServiceImpl implements VedatProductImageService {

    private static final int MAX_IMAGES_PER_PRODUCT = 10;

    private final VedatProductRepository productRepository;
    private final VedatProductMapper productMapper;
    private final VedatStorageService storageService;
    private final VedatImageFileValidator imageFileValidator;

    @Override
    @Transactional
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#productId")
    public VedatProductDetailResponse uploadImages(Long productId, List<MultipartFile> files) {
        VedatProduct product = findProduct(productId);
        if (files == null || files.isEmpty()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "En az bir gorsel secmelisiniz");
        }
        if (product.getImages().size() + files.size() > MAX_IMAGES_PER_PRODUCT) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Bir urune en fazla 10 gorsel eklenebilir");
        }

        files.forEach(imageFileValidator::validate);

        boolean productHasMainImage = product.getImages().stream().anyMatch(VedatProductImage::isMain);
        for (MultipartFile file : files) {
            VedatStoredFile storedFile = storageService.store(file, "product-images/" + productId);
            product.getImages().add(VedatProductImage.builder()
                    .product(product)
                    .imageUrl(storedFile.publicUrl())
                    .storageKey(storedFile.storageKey())
                    .contentType(storedFile.contentType())
                    .sizeBytes(storedFile.sizeBytes())
                    .main(!productHasMainImage)
                    .build());
            productHasMainImage = true;
        }

        VedatProduct saved = productRepository.save(product);
        log.info("Vedat: urun gorseli yuklendi - productId={}, count={}", productId, files.size());
        return productMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#productId")
    public VedatProductDetailResponse deleteImage(Long productId, Long imageId) {
        VedatProduct product = findProduct(productId);
        VedatProductImage image = findProductImage(product, imageId);

        product.getImages().remove(image);
        storageService.delete(image.getStorageKey());
        ensureOneMainImage(product);

        VedatProduct saved = productRepository.save(product);
        log.info("Vedat: urun gorseli silindi - productId={}, imageId={}", productId, imageId);
        return productMapper.toDetailResponse(saved);
    }

    @Override
    @Transactional
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#productId")
    public VedatProductDetailResponse makeMainImage(Long productId, Long imageId) {
        VedatProduct product = findProduct(productId);
        VedatProductImage selectedImage = findProductImage(product, imageId);

        product.getImages().forEach(image -> image.setMain(image.getId().equals(selectedImage.getId())));
        VedatProduct saved = productRepository.save(product);
        log.info("Vedat: ana urun gorseli degisti - productId={}, imageId={}", productId, imageId);
        return productMapper.toDetailResponse(saved);
    }

    private VedatProduct findProduct(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND,
                        "Urun bulunamadi: id=" + productId));
    }

    private VedatProductImage findProductImage(VedatProduct product, Long imageId) {
        return product.getImages().stream()
                .filter(image -> image.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND,
                        "Urun gorseli bulunamadi: id=" + imageId));
    }

    private void ensureOneMainImage(VedatProduct product) {
        if (!product.getImages().isEmpty() && product.getImages().stream().noneMatch(VedatProductImage::isMain)) {
            product.getImages().get(0).setMain(true);
        }
    }
}
