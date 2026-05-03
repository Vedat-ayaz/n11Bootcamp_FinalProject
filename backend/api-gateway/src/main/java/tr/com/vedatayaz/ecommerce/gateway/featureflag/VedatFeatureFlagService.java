package tr.com.vedatayaz.ecommerce.gateway.featureflag;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import tr.com.vedatayaz.ecommerce.common.enums.VedatFeatureFlag;

/**
 * Vedat: Redis tabanlı Feature Flag servisi (Reactive).
 *
 * Key formatı: "vedat:feature:{FLAG_NAME}"
 * Değer      : "true" veya "false" (string)
 *
 * Varsayılan: flag Redis'te yoksa → true (feature enabled).
 * MAINTENANCE_MODE için → varsayılan false (maintenance kapalı).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatFeatureFlagService {

    private static final String KEY_PREFIX = "vedat:feature:";

    private final ReactiveStringRedisTemplate redisTemplate;

    /** Flag aktif mi? (default: true — bilinmeyen flaglar için enabled) */
    public Mono<Boolean> isEnabled(VedatFeatureFlag flag) {
        String key = KEY_PREFIX + flag.name();
        return redisTemplate.opsForValue().get(key)
                .map(val -> "true".equalsIgnoreCase(val))
                .defaultIfEmpty(defaultValue(flag))
                .doOnNext(enabled -> log.debug("Vedat: FeatureFlag {} = {}", flag.name(), enabled));
    }

    /** Flag'ı etkinleştir (true). */
    public Mono<Boolean> enable(VedatFeatureFlag flag) {
        String key = KEY_PREFIX + flag.name();
        log.info("Vedat: FeatureFlag ENABLED  → {}", flag.name());
        return redisTemplate.opsForValue().set(key, "true");
    }

    /** Flag'ı devre dışı bırak (false). */
    public Mono<Boolean> disable(VedatFeatureFlag flag) {
        String key = KEY_PREFIX + flag.name();
        log.info("Vedat: FeatureFlag DISABLED → {}", flag.name());
        return redisTemplate.opsForValue().set(key, "false");
    }

    /** Mevcut değeri toggle et. */
    public Mono<Boolean> toggle(VedatFeatureFlag flag) {
        return isEnabled(flag)
                .flatMap(current -> current ? disable(flag) : enable(flag))
                .thenReturn(true);
    }

    /** Tüm flag değerlerini döndür. */
    public Mono<java.util.Map<String, Boolean>> getAllFlags() {
        var flags = VedatFeatureFlag.values();
        return reactor.core.publisher.Flux.fromArray(flags)
                .flatMap(flag -> isEnabled(flag)
                        .map(enabled -> java.util.Map.entry(flag.name(), enabled)))
                .collectMap(java.util.Map.Entry::getKey, java.util.Map.Entry::getValue);
    }

    /** Flag'ın varsayılan değeri (Redis'te kayıt yoksa). */
    private boolean defaultValue(VedatFeatureFlag flag) {
        // MAINTENANCE_MODE varsayılan olarak kapalı
        return flag != VedatFeatureFlag.MAINTENANCE_MODE;
    }
}
