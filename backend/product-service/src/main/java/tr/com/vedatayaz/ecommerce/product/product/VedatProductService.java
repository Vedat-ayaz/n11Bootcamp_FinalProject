package tr.com.vedatayaz.ecommerce.product.product;

import org.springframework.data.domain.Pageable;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductRequest;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductResponse;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductReviewDto;
import tr.com.vedatayaz.ecommerce.product.product.spec.VedatProductSpecifications.VedatProductFilter;

import java.util.List;

public interface VedatProductService {

    VedatPagedResponse<VedatProductResponse> ara(VedatProductFilter filtre, Pageable pageable);

    VedatPagedResponse<VedatProductDetailResponse> araAdmin(VedatProductFilter filtre, Pageable pageable);


    VedatProductDetailResponse detayGetir(Long id);

    List<VedatProductReviewDto> urunYorumlariniGetir(Long productId);

    VedatProductDetailResponse detayGetirSlug(String slug);

    List<VedatProductDetailResponse> getByIds(List<Long> ids);

    VedatProductDetailResponse olustur(VedatProductRequest request);

    VedatProductDetailResponse olusturSatici(Long sellerId, VedatProductRequest request);

    VedatProductDetailResponse guncelle(Long id, VedatProductRequest request);

    VedatProductDetailResponse guncelleSatici(Long id, Long sellerId, VedatProductRequest request);

    void softDelete(Long id);

    void softDeleteSatici(Long id, Long sellerId);

    void durumDegistir(Long id, boolean aktif);

    /** Vedat: Yorum ekleme ve silme (BOLA destekli) */
    void yorumEkle(Long productId, Long userId, String userName, VedatProductReviewDto request);
    void yorumSil(Long reviewId);

    /** Vedat: Benzer urunler (Recommendation) */
    List<VedatProductResponse> benzerUrunler(Long productId, int limit);
}
