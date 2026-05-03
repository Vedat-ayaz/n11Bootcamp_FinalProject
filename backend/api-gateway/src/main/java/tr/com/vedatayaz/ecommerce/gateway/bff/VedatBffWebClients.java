package tr.com.vedatayaz.ecommerce.gateway.bff;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Vedat: BFF için load-balanced WebClient'lar.
 * Gateway reactive ortamında Feign yerine WebClient kullanılır.
 */
@Configuration
public class VedatBffWebClients {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }
}
