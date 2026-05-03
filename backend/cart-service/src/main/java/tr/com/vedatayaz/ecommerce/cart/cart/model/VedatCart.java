package tr.com.vedatayaz.ecommerce.cart.cart.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Vedat: Redis JSON value olarak serialize edilen sepet aggregate'i.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VedatCart implements Serializable {

    private Long userId;
    @Builder.Default
    private List<VedatCartItem> items = new ArrayList<>();
    private String appliedCouponCode;
    private Instant updatedAt;

    public BigDecimal subtotal() {
        return items.stream()
                .map(VedatCartItem::toplamFiyat)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int kalemSayisi() {
        return items.stream().mapToInt(VedatCartItem::getQuantity).sum();
    }
}
