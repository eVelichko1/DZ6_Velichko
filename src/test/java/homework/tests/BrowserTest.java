package homework.tests;

import homework.factory.Browser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Имена браузеров")
class BrowserTest {

    @Test
    @DisplayName("регистр и пробелы вокруг имени не меняют результат")
    void ignoresCaseAndSurroundingSpaces() {
        assertEquals(Browser.CHROME, Browser.from("chrome"));
        assertEquals(Browser.CHROME, Browser.from("CHROME"));
        assertEquals(Browser.CHROME, Browser.from("ChRoMe"));
        assertEquals(Browser.FIREFOX, Browser.from("  firefox  "));
        assertEquals(Browser.EDGE, Browser.from("Edge"));
    }

    @Test
    @DisplayName("пустое или неизвестное имя отклоняется")
    void rejectsUnknownName() {
        assertThrows(IllegalArgumentException.class, () -> Browser.from(null));
        assertThrows(IllegalArgumentException.class, () -> Browser.from("  "));
        assertThrows(IllegalArgumentException.class, () -> Browser.from("safari"));
    }
}
