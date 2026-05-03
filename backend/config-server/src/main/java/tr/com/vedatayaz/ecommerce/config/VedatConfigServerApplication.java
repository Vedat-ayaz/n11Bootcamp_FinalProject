package tr.com.vedatayaz.ecommerce.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Vedat Config Server - native (filesystem) backend ile cikar.
 * config-repo path'i container icine mount edilir.
 */
@SpringBootApplication
@EnableConfigServer
public class VedatConfigServerApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatConfigServerApplication.class, vedatArgs);
    }
}
