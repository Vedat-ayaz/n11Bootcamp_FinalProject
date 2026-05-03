package tr.com.vedatayaz.ecommerce.product.product;

import org.springframework.web.multipart.MultipartFile;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatProductDetailResponse;

import java.util.List;

public interface VedatProductImageService {

    VedatProductDetailResponse uploadImages(Long productId, List<MultipartFile> files);

    VedatProductDetailResponse deleteImage(Long productId, Long imageId);

    VedatProductDetailResponse makeMainImage(Long productId, Long imageId);
}
