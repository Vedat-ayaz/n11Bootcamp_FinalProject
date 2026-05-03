package tr.com.vedatayaz.ecommerce.cart.coupon;

import org.mapstruct.Mapper;
import tr.com.vedatayaz.ecommerce.cart.coupon.dto.VedatCouponResponse;

@Mapper(componentModel = "spring")
public interface VedatCouponMapper {

    VedatCouponResponse toResponse(VedatCoupon entity);
}
