package tr.com.vedatayaz.ecommerce.payment.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import tr.com.vedatayaz.ecommerce.common.security.VedatSecurityHeaders;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Component
public class VedatGatewayUserContextFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String userIdHeader = request.getHeader(VedatSecurityHeaders.HEADER_USER_ID);
        String emailHeader  = request.getHeader(VedatSecurityHeaders.HEADER_USER_EMAIL);
        String rolesHeader  = request.getHeader(VedatSecurityHeaders.HEADER_USER_ROLES);

        if (StringUtils.hasText(userIdHeader)) {
            List<SimpleGrantedAuthority> authorities = StringUtils.hasText(rolesHeader)
                    ? Arrays.stream(rolesHeader.split(","))
                            .map(String::trim)
                            .map(SimpleGrantedAuthority::new)
                            .toList()
                    : Collections.emptyList();

            var principal = new VedatGatewayUser(Long.parseLong(userIdHeader), emailHeader, authorities);
            var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }

        chain.doFilter(request, response);
    }
}
