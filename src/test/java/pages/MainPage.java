package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MainPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final By LOCATION_CONFIRM_BUTTON =
        By.xpath("//div[contains(@class,'header-location-popup')]//button[.//div[contains(.,'Да, я здесь')] or contains(.,'Да, я здесь')]");
    private static final By SEARCH_RESULTS = By.cssSelector(
        "[class*='product-card'], [class*='book-card'], [data-product], article.product, [class*='search-results']"
    );
    private static final By LOCATION_POPUP = By.cssSelector(".header-location-popup");
    private static final By SEARCH_INPUTS = By.cssSelector("input[type='search'], input[placeholder*='Поиск'], input[id='app-search']");
    private static final By SEARCH_BUTTONS = By.cssSelector("button[type='submit'], button[aria-label='Найти']");
    private static final By FOOTER = By.cssSelector("footer");
    private static final By BOOK_CARD = By.cssSelector(
        "[class*='product-card'], [class*='book-card'], [data-product], article.product"
    );

    public MainPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void closeLocationPopupIfPresent() {
        try {
            List<WebElement> buttons = driver.findElements(LOCATION_CONFIRM_BUTTON);
            if (!buttons.isEmpty() && buttons.get(0).isDisplayed()) {
                buttons.get(0).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(LOCATION_POPUP));
            }
        } catch (Exception ignored) {
        }
    }

    public void open() {
        driver.get("https://www.chitai-gorod.ru");
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        closeLocationPopupIfPresent();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public void waitForSearchResults() {
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(BOOK_CARD, 3));
        wait.until(ExpectedConditions.visibilityOfElementLocated(BOOK_CARD));

        WebElement firstCard = driver.findElements(BOOK_CARD).get(0);

        wait.until(d -> {
            try {
                return firstCard.isDisplayed()
                    && firstCard.getRect().getHeight() > 100
                    && firstCard.getRect().getWidth() > 100;
            } catch (Exception e) {
                return false;
            }
        });

        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", firstCard
        );

        try {
            Thread.sleep(2500);
        } catch (InterruptedException ignored) {}
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    private WebElement getVisibleSearchInput() {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(SEARCH_INPUTS));
        List<WebElement> inputs = driver.findElements(SEARCH_INPUTS);

        for (WebElement el : inputs) {
            try {
                if (el.isDisplayed() && el.isEnabled()) {
                    Rectangle r = el.getRect();
                    if (r.getWidth() > 0 && r.getHeight() > 0) {
                        return el;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }

        throw new NoSuchElementException("Видимое поле поиска не найдено");
    }

    public void typeSearch(String query) {
        WebElement input = getVisibleSearchInput();

        wait.until(ExpectedConditions.visibilityOf(input));
        wait.until(ExpectedConditions.elementToBeClickable(input));

        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", input
        );

        input.click();
        input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        input.sendKeys(Keys.DELETE);

        for (char c : query.toCharArray()) {
            input.sendKeys(String.valueOf(c));
            try {
                Thread.sleep(120);
            } catch (InterruptedException ignored) {}
        }

        wait.until(d -> query.equals(input.getAttribute("value")));

        try {
            Thread.sleep(700);
        } catch (InterruptedException ignored) {}

        String actual = input.getAttribute("value");
        if (!query.equals(actual)) {
            throw new AssertionError(
                "Поле поиска очищается после ввода. Ожидалось: '" + query + "', фактически: '" + actual + "'"
            );
        }
    }

    public void submitSearchByEnter() {
        WebElement input = getVisibleSearchInput();
        input.sendKeys(Keys.ENTER);
    }

    public WebElement getFirstBookCard() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(BOOK_CARD));
    }

    public void clickFirstBookCard() {
        getFirstBookCard().click();
    }

    public void scrollToFooter() {
        ((JavascriptExecutor) driver).executeScript(
            "window.scrollTo(0, document.body.scrollHeight);"
        );

        WebElement footer = wait.until(ExpectedConditions.presenceOfElementLocated(FOOTER));
        wait.until(ExpectedConditions.visibilityOf(footer));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    public void scrollToFirstBookCard() {
        WebElement card = getFirstBookCard();

        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", card
        );

        wait.until(d -> {
            try {
                return card.isDisplayed()
                    && card.getRect().getHeight() > 100
                    && card.getRect().getWidth() > 100;
            } catch (Exception e) {
                return false;
            }
        });

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }
}