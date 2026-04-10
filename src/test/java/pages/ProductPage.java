package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private static final By[] TITLE_LOCATORS = {
        By.cssSelector("h1"),
        By.cssSelector("[class*='product-detail__title']"),
        By.cssSelector("[class*='book-title']"),
        By.cssSelector("[class*='product__title']")
    };

    private static final By[] CART_BTN_LOCATORS = {
        By.cssSelector("button[class*='cart']"),
        By.cssSelector("button[class*='buy']"),
        By.cssSelector("[class*='product-buy'] button"),
        By.cssSelector("button[class*='add-to-cart']"),
        By.xpath("//button[contains(text(),'корзин') or contains(text(),'Купить')]")
    };

    private static final By[] DESC_LOCATORS = {
        By.cssSelector("[class*='description']"),
        By.cssSelector("[class*='product-detail__description']"),
        By.cssSelector("[class*='book-description']"),
        By.cssSelector("[itemprop='description']")
    };

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(12));
    }
    public boolean isBuyButtonVisible() {
        return !driver.findElements(By.xpath("//button[contains(.,'Купить') or contains(.,'В корзину')]"))
            .isEmpty();
    }
    public void waitForProductPageLoaded() {
        wait.until(d -> ((JavascriptExecutor) d)
            .executeScript("return document.readyState").equals("complete"));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    public void waitAfterAddToCart() {
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {}
    }

    public String getBookTitle() {
        for (By loc : TITLE_LOCATORS) {
            try {
                WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(loc));
                String text = el.getText().trim();
                if (!text.isBlank()) return text;
            } catch (Exception ignored) {}
        }
        return "";
    }

    public boolean isAddToCartButtonVisible() {
        for (By loc : CART_BTN_LOCATORS) {
            List<WebElement> els = driver.findElements(loc);
            if (els.stream().anyMatch(WebElement::isDisplayed)) return true;
        }
        return false;
    }

    public void clickAddToCart() {
        WebElement btn = driver.findElements(
                By.xpath("//button[contains(.,'Купить') or contains(.,'В корзину')]")
            ).stream()
            .filter(WebElement::isDisplayed)
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("Кнопка Купить/В корзину не найдена"));

        try {
            btn.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
    }

    public void scrollToDescription() {
        for (By loc : DESC_LOCATORS) {
            List<WebElement> els = driver.findElements(loc);
            if (!els.isEmpty()) {
                ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView(true);", els.get(0));
                return;
            }
        }
        ((JavascriptExecutor) driver).executeScript("window.scrollBy(0, 600);");
    }

    public String getCurrentUrl() { return driver.getCurrentUrl(); }
}
