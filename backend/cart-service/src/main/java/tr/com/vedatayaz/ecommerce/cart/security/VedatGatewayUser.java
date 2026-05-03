package tr.com.vedatayaz.ecommerce.cart.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public record VedatGatewayUser(
        Long userId,
        String email,
        Collection<? extends GrantedAuthority> authorities
) {
    public boolean adminMi() {
        return authorities.stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
