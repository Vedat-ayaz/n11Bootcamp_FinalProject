package tr.com.vedatayaz.ecommerce.payment.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatPaymentRepository;
import tr.com.vedatayaz.ecommerce.payment.repository.VedatSavedPaymentCardRepository;

/**
 * Vedat: BOLA – Ödeme kaynaklarına object-level authorization.
 * Kullanıcı sadece kendi ödeme geçmişini ve kayıtlı kartlarını görebilir/silebilir.
 */
@Slf4j
@Service("paymentPermissionService")
@RequiredArgsConstructor
public class VedatPaymentPermissionService {

    private final VedatPaymentRepository paymentRepository;
    private final VedatSavedPaymentCardRepository cardRepository;

    /**
     * Bu ödeme kaydı bu kullanıcıya mı ait?
     */
    public boolean canViewPayment(Long paymentId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        boolean owns = paymentRepository.existsByIdAndUserId(paymentId, userId);
        if (!owns) {
            log.warn("Vedat: BOLA girisimi - userId={} paymentId={} icin erisim girisimi", userId, paymentId);
        }
        return owns;
    }

    /**
     * Bu kayıtlı kart bu kullanıcıya mı ait?
     */
    public boolean canDeleteCard(Long cardId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        boolean owns = cardRepository.existsByIdAndUserId(cardId, userId);
        if (!owns) {
            log.warn("Vedat: BOLA girisimi - userId={} cardId={} icin kart silme girisimi", userId, cardId);
        }
        return owns;
    }

    // ── Yardımcı metodlar ─────────────────────────────────────────────────────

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
