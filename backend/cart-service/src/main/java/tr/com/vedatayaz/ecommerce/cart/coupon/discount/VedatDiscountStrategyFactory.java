package tr.com.vedatayaz.ecommerce.cart.coupon.discount;

import org.springframework.stereotype.Component;
import tr.com.vedatayaz.ecommerce.cart.coupon.VedatDiscountType;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Vedat: Spring tum VedatDiscountStrategy bean'lerini inject eder.
 * Yeni Strategy eklendiginde otomatik discovery (OCP).
 */
@Component
public class VedatDiscountStrategyFactory {

    private final Map<VedatDiscountType, VedatDiscountStrategy> stratejiHaritasi;

    public VedatDiscountStrategyFactory(List<VedatDiscountStrategy> strategiler) {
        this.stratejiHaritasi = strategiler.stream()
                .collect(Collectors.toUnmodifiableMap(VedatDiscountStrategy::type, Function.identity()));
    }

    public VedatDiscountStrategy of(VedatDiscountType type) {
        VedatDiscountStrategy s = stratejiHaritasi.get(type);
        if (s == null) {
            throw new IllegalStateException("Vedat: bilinmeyen indirim tipi - " + type);
        }
        return s;
    }
}
