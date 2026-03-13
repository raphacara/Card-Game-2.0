import java.util.Locale;

public enum AppLanguage {
    ENGLISH("English"),
    FRANCAIS("Français"),
    CESTINA("Čeština");

    private final String label;

    AppLanguage(String label) {
        this.label = label;
    }

    public static AppLanguage fromLocale(Locale locale) {
        String language = locale.getLanguage();
        if ("fr".equalsIgnoreCase(language)) {
            return FRANCAIS;
        }
        if ("cs".equalsIgnoreCase(language) || "cz".equalsIgnoreCase(language)) {
            return CESTINA;
        }
        return ENGLISH;
    }

    @Override
    public String toString() {
        return label;
    }
}
