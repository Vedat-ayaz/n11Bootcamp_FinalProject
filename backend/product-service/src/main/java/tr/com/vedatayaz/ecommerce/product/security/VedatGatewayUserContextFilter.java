package tr.com.vedatayaz.ecommerce.product.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tr.com.vedatayaz.ecommerce.common.security.VedatSecurityHeaders;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Vedat: downstream servislerin gateway tarafindan dogrulanmis kullanici
 * kimligini header'lardan okuyup SecurityContext'e koyan filter.
 * Gateway disindan gelen istekler bu header'lari tasiyamaz cunku gateway
 * disinda bu header'lar siliniyor (production'da network policy ile garanti).
 */
@Slf4j
@Component
public class VedatGatewayUserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {

        String userId = request.getHeader(VedatSecurityHeaders.HEADER_USER_ID);
        String email  = request.getHeader(VedatSecurityHeaders.HEADER_USER_EMAIL);
        String roles  = request.getHeader(VedatSecurityHeaders.HEADER_USER_ROLES);

        if (userId != null && email != null) {
            List<SimpleGrantedAuthority> authorities = (roles == null || roles.isBlank())
                    ? List.of()
                    : Arrays.stream(roles.split(","))
                        .filter(s -> !s.isBlank())
                        .map(SimpleGrantedAuthority::new)
                        .toList();

            VedatGatewayUser principal = new VedatGatewayUser(Long.valueOf(userId), email, authorities);
            var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(request, response);
    }
}
