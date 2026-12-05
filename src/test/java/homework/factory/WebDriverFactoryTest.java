package homework.factory;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("WebDriverFactory")
class WebDriverFactoryTest {

    @Test
    @DisplayName("в API есть create и createNewDriver")
    void exposesCreateMethods() throws Exception {
        assertNotNull(WebDriverFactory.class.getMethod("create", String.class));
        assertNotNull(WebDriverFactory.class.getMethod("create", String.class, Capabilities.class));
        assertNotNull(WebDriverFactory.class.getMethod("createNewDriver", String.class));
        assertNotNull(WebDriverFactory.class.getMethod("createNewDriver", String.class, Capabilities.class));
    }

    @Test
    @DisplayName("пустое имя браузера отклоняется до запуска драйвера")
    void rejectsBlankBrowserName() {
        assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.create(" "));
        assertThrows(IllegalArgumentException.class, () -> WebDriverFactory.createNewDriver(null));
    }

    @Test
    @DisplayName("options другого браузера отклоняются до запуска драйвера")
    void rejectsMismatchedOptions() {
        assertThrows(IllegalArgumentException.class,
                () -> WebDriverFactory.create("chrome", new FirefoxOptions()));
        assertThrows(IllegalArgumentException.class,
                () -> WebDriverFactory.createNewDriver("firefox", new ChromeOptions()));
        assertThrows(IllegalArgumentException.class,
                () -> WebDriverFactory.create("EDGE", new FirefoxOptions()));
    }
}
