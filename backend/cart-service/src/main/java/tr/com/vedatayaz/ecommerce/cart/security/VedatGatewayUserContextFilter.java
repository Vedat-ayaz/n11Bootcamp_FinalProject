package tr.com.vedatayaz.ecommerce.cart.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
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
import java.util.UUID;

@Component
public class VedatGatewayUserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String cid = request.getHeader(VedatSecurityHeaders.CORRELATION_ID);
        if (cid == null || cid.isBlank()) cid = UUID.randomUUID().toString();
        MDC.put("correlationId", cid);
        response.setHeader(VedatSecurityHeaders.CORRELATION_ID, cid);

        String userId = request.getHeader(VedatSecurityHeaders.HEADER_USER_ID);
        String email  = request.getHeader(VedatSecurityHeaders.HEADER_USER_EMAIL);
        String roles  = request.getHeader(VedatSecurityHeaders.HEADER_USER_ROLES);

        if (userId != null && email != null) {
            List<SimpleGrantedAuthority> authorities = (roles == null || roles.isBlank())
                    ? List.of()
                    : Arrays.stream(roles.split(","))
                        .filter(s -> !s.isBlank())
                        .map(SimpleGrantedAuthority::new).toList();

            VedatGatewayUser principal = new VedatGatewayUser(Long.valueOf(userId), email, authorities);
            var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
