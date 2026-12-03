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

import static org.junit.jupiter.api.Assertions.*;

/**
 * UI-тести кошика покупця у demo Toolshop (сценарії TC-022, TC-023 спринта 3).
 * Автор: Сапронов А. · Рецензент: Новосьолова О.
 * Запуск: mvn test -DexcludedGroups=none -Dtest=CartUiTest
 */
@Tag("ui")
@DisplayName("UI · Кошик покупця (TC-022, TC-023)")
class CartUiTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com";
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
    @DisplayName("TC-022 (F-90): повторне додавання товару в кошик сумує кількість (2 + 2 = 4)")
    void addProductTwiceSumsQuantityInCart() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//h5[normalize-space()='Pliers']"))).click();

        WebElement qtyInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='quantity']")));
        qtyInput.clear();
        qtyInput.sendKeys("2");

        WebElement addBtn = driver.findElement(By.cssSelector("[data-test='add-to-cart']"));
        addBtn.click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("[data-test='cart-quantity']"), "2"));

        addBtn.click();
        String badge = wait.until(d -> {
            String text = d.findElement(By.cssSelector("[data-test='cart-quantity']")).getText().trim();
            return "4".equals(text) ? text : null;
        });

        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        wait.until(ExpectedConditions.urlContains("/checkout"));
        String cartQtyValue = wait.until(ExpectedConditions
            .visibilityOfElementLocated(By.cssSelector("[data-test='product-quantity']"))).getAttribute("value");

        assertAll(
            () -> assertEquals("4", badge),
            () -> assertEquals("4", cartQtyValue)
        );
    }

    @Test
    @DisplayName("TC-023 (F-100, GUI-70): видалення останнього товару показує повідомлення про порожній кошик")
    void removeAllItemsShowsEmptyCartMessage() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//h5[normalize-space()='Pliers']"))).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='add-to-cart']"))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='cart-quantity']")));

        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        wait.until(ExpectedConditions.urlContains("/checkout"));

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a.btn.btn-danger"))).click();

        WebElement cartContainer = wait.until(d -> {
            WebElement el = d.findElement(By.tagName("app-cart"));
            return el.getText().contains("The cart is empty") ? el : null;
        });

        assertTrue(cartContainer.getText().contains("The cart is empty"));
    }
}
