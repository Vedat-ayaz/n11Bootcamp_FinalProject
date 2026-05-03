package tr.com.vedatayaz.ecommerce.product.media;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.io.IOException;
import java.net.URI;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "vedat.storage", name = "provider", havingValue = "r2")
public class VedatR2StorageService implements VedatStorageService {

    private final VedatStorageProperties properties;
    private final VedatFileNameGenerator fileNameGenerator;

    @Override
    public VedatStoredFile store(MultipartFile file, String folder) {
        String storageKey = r2Key(fileNameGenerator.createStorageKey(file, folder));

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(r2().getBucket())
                .key(storageKey)
                .contentType(file.getContentType())
                .contentLength(file.getSize())
                .build();

        try (S3Client client = createClient()) {
            client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
            return new VedatStoredFile(publicUrl(storageKey), storageKey, file.getContentType(), file.getSize());
        } catch (IOException ex) {
            throw new VedatBusinessException(VedatErrorCode.FILE_UPLOAD_FAILED, "Gorsel R2 uzerine yuklenemedi");
        }
    }

    @Override
    public void delete(String storageKey) {
        if (storageKey == null || storageKey.isBlank()) {
            return;
        }

        try (S3Client client = createClient()) {
            client.deleteObject(DeleteObjectRequest.builder()
                    .bucket(r2().getBucket())
                    .key(storageKey)
                    .build());
        }
    }

    private S3Client createClient() {
        validateConfiguration();
        return S3Client.builder()
                .endpointOverride(URI.create(r2().getEndpoint()))
                .region(Region.of(r2().getRegion()))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(r2().getAccessKey(), r2().getSecretKey())))
                .forcePathStyle(true)
                .build();
    }

    private String r2Key(String generatedKey) {
        String prefix = r2().getPathPrefix();
        if (prefix == null || prefix.isBlank()) {
            return generatedKey;
        }
        return prefix.replaceAll("^/+|/+$", "") + "/" + generatedKey;
    }

    private String publicUrl(String storageKey) {
        return properties.getPublicUrl().replaceAll("/+$", "") + "/" + storageKey;
    }

    private VedatStorageProperties.R2 r2() {
        return properties.getR2();
    }

    private void validateConfiguration() {
        if (isBlank(r2().getEndpoint()) || isBlank(r2().getBucket())
                || isBlank(r2().getAccessKey()) || isBlank(r2().getSecretKey())) {
            throw new VedatBusinessException(VedatErrorCode.INTERNAL_SERVER_ERROR, "R2 storage konfigurasyonu eksik");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
