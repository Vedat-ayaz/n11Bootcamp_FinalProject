package tr.com.vedatayaz.ecommerce.common.util;

/**
 * Vedat: PII (Kişisel Tanımlayıcı Bilgi) maskeleme yardımcısı.
 *
 * Loglar ve hata mesajlarında kullanıcı verilerinin gizlenmesi için.
 * Örnek: "vedat@example.com" → "v***@example.com"
 *        "05301234567"      → "0530***4567"
 *        "4111111111111111" → "4111********1111"
 */
public final class VedatMaskingUtils {

    private VedatMaskingUtils() {}

    /**
     * E-posta maskele: "vedat@example.com" → "v***@example.com"
     */
    public static String emailMaskele(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@", 2);
        String local = parts[0];
        String domain = parts[1];

        if (local.length() <= 2) {
            return local.charAt(0) + "***@" + domain;
        }
        return local.charAt(0) + "***" + local.charAt(local.length() - 1) + "@" + domain;
    }

    /**
     * Telefon maskele: "05301234567" → "0530***4567"
     */
    public static String telefonMaskele(String phone) {
        if (phone == null || phone.length() < 7) return "***";
        int visiblePrefix = 4;
        int visibleSuffix = 4;
        String prefix = phone.substring(0, Math.min(visiblePrefix, phone.length()));
        String suffix = phone.substring(Math.max(0, phone.length() - visibleSuffix));
        return prefix + "***" + suffix;
    }

    /**
     * Kredi kartı maskele: "4111111111111111" → "411111******1111"
     * Son 4 hane görünür, PCI-DSS uyumlu.
     */
    public static String kartMaskele(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 8) return "****";
        String clean = cardNumber.replaceAll("\\s|-", "");
        int len = clean.length();
        return clean.substring(0, 4) + "****" + "****" + clean.substring(len - 4);
    }

    /**
     * IBAN maskele: "TR330006100519786457841326" → "TR33****41326"
     */
    public static String ibanMaskele(String iban) {
        if (iban == null || iban.length() < 10) return "***";
        return iban.substring(0, 4) + "****" + iban.substring(iban.length() - 5);
    }

    /**
     * Ad/soyad maskele: "Vedat Ayaz" → "V**** A***"
     */
    public static String adMaskele(String name) {
        if (name == null || name.isBlank()) return "***";
        String[] words = name.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(word.charAt(0)).append("*".repeat(Math.max(1, word.length() - 1)));
        }
        return sb.toString();
    }

    /**
     * Genel string maskele: ortasını gizle.
     * "hello" → "h***o"
     */
    public static String maskele(String value) {
        if (value == null || value.length() <= 2) return "***";
        return value.charAt(0) + "*".repeat(value.length() - 2) + value.charAt(value.length() - 1);
    }
}
