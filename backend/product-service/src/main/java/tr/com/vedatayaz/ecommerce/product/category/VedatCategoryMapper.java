package tr.com.vedatayaz.ecommerce.product.category;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryResponse;

import java.util.List;

@Mapper(componentModel = "spring")
public interface VedatCategoryMapper {

    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "children", source = "altKategoriler")
    VedatCategoryResponse toResponse(VedatCategory entity);

    List<VedatCategoryResponse> toResponseList(List<VedatCategory> entities);
}
