package tr.com.vedatayaz.ecommerce.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Vedat Product Service. Urun + Kategori + ProductImage CRUD,
 * dinamik filtreleme (Specification), Redis cache, soft delete.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaAuditing
@EnableCaching
public class VedatProductServiceApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatProductServiceApplication.class, vedatArgs);
    }
}
