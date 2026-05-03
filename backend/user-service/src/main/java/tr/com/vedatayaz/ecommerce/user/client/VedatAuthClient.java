package tr.com.vedatayaz.ecommerce.user.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "vedat-auth-service")
public interface VedatAuthClient {

    @PostMapping("/api/auth/internal/users/{userId}/roles")
    void addRole(@PathVariable("userId") Long userId, @RequestParam("role") String role);
}
