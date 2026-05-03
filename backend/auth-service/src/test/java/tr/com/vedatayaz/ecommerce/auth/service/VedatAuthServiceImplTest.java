package tr.com.vedatayaz.ecommerce.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import tr.com.vedatayaz.ecommerce.auth.dto.VedatRegisterRequest;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRole;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRoleName;
import tr.com.vedatayaz.ecommerce.auth.role.VedatRoleRepository;
import tr.com.vedatayaz.ecommerce.auth.security.VedatJwtTokenProvider;
import tr.com.vedatayaz.ecommerce.auth.security.VedatTokenBlacklistService;
import tr.com.vedatayaz.ecommerce.auth.token.VedatPasswordResetTokenRepository;
import tr.com.vedatayaz.ecommerce.auth.token.VedatRefreshTokenRepository;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUser;
import tr.com.vedatayaz.ecommerce.auth.user.VedatUserRepository;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VedatAuthServiceImplTest {

    @Mock VedatUserRepository userRepository;
    @Mock VedatRoleRepository roleRepository;
    @Mock VedatRefreshTokenRepository refreshTokenRepository;
    @Mock VedatPasswordResetTokenRepository resetTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock VedatJwtTokenProvider tokenProvider;
    @Mock VedatTokenBlacklistService blacklistService;
    @Mock AuthenticationManager authenticationManager;
    @Mock VedatNotificationGateway notificationGateway;

    @InjectMocks VedatAuthServiceImpl authService;

    @BeforeEach
    void hazirla() {}

    @Test
    @DisplayName("Mevcut email ile kayit denemesi VedatBusinessException firlatir")
    void kayitOl_emailZatenVarsa_hataFirlatir() {
        var req = new VedatRegisterRequest("vedat@test.com", "Vedat1234!", "Vedat", "Ayaz", null);
        when(userRepository.existsByEmail("vedat@test.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.kayitOl(req))
                .isInstanceOf(VedatBusinessException.class)
                .hasMessageContaining("kayitli kullanici");
    }

    @Test
    @DisplayName("Yeni kullanici kaydi access + refresh token doner")
    void kayitOl_basarili() {
        var req = new VedatRegisterRequest("yeni@test.com", "Vedat1234!", "Yeni", "Kullanici", null);
        var role = VedatRole.builder().id(1L).name(VedatRoleName.ROLE_USER).build();
        var kayitliKullanici = VedatUser.builder()
                .id(99L).email("yeni@test.com").firstName("Yeni").lastName("Kullanici")
                .passwordHash("hash").active(true).roles(Set.of(role)).build();

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(roleRepository.findByName(VedatRoleName.ROLE_USER)).thenReturn(Optional.of(role));
        when(passwordEncoder.encode(anyString())).thenReturn("hash");
        when(userRepository.save(any(VedatUser.class))).thenReturn(kayitliKullanici);
        when(tokenProvider.erisimTokeniUret(any())).thenReturn("access-token-mock");
        when(tokenProvider.yenilemeTokeniUret(any())).thenReturn("refresh-token-mock");
        when(tokenProvider.accessTokenSonGecerlilik()).thenReturn(Instant.now().plusSeconds(900));
        when(tokenProvider.refreshTokenSonGecerlilik()).thenReturn(Instant.now().plusSeconds(7 * 86400));

        var resp = authService.kayitOl(req);

        assertThat(resp.accessToken()).isEqualTo("access-token-mock");
        assertThat(resp.refreshToken()).isEqualTo("refresh-token-mock");
        assertThat(resp.userId()).isEqualTo(99L);
        assertThat(resp.roles()).containsExactly("ROLE_USER");
    }
}
