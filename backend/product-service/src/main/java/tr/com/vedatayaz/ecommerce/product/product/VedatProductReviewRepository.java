package tr.com.vedatayaz.ecommerce.product.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VedatProductReviewRepository extends JpaRepository<VedatProductReview, Long> {

    List<VedatProductReview> findByProductIdOrderByCreatedAtDesc(Long productId);

    /** Vedat: BOLA kontrolu – bu yorum bu kullaniciya mi ait? */
    boolean existsByIdAndUserId(Long id, Long userId);

    /** Vedat: Urun icin yorum sayisi. */
    @Query("SELECT COUNT(r) FROM VedatProductReview r WHERE r.product.id = :productId")
    Integer countByProductId(@Param("productId") Long productId);

    /** Vedat: Urun icin ortalama puan (yorum yoksa null doner). */
    @Query("SELECT AVG(r.rating) FROM VedatProductReview r WHERE r.product.id = :productId")
    Double averageRatingByProductId(@Param("productId") Long productId);
}
