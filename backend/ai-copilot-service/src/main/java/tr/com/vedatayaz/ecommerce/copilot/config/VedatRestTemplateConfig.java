package tr.com.vedatayaz.ecommerce.copilot.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.copilot.collector.VedatObservabilityProperties;

/**
 * Vedat: RestTemplate bean'leri — iç servis çağrıları için X-Internal-Service header ekler.
 */
@Configuration
@EnableConfigurationProperties(VedatObservabilityProperties.class)
public class VedatRestTemplateConfig {

    @Value("${vedat.internal.secret:vedat-internal-secret-dev}")
    private String internalSecret;

    @Bean
    public RestTemplate internalRestTemplate() {
        RestTemplate rt = new RestTemplate();
        rt.getInterceptors().add(internalServiceInterceptor());
        return rt;
    }

    private ClientHttpRequestInterceptor internalServiceInterceptor() {
        return (request, body, execution) -> {
            request.getHeaders().set("X-Internal-Service", "ai-copilot");
            request.getHeaders().set("X-Internal-Secret", internalSecret);
            return execution.execute(request, body);
        };
    }
}
