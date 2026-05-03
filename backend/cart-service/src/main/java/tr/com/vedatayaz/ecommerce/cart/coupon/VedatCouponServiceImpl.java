package tr.com.vedatayaz.ecommerce.cart.coupon;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.cart.coupon.discount.VedatDiscountStrategyFactory;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponRequest;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponResponse;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VedatCouponServiceImpl implements VedatCouponService {

    private final VedatCouponRepository couponRepository;
    private final VedatCouponMapper couponMapper;
    private final VedatDiscountStrategyFactory discountStrategyFactory;

    @Override
    @Transactional(readOnly = true)
    public VedatCoupon dogrulaVeGetir(String code, BigDecimal subtotal) {
        VedatCoupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new VedatBusinessException(VedatErrorCode.COUPON_NOT_FOUND,
                        "Kupon bulunamadi: " + code));

        if (!coupon.isActive()) {
            throw new VedatBusinessException(VedatErrorCode.COUPON_NOT_VALID, "Kupon aktif degil");
        }
        if (coupon.getExpiresAt().isBefore(Instant.now())) {
            throw new VedatBusinessException(VedatErrorCode.COUPON_EXPIRED, "Kuponun suresi dolmus");
        }
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            throw new VedatBusinessException(VedatErrorCode.COUPON_USAGE_LIMIT_EXCEEDED, "Kupon kullanim limiti dolmus");
        }
        if (subtotal.compareTo(coupon.getMinOrderAmount()) < 0) {
            throw new VedatBusinessException(VedatErrorCode.COUPON_NOT_VALID,
                    "Minimum sepet tutari saglanmiyor: %s TL".formatted(coupon.getMinOrderAmount()));
        }
        return coupon;
    }

    @Override
    public BigDecimal indirimTutariniHesapla(VedatCoupon coupon, BigDecimal subtotal) {
        return discountStrategyFactory.of(coupon.getDiscountType()).indirimHesapla(coupon, subtotal);
    }

    @Override
    @Transactional
    public void kullanimiKaydet(String code) {
        couponRepository.findByCodeIgnoreCase(code).ifPresent(coupon -> {
            coupon.kullanimSayisiniArtir();
            couponRepository.save(coupon);
            log.info("Vedat: kupon kullanildi - code={}, usedCount={}", code, coupon.getUsedCount());
        });
    }

    @Override
    @Transactional
    public VedatCouponResponse olustur(VedatCouponRequest request) {
        if (couponRepository.existsByCodeIgnoreCase(request.code())) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR,
                    "Bu kupon kodu zaten var: " + request.code());
        }
        VedatCoupon coupon = VedatCoupon.builder()
                .code(request.code().toUpperCase())
                .discountType(request.discountType())
                .discountValue(request.discountValue())
                .minOrderAmount(request.minOrderAmount())
                .usageLimit(request.usageLimit())
                .usedCount(0)
                .expiresAt(request.expiresAt())
                .active(request.active() == null ? true : request.active())
                .build();
        return couponMapper.toResponse(couponRepository.save(coupon));
    }

    @Override
    @Transactional
    public VedatCouponResponse guncelle(Long id, VedatCouponRequest request) {
        VedatCoupon mevcut = couponBulVeyaHataFirlat(id);
        mevcut.setDiscountType(request.discountType());
        mevcut.setDiscountValue(request.discountValue());
        mevcut.setMinOrderAmount(request.minOrderAmount());
        mevcut.setUsageLimit(request.usageLimit());
        mevcut.setExpiresAt(request.expiresAt());
        if (request.active() != null) mevcut.setActive(request.active());
        return couponMapper.toResponse(couponRepository.save(mevcut));
    }

    @Override
    @Transactional
    public void sil(Long id) {
        VedatCoupon mevcut = couponBulVeyaHataFirlat(id);
        mevcut.setActive(false);
        couponRepository.save(mevcut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VedatCouponResponse> tumKuponlar() {
        return couponRepository.findAll().stream().map(couponMapper::toResponse).toList();
    }

    private VedatCoupon couponBulVeyaHataFirlat(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.COUPON_NOT_FOUND, "Kupon yok: " + id));
    }

    @Override
    @Transactional
    public VedatCouponResponse toggleAktiflik(Long id) {
        VedatCoupon coupon = couponBulVeyaHataFirlat(id);
        coupon.setActive(!coupon.isActive());
        return couponMapper.toResponse(couponRepository.save(coupon));
    }
}
