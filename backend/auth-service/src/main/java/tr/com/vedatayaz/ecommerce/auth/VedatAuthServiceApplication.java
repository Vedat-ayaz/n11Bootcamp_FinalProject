package tr.com.vedatayaz.ecommerce.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Vedat Auth Service. Kullanici kayit / giris / refresh / sifre sifirlama akislarini yonetir.
 * JWT uretir, refresh token DB'de saklar, Redis blacklist'te logout edilen accessToken'lar tutulur.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
public class VedatAuthServiceApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatAuthServiceApplication.class, vedatArgs);
    }
}
