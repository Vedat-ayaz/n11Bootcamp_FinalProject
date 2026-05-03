package tr.com.vedatayaz.ecommerce.order.dto;

/**
 * Vedat: Admin Analytics – sipariş durum dağılımı.
 */
public record VedatOrderStatusDistributionDto(
        String status,
        long count,
        double percentage
) {}
