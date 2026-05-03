package tr.com.vedatayaz.ecommerce.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.user.repository.VedatUserProfileRepository;
import tr.com.vedatayaz.ecommerce.user.seller.VedatSellerProfileRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/users/stats")
@RequiredArgsConstructor
@Tag(name = "Admin User Stats", description = "Admin Dashboard için kullanıcı ve satıcı istatistikleri")
public class VedatAdminUserStatsController {

    private final VedatUserProfileRepository userRepository;
    private final VedatSellerProfileRepository sellerRepository;

    @GetMapping
    @Operation(summary = "Platform kullanıcı istatistiklerini getir")
    public VedatApiResponse<Map<String, Long>> getStats() {
        long totalUsers = userRepository.count();
        long totalSellers = sellerRepository.count();
        
        return VedatApiResponse.ok(Map.of(
                "totalUsers", totalUsers,
                "totalSellers", totalSellers
        ));
    }
}
