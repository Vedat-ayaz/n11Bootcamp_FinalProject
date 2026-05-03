package tr.com.vedatayaz.ecommerce.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderStatusDistributionDto;
import tr.com.vedatayaz.ecommerce.order.dto.VedatSalesByDayDto;
import tr.com.vedatayaz.ecommerce.order.dto.VedatTopProductDto;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Vedat: Admin Analytics için read-only JPQL/native sorgular.
 * Bu repository sadece analytics endpointlerinden çağrılır.
 */
public interface VedatAnalyticsRepository extends JpaRepository<VedatOrder, Long> {

    /** Belirtilen tarih aralığında toplam ciro. */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM VedatOrder o " +
           "WHERE o.status NOT IN ('CANCELLED', 'PAYMENT_FAILED', 'REFUNDED') " +
           "AND o.createdAt BETWEEN :start AND :end")
    BigDecimal toplamCiro(@Param("start") Instant start, @Param("end") Instant end);

    /** Toplam sipariş sayısı. */
    @Query("SELECT COUNT(o) FROM VedatOrder o WHERE o.createdAt BETWEEN :start AND :end")
    long toplamSiparis(@Param("start") Instant start, @Param("end") Instant end);

    /** Duruma göre sipariş sayıları. */
    @Query("""
            SELECT new tr.com.vedatayaz.ecommerce.order.dto.VedatOrderStatusDistributionDto(
                CAST(o.status AS string), COUNT(o), 0.0
            )
            FROM VedatOrder o
            WHERE o.createdAt BETWEEN :start AND :end
            GROUP BY o.status
            ORDER BY COUNT(o) DESC
            """)
    List<VedatOrderStatusDistributionDto> statusDagilimi(
            @Param("start") Instant start, @Param("end") Instant end);

    /** Güne göre satış raporu – native sorgu (date_trunc PostgreSQL). */
    @Query(value = """
            SELECT TO_CHAR(DATE_TRUNC('day', created_at), 'YYYY-MM-DD') AS date,
                   COUNT(*) AS order_count,
                   COALESCE(SUM(total_amount), 0) AS revenue,
                   0 AS refund_amount,
                   COALESCE(SUM(total_amount), 0) AS net_revenue
            FROM orders
            WHERE created_at BETWEEN :start AND :end
            GROUP BY DATE_TRUNC('day', created_at)
            ORDER BY DATE_TRUNC('day', created_at)
            """, nativeQuery = true)
    List<Object[]> gunlukSatislarRaw(@Param("start") Instant start, @Param("end") Instant end);

    /** En çok satılan ürünler. */
    @Query("""
            SELECT new tr.com.vedatayaz.ecommerce.order.dto.VedatTopProductDto(
                oi.productId, oi.productName,
                SUM(oi.quantity),
                SUM(CAST(oi.quantity AS java.math.BigDecimal) * oi.unitPrice)
            )
            FROM VedatOrderItem oi
            JOIN oi.order o
            WHERE o.status NOT IN ('CANCELLED', 'PAYMENT_FAILED')
              AND o.createdAt BETWEEN :start AND :end
            GROUP BY oi.productId, oi.productName
            ORDER BY SUM(oi.quantity) DESC
            """)
    List<VedatTopProductDto> enCokSatilanUrunler(
            @Param("start") Instant start, @Param("end") Instant end,
            org.springframework.data.domain.Pageable pageable);

    // ── Seller Specific Queries ──
    @Query("SELECT COUNT(DISTINCT c.orderId) FROM VedatSellerCommission c WHERE c.sellerId = :sellerId AND c.status <> :excludedStatus")
    long sellerToplamSiparis(@Param("sellerId") Long sellerId, @Param("excludedStatus") CommissionStatus excludedStatus);

    @Query("SELECT SUM(c.itemTotal) FROM VedatSellerCommission c WHERE c.sellerId = :sellerId AND c.status <> :excludedStatus")
    BigDecimal sellerToplamCiro(@Param("sellerId") Long sellerId, @Param("excludedStatus") CommissionStatus excludedStatus);

    @Query("SELECT SUM(c.sellerEarning) FROM VedatSellerCommission c WHERE c.sellerId = :sellerId AND c.status <> :excludedStatus")
    BigDecimal sellerToplamKazanc(@Param("sellerId") Long sellerId, @Param("excludedStatus") CommissionStatus excludedStatus);

    @Query("SELECT COUNT(c) FROM VedatSellerCommission c WHERE c.sellerId = :sellerId AND c.status <> :excludedStatus")
    long sellerToplamSatilanUrun(@Param("sellerId") Long sellerId, @Param("excludedStatus") CommissionStatus excludedStatus);

    @Query(value = """
            SELECT TO_CHAR(DATE_TRUNC('day', o.created_at), 'YYYY-MM-DD') AS date,
                   COUNT(DISTINCT o.id) AS order_count,
                   COALESCE(SUM(oi.total_price), 0) AS revenue
            FROM orders o
            JOIN order_items oi ON oi.order_id = o.id
            WHERE oi.seller_id = :sellerId
              AND o.status NOT IN ('CANCELLED', 'PAYMENT_FAILED')
              AND o.created_at BETWEEN :start AND :end
            GROUP BY DATE_TRUNC('day', o.created_at)
            ORDER BY DATE_TRUNC('day', o.created_at)
            """, nativeQuery = true)
    List<Object[]> sellerGunlukSatislarRaw(
            @Param("sellerId") Long sellerId,
            @Param("start") Instant start,
            @Param("end") Instant end);

    @Query("""
            SELECT new tr.com.vedatayaz.ecommerce.order.dto.VedatTopProductDto(
                oi.productId, oi.productName,
                SUM(oi.quantity),
                SUM(CAST(oi.quantity AS java.math.BigDecimal) * oi.unitPrice)
            )
            FROM VedatOrderItem oi
            JOIN oi.order o
            WHERE oi.sellerId = :sellerId
              AND o.status NOT IN ('CANCELLED', 'PAYMENT_FAILED')
            GROUP BY oi.productId, oi.productName
            ORDER BY SUM(oi.quantity) DESC
            """)
    List<VedatTopProductDto> sellerEnCokSatilanUrunler(
            @Param("sellerId") Long sellerId,
            org.springframework.data.domain.Pageable pageable);
}
