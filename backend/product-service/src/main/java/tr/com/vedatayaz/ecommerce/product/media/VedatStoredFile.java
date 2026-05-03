package tr.com.vedatayaz.ecommerce.product.media;

public record VedatStoredFile(
        String publicUrl,
        String storageKey,
        String contentType,
        long sizeBytes
) {
}
