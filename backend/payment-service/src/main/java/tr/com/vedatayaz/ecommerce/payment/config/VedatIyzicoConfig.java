package tr.com.vedatayaz.ecommerce.payment.config;

import com.iyzipay.Options;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VedatIyzicoConfig {

    @Value("${vedat.iyzico.api-key}")
    private String apiKey;

    @Value("${vedat.iyzico.secret-key}")
    private String secretKey;

    @Value("${vedat.iyzico.base-url}")
    private String baseUrl;

    @Bean
    public Options iyzicoOptions() {
        Options options = new Options();
        options.setApiKey(apiKey);
        options.setSecretKey(secretKey);
        options.setBaseUrl(baseUrl);
        return options;
    }
}
