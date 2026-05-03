package tr.com.vedatayaz.ecommerce.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Vedat API Gateway. Frontend ve disar dunya icin tek giris noktasi.
 * Routing + JWT validation + correlation id propagation burada yapilir.
 */
@SpringBootApplication
public class VedatGatewayApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatGatewayApplication.class, vedatArgs);
    }
}
