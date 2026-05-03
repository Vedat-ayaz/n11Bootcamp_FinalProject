package tr.com.vedatayaz.ecommerce.cart.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.context.SecurityContextHolder;
import tr.com.vedatayaz.ecommerce.cart.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.common.security.VedatSecurityHeaders;

/**
 * Vedat: Feign cagrilarinda mevcut SecurityContext'teki kullanici bilgilerini
 * downstream servise header olarak iletiyoruz. Boylece servisler-arasi cagrilar
 * gateway'den gecmis gibi davranir.
 */
@Configuration
public class VedatFeignAuthInterceptor {

    @Bean
    public RequestInterceptor vedatFeignAuthHeaders() {
        return (RequestTemplate template) -> {
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof VedatGatewayUser principal) {
                template.header(VedatSecurityHeaders.HEADER_USER_ID, String.valueOf(principal.userId()));
                template.header(VedatSecurityHeaders.HEADER_USER_EMAIL, principal.email());
                String roles = principal.authorities().stream()
                        .map(a -> a.getAuthority())
                        .reduce((a, b) -> a + "," + b).orElse("");
                template.header(VedatSecurityHeaders.HEADER_USER_ROLES, roles);
            }
            String cid = MDC.get("correlationId");
            if (cid != null) {
                template.header(VedatSecurityHeaders.CORRELATION_ID, cid);
            }
        };
    }
}
