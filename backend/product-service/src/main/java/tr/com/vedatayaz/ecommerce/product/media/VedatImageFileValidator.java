package tr.com.vedatayaz.ecommerce.product.media;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.util.Set;

@Component
public class VedatImageFileValidator {

    private static final long MAX_IMAGE_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Yuklenecek gorsel bos olamaz");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Gorsel boyutu 5 MB'i asmamalidir");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Sadece JPG, PNG, WEBP veya GIF yukleyebilirsiniz");
        }
    }
}
