package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class SearchResultsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private static final By RESULT_CARDS = By.cssSelector(
        "[class*='product-card'], [class*='book-card'], [data-product], article.product"
    );

    private static final By RESULT_LINKS = By.cssSelector(
        "[class*='product-card'] a[href], [class*='book-card'] a[href], [data-product] a[href], article.product a[href]"
    );
    private static final By[] RESULT_LOCATORS = {
        By.cssSelector("[class*='product-card']"),
        By.cssSelector("[class*='book-card']"),
        By.cssSelector("[class*='search-product']"),
        By.cssSelector("[data-product]"),
        By.cssSelector("article.product"),
        By.cssSelector("li.product"),
        By.cssSelector(".products-list > *"),
        By.cssSelector("[class*='product-list'] > *")
    };

    private static final By PAGINATION_NEXT = By.cssSelector(
        "a[aria-label*='ледующ'], [class*='pagination'] a[rel='next'], " +
        "[class*='pagination__next'], a.next"
    );

    public SearchResultsPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    public String getPageUrl() {
        return driver.getCurrentUrl();
    }

    public void clickFirstResult() {
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(RESULT_LINKS, 0));

        WebElement firstLink = driver.findElements(RESULT_LINKS).stream()
            .filter(WebElement::isDisplayed)
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Ссылка первого товара не найдена"));

        String oldUrl = driver.getCurrentUrl();

        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block:'center'});", firstLink
        );

        try {
            wait.until(ExpectedConditions.elementToBeClickable(firstLink));
            firstLink.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", firstLink);
        }

        wait.until(d -> {
            try {
                return !d.getCurrentUrl().equals(oldUrl);
            } catch (Exception ex) {
                return false;
            }
        });

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    public void waitForSearchPageLoaded() {
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    public void waitForResultsLoaded() {
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(RESULT_CARDS, 0));
        wait.until(ExpectedConditions.visibilityOfElementLocated(RESULT_CARDS));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    private List<WebElement> findResults() {
        for (By loc : RESULT_LOCATORS) {
            List<WebElement> els = driver.findElements(loc);
            if (!els.isEmpty()) return els;
        }
        return List.of();
    }

    public boolean hasResults() {
        return !findResults().isEmpty();
    }

    public int getResultCount() {
        return findResults().size();
    }

    public void scrollToResult(int index) {
        List<WebElement> items = findResults();
        int i = Math.min(index, items.size() - 1);
        if (i >= 0) {
            ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView(true);", items.get(i));
        }
    }

    public boolean isPaginationVisible() {
        return !driver.findElements(PAGINATION_NEXT).isEmpty();
    }

}
