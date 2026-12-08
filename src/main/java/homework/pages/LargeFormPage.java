package homework.pages;

import homework.model.LargeFormData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Page Object большой формы. Хранится только путь, хост берётся из {@link BasePage#host()}.
 */
public class LargeFormPage extends BasePage {

    static final String PATH = "/large_form";

    private static final Logger log = LoggerFactory.getLogger(LargeFormPage.class);

    @FindBy(id = "large-form")
    private WebElement form;

    @FindBy(id = "first-name")
    private WebElement firstName;

    @FindBy(id = "last-name")
    private WebElement lastName;

    @FindBy(css = "input[name='email']")
    private WebElement email;

    @FindBy(css = "input[name='password']")
    private WebElement password;

    @FindBy(css = "input[name='nickname']")
    private WebElement nickname;

    @FindBy(id = "birthday")
    private WebElement birthday;

    @FindBy(css = "input[name='age']")
    private WebElement age;

    @FindBy(id = "country")
    private WebElement country;

    @FindBy(xpath = "//select[@name='languages[]']")
    private WebElement languages;

    @FindBy(id = "bio")
    private WebElement bio;

    @FindBy(id = "experience")
    private WebElement experience;

    @FindBy(css = "input[name='color']")
    private WebElement color;

    @FindBy(id = "terms")
    private WebElement terms;

    @FindBy(id = "submit")
    private WebElement submitButton;

    public LargeFormPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 15), this);
    }

    public LargeFormPage open() {
        String url = host() + PATH;
        log.info("Открытие формы: {}", url);
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOf(firstName));
        log.info("Форма открыта");
        return this;
    }

    public LargeFormPage fill(LargeFormData data) {
        log.info("Заполнение блока Account");
        type(firstName, data.firstName());
        type(lastName, data.lastName());
        type(email, data.email());
        type(password, data.password());
        type(nickname, data.nickname());

        log.info("Заполнение блока Details");
        setNativeValue(birthday, data.birthday());
        type(age, Integer.toString(data.age()));
        scrollTo(country);
        new Select(country).selectByValue(data.country());
        scrollTo(languages);
        Select languageSelect = new Select(languages);
        languageSelect.deselectAll();
        for (String language : data.languages()) {
            languageSelect.selectByVisibleText(language);
        }
        type(bio, data.bio());

        log.info("Заполнение блоков Preferences и Terms");
        scrollAndClick(option("input[name='contact']", data.contact()));
        for (String interest : data.interests()) {
            WebElement checkbox = option("input.interest", interest);
            if (!checkbox.isSelected()) {
                scrollAndClick(checkbox);
            }
        }
        setNativeValue(experience, Integer.toString(data.experience()));
        setNativeValue(color, data.color());
        if (data.acceptTerms() != terms.isSelected()) {
            scrollAndClick(terms);
        }
        log.info("Все поля формы заполнены");
        return this;
    }

    public SubmittedFormPage submit() {
        log.info("Нажатие кнопки Submit");
        // Поле email имеет type=email. Снимаем встроенную проверку браузера,
        // чтобы логин, переданный параметром, ушёл на сервер как есть.
        js().executeScript("arguments[0].noValidate = true;", form);
        scrollAndClick(submitButton);
        return new SubmittedFormPage(driver);
    }

    private WebElement option(String cssPrefix, String value) {
        if (value == null || !value.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Недопустимое значение поля формы: " + value);
        }
        return driver.findElement(By.cssSelector(cssPrefix + "[value='" + value + "']"));
    }
}
