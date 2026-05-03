package tr.com.vedatayaz.ecommerce.common.security;

/**
 * Vedat: gateway -> downstream servislere kullanici kimligini gecirmek icin
 * kullanilan custom header'lar. Downstream servisler bu header'lara guvenir
 * (gateway disindan gelen isteklerde silinir).
 */
public final class VedatSecurityHeaders {

    public static final String HEADER_USER_ID    = "X-Vedat-User-Id";
    public static final String HEADER_USER_EMAIL = "X-Vedat-User-Email";
    public static final String HEADER_USER_ROLES = "X-Vedat-User-Roles";
    public static final String CORRELATION_ID    = "X-Correlation-ID";

    private VedatSecurityHeaders() {}
}
