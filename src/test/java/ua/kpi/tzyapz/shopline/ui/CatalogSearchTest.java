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
 * WebDriver UI-тести пошуку та скидання фільтра каталогу (TC-010, TC-011 зі спринта 3).
 * Автор: Сапронов Анатолій (SDET).
 */
@Tag("ui")
@DisplayName("ШопЛайн UI: пошук товарів та очищення пошукового запиту")
class CatalogSearchTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com/";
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

    @Test
    @DisplayName("TC-010: пошук без збігів за запитом zzqq показує заголовок і повідомлення про відсутність товарів")
    void searchWithNoMatchesShowsEmptyMessage() {
        driver.get(BASE_URL);
        WebElement searchInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='search-query']")));
        searchInput.sendKeys("zzqq");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();

        WebElement caption = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='search-caption']")));
        WebElement noResults = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='no-results']")));
        List<WebElement> productCards = driver.findElements(By.cssSelector("a[data-test^='product-']"));

        assertAll("Крок 3: результат пошуку без збігів",
            () -> assertEquals("Searched for: zzqq", caption.getText().trim()),
            () -> assertTrue(productCards.isEmpty(), "Картки товарів мають бути відсутні"),
            () -> assertTrue(noResults.getText().contains("There are no products found."))
        );
    }

    @Test
    @DisplayName("TC-011: кнопка X очищає запит hammer і повертає повний каталог з Combination Pliers")
    void clearSearchRestoresFullCatalog() {
        driver.get(BASE_URL);
        WebElement searchInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='search-query']")));
        searchInput.sendKeys("hammer");
        driver.findElement(By.cssSelector("[data-test='search-submit']")).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("[data-test='search-caption']"), "Searched for: hammer"));

        driver.findElement(By.cssSelector("[data-test='search-reset']")).click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("[data-test='search-caption']")));
        List<WebElement> names = wait.until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("[data-test='product-name']"));
            return !found.isEmpty() && "Combination Pliers".equals(found.get(0).getText().trim()) ? found : null;
        });
        WebElement pagination = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("ul.pagination")));

        assertAll("Крок 3: відновлення повного каталогу після натискання X",
            () -> assertEquals("", searchInput.getAttribute("value")),
            () -> assertTrue(driver.findElements(By.cssSelector("[data-test='search-caption']")).isEmpty()),
            () -> assertEquals("Combination Pliers", names.get(0).getText().trim()),
            () -> assertTrue(pagination.isDisplayed(), "Посторінкова навігація має відображатися")
        );
    }
}
