package util;

import java.text.Normalizer;
import java.util.Locale;

public final class SearchText {
    private SearchText() {}
    public static String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text.strip().toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replace('đ', 'd');
    }
}
