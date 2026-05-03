package tr.com.vedatayaz.ecommerce.product.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.util.Map;

/**
 * Vedat: inventory-service ile haberlesmek icin Feign Client.
 */
@FeignClient(name = "inventory-service")
public interface VedatInventoryClient {

    @PostMapping("/api/admin/inventory/{productId}/adjust")
    VedatApiResponse<Void> adminAdjust(
            @PathVariable("productId") Long productId,
            @RequestBody Map<String, Object> request
    );
}
