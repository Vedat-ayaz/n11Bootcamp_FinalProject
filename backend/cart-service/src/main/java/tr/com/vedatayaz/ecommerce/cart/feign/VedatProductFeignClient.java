package tr.com.vedatayaz.ecommerce.cart.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tr.com.vedatayaz.ecommerce.cart.feign.dto.VedatProductInfoResponse;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

/**
 * Vedat: product-service'e Feign uzerinden cagri. Eureka uzerinden discover edilir.
 * Authentication header'lari VedatFeignAuthInterceptor ile forward edilir.
 */
@FeignClient(name = "${vedat.feign.product-service-name:vedat-product-service}",
             configuration = VedatFeignAuthInterceptor.class)
public interface VedatProductFeignClient {

    @GetMapping("/api/products/{id}")
    VedatApiResponse<VedatProductInfoResponse> urunDetayi(@PathVariable("id") Long id);
}
