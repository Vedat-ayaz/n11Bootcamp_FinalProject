package tr.com.vedatayaz.ecommerce.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.auth.dto.*;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRoleName;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRoleRepository;
import tr.com.vedatayaz.ecommerce.auth.security.VedatJwtTokenProvider;
import tr.com.vedatayaz.ecommerce.auth.security.VedatTokenBlacklistService;
import tr.com.vedatayaz.ecommerce.auth.token.VedatPasswordResetToken;
import tr.com.vedatayaz.ecommerce.auth.token.VedatPasswordResetTokenRepository;
import tr.com.vedatayaz.ecommerce.auth.token.VedatRefreshToken;
import tr.com.vedatayaz.ecommerce.auth.token.VedatRefreshTokenRepository;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRole;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUserRepository;
import tr.com.vedatayaz.ecommerce.common.enums.RevokedReason;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.exception.VedatAuthException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

/**
 * Vedat: AuthService implementasyonu.
 *
 * V4 (Refresh Token Rotation + Reuse Detection):
 * - Her login yeni bir tokenFamilyId uretir.
 * - Token refresh'te eski token ROTATED olarak revoke edilir, yeni token ayni family'den uretilir.
 * - Eger revoke edilmis bir token tekrar kullanilirsa → REUSE_DETECTED:
 *   tum family revoke edilir, kullaniciya hata donulur, log uyarisi yazilir.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatAuthServiceImpl implements VedatAuthService {

    private static final long PASSWORD_RESET_TTL_MINUTES = 15;

    private final VedatUserRepository userRepository;
    private final VedatRoleRepository roleRepository;
    private final VedatRefreshTokenRepository refreshTokenRepository;
    private final VedatPasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final VedatJwtTokenProvider tokenProvider;
    private final VedatTokenBlacklistService blacklistService;
    private final AuthenticationManager authenticationManager;
    private final VedatNotificationGateway notificationGateway;

    @Override
    @Transactional
    public VedatAuthResponse kayitOl(VedatRegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new VedatBusinessException(VedatErrorCode.USER_ALREADY_EXISTS,
                    "Bu email ile kayitli kullanici mevcut: " + request.email());
        }

        var userRole = roleRepository.findByName(VedatRoleName.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Vedat: ROLE_USER seed eksik"));

        VedatUser yeniKullanici = VedatUser.builder()
                .email(request.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .active(true)
                .roles(Set.of(userRole))
                .build();

        VedatUser kayitliKullanici = userRepository.save(yeniKullanici);
        log.info("Vedat: yeni kullanici kayit oldu - id={}, email={}", kayitliKullanici.getId(), kayitliKullanici.getEmail());

        notificationGateway.kullaniciKaydiEventiYayinla(
                kayitliKullanici.getId(),
                kayitliKullanici.getEmail(),
                kayitliKullanici.getFirstName(),
                kayitliKullanici.getLastName()
        );

        return yeniOturumAc(kayitliKullanici, null, null);
    }

    @Override
    @Transactional
    public VedatAuthResponse girisYap(VedatLoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (BadCredentialsException ex) {
            throw new VedatAuthException(VedatErrorCode.INVALID_CREDENTIALS, "Email veya sifre hatali");
        }

        VedatUser kullanici = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new VedatAuthException(VedatErrorCode.INVALID_CREDENTIALS, "Email veya sifre hatali"));

        if (!kullanici.isActive()) {
            throw new VedatAuthException(VedatErrorCode.UNAUTHORIZED_OPERATION, "Hesap pasif durumda");
        }

        log.info("Vedat: giris basarili - userId={}", kullanici.getId());
        return yeniOturumAc(kullanici, null, null);
    }

    @Override
    @Transactional
    public VedatAuthResponse erisimTokeniYenile(VedatRefreshTokenRequest request) {
        VedatRefreshToken mevcutToken = refreshTokenRepository.findByToken(request.refreshToken())
                .orElseThrow(() -> new VedatAuthException(
                        VedatErrorCode.REFRESH_TOKEN_INVALID, "Refresh token bulunamadi"));

        // ── REUSE DETECTION ──────────────────────────────────────────────────────
        // Eger token zaten revoke edilmisse → bu bir reuse saldirisidir.
        // Ayni family'deki tum token'lari revoke et (tum cihazlardaki oturumlar kapanir).
        if (mevcutToken.isRevoked()) {
            String familyId = mevcutToken.getTokenFamilyId();
            log.warn("Vedat: REFRESH TOKEN REUSE DETECTED - familyId={}, userId={}",
                    familyId, mevcutToken.getOwner().getId());

            refreshTokenRepository.familyiRevokeEt(familyId, Instant.now(), RevokedReason.REUSE_DETECTED);

            throw new VedatAuthException(
                    VedatErrorCode.REFRESH_TOKEN_REUSE_DETECTED,
                    "Guvenlik ihlali tespit edildi. Lutfen tekrar giris yapin.");
        }

        // Suresi dolmus mu?
        if (!mevcutToken.kullanilabilirMi()) {
            throw new VedatAuthException(VedatErrorCode.REFRESH_TOKEN_INVALID,
                    "Refresh token suresi dolmus");
        }

        // ── ROTATION ──────────────────────────────────────────────────────────────
        // Yeni access + refresh token uret, AYNI family'yi kullan
        VedatUser kullanici = mevcutToken.getOwner();
        String accessToken      = tokenProvider.erisimTokeniUret(kullanici);
        String yeniRefreshValue = tokenProvider.yenilemeTokeniUret(kullanici);

        // Eski token'i ROTATED olarak kapat
        mevcutToken.rotasyonlaRevoke(yeniRefreshValue);
        refreshTokenRepository.save(mevcutToken);

        // Yeni token — eski family devam eder
        VedatRefreshToken yeniToken = VedatRefreshToken.builder()
                .owner(kullanici)
                .token(yeniRefreshValue)
                .expiresAt(tokenProvider.refreshTokenSonGecerlilik())
                .revoked(false)
                .tokenFamilyId(mevcutToken.getTokenFamilyId())   // <-- ayni family
                .build();
        refreshTokenRepository.save(yeniToken);

        log.debug("Vedat: token rotasyonu tamamlandi - userId={}, family={}",
                kullanici.getId(), mevcutToken.getTokenFamilyId());

        return tokenSetiniDoldur(accessToken, yeniRefreshValue, kullanici);
    }

    @Override
    @Transactional
    public void cikisYap(String accessToken, VedatLogoutRequest request) {
        refreshTokenRepository.findByToken(request.refreshToken()).ifPresent(rt -> {
            rt.logoutIleRevoke();
            refreshTokenRepository.save(rt);
        });
        if (accessToken != null && !accessToken.isBlank()) {
            blacklistService.karaListeyeEkle(accessToken);
        }
        log.info("Vedat: cikis tamamlandi");
    }

    @Override
    @Transactional
    public void sifreSifirlamaTalebi(VedatForgotPasswordRequest request) {
        // Enumeration attack'a karsi: kullanici yoksa sessizce gec.
        userRepository.findByEmail(request.email()).ifPresent(kullanici -> {
            String token = guvenliTokenUret();
            VedatPasswordResetToken resetToken = VedatPasswordResetToken.builder()
                    .owner(kullanici)
                    .token(token)
                    .expiresAt(Instant.now().plusSeconds(PASSWORD_RESET_TTL_MINUTES * 60))
                    .used(false)
                    .build();
            resetTokenRepository.save(resetToken);
            notificationGateway.sifreSifirlamaMailiGonder(kullanici.getEmail(), token);
        });
    }

    @Override
    @Transactional
    public void sifreyiSifirla(VedatResetPasswordRequest request) {
        VedatPasswordResetToken resetToken = resetTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new VedatAuthException(
                        VedatErrorCode.PASSWORD_RESET_TOKEN_INVALID, "Token bulunamadi"));

        if (!resetToken.gecerliMi()) {
            throw new VedatAuthException(VedatErrorCode.PASSWORD_RESET_TOKEN_INVALID,
                    "Token kullanilmis veya suresi dolmus");
        }

        VedatUser kullanici = resetToken.getOwner();
        kullanici.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(kullanici);

        resetToken.setUsed(true);
        resetTokenRepository.save(resetToken);

        // Guvenlik: sifre sifirlamada tum oturumlar kapatilir
        refreshTokenRepository.tumOturumlariRevokeEt(kullanici, Instant.now(), RevokedReason.LOGOUT);
        log.info("Vedat: sifre sifirlandi - userId={}", kullanici.getId());
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Yeni bir login oturumu acar: yeni tokenFamilyId ile refresh token uretir.
     * Kayit ve giris sirasinda cagrilir (her zaman yeni family).
     */
    private VedatAuthResponse yeniOturumAc(VedatUser kullanici, String ipAddress, String userAgent) {
        String accessToken      = tokenProvider.erisimTokeniUret(kullanici);
        String refreshTokenValue = tokenProvider.yenilemeTokeniUret(kullanici);
        String familyId         = UUID.randomUUID().toString();

        VedatRefreshToken refreshTokenEntity = VedatRefreshToken.builder()
                .owner(kullanici)
                .token(refreshTokenValue)
                .expiresAt(tokenProvider.refreshTokenSonGecerlilik())
                .revoked(false)
                .tokenFamilyId(familyId)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build();
        refreshTokenRepository.save(refreshTokenEntity);

        return tokenSetiniDoldur(accessToken, refreshTokenValue, kullanici);
    }

    private VedatAuthResponse tokenSetiniDoldur(String accessToken, String refreshTokenValue, VedatUser kullanici) {
        return new VedatAuthResponse(
                accessToken,
                refreshTokenValue,
                "Bearer",
                tokenProvider.accessTokenSonGecerlilik(),
                kullanici.getId(),
                kullanici.getEmail(),
                kullanici.getFirstName(),
                kullanici.getLastName(),
                kullanici.getRoles().stream().map(r -> r.getName().name()).toList()
        );
    }

    private String guvenliTokenUret() {
        byte[] buf = new byte[32];
        new SecureRandom().nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }

    @Override
    @Transactional
    public void rolEkle(Long userId, VedatRoleName roleName) {
        VedatUser user = userRepository.findById(userId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Kullanıcı bulunamadı."));

        VedatRole role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.RESOURCE_NOT_FOUND, "Rol bulunamadı: " + roleName));

        user.getRoles().add(role);
        userRepository.save(user);
        log.info("Vedat: Kullanıcıya rol eklendi - userId={}, role={}", userId, roleName);
    }
}
