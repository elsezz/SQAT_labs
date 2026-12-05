package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UI-тести пошуку в каталозі demo Toolshop (сценарії TC-010, TC-011 спринта 3).
 * Автор: Сапронов А. · Рецензент: Новосьолова О.
 * Запуск: mvn test -DexcludedGroups=none -Dtest=CatalogSearchTest
 */
@Tag("ui")
@DisplayName("UI · Пошук у каталозі (TC-010, TC-011)")
class CatalogSearchTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com";
    private static final By SEARCH_QUERY = By.cssSelector("[data-test='search-query']");
    private static final By PRODUCT_NAME = By.cssSelector("[data-test='product-name']");
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    private void search(String text) {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(PRODUCT_NAME, 1));
        WebElement query = wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_QUERY));
        query.clear();
        query.sendKeys(text);
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();
    }

    @Test
    @DisplayName("TC-010 (F-60): пошук без збігів показує повідомлення про відсутність товарів")
    void searchWithNoMatchesShowsEmptyMessage() {
        search("qqzzxx404");

        String message = wait.until(ExpectedConditions
            .visibilityOfElementLocated(By.cssSelector("[data-test='no-results']"))).getText();
        List<WebElement> products = driver.findElements(PRODUCT_NAME);

        assertAll(
            () -> assertTrue(message.contains("There are no products found."), "Отримано текст: " + message),
            () -> assertTrue(products.isEmpty(), "Знайдено карток: " + products.size())
        );
    }

    @Test
    @DisplayName("TC-011 (F-60): кнопка X очищує пошук і відновлює повний каталог")
    void clearSearchButtonRestoresFullCatalog() {
        search("Pliers");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='search-caption']")));

        driver.findElement(By.cssSelector("[data-test='search-reset']")).click();
        wait.until(d -> d.findElements(By.cssSelector("[data-test='search-caption']")).isEmpty()
            && d.findElements(PRODUCT_NAME).size() > 1);

        String queryValue = driver.findElement(SEARCH_QUERY).getAttribute("value");
        int productCount = driver.findElements(PRODUCT_NAME).size();

        assertAll(
            () -> assertEquals("", queryValue),
            () -> assertTrue(productCount > 1, "Карток у каталозі: " + productCount)
        );
    }
}
