package tr.com.vedatayaz.ecommerce.product.category;

import java.text.Collator;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public enum VedatCatalogCategory {
    ELEKTRONIK("Elektronik", "elektronik", "Telefon, bilgisayar ve aksesuar"),
    GIYIM("Giyim", "giyim", "Giyim ve aksesuar"),
    EV("Ev", "ev", "Ev ürünleri, mobilya, mutfak ve dekorasyon"),
    SPOR("Spor", "spor", "Spor ekipmanları ve giyim"),
    KITAP("Kitap", "kitap", "Kitap ve kırtasiye ürünleri"),
    KOZMETIK("Kozmetik", "kozmetik", "Kişisel bakım ve kozmetik"),
    OYUNCAK("Oyuncak", "oyuncak", "Oyuncak ve hobi ürünleri"),
    OTOMATIV("Otomativ", "otomativ", "Araç aksesuar ve bakım ürünleri");

    private static final Set<String> SLUGS = Arrays.stream(values())
            .map(VedatCatalogCategory::slug)
            .collect(Collectors.toUnmodifiableSet());

    private static final Map<String, Integer> ORDER = Arrays.stream(values())
            .collect(Collectors.toUnmodifiableMap(VedatCatalogCategory::slug, VedatCatalogCategory::ordinal));

    private final String displayName;
    private final String slug;
    private final String description;

    VedatCatalogCategory(String displayName, String slug, String description) {
        this.displayName = displayName;
        this.slug = slug;
        this.description = description;
    }

    public String displayName() {
        return displayName;
    }

    public String slug() {
        return slug;
    }

    public String description() {
        return description;
    }

    public static boolean isCatalogRoot(VedatCategory category) {
        return category != null
                && category.isActive()
                && category.getParent() == null
                && SLUGS.contains(category.getSlug());
    }

    public static Comparator<VedatCategory> orderByCatalog() {
        return Comparator
                .comparingInt((VedatCategory category) -> ORDER.getOrDefault(category.getSlug(), Integer.MAX_VALUE))
                .thenComparing(VedatCategory::getName, Collator.getInstance(Locale.forLanguageTag("tr-TR")));
    }
}
