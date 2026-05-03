package tr.com.vedatayaz.ecommerce.payment.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

@FeignClient(name = "vedat-order-service")
public interface VedatOrderFeignClient {

    @PostMapping("/api/internal/orders/{orderNumber}/payment-confirmed")
    VedatApiResponse<Void> odemeOnaylandi(@PathVariable String orderNumber);

    @PostMapping("/api/internal/orders/{orderNumber}/payment-failed")
    VedatApiResponse<Void> odemeBasarisiz(@PathVariable String orderNumber,
                                          @RequestParam String neden);

    @org.springframework.web.bind.annotation.GetMapping("/api/internal/orders/{orderNumber}")
    VedatApiResponse<tr.com.vedatayaz.ecommerce.payment.feign.dto.VedatOrderInternalResponse> siparisBul(@PathVariable String orderNumber);
}
