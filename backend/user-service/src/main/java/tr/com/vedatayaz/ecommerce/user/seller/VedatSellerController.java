package tr.com.vedatayaz.ecommerce.user.seller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.util.List;

/**
 * Vedat: Satıcı Marketplace endpoint'leri.
 *
 * Kullanıcı:
 *   POST   /api/sellers/register             → satıcı başvurusu
 *   GET    /api/sellers/me                   → kendi profili
 *   PUT    /api/sellers/me                   → profil güncelle
 *   GET    /api/sellers/{slug}               → public mağaza profili
 *
 * Admin:
 *   GET    /api/admin/sellers/pending        → bekleyen başvurular
 *   POST   /api/admin/sellers/{id}/review    → onayla / reddet
 *   POST   /api/admin/sellers/{id}/suspend   → askıya al
 */
@RestController
@RequiredArgsConstructor
public class VedatSellerController {

    private final VedatSellerService sellerService;

    // ── Kullanıcı endpoint'leri ───────────────────────────────────────

    @PostMapping("/api/sellers/register")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> register(
            @RequestBody VedatSellerDto.RegisterRequest request,
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(
                        sellerService.basvuruOlustur(userId, request),
                        "Satıcı başvurunuz alındı, inceleme sürecindedir"));
    }

    @GetMapping("/api/sellers/me")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> getMyProfile(
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.profilGetir(userId)));
    }

    @PutMapping("/api/sellers/me")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> updateProfile(
            @RequestBody VedatSellerDto.UpdateRequest request,
            @RequestHeader("X-Vedat-User-Id") Long userId) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                sellerService.profilGuncelle(userId, request)));
    }

    @GetMapping("/api/sellers/{slug}")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> getBySlug(
            @PathVariable String slug) {

        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.slugileGetir(slug)));
    }

    @GetMapping("/api/sellers/user/{userId}")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> getByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.profilGetirPublic(userId)));
    }

    @PostMapping("/api/sellers/me/logo")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> uploadLogo(
            @RequestHeader("X-Vedat-User-Id") Long userId,
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
            
        try {
            // Basit lokal depolama (MVP icin)
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            java.nio.file.Path path = java.nio.file.Paths.get("uploads", filename);
            java.nio.file.Files.createDirectories(path.getParent());
            java.nio.file.Files.write(path, file.getBytes());
            
            // Profil guncelleme
            String logoUrl = "/uploads/" + filename;
            VedatSellerDto.UpdateRequest req = new VedatSellerDto.UpdateRequest(
                null, null, logoUrl, null, null, null
            );
                
            return ResponseEntity.ok(VedatApiResponse.ok(
                    sellerService.profilGuncelle(userId, req)));
        } catch (Exception e) {
            throw new tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException(
                tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode.INTERNAL_SERVER_ERROR, 
                "Logo yuklenirken hata olustu"
            );
        }
    }

    // ── Admin endpoint'leri ───────────────────────────────────────────

    @GetMapping("/api/admin/sellers/pending")
    public ResponseEntity<VedatApiResponse<List<VedatSellerDto.SellerResponse>>> getPending() {
        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.bekleyenleriListele()));
    }

    @GetMapping("/api/admin/sellers")
    public ResponseEntity<VedatApiResponse<List<VedatSellerDto.SellerResponse>>> getSellers(
            @RequestParam(required = false) String status) {

        if ("ACTIVE".equalsIgnoreCase(status)) {
            return ResponseEntity.ok(VedatApiResponse.ok(sellerService.aktifleriListele()));
        }
        if ("PENDING_APPROVAL".equalsIgnoreCase(status)) {
            return ResponseEntity.ok(VedatApiResponse.ok(sellerService.bekleyenleriListele()));
        }
        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.tumunuListele()));
    }

    @GetMapping("/api/admin/sellers/{id}")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.idileGetir(id)));
    }

    /** Admin: slug ile satıcı profili getir (durum filtresi yok). */
    @GetMapping("/api/admin/sellers/slug/{slug}")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> getBySlugAdmin(
            @PathVariable String slug) {
        return ResponseEntity.ok(VedatApiResponse.ok(sellerService.slugileGetirAdmin(slug)));
    }

    @PostMapping("/api/admin/sellers/{sellerId}/review")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> review(
            @PathVariable Long sellerId,
            @RequestBody VedatSellerDto.ReviewRequest request) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                sellerService.incele(sellerId, request)));
    }

    @PostMapping("/api/admin/sellers/{sellerId}/suspend")
    public ResponseEntity<VedatApiResponse<VedatSellerDto.SellerResponse>> suspend(
            @PathVariable Long sellerId,
            @RequestParam(required = false, defaultValue = "Admin tarafından askıya alındı") String reason) {

        return ResponseEntity.ok(VedatApiResponse.ok(
                sellerService.askiyaAl(sellerId, reason)));
    }
}
