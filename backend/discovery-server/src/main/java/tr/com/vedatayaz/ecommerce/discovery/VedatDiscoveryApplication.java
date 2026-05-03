package tr.com.vedatayaz.ecommerce.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Vedat Bitirme Projesi - Eureka Discovery Server.
 * Tum mikroservisler buraya register olur.
 */
@SpringBootApplication
@EnableEurekaServer
public class VedatDiscoveryApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatDiscoveryApplication.class, vedatArgs);
    }
}
