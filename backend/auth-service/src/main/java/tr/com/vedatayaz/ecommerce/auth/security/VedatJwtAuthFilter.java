package tr.com.vedatayaz.ecommerce.auth.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Vedat: auth-service icin local JWT filter. Gateway'den gelen istekler de
 * burada tekrar dogrulanir (defense in depth).
 */
@Component
@RequiredArgsConstructor
public class VedatJwtAuthFilter extends OncePerRequestFilter {

    private final VedatJwtTokenProvider tokenProvider;
    private final VedatTokenBlacklistService blacklistService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (tokenProvider.tokenGecerliMi(token) && !blacklistService.karaListedeMi(token)) {
                Claims claims = tokenProvider.tokenIcerigiCoz(token);
                if (VedatJwtTokenProvider.TYPE_ACCESS.equals(tokenProvider.claimType(claims))) {
                    String email = tokenProvider.claimEmail(claims);
                    var authorities = tokenProvider.claimRoles(claims).stream()
                            .map(r -> new SimpleGrantedAuthority(r.name()))
                            .toList();

                    var auth = new UsernamePasswordAuthenticationToken(email, null, authorities.isEmpty() ? List.of() : authorities);
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }

        chain.doFilter(request, response);
    }
}
