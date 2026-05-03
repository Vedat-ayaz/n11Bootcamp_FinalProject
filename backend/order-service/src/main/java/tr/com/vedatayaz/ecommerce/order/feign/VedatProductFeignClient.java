package tr.com.vedatayaz.ecommerce.order.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.order.feign.dto.VedatStockReservationRequest;

@FeignClient(name = "vedat-product-service", configuration = VedatFeignAuthInterceptor.class)
public interface VedatProductFeignClient {

    @PostMapping("/api/products/internal/reservations")
    VedatApiResponse<Void> stokRezerveEt(@RequestBody VedatStockReservationRequest request);

    @PostMapping("/api/products/internal/reservations/commit")
    VedatApiResponse<Void> rezervasyonuSatisaCevir(@RequestBody VedatStockReservationRequest request);

    @PostMapping("/api/products/internal/reservations/release")
    VedatApiResponse<Void> rezervasyonuSerbestBirak(@RequestBody VedatStockReservationRequest request);

    @org.springframework.web.bind.annotation.GetMapping("/api/products/internal/batch")
    VedatApiResponse<java.util.List<tr.com.vedatayaz.ecommerce.order.feign.dto.VedatProductInternalResponse>> getByIds(
            @org.springframework.web.bind.annotation.RequestParam("ids") java.util.List<Long> ids);
}
