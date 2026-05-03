package tr.com.vedatayaz.ecommerce.product.media;

import org.springframework.web.multipart.MultipartFile;

public interface VedatStorageService {

    VedatStoredFile store(MultipartFile file, String folder);

    void delete(String storageKey);
}
