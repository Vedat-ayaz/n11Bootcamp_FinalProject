package tr.com.vedatayaz.ecommerce.user.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.user.dto.*;
import tr.com.vedatayaz.ecommerce.user.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.user.service.VedatUserProfileServiceImpl;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Profile")
public class VedatUserProfileController {

    private final VedatUserProfileServiceImpl profileService;

    @GetMapping("/me")
    @Operation(summary = "Profilimi getir (yoksa oluştur)")
    public VedatApiResponse<VedatProfileResponse> profilim(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(profileService.profilOlusturVeyaGetir(user.userId(), user.email()));
    }

    @PutMapping("/me")
    @Operation(summary = "Profilimi güncelle")
    public VedatApiResponse<VedatProfileResponse> profilGuncelle(
            @AuthenticationPrincipal VedatGatewayUser user,
            @RequestBody VedatUpdateProfileRequest request) {
        return VedatApiResponse.ok(profileService.profilGuncelle(user.userId(), request));
    }

    @GetMapping("/me/addresses")
    @Operation(summary = "Adreslerim")
    public VedatApiResponse<List<VedatAddressResponse>> adreslerim(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(profileService.adresleri(user.userId()));
    }

    @PostMapping("/me/addresses")
    @Operation(summary = "Yeni adres ekle")
    public ResponseEntity<VedatApiResponse<VedatAddressResponse>> adresEkle(
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatAddressRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(profileService.adresEkle(user.userId(), request), "Adres eklendi"));
    }

    /** Vedat: BOLA – kullanici sadece kendi adresini guncelleyebilir. */
    @PutMapping("/me/addresses/{id}")
    @Operation(summary = "Adres güncelle")
    @PreAuthorize("@addressPermissionService.canAccessAddress(#id, authentication)")
    public VedatApiResponse<VedatAddressResponse> adresGuncelle(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long id,
            @Valid @RequestBody VedatAddressRequest request) {
        return VedatApiResponse.ok(profileService.adresGuncelle(user.userId(), id, request));
    }

    /** Vedat: BOLA – kullanici sadece kendi adresini silebilir. */
    @DeleteMapping("/me/addresses/{id}")
    @Operation(summary = "Adres sil")
    @PreAuthorize("@addressPermissionService.canAccessAddress(#id, authentication)")
    public VedatApiResponse<Void> adresSil(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long id) {
        profileService.adresSil(user.userId(), id);
        return VedatApiResponse.ok(null, "Adres silindi");
    }

    /** Vedat: BOLA – kullanici sadece kendi adresini varsayilan yapabilir. */
    @PatchMapping("/me/addresses/{id}/default")
    @Operation(summary = "Varsayılan adres yap")
    @PreAuthorize("@addressPermissionService.canAccessAddress(#id, authentication)")
    public VedatApiResponse<VedatAddressResponse> varsayilanYap(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long id) {
        return VedatApiResponse.ok(profileService.varsayilanAdresYap(user.userId(), id));
    }
}

