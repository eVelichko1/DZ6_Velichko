package homework.tests;

import homework.config.RunParameters;
import homework.factory.WebDriverFactory;
import homework.model.LargeFormData;
import homework.pages.LargeFormPage;
import homework.pages.SubmittedFormPage;
import homework.validation.PasswordConfirmation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Большая форма")
class LargeFormTest {

    private static final Logger log = LoggerFactory.getLogger(LargeFormTest.class);

    private WebDriver driver;
    private RunParameters params;

    @BeforeEach
    void setUp() {
        params = RunParameters.fromSystemProperties();
        PasswordConfirmation.requireMatch(params.password(), params.passwordConfirmation());
        String browser = System.getProperty("browser", "chrome");
        log.info("Параметр -Dbrowser='{}'", browser);
        driver = WebDriverFactory.createNewDriver(browser);
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            log.info("Закрытие браузера");
            driver.quit();
        }
    }

    @Test
    @DisplayName("после отправки на странице видны все введённые значения")
    void submittedFormShowsEveryEnteredValue() {
        LargeFormData data = LargeFormData.forAccount(params.login(), params.password());

        SubmittedFormPage submitted = new LargeFormPage(driver)
                .open()
                .fill(data)
                .submit();

        assertEquals("Form Submitted", submitted.heading(), "Заголовок страницы результата");

        Map<String, String> actual = submitted.values();
        Map<String, String> expected = data.expectedSubmittedValues();
        for (Map.Entry<String, String> field : expected.entrySet()) {
            String name = field.getKey();
            assertTrue(actual.containsKey(name), () -> "На странице нет поля " + name);
            assertEquals(field.getValue(), actual.get(name), () -> "Поле " + name);
            if ("password".equals(name)) {
                log.info("Поле password показано маской, длина {}", field.getValue().length());
            } else {
                log.info("Поле {} = {}", name, actual.get(name));
            }
        }
        log.info("Данные на странице совпадают с отправленными");
    }
}
