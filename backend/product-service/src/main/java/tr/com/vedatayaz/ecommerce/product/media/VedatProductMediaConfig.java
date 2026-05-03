package tr.com.vedatayaz.ecommerce.product.media;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "vedat.storage", name = "provider", havingValue = "local", matchIfMissing = true)
public class VedatProductMediaConfig implements WebMvcConfigurer {

    private final VedatStorageProperties properties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String uploadLocation = Path.of(properties.getLocal().getRootPath())
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();
        registry.addResourceHandler("/api/products/media/**")
                .addResourceLocations(uploadLocation);
    }
}
