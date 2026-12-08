package homework.pages;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Хост стенда")
class BasePageHostTest {

    @Test
    @DisplayName("без параметра используется стенд the-internet")
    void usesDefaultHost() {
        String previous = System.getProperty("base.url");
        try {
            System.clearProperty("base.url");
            assertEquals("https://the-internet.herokuapp.com", BasePage.host());
            assertEquals("https://the-internet.herokuapp.com/large_form", BasePage.host() + LargeFormPage.PATH);
        } finally {
            restore(previous);
        }
    }

    @Test
    @DisplayName("другой стенд задаётся параметром base.url")
    void hostComesFromBaseUrl() {
        String previous = System.getProperty("base.url");
        try {
            System.setProperty("base.url", "https://stand.example/");
            assertEquals("https://stand.example", BasePage.host());
            assertEquals("https://stand.example/large_form", BasePage.host() + LargeFormPage.PATH);
        } finally {
            restore(previous);
        }
    }

    private static void restore(String previous) {
        if (previous == null) {
            System.clearProperty("base.url");
        } else {
            System.setProperty("base.url", previous);
        }
    }
}
