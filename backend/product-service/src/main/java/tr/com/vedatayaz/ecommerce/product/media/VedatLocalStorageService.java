package tr.com.vedatayaz.ecommerce.product.media;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "vedat.storage", name = "provider", havingValue = "local", matchIfMissing = true)
public class VedatLocalStorageService implements VedatStorageService {

    private final VedatStorageProperties properties;
    private final VedatFileNameGenerator fileNameGenerator;

    @Override
    public VedatStoredFile store(MultipartFile file, String folder) {
        String storageKey = fileNameGenerator.createStorageKey(file, folder);
        Path root = Path.of(properties.getLocal().getRootPath()).toAbsolutePath().normalize();
        Path destination = root.resolve(storageKey).normalize();

        if (!destination.startsWith(root)) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Gecersiz dosya yolu");
        }

        try {
            Files.createDirectories(destination.getParent());
            file.transferTo(destination);
            return new VedatStoredFile(publicUrl(storageKey), storageKey, file.getContentType(), file.getSize());
        } catch (IOException ex) {
            throw new VedatBusinessException(VedatErrorCode.FILE_UPLOAD_FAILED, "Gorsel kaydedilemedi");
        }
    }

    @Override
    public void delete(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }

        Path root = Path.of(properties.getLocal().getRootPath()).toAbsolutePath().normalize();
        Path target = root.resolve(storageKey).normalize();
        if (!target.startsWith(root)) {
            return;
        }

        try {
            Files.deleteIfExists(target);
        } catch (IOException ignored) {
            // Dosya silinemese bile DB islemini geri almaya degmez; periyodik temizlik yakalayabilir.
        }
    }

    private String publicUrl(String storageKey) {
        return properties.getPublicUrl().replaceAll("/+$", "") + "/" + storageKey;
    }
}
