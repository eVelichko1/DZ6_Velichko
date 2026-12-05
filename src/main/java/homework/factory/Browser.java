package homework.factory;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Имена браузеров, которые умеет создавать {@link WebDriverFactory}.
 * Сравнение не зависит от регистра: {@code chrome} и {@code CHROME} — одно значение.
 */
public enum Browser {
    CHROME,
    FIREFOX,
    EDGE;

    public static Browser from(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя браузера обязательно. Допустимые значения: " + supported());
        }
        String normalized = name.trim().toUpperCase(Locale.ROOT);
        try {
            return Browser.valueOf(normalized);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Неизвестный браузер '" + name + "'. Допустимые значения: " + supported(), ex);
        }
    }

    public static String supported() {
        return Arrays.stream(values())
                .map(browser -> browser.name().toLowerCase(Locale.ROOT))
                .collect(Collectors.joining(", "));
    }
}
