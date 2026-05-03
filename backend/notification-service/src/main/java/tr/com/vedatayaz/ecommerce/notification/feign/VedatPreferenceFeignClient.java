package tr.com.vedatayaz.ecommerce.notification.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

/**
 * Vedat: user-service bildirim tercihi kontrol Feign client.
 *
 * Bildirim göndermeden önce kullanıcının tercihini kontrol eder.
 * user-service'teki /api/internal/notification-preferences/{userId}/check endpoint'ini çağırır.
 */
@FeignClient(name = "user-service", path = "/api/internal")
public interface VedatPreferenceFeignClient {

    @GetMapping("/notification-preferences/{userId}/check")
    VedatApiResponse<Boolean> gonderilmeliMi(
            @PathVariable("userId") Long userId,
            @RequestParam("channel") String channel,
            @RequestParam("topic") String topic
    );
}
