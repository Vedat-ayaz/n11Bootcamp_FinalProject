package tr.com.vedatayaz.ecommerce.user.gdpr;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.util.VedatMaskingUtils;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserProfile;
import tr.com.vedatayaz.ecommerce.user.repository.VedatUserProfileRepository;

import java.util.List;
import java.util.UUID;

/**
 * Vedat: GDPR "Silinme Hakkı" (Right to Erasure) implementasyonu.
 *
 * KVKK Md. 7 / GDPR Art. 17 uyumlu:
 *  1. Kullanıcı silme talebini iletir → PENDING kaydı oluşur.
 *  2. Sistem otomatik olarak ya da admin manuel onaylar.
 *  3. Kişisel veriler anonimleştirilir (gerçek silme değil — muhasebe verileri korunur).
 *
 * Anonimleştirme:
 *  - email       → "anonymized-{uuid}@deleted.vedat"
 *  - firstName   → "Silinmiş"
 *  - lastName    → "Kullanıcı"
 *  - phone       → NULL
 *  - birthDate   → NULL
 *  - avatarUrl   → NULL
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatGdprService {

    private final VedatGdprDeletionRequestRepository gdprRepository;
    private final VedatUserProfileRepository profileRepository;

    /**
     * Kullanıcı silme talebini başlat.
     */
    @Transactional
    public VedatGdprDeletionRequest silmeTalebiOlustur(Long userId, String reason) {
        // Zaten bekleyen talep var mı?
        gdprRepository.findByUserIdAndStatus(userId, "PENDING").ifPresent(req -> {
            throw new VedatBusinessException(
                    VedatErrorCode.GDPR_REQUEST_ALREADY_PENDING,
                    "Zaten işlemde olan bir silme talebiniz bulunmaktadır (ID: " + req.getId() + ")");
        });

        VedatGdprDeletionRequest request = VedatGdprDeletionRequest.builder()
                .userId(userId)
                .reason(reason)
                .build();

        VedatGdprDeletionRequest saved = gdprRepository.save(request);
        log.info("Vedat: GDPR silme talebi oluşturuldu — userId={}, requestId={}", userId, saved.getId());

        // Otomatik işleme (30 günlük bekleme dönemi olmaksızın direkt anonimleştir)
        // Gerçek üretim ortamında 30 günlük gecikme uygulanabilir
        kullaniciyiAnonimlestir(userId, "system-auto");
        saved.tamamlandi("system-auto");
        return gdprRepository.save(saved);
    }

    /**
     * Admin: tüm bekleyen talepleri listele.
     */
    @Transactional(readOnly = true)
    public List<VedatGdprDeletionRequest> bekleyenleriListele() {
        return gdprRepository.findAllByStatus("PENDING");
    }

    /**
     * Kişisel verileri anonimleştir.
     */
    @Transactional
    public void kullaniciyiAnonimlestir(Long userId, String islemYapan) {
        VedatUserProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.USER_NOT_FOUND, "Kullanıcı profili bulunamadı"));

        String anonymizedEmail = "anonymized-" + UUID.randomUUID() + "@deleted.vedat";

        log.info("Vedat: GDPR anonimleştirme başlıyor — userId={}, originalEmail={}",
                userId, VedatMaskingUtils.emailMaskele(profile.getEmail()));

        profile.setEmail(anonymizedEmail);
        profile.setFirstName("Silinmiş");
        profile.setLastName("Kullanıcı");
        profile.setPhone(null);
        profile.setBirthDate(null);
        profile.setAvatarUrl(null);

        profileRepository.save(profile);

        log.info("Vedat: GDPR anonimleştirme TAMAMLANDI — userId={}, islemYapan={}",
                userId, islemYapan);
    }

    /**
     * Kullanıcının verilerini JSON formatında döndür (GDPR Art. 20 — Veri Taşınabilirliği).
     */
    @Transactional(readOnly = true)
    public VedatUserProfile veriGetir(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.USER_NOT_FOUND, "Kullanıcı profili bulunamadı"));
    }
}
