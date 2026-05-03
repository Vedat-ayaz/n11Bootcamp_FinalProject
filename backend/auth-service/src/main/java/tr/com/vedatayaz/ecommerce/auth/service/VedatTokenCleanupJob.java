package tr.com.vedatayaz.ecommerce.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.auth.token.VedatRefreshTokenRepository;

import java.time.Instant;

/**
 * Vedat: suresi dolan refresh tokenlari temizleyen scheduled job.
 * Her 6 saatte bir calisir.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VedatTokenCleanupJob {

    private final VedatRefreshTokenRepository refreshTokenRepository;

    @Scheduled(cron = "0 0 */6 * * *")
    public void suresiDolanlariTemizle() {
        int silinen = refreshTokenRepository.suresiDolanlariSil(Instant.now());
        if (silinen > 0) {
            log.info("Vedat: suresi dolan {} refresh token silindi", silinen);
        }
    }
}
