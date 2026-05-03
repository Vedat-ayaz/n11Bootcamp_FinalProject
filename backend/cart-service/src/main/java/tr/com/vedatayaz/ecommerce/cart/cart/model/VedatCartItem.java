package tr.com.vedatayaz.ecommerce.cart.cart.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Vedat: Redis'te tutulan sepet kalem snapshot'i. Urun adi/fiyati cart'ta
 * dondurulurken her seferinde product-service'i cagirmaya gerek kalmasin diye
 * eklendiginde snapshot olarak kaydediliyor.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VedatCartItem implements Serializable {

    private String cartItemId;     // UUID, sepet icindeki tekil id
    private Long productId;
    private String productName;
    private String productSlug;
    private String mainImageUrl;
    private BigDecimal unitPrice;
    private Integer quantity;

    public BigDecimal toplamFiyat() {
        if (unitPrice == null || quantity == null) return BigDecimal.ZERO;
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
