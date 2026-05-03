package tr.com.vedatayaz.ecommerce.product.media;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
public class VedatFileNameGenerator {

    private static final Set<String> SAFE_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    public String createStorageKey(MultipartFile file, String folder) {
        String extension = extensionOf(file.getOriginalFilename());
        String safeFolder = normalizePath(folder);
        return safeFolder + "/" + UUID.randomUUID() + "." + extension;
    }

    private String extensionOf(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "jpg";
        }

        String extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        return SAFE_IMAGE_EXTENSIONS.contains(extension) ? extension : "jpg";
    }

    private String normalizePath(String folder) {
        String normalized = Normalizer.normalize(folder == null ? "product-images" : folder, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^a-zA-Z0-9/_-]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^/+|/+$", "");
        return normalized.isBlank() ? "product-images" : normalized;
    }
}
