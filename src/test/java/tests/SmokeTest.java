package tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.support.ui.WebDriverWait;
import pages.MainPage;
import pages.ProductPage;
import pages.SearchResultsPage;
import utils.BaseTest;
import utils.ScreenshotUtils;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Читай-город — Дымовое тестирование")
class SmokeTest extends BaseTest {

    private MainPage mainPage;
    private WebDriverWait wait;

    @BeforeEach
    void init() {
        mainPage = new MainPage(driver);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @Test
    @Order(1)
    @DisplayName("TC-01 — Открытие главной страницы")
    void testHomepageLoads() {
        mainPage.open();

        String title = mainPage.getTitle();
        String url = mainPage.getCurrentUrl();

        ScreenshotUtils.take(driver, "TC-01_homepage");

        assertFalse(title.isBlank(), "Заголовок страницы не должен быть пустым");
        assertTrue(url.contains("chitai-gorod"), "URL должен содержать chitai-gorod");
    }

    @Test
    @Order(2)
    @DisplayName("TC-02 — Заполнение поля поиска и отправка")
    void testSearchInputAndButton() {
        mainPage.open();

        String query = "Мастер и Маргарита";
        mainPage.typeSearch(query);

        ScreenshotUtils.take(driver, "TC-02_search_typed");

        mainPage.submitSearchByEnter();
        mainPage.waitForSearchResults();

        ScreenshotUtils.take(driver, "TC-02_search_results");

        String url = mainPage.getCurrentUrl();
        assertTrue(
            url.contains("search") || url.contains("phrase") || url.contains("catalog"),
            "После поиска URL должен измениться. Текущий URL: " + url
        );
    }

    @Test
    @Order(3)
    @DisplayName("TC-03 — Результаты поиска содержат карточки товаров")
    void testSearchResultsVisible() {
        mainPage.open();
        mainPage.typeSearch("Достоевский");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();

        ScreenshotUtils.take(driver, "TC-03_results_loaded");

        assertTrue(results.hasResults(), "На странице поиска должны отображаться результаты");
        assertTrue(results.getResultCount() > 0, "Количество результатов должно быть больше 0");
    }

    @Test
    @Order(4)
    @DisplayName("TC-04 — Скролл до карточки товара по локатору")
    void testScrollToResultCard() {
        mainPage.open();
        mainPage.typeSearch("Пушкин");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();
        results.scrollToResult(3);

        ScreenshotUtils.take(driver, "TC-04_scroll_to_card");

        assertTrue(results.getResultCount() > 0, "Карточки товаров должны быть видны");
    }

    @Test
    @Order(5)
    @DisplayName("TC-05 — Переход на страницу товара из результатов поиска")
    void testOpenProductFromSearch() {
        mainPage.open();
        mainPage.typeSearch("Гарри Поттер");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();

        String searchUrl = results.getPageUrl();

        results.clickFirstResult();

        ProductPage product = new ProductPage(driver);
        product.waitForProductPageLoaded();

        ScreenshotUtils.take(driver, "TC-05_product_page");

        String productUrl = driver.getCurrentUrl();
        assertNotEquals(searchUrl, productUrl, "URL должен измениться после клика на товар");
        assertFalse(productUrl.isBlank(), "URL страницы товара не должен быть пустым");
        assertFalse(productUrl.contains("search"), "После клика должна открыться карточка товара, а не остаться страница поиска");
    }

    @Test
    @Order(6)
    @DisplayName("TC-06 — Заголовок книги отображается на странице товара")
    void testProductTitleVisible() {
        mainPage.open();
        mainPage.typeSearch("Преступление и наказание");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();
        results.clickFirstResult();

        ProductPage product = new ProductPage(driver);
        product.waitForProductPageLoaded();

        String title = product.getBookTitle();

        ScreenshotUtils.take(driver, "TC-06_product_title");

        assertFalse(title.isBlank(), "Заголовок книги не должен быть пустым");
    }

    @Test
    @Order(7)
    @DisplayName("TC-07 — Скролл до блока описания на странице товара")
    void testScrollToDescription() {
        mainPage.open();
        mainPage.typeSearch("Война и мир");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();
        results.clickFirstResult();

        ProductPage product = new ProductPage(driver);
        product.waitForProductPageLoaded();
        product.scrollToDescription();

        ScreenshotUtils.take(driver, "TC-07_scroll_description");

        assertFalse(product.getCurrentUrl().isBlank(), "URL страницы товара не должен быть пустым");
    }

    @Test
    @Order(8)
    @DisplayName("TC-08 — Кнопка «Купить / В корзину» присутствует на странице товара")
    void testAddToCartButtonVisible() {
        mainPage.open();
        mainPage.typeSearch("Гарри Поттер философский камень");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();
        results.clickFirstResult();

        ProductPage product = new ProductPage(driver);
        product.waitForProductPageLoaded();

        ScreenshotUtils.take(driver, "TC-08_cart_button");

        assertTrue(product.isBuyButtonVisible(),
            "Кнопка «Купить» или «В корзину» должна присутствовать на странице товара");
    }

    @Test
    @Order(9)
    @DisplayName("TC-09 — Нажатие кнопки «Купить / В корзину»")
    void testAddToCart() {
        mainPage.open();
        mainPage.typeSearch("Преступление и наказание");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForResultsLoaded();
        results.clickFirstResult();

        ProductPage product = new ProductPage(driver);
        product.waitForProductPageLoaded();

        assertTrue(product.isBuyButtonVisible(), "Кнопка Купить/В корзину должна быть");

        product.clickAddToCart();
        product.waitAfterAddToCart();

        ScreenshotUtils.take(driver, "TC-09_added_to_cart");

        String url = product.getCurrentUrl();
        assertFalse(url.contains("404") || url.contains("error"),
            "После добавления в корзину не должно быть ошибки");
    }

    @Test
    @Order(10)
    @DisplayName("TC-10 — Скролл до футера главной страницы по локатору")
    void testScrollToFooter() {
        mainPage.open();
        mainPage.scrollToFooter();

        ScreenshotUtils.take(driver, "TC-10_footer");

        assertTrue(mainPage.getCurrentUrl().contains("chitai-gorod"));
    }

    @Test
    @Order(11)
    @DisplayName("TC-11 — Поиск несуществующей книги возвращает пустой результат")
    void testNotFoundSearch() {
        mainPage.open();
        mainPage.typeSearch("asdasdsadadad");
        mainPage.submitSearchByEnter();

        SearchResultsPage results = new SearchResultsPage(driver);
        results.waitForSearchPageLoaded();

        ScreenshotUtils.take(driver, "TC-11_not_found");

        String src = driver.getPageSource().toLowerCase();
        boolean noResults =
            results.getResultCount() == 0 ||
                src.contains("не найден") ||
                src.contains("ничего не найдено") ||
                src.contains("0 результатов") ||
                src.contains("нет результатов");

        assertTrue(noResults, "При несуществующем запросе результатов быть не должно");
    }

    @Test
    @Order(12)
    @DisplayName("TC-12 — Скролл до первой карточки на главной странице")
    void testScrollToFirstCardOnMain() {
        mainPage.open();
        mainPage.scrollToFirstBookCard();

        ScreenshotUtils.take(driver, "TC-12_scroll_main_card");

        assertFalse(mainPage.getTitle().isBlank());
    }
}