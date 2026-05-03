package tr.com.vedatayaz.ecommerce.auth.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "vedat.security.jwt")
public class VedatJwtProperties {

    private String secret;
    private long accessExpirationMs;
    private long refreshExpirationMs;
    private String issuer;
}
