package tr.com.vedatayaz.ecommerce.product.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VedatOpenApiConfig {

    private static final String JWT = "vedat-jwt";

    @Bean
    public OpenAPI vedatOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Vedat E-Commerce - Product Service")
                        .description("Urun + kategori + stok rezervasyonu API")
                        .version("1.0.0")
                        .contact(new Contact().name("Vedat Ayaz")))
                .addSecurityItem(new SecurityRequirement().addList(JWT))
                .components(new Components().addSecuritySchemes(JWT,
                        new SecurityScheme().name(JWT).type(SecurityScheme.Type.HTTP)
                                .scheme("bearer").bearerFormat("JWT")));
    }
}
