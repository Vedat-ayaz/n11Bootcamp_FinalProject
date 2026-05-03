package tr.com.vedatayaz.ecommerce.gateway.featureflag;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.common.enums.VedatFeatureFlag;

import java.util.Map;

/**
 * Vedat: Feature Flag yönetim API'si.
 * Sadece ROLE_ADMIN yetkisiyle erişilebilir (Gateway security config).
 *
 * GET    /api/admin/feature-flags          → tüm flaglar
 * GET    /api/admin/feature-flags/{name}   → tek flag durumu
 * PUT    /api/admin/feature-flags/{name}/enable   → aktifleştir
 * PUT    /api/admin/feature-flags/{name}/disable  → devre dışı bırak
 * PUT    /api/admin/feature-flags/{name}/toggle   → toggle
 */
@RestController
@RequestMapping("/api/admin/feature-flags")
@RequiredArgsConstructor
public class VedatFeatureFlagController {

    private final VedatFeatureFlagService featureFlagService;

    /** Tüm flag'ların durumunu listele. */
    @GetMapping
    public Mono<ResponseEntity<VedatApiResponse<Map<String, Boolean>>>> getAllFlags() {
        return featureFlagService.getAllFlags()
                .map(flags -> ResponseEntity.ok(VedatApiResponse.ok(flags)));
    }

    /** Tek flag'ın durumunu sorgula. */
    @GetMapping("/{flagName}")
    public Mono<ResponseEntity<VedatApiResponse<Map<String, Object>>>> getFlag(
            @PathVariable String flagName) {
        VedatFeatureFlag flag = parseFlag(flagName);
        return featureFlagService.isEnabled(flag)
                .map(enabled -> ResponseEntity.ok(VedatApiResponse.ok(
                        Map.of("flag", flag.name(), "enabled", enabled))));
    }

    /** Flag'ı aktifleştir. */
    @PutMapping("/{flagName}/enable")
    public Mono<ResponseEntity<VedatApiResponse<String>>> enableFlag(
            @PathVariable String flagName) {
        VedatFeatureFlag flag = parseFlag(flagName);
        return featureFlagService.enable(flag)
                .map(ok -> ResponseEntity.ok(
                        VedatApiResponse.ok(flag.name() + " aktifleştirildi")));
    }

    /** Flag'ı devre dışı bırak. */
    @PutMapping("/{flagName}/disable")
    public Mono<ResponseEntity<VedatApiResponse<String>>> disableFlag(
            @PathVariable String flagName) {
        VedatFeatureFlag flag = parseFlag(flagName);
        return featureFlagService.disable(flag)
                .map(ok -> ResponseEntity.ok(
                        VedatApiResponse.ok(flag.name() + " devre dışı bırakıldı")));
    }

    /** Mevcut değeri toggle et. */
    @PutMapping("/{flagName}/toggle")
    public Mono<ResponseEntity<VedatApiResponse<Map<String, Object>>>> toggleFlag(
            @PathVariable String flagName) {
        VedatFeatureFlag flag = parseFlag(flagName);
        return featureFlagService.toggle(flag)
                .then(featureFlagService.isEnabled(flag))
                .map(newValue -> ResponseEntity.ok(VedatApiResponse.ok(
                        Map.of("flag", flag.name(), "enabled", newValue))));
    }

    private VedatFeatureFlag parseFlag(String name) {
        try {
            return VedatFeatureFlag.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Geçersiz feature flag: " + name +
                    ". Geçerli değerler: " + java.util.Arrays.toString(VedatFeatureFlag.values()));
        }
    }
}
