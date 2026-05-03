package tr.com.vedatayaz.ecommerce.product.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.product.product.VedatProductReviewRepository;
import tr.com.vedatayaz.ecommerce.product.security.VedatGatewayUser;

/**
 * Vedat: BOLA (Broken Object-Level Authorization) kontrolü – Ürün Yorumları.
 * Kullanıcı sadece kendi yorumunu silebilir/güncelleyebilir.
 */
@Slf4j
@Service("reviewPermissionService")
@RequiredArgsConstructor
public class VedatReviewPermissionService {

    private final VedatProductReviewRepository reviewRepository;

    public boolean canManageReview(Long reviewId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        
        boolean owns = reviewRepository.existsByIdAndUserId(reviewId, userId);
        if (!owns) {
            log.warn("Vedat: BOLA girisimi - userId={} reviewId={} icin yetkisiz erisim", userId, reviewId);
        }
        return owns;
    }

    private boolean isAdmin(Authentication auth) {
        if (auth == null) return false;
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Long extractUserId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof VedatGatewayUser user) {
            return user.userId();
        }
        throw new VedatBusinessException(
                VedatErrorCode.UNAUTHORIZED_OPERATION, "Kullanici kimlik bilgisi bulunamadi");
    }
}
