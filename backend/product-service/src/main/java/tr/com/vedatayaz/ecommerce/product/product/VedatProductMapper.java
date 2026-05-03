package tr.com.vedatayaz.ecommerce.product.product;

import lombok.Setter;
import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductResponse;

/**
 * Vedat: urun entity <-> DTO donusumu.
 * Abstract class olmasi gerekiyor cunku @AfterMapping ile
 * reviewRepository'den puan/yorum istatistiklerini okuyacagiz.
 */
@Mapper(componentModel = "spring")
public abstract class VedatProductMapper {

    protected VedatProductReviewRepository reviewRepository;
    
    @Autowired
    public void setReviewRepository(VedatProductReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Mapping(target = "satilabilirStok", expression = "java(entity.satilabilirStok())")
    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "mainImageUrl", source = "entity", qualifiedByName = "mainImageUrl")
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "reviewCount", ignore = true)
    @Mapping(target = "availableColors", source = "availableColors", qualifiedByName = "stringToList")
    @Mapping(target = "availableSizes", source = "availableSizes", qualifiedByName = "stringToList")
    public abstract VedatProductResponse toListResponse(VedatProduct entity);

    @Mapping(target = "satilabilirStok", expression = "java(entity.satilabilirStok())")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "categorySlug", source = "category.slug")
    @Mapping(target = "availableColors", source = "availableColors", qualifiedByName = "stringToList")
    @Mapping(target = "availableSizes", source = "availableSizes", qualifiedByName = "stringToList")
    public abstract VedatProductDetailResponse toDetailResponse(VedatProduct entity);

    public abstract VedatProductDetailResponse.VedatProductImageResponse toImageResponse(VedatProductImage img);

    @Named("mainImageUrl")
    String mainImageUrl(VedatProduct p) {
        if (p.getImages() == null) return null;
        return p.getImages().stream()
                .filter(VedatProductImage::isMain)
                .map(VedatProductImage::getImageUrl)
                .findFirst()
                .orElse(p.getImages().isEmpty() ? null : p.getImages().get(0).getImageUrl());
    }

    /**
     * Vedat: VedatProductResponse record immutable oldugu icin istatistikleri
     * yeni bir instance ile zenginlestiriyoruz.
     */
    public VedatProductResponse toListResponseWithStats(VedatProduct entity) {
        if (entity == null) return null;
        VedatProductResponse base = toListResponse(entity);
        Double avg = reviewRepository.averageRatingByProductId(entity.getId());
        Integer count = reviewRepository.countByProductId(entity.getId());
        return new VedatProductResponse(
                base.id(), base.name(), base.slug(), base.price(),
                base.satilabilirStok(), base.brand(), base.mainImageUrl(),
                base.categorySlug(), base.active(), base.sellerId(),
                avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0,
                count != null ? count : 0,
                base.availableColors(),
                base.availableSizes()
        );
    }

    @Named("stringToList")
    protected java.util.List<String> stringToList(String value) {
        if (value == null || value.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return java.util.Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toList());
    }
}
