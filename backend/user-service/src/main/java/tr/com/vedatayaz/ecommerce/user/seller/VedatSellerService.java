package tr.com.vedatayaz.ecommerce.user.seller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.SellerStatus;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.util.List;

/**
 * Vedat: Satıcı marketplace servis katmanı.
 *
 * Akış:
 *  1. Kullanıcı başvuru yapar → PENDING_APPROVAL
 *  2. Admin inceler → ACTIVE veya REJECTED
 *  3. Admin askıya alabilir → SUSPENDED
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatSellerService {

    private final VedatSellerProfileRepository repository;
    private final tr.com.vedatayaz.ecommerce.user.client.VedatAuthClient authClient;

    /** Kullanıcı satıcı başvurusu oluştur. */
    @Transactional
    public VedatSellerDto.SellerResponse basvuruOlustur(Long userId,
                                                        VedatSellerDto.RegisterRequest req) {
        // Zaten başvuru var mı?
        if (repository.existsByUserId(userId)) {
            throw new VedatBusinessException(
                    VedatErrorCode.SELLER_ALREADY_REGISTERED,
                    "Zaten bir satıcı başvurunuz bulunmaktadır");
        }
        // Vergi numarası benzersizliği
        if (req.taxNumber() != null && repository.existsByTaxNumber(req.taxNumber())) {
            throw new VedatBusinessException(
                    VedatErrorCode.SELLER_TAX_NUMBER_DUPLICATE,
                    "Bu vergi numarası zaten kayıtlı");
        }

        String slug = generateUniqueSlug(req.storeName());

        VedatSellerProfile profile = VedatSellerProfile.builder()
                .userId(userId)
                .storeName(req.storeName())
                .storeSlug(slug)
                .description(req.description())
                .contactEmail(req.contactEmail())
                .contactPhone(req.contactPhone())
                .taxNumber(req.taxNumber())
                .taxDocumentUrl(req.taxDocumentUrl())
                .iban(req.iban())
                .status(SellerStatus.PENDING_APPROVAL)
                .build();

        VedatSellerProfile saved = repository.save(profile);
        log.info("Vedat: Satıcı başvurusu oluşturuldu — userId={}, slug={}", userId, slug);
        return VedatSellerDto.SellerResponse.from(saved);
    }

    /** Kullanıcı kendi profilini görüntüler. */
    @Transactional(readOnly = true)
    public VedatSellerDto.SellerResponse profilGetir(Long userId) {
        return repository.findByUserId(userId)
                .map(VedatSellerDto.SellerResponse::from)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Satıcı profili bulunamadı"));
    }

    /** Public: User ID ile profil getir (mağaza linki için). */
    @Transactional(readOnly = true)
    public VedatSellerDto.SellerResponse profilGetirPublic(Long userId) {
        return repository.findByUserId(userId)
                .filter(p -> p.getStatus() == SellerStatus.ACTIVE)
                .map(VedatSellerDto.SellerResponse::from)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Aktif mağaza bulunamadı"));
    }

    /** Mağaza slug ile public profil görüntüle. */
    @Transactional(readOnly = true)
    public VedatSellerDto.SellerResponse slugileGetir(String slug) {
        return repository.findByStoreSlug(slug)
                .filter(p -> p.getStatus() == SellerStatus.ACTIVE)
                .map(VedatSellerDto.SellerResponse::from)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Mağaza bulunamadı: " + slug));
    }

    /** Kullanıcı profilini günceller. */
    @Transactional
    public VedatSellerDto.SellerResponse profilGuncelle(Long userId,
                                                         VedatSellerDto.UpdateRequest req) {
        VedatSellerProfile profile = repository.findByUserId(userId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Satıcı profili bulunamadı"));

        if (req.storeName() != null)    profile.setStoreName(req.storeName());
        if (req.description() != null)  profile.setDescription(req.description());
        if (req.logoUrl() != null)      profile.setLogoUrl(req.logoUrl());
        if (req.contactEmail() != null) profile.setContactEmail(req.contactEmail());
        if (req.contactPhone() != null) profile.setContactPhone(req.contactPhone());
        if (req.iban() != null)         profile.setIban(req.iban());

        return VedatSellerDto.SellerResponse.from(repository.save(profile));
    }

    // ── Admin işlemleri ───────────────────────────────────────────────

    /** Admin: bekleyen başvuruları listele. */
    @Transactional(readOnly = true)
    public List<VedatSellerDto.SellerResponse> bekleyenleriListele() {
        return repository.findAllByStatus(SellerStatus.PENDING_APPROVAL)
                .stream()
                .map(VedatSellerDto.SellerResponse::from)
                .toList();
    }

    /** Admin: aktif satıcıları listele. */
    @Transactional(readOnly = true)
    public List<VedatSellerDto.SellerResponse> aktifleriListele() {
        return repository.findAllByStatus(SellerStatus.ACTIVE)
                .stream()
                .map(VedatSellerDto.SellerResponse::from)
                .toList();
    }

    /** Admin: slug ile satıcı getir — durum filtresi yok. */
    @Transactional(readOnly = true)
    public VedatSellerDto.SellerResponse slugileGetirAdmin(String slug) {
        return repository.findByStoreSlug(slug)
                .map(VedatSellerDto.SellerResponse::from)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Mağaza bulunamadı: " + slug));
    }

    /** Admin: tüm satıcıları listele (tüm statüler). */
    @Transactional(readOnly = true)
    public List<VedatSellerDto.SellerResponse> tumunuListele() {
        return repository.findAll()
                .stream()
                .map(VedatSellerDto.SellerResponse::from)
                .toList();
    }

    /** Admin: başvuruyu onayla veya reddet. */
    @Transactional
    public VedatSellerDto.SellerResponse incele(Long sellerId,
                                                 VedatSellerDto.ReviewRequest req) {
        VedatSellerProfile profile = repository.findById(sellerId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Satıcı bulunamadı"));

        if (req.approved()) {
            profile.onayla();
            try {
                authClient.addRole(profile.getUserId(), "ROLE_SELLER");
                log.info("Vedat: Kullanıcıya ROLE_SELLER eklendi — userId={}", profile.getUserId());
            } catch (Exception e) {
                log.error("Vedat: Rol güncelleme hatası: {}", e.getMessage());
            }
            log.info("Vedat: Satıcı ONAYLANDI — sellerId={}, userId={}", sellerId, profile.getUserId());
        } else {
            profile.reddet(req.reason());
            log.info("Vedat: Satıcı REDDEDİLDİ — sellerId={}, sebep={}", sellerId, req.reason());
        }

        return VedatSellerDto.SellerResponse.from(repository.save(profile));
    }

    /** Admin: satıcıyı askıya al. */
    @Transactional
    public VedatSellerDto.SellerResponse askiyaAl(Long sellerId, String sebep) {
        VedatSellerProfile profile = repository.findById(sellerId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Satıcı bulunamadı"));
        profile.askiyaAl(sebep);
        log.warn("Vedat: Satıcı ASKIYA ALINDI — sellerId={}, sebep={}", sellerId, sebep);
        return VedatSellerDto.SellerResponse.from(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public VedatSellerDto.SellerResponse idileGetir(Long id) {
        return repository.findById(id)
                .map(VedatSellerDto.SellerResponse::from)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.SELLER_NOT_FOUND, "Satıcı bulunamadı"));
    }

    // ── Yardımcı metotlar ─────────────────────────────────────────────

    private String generateUniqueSlug(String storeName) {
        String base = VedatSellerProfile.slugOlustur(storeName);
        String slug = base;
        int counter = 1;
        while (repository.findByStoreSlug(slug).isPresent()) {
            slug = base + "-" + counter++;
        }
        return slug;
    }
}
