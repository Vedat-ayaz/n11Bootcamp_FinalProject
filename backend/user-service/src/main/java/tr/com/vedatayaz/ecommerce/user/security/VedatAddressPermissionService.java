package tr.com.vedatayaz.ecommerce.user.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.user.repository.VedatUserAddressRepository;

/**
 * Vedat: BOLA – Adres kaynaklarına object-level authorization.
 * Kullanıcı sadece kendi adresine erişebilir/güncelleyebilir/silebilir.
 * Admin tüm adreslere erişebilir.
 */
@Slf4j
@Service("addressPermissionService")
@RequiredArgsConstructor
public class VedatAddressPermissionService {

    private final VedatUserAddressRepository addressRepository;

    /**
     * Bu adres bu kullanıcıya mı ait?
     */
    public boolean canAccessAddress(Long addressId, Authentication auth) {
        if (isAdmin(auth)) return true;
        Long userId = extractUserId(auth);
        boolean owns = addressRepository.existsByIdAndUserId(addressId, userId);
        if (!owns) {
            log.warn("Vedat: BOLA girisimi - userId={} addressId={} icin erisim girişimi", userId, addressId);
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
