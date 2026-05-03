package tr.com.vedatayaz.ecommerce.product.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/**
 * Vedat: SecurityContext'e koyulan principal. Gateway'in dogruladigi kullanicinin
 * id'si, email'i ve rolleri.
 */
public record VedatGatewayUser(
        Long userId,
        String email,
        Collection<? extends GrantedAuthority> authorities
) {
    public boolean adminMi() {
        return authorities.stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
