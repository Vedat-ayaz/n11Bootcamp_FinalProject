package tr.com.vedatayaz.ecommerce.auth.security;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * Vedat: logout sonrasi access token'i Redis'te blacklist'e atan ve sorgulayan servis.
 * Token'in expire'ina kadar TTL ile tutulur, sonra otomatik silinir.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatTokenBlacklistService {

    private static final String KEY_PREFIX = "vedat:blacklist:token:";

    private final StringRedisTemplate redisTemplate;
    private final VedatJwtTokenProvider tokenProvider;

    public void karaListeyeEkle(String accessToken) {
        try {
            Claims claims = tokenProvider.tokenIcerigiCoz(accessToken);
            long ttlMs = claims.getExpiration().getTime() - Instant.now().toEpochMilli();
            if (ttlMs <= 0) {
                return;
            }
            redisTemplate.opsForValue().set(KEY_PREFIX + accessToken, "1", Duration.ofMillis(ttlMs));
            log.info("Vedat: token blackliste eklendi (ttl={}ms)", ttlMs);
        } catch (Exception ex) {
            log.warn("Vedat: blackliste ekleme atlandi - {}", ex.getMessage());
        }
    }

    public boolean karaListedeMi(String accessToken) {
        Boolean has = redisTemplate.hasKey(KEY_PREFIX + accessToken);
        return Boolean.TRUE.equals(has);
    }
}
