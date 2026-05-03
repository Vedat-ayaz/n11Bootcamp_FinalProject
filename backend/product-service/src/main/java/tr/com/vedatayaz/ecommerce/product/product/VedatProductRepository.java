package tr.com.vedatayaz.ecommerce.product.product;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

public interface VedatProductRepository extends JpaRepository<VedatProduct, Long>, JpaSpecificationExecutor<VedatProduct> {

    Optional<VedatProduct> findBySlug(String slug);

    /**
     * Vedat: stok rezervasyonunda yaris durumunu engellemek icin pessimistic lock.
     * Order servisi cok sayida ayni urune ayni anda istek gonderdiginde gerekli.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM VedatProduct p WHERE p.id = :id")
    Optional<VedatProduct> findByIdForUpdate(Long id);

    long countByActiveTrueAndDeletedFalse();

    @Query("SELECT p FROM VedatProduct p WHERE p.stockQuantity - p.reservedStock < :esik AND p.active = true")
    List<VedatProduct> kritikStokSeviyesi(int esik);

    /** Vedat: Benzer urunler algoritmasi - ayni kategori veya marka, stokta olanlar. */
    @Query("""
           SELECT p FROM VedatProduct p
           WHERE p.id <> :productId
             AND p.active = true
             AND (p.category.id = :categoryId OR p.brand = :brand)
           ORDER BY (CASE WHEN p.category.id = :categoryId THEN 2 ELSE 0 END +
                     CASE WHEN p.brand = :brand THEN 1 ELSE 0 END) DESC,
                    p.createdAt DESC
           """)
    List<VedatProduct> findSimilarProducts(
            @Param("productId") Long productId,
            @Param("categoryId") Long categoryId,
            @Param("brand") String brand,
            Pageable pageable);
}
