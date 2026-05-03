package tr.com.vedatayaz.ecommerce.order.coupon;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.math.BigDecimal;

/**
 * Vedat: Kupon doğrulama ve abuse prevention servisi.
 *
 * Kontrol sırası:
 *  1. Kupon mevcut ve aktif mi?
 *  2. Geçerlilik tarihi uygun mu?
 *  3. Sipariş tutarı minimum eşiği geçiyor mu?
 *  4. Genel kullanım limiti doldu mu? (max_uses)
 *  5. Kullanıcı bu kuponu daha önce kullandı mı? (max_uses_per_user)
 *  6. First-order-only ise kullanıcının ilk siparişi mi?
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatCouponService {

    private final VedatCouponRepository couponRepository;
    private final VedatCouponUsageRepository usageRepository;

    /**
     * Kuponu doğrula ve indirim tutarını döndür.
     *
     * @param couponCode  Kupon kodu
     * @param userId      İsteği yapan kullanıcı
     * @param orderAmount Sipariş tutarı
     * @return İndirim tutarı
     */
    @Transactional(readOnly = true)
    public BigDecimal kuponuDogrula(String couponCode, Long userId, BigDecimal orderAmount) {
        // 1. Kupon varlık + aktiflik
        VedatCoupon coupon = couponRepository.findByCodeAndActiveTrue(couponCode)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.COUPON_NOT_FOUND, "Kupon bulunamadı: " + couponCode));

        // 2. Geçerlilik tarihi
        if (!coupon.gecerliMi()) {
            throw new VedatBusinessException(
                    VedatErrorCode.COUPON_EXPIRED, "Kupon süresi dolmuş veya henüz geçerli değil");
        }

        // 3. Minimum sipariş tutarı
        if (orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new VedatBusinessException(
                    VedatErrorCode.COUPON_MIN_AMOUNT_NOT_MET,
                    "Minimum sipariş tutarı sağlanmadı. Gerekli: " + coupon.getMinOrderAmount());
        }

        // 4. Genel kullanım limiti
        if (coupon.getMaxUses() != null) {
            long toplam = couponRepository.toplamKullanimSayisi(coupon.getId());
            if (toplam >= coupon.getMaxUses()) {
                log.warn("Vedat: Kupon kullanım limiti doldu — code={}, kullanim={}/{}",
                        couponCode, toplam, coupon.getMaxUses());
                throw new VedatBusinessException(
                        VedatErrorCode.COUPON_USAGE_LIMIT_EXCEEDED,
                        "Bu kuponun kullanım limiti dolmuştur");
            }
        }

        // 5. Per-user kullanım limiti
        int userUsageCount = usageRepository.countByCouponIdAndUserId(coupon.getId(), userId);
        if (userUsageCount >= coupon.getMaxUsesPerUser()) {
            log.warn("Vedat: Kupon user limiti aşıldı — code={}, userId={}, usage={}/{}",
                    couponCode, userId, userUsageCount, coupon.getMaxUsesPerUser());
            throw new VedatBusinessException(
                    VedatErrorCode.COUPON_PER_USER_LIMIT_EXCEEDED,
                    "Bu kuponu daha önce kullandınız");
        }

        // 6. İlk sipariş kuponu kontrolü
        if (coupon.isFirstOrderOnly()) {
            long siparisAdedi = usageRepository.kullanicininToplamSiparisAdedi(userId);
            if (siparisAdedi > 0) {
                log.warn("Vedat: First-order kupon ihlali — code={}, userId={}, orders={}",
                        couponCode, userId, siparisAdedi);
                throw new VedatBusinessException(
                        VedatErrorCode.COUPON_FIRST_ORDER_ONLY,
                        "Bu kupon yalnızca ilk siparişinizde geçerlidir");
            }
        }

        BigDecimal discount = coupon.indirimHesapla(orderAmount);
        log.info("Vedat: Kupon geçerli — code={}, userId={}, indirim={}", couponCode, userId, discount);
        return discount;
    }

    /**
     * Kupon kullanımını kaydet (sipariş tamamlandıktan sonra çağrılır).
     */
    @Transactional
    public void kullanimiKaydet(String couponCode, Long userId, Long orderId, BigDecimal discountAmount) {
        VedatCoupon coupon = couponRepository.findByCodeAndActiveTrue(couponCode)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.COUPON_NOT_FOUND, "Kupon bulunamadı"));

        VedatCouponUsage usage = VedatCouponUsage.builder()
                .coupon(coupon)
                .userId(userId)
                .orderId(orderId)
                .discountAmount(discountAmount)
                .build();

        usageRepository.save(usage);
        log.info("Vedat: Kupon kullanımı kaydedildi — code={}, userId={}, orderId={}", couponCode, userId, orderId);
    }

    /**
     * Yeni kupon oluştur (admin).
     */
    @Transactional
    public VedatCoupon kuponOlustur(VedatCoupon coupon) {
        if (couponRepository.findByCodeAndActiveTrue(coupon.getCode()).isPresent()) {
            throw new VedatBusinessException(
                    VedatErrorCode.COUPON_ALREADY_EXISTS, "Bu kupon kodu zaten kullanımda: " + coupon.getCode());
        }
        return couponRepository.save(coupon);
    }

    /**
     * Kuponu devre dışı bırak (admin).
     */
    @Transactional
    public void kuponuDevreDisiiBirak(Long couponId) {
        VedatCoupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new VedatBusinessException(
                        VedatErrorCode.COUPON_NOT_FOUND, "Kupon bulunamadı"));
        coupon.setActive(false);
        couponRepository.save(coupon);
    }
}
