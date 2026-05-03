package tr.com.vedatayaz.ecommerce.order.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.repository.VedatOrderRepository;
import tr.com.vedatayaz.ecommerce.order.refund.VedatRefundRequest;
import tr.com.vedatayaz.ecommerce.order.refund.VedatRefundRepository;

/**
 * Vedat: BOLA (Broken Object-Level Authorization) kontrolü.
 * Spring Security @PreAuthorize içinde bean metot olarak kullanılır.
 * Örnek: @PreAuthorize("@orderPermissionService.canViewOrder(#orderId, authentication)")
 */
@Slf4j
@Service("orderPermissionService")
@RequiredArgsConstructor
public class VedatOrderPermissionService {

    private final VedatOrderRepository orderRepository;
    private final VedatRefundRepository refundRepository;

    /**
     * Kullanıcı bu siparişi görme iznine sahip mi?
     * Admin her siparişi görebilir, normal kullanıcı yalnızca kendisine ait olanı.
     */
    public boolean canViewOrder(Long orderId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        return orderRepository.existsByIdAndUserId(orderId, userId);
    }

    /**
     * Kullanıcı bu siparişi iptal edebilir mi?
     */
    public boolean canCancelOrder(Long orderId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        boolean owns = orderRepository.existsByIdAndUserId(orderId, userId);
        if (!owns) {
            log.warn("Vedat: BOLA girisimi - userId={} orderId={} icin iptal yetkisi yok", userId, orderId);
        }
        return owns;
    }

    /**
     * Kullanıcı bu sipariş için iade talebi açabilir mi?
     */
    public boolean canCreateRefund(Long orderId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        return orderRepository.existsByIdAndUserId(orderId, userId);
    }

    /**
     * Kullanıcı bu iade kaydını görme iznine sahip mi?
     */
    public boolean canViewRefund(Long refundId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        return refundRepository.existsByIdAndUserId(refundId, userId);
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

    /**
     * BOLA ihlali durumunda standart exception fırlat.
     */
    public static void erisimReddet(String kaynak, Long kaynakId, Long userId) {
        log.warn("Vedat: BOLA ihlali - kaynak={} id={} userId={}", kaynak, kaynakId, userId);
        throw new VedatBusinessException(
                VedatErrorCode.RESOURCE_ACCESS_DENIED,
                kaynak + " kaynağına erişim yetkiniz bulunmamaktadır.");
    }
}
