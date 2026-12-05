package homework.factory;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Создаёт экземпляр {@link WebDriver} по имени браузера.
 * Двоичный файл драйвера подбирает Selenium Manager, отдельно скачивать его не нужно.
 */
public final class WebDriverFactory {

    private static final Logger log = LoggerFactory.getLogger(WebDriverFactory.class);

    private WebDriverFactory() {
    }

    public static WebDriver create(String webDriverName) {
        return create(webDriverName, null);
    }

    /**
     * @param webDriverName имя браузера: chrome, firefox или edge, регистр не важен
     * @param options       настройки браузера или {@code null}, если достаточно настроек по умолчанию
     */
    public static WebDriver create(String webDriverName, Capabilities options) {
        Browser browser = Browser.from(webDriverName);
        log.info(
                "Создание WebDriver: enum={}, параметр='{}', options={}",
                browser,
                webDriverName,
                options == null ? "не заданы" : options.getClass().getSimpleName());

        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(chromeOptions(options));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(options));
            case EDGE -> new EdgeDriver(edgeOptions(options));
        };

        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        driver.manage().window().setSize(new Dimension(1440, 1400));
        log.info("WebDriver создан: {}", driver.getClass().getSimpleName());
        return driver;
    }

    public static WebDriver createNewDriver(String webDriverName) {
        return create(webDriverName);
    }

    public static WebDriver createNewDriver(String webDriverName, Capabilities options) {
        return create(webDriverName, options);
    }

    private static ChromeOptions chromeOptions(Capabilities options) {
        ChromeOptions chrome = specific(options, ChromeOptions.class, Browser.CHROME);
        if (chrome == null) {
            chrome = new ChromeOptions();
            Map<String, Object> prefs = new HashMap<>();
            prefs.put("credentials_enable_service", false);
            prefs.put("profile.password_manager_enabled", false);
            chrome.setExperimentalOption("prefs", prefs);
        }
        applyChromium(chrome);
        return chrome;
    }

    private static EdgeOptions edgeOptions(Capabilities options) {
        EdgeOptions edge = specific(options, EdgeOptions.class, Browser.EDGE);
        if (edge == null) {
            edge = new EdgeOptions();
        }
        applyChromium(edge);
        return edge;
    }

    private static FirefoxOptions firefoxOptions(Capabilities options) {
        FirefoxOptions firefox = specific(options, FirefoxOptions.class, Browser.FIREFOX);
        if (firefox == null) {
            firefox = new FirefoxOptions();
        }
        if (headless()) {
            firefox.addArguments("-headless");
        }
        return firefox;
    }

    private static <T extends Capabilities> T specific(Capabilities options, Class<T> type, Browser browser) {
        if (options == null) {
            return null;
        }
        if (!type.isInstance(options)) {
            throw new IllegalArgumentException(
                    "Для " + browser.name().toLowerCase(Locale.ROOT)
                            + " ожидаются " + type.getSimpleName()
                            + ", переданы " + options.getClass().getSimpleName());
        }
        return type.cast(options);
    }

    private static void applyChromium(ChromiumOptions<?> options) {
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-gpu");
        options.addArguments("--no-first-run");
        options.addArguments("--no-default-browser-check");
        options.addArguments("--disable-extensions");
        if (headless()) {
            log.info("Браузер запускается в headless-режиме");
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1440,1400");
        }
    }

    /**
     * {@code -Dheadless=true/false} задаёт режим явно.
     * Без параметра окно открывается на Windows и macOS и на Linux с дисплеем.
     * На Linux без DISPLAY браузер стартует headless, чтобы тест шёл без ручной настройки.
     */
    static boolean headless() {
        String property = System.getProperty("headless");
        if (property != null && !property.isBlank()) {
            return Boolean.parseBoolean(property.trim());
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win") || os.contains("mac")) {
            return false;
        }
        String display = System.getenv("DISPLAY");
        String wayland = System.getenv("WAYLAND_DISPLAY");
        boolean hasDisplay = (display != null && !display.isBlank())
                || (wayland != null && !wayland.isBlank());
        return !hasDisplay;
    }
}
