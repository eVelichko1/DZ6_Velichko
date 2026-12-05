package homework.pages;

import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected void scrollTo(WebElement element) {
        js().executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
    }

    protected void scrollAndClick(WebElement element) {
        scrollTo(element);
        try {
            element.click();
        } catch (ElementClickInterceptedException ex) {
            js().executeScript("arguments[0].click();", element);
        }
    }

    protected void type(WebElement element, String value) {
        scrollTo(element);
        element.clear();
        element.sendKeys(value);
    }

    /**
     * Для input[type=date], range и color sendKeys зависит от локали браузера.
     * Значение записывается в свойство value и проверяется сразу после записи.
     */
    protected void setNativeValue(WebElement element, String value) {
        scrollTo(element);
        js().executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                element,
                value);
        String actual = element.getAttribute("value");
        if (actual == null || !actual.equalsIgnoreCase(value)) {
            throw new IllegalStateException("Поле не приняло значение " + value + " (сейчас: " + actual + ")");
        }
    }

    protected JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }
}
