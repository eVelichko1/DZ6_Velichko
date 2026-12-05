package homework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Page Object страницы, которую сайт показывает после отправки большой формы.
 */
public class SubmittedFormPage extends BasePage {

    private static final Logger log = LoggerFactory.getLogger(SubmittedFormPage.class);

    @FindBy(css = "#content h3")
    private WebElement heading;

    @FindBy(css = "#submitted-data tbody tr")
    private List<WebElement> rows;

    public SubmittedFormPage(WebDriver driver) {
        super(driver);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("submitted-data")));
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 15), this);
    }

    public String heading() {
        return heading.getText().trim();
    }

    public Map<String, String> values() {
        Map<String, String> result = new LinkedHashMap<>();
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() < 2) {
                continue;
            }
            result.put(cells.get(0).getText().trim(), cells.get(1).getText().trim());
        }
        log.info("Со страницы результата прочитано полей: {}", result.size());
        return result;
    }
}
