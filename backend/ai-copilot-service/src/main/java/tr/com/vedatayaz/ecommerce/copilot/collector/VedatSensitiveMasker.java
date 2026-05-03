package tr.com.vedatayaz.ecommerce.copilot.collector;

import java.util.regex.Pattern;

/**
 * Vedat: Log ve response'lardan hassas verileri maskeler.
 * GDPR + PCI-DSS uyumlu.
 */
public final class VedatSensitiveMasker {

    private VedatSensitiveMasker() {}

    private static final Pattern CARD_PATTERN  = Pattern.compile("\\b(?:\\d[ -]?){13,16}\\b");
    private static final Pattern TOKEN_PATTERN = Pattern.compile("(?i)(token|jwt|bearer|password|secret|cvv|pan|apikey|api_key)[\"\\s:=]+[^\\s,\"}{]+");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}\\b");
    private static final Pattern IBAN_PATTERN  = Pattern.compile("\\b[A-Z]{2}[0-9]{2}[A-Z0-9]{4}[0-9]{7}(?:[A-Z0-9]?){0,16}\\b");

    public static String mask(String input) {
        if (input == null) return null;
        String result = input;
        result = TOKEN_PATTERN.matcher(result).replaceAll(m -> {
            String key = m.group(1);
            return key + "=***MASKED***";
        });
        result = CARD_PATTERN.matcher(result).replaceAll("****-****-****-****");
        result = IBAN_PATTERN.matcher(result).replaceAll("***IBAN_MASKED***");
        // Keep emails but partially mask them
        result = EMAIL_PATTERN.matcher(result).replaceAll(m -> {
            String email = m.group();
            int at = email.indexOf('@');
            if (at <= 2) return "***@" + email.substring(at+1);
            return email.substring(0, 2) + "***@" + email.substring(at+1);
        });
        return result;
    }
}
