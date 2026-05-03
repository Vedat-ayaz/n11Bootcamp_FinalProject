package tr.com.vedatayaz.ecommerce.user.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public record VedatGatewayUser(
        Long userId,
        String email,
        Collection<? extends GrantedAuthority> authorities
) {}
