package tr.com.vedatayaz.ecommerce.cart.cart;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;
import tr.com.vedatayaz.ecommerce.cart.cart.model.VedatCart;

import java.time.Duration;
import java.util.Optional;

/**
 * Vedat: sepet Redis'te tutuluyor. Key: vedat:cart:user:{userId}
 * TTL: 30 gun (configurable). Bu sayede uzun sure dokunulmayan sepetler
 * otomatik temizlenir.
 */
@Repository
@RequiredArgsConstructor
public class VedatCartRedisRepository {

    private static final String KEY_PREFIX = "vedat:cart:user:";

    private final RedisTemplate<String, VedatCart> cartRedisTemplate;

    @Value("${vedat.cart.ttl-days:30}")
    private long ttlGun;

    public Optional<VedatCart> bul(Long userId) {
        return Optional.ofNullable(cartRedisTemplate.opsForValue().get(key(userId)));
    }

    public VedatCart kaydet(VedatCart cart) {
        cartRedisTemplate.opsForValue().set(key(cart.getUserId()), cart, Duration.ofDays(ttlGun));
        return cart;
    }

    public void sil(Long userId) {
        cartRedisTemplate.delete(key(userId));
    }

    private String key(Long userId) {
        return KEY_PREFIX + userId;
    }
}
