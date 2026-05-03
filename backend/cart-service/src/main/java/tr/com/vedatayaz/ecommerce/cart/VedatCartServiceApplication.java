package tr.com.vedatayaz.ecommerce.cart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Vedat Cart Service. Sepet Redis-first; coupon admin tarafi PostgreSQL'de.
 * Ozellikler: stok kontrolu (Feign -> product-service), kupon validation,
 * indirim hesaplama (Strategy pattern), TTL'li sepet (30 gun).
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaAuditing
public class VedatCartServiceApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatCartServiceApplication.class, vedatArgs);
    }
}
