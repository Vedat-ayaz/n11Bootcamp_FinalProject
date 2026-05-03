package tr.com.vedatayaz.ecommerce.auth.common;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tr.com.vedatayaz.ecommerce.common.security.VedatSecurityHeaders;

import java.io.IOException;
import java.util.UUID;

/**
 * Vedat: correlation ID'yi MDC'ye basar, response header'ina ekler.
 * Logback pattern'i %X{correlationId} ile bunu yakalar.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class VedatCorrelationIdFilter extends OncePerRequestFilter {

    private static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain chain) throws ServletException, IOException {
        String cid = request.getHeader(VedatSecurityHeaders.CORRELATION_ID);
        if (cid == null || cid.isBlank()) {
            cid = UUID.randomUUID().toString();
        }
        MDC.put(MDC_KEY, cid);
        response.setHeader(VedatSecurityHeaders.CORRELATION_ID, cid);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }
}
