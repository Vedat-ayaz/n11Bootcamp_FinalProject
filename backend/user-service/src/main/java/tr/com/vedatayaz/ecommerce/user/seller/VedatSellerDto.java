package tr.com.vedatayaz.ecommerce.user.seller;

import tr.com.vedatayaz.ecommerce.common.enums.SellerStatus;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Vedat: Satıcı başvuru + görüntüleme DTO'ları.
 */
public class VedatSellerDto {

    /** Yeni satıcı başvurusu */
    public record RegisterRequest(
            String storeName,
            String description,
            String contactEmail,
            String contactPhone,
            String taxNumber,
            String taxDocumentUrl,
            String iban
    ) {}

    /** Satıcı profil güncelleme */
    public record UpdateRequest(
            String storeName,
            String description,
            String logoUrl,
            String contactEmail,
            String contactPhone,
            String iban
    ) {}

    /** Admin onay/red isteği */
    public record ReviewRequest(
            boolean approved,
            String reason   // red sebebi
    ) {}

    /** Satıcı profil yanıtı */
    public record SellerResponse(
            Long id,
            Long userId,
            String storeName,
            String storeSlug,
            String description,
            String logoUrl,
            String contactEmail,
            String contactPhone,
            String taxNumber,
            String taxDocumentUrl,
            String iban,
            SellerStatus status,
            BigDecimal commissionRate,
            String rejectionReason,
            Instant approvedAt,
            Instant createdAt
    ) {
        public static SellerResponse from(VedatSellerProfile p) {
            return new SellerResponse(
                    p.getId(), p.getUserId(), p.getStoreName(), p.getStoreSlug(),
                    p.getDescription(), p.getLogoUrl(), p.getContactEmail(),
                    p.getContactPhone(), p.getTaxNumber(), p.getTaxDocumentUrl(), p.getIban(),
                    p.getStatus(), p.getCommissionRate(), p.getRejectionReason(),
                    p.getApprovedAt(), p.getCreatedAt()
            );
        }
    }
}
