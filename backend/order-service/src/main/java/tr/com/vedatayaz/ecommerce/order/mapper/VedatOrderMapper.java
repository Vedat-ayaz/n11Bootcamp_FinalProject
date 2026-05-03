package tr.com.vedatayaz.ecommerce.order.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderItemResponse;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrder;
import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderItem;

@Mapper(componentModel = "spring")
public interface VedatOrderMapper {

    VedatOrderResponse sipariseCevir(VedatOrder order);

    VedatOrderItemResponse kalemeCevir(VedatOrderItem item);
}
