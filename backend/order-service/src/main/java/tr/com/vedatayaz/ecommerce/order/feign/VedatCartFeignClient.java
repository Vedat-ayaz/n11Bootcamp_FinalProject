package tr.com.vedatayaz.ecommerce.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.order.feign.dto.VedatCartResponse;

@FeignClient(name = "vedat-cart-service", configuration = VedatFeignAuthInterceptor.class)
public interface VedatCartFeignClient {

    @GetMapping("/api/cart")
    VedatApiResponse<VedatCartResponse> sepetimiBul();

    @DeleteMapping("/api/cart/clear")
    VedatApiResponse<VedatCartResponse> sepetiBosalt();
}
