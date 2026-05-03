package tr.com.vedatayaz.ecommerce.auth.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.auth.dto.*;
import tr.com.vedatayaz.ecommerce.auth.service.VedatAuthService;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Vedat: kayit, giris, JWT yenileme, sifre sifirlama")
public class VedatAuthController {

    private final VedatAuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Yeni kullanici kaydi")
    public ResponseEntity<VedatApiResponse<VedatAuthResponse>> kayitOl(
            @Valid @RequestBody VedatRegisterRequest request) {
        VedatAuthResponse response = authService.kayitOl(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(response, "Kayit basarili"));
    }

    @PostMapping("/login")
    @Operation(summary = "Giris yap (JWT access + refresh doner)")
    public VedatApiResponse<VedatAuthResponse> girisYap(
            @Valid @RequestBody VedatLoginRequest request) {
        return VedatApiResponse.ok(authService.girisYap(request));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Access token'i refresh token ile yenile")
    public VedatApiResponse<VedatAuthResponse> tokenYenile(
            @Valid @RequestBody VedatRefreshTokenRequest request) {
        return VedatApiResponse.ok(authService.erisimTokeniYenile(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cikis yap (refresh token revoke + access token blacklist)")
    public VedatApiResponse<Void> cikisYap(
            HttpServletRequest httpRequest,
            @Valid @RequestBody VedatLogoutRequest request) {
        String authHeader = httpRequest.getHeader("Authorization");
        String accessToken = (authHeader != null && authHeader.startsWith("Bearer ")) ? authHeader.substring(7) : null;
        authService.cikisYap(accessToken, request);
        return VedatApiResponse.ok(null, "Cikis yapildi");
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Sifre sifirlama linki ister")
    public VedatApiResponse<Void> sifreUnuttum(
            @Valid @RequestBody VedatForgotPasswordRequest request) {
        authService.sifreSifirlamaTalebi(request);
        return VedatApiResponse.ok(null, "Eger email kayitliysa sifirlama linki gonderildi");
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Token + yeni sifre ile sifreyi sifirla")
    public VedatApiResponse<Void> sifreyiSifirla(
            @Valid @RequestBody VedatResetPasswordRequest request) {
        authService.sifreyiSifirla(request);
        return VedatApiResponse.ok(null, "Sifre basariyla guncellendi");
    }

    // ── Internal (Microservice-to-Microservice) ───────────────────────

    @PostMapping("/internal/users/{userId}/roles")
    public ResponseEntity<VedatApiResponse<Void>> addRole(
            @PathVariable Long userId,
            @RequestParam String role) {
        authService.rolEkle(userId, tr.com.vedatayaz.ecommerce.auth.role.VedatRoleName.valueOf(role));
        return ResponseEntity.ok(VedatApiResponse.ok(null, "Rol eklendi"));
    }
}
