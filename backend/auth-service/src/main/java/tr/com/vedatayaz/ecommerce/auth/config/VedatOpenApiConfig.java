package tr.com.vedatayaz.ecommerce.auth.config;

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

    private static final String JWT_SCHEME = "vedat-jwt";

    @Bean
    public OpenAPI vedatOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Vedat E-Commerce - Auth Service")
                        .description("Authentication & Authorization API. JWT + Refresh Token akislari.")
                        .version("1.0.0")
                        .contact(new Contact().name("Vedat Ayaz").email("vedat@bitirme.local")))
                .addSecurityItem(new SecurityRequirement().addList(JWT_SCHEME))
                .components(new Components().addSecuritySchemes(JWT_SCHEME,
                        new SecurityScheme()
                                .name(JWT_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
