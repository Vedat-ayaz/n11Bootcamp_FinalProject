package tr.com.vedatayaz.ecommerce.auth.service;

import tr.com.vedatayaz.ecommerce.auth.dto.*;

/**
 * Vedat: auth orkestrasyonu icin contract. Implementasyondan ayrik tutuluyor (DIP).
 */
public interface VedatAuthService {

    VedatAuthResponse kayitOl(VedatRegisterRequest request);

    VedatAuthResponse girisYap(VedatLoginRequest request);

    VedatAuthResponse erisimTokeniYenile(VedatRefreshTokenRequest request);

    void cikisYap(String accessToken, VedatLogoutRequest request);

    void sifreSifirlamaTalebi(VedatForgotPasswordRequest request);

    void sifreyiSifirla(VedatResetPasswordRequest request);

    void rolEkle(Long userId, tr.com.vedatayaz.ecommerce.auth.role.VedatRoleName roleName);
}
