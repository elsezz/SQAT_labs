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
 * WebDriver UI-тести роботи з кошиком покупця (TC-022, TC-023 зі спринта 3).
 * Автор: Сапронов Анатолій (SDET).
 */
@Tag("ui")
@DisplayName("ШопЛайн UI: додавання товарів до кошика, перерахунок та очищення")
class CartUiTest {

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

    private void addProductFromCatalog(String productName, int qty, String expectedBadgeAfter) {
        driver.get(BASE_URL);
        By cardLocator = By.xpath("//h5[normalize-space()='" + productName + "']/ancestor::a");
        wait.until(ExpectedConditions.elementToBeClickable(cardLocator)).click();

        WebElement qtyInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='quantity']")));
        qtyInput.clear();
        qtyInput.sendKeys(String.valueOf(qty));

        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("[data-test='cart-quantity']"), expectedBadgeAfter));
    }

    @Test
    @DisplayName("TC-022: додавання Pliers (2+2) об'єднує рядок у кошику з кількістю 4 і сумою 48.04")
    void addAndReAddProductUpdatesQuantityAndTotal() {
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//h5[normalize-space()='Pliers']/ancestor::a"))).click();

        WebElement qtyInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='quantity']")));
        qtyInput.clear();
        qtyInput.sendKeys("2");
        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();

        WebElement toast = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".toast-body")));
        assertTrue(toast.getText().contains("Product added to shopping cart."));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("[data-test='cart-quantity']"), "2"));

        // Повторне додавання ще 2 одиниць
        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                By.cssSelector("[data-test='cart-quantity']"), "4"));

        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        List<WebElement> rows = wait.until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("table tbody tr"));
            return found.size() == 1 ? found : null;
        });

        String rowTitle = rows.get(0).findElement(By.cssSelector("[data-test='product-title']")).getText().trim();
        String rowQty = rows.get(0).findElement(By.cssSelector("[data-test='product-quantity']")).getAttribute("value");
        String cartTotal = driver.findElement(By.cssSelector("[data-test='cart-total']")).getText().trim();

        assertAll("Крок 6: перевірка рядка та підсумку в кошику",
            () -> assertEquals(1, rows.size()),
            () -> assertEquals("Pliers", rowTitle),
            () -> assertEquals("4", rowQty),
            () -> assertTrue(cartTotal.contains("48.04"), "Очікувався підсумок 48.04, отримано: " + cartTotal)
        );
    }

    @Test
    @DisplayName("TC-023: таблиця кошика, сума 96.45, перерахунок після видалення рядка і порожній кошик")
    void cartTableRecalculatesAndDeletesItems() {
        // Крок 1: додаємо Bolt Cutters (1) і Pliers (4)
        addProductFromCatalog("Bolt Cutters", 1, "1");
        addProductFromCatalog("Pliers", 4, "5");
        assertEquals("5", driver.findElement(By.cssSelector("[data-test='cart-quantity']")).getText().trim());

        // Крок 2: переходимо в кошик і перевіряємо таблицю та Total = 96.45
        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        List<WebElement> rows = wait.until(d -> {
            List<WebElement> found = d.findElements(By.cssSelector("table tbody tr"));
            return found.size() == 2 ? found : null;
        });
        String initialTotal = driver.findElement(By.cssSelector("[data-test='cart-total']")).getText().trim();
        WebElement proceedBtn = driver.findElement(By.cssSelector("[data-test='proceed-1']"));
        String tableHeader = driver.findElement(By.cssSelector("table thead")).getText();

        assertAll("Крок 2: структура таблиці кошика і початкова сума",
            () -> assertEquals(2, rows.size()),
            () -> assertTrue(tableHeader.contains("Item") && tableHeader.contains("Quantity")
                    && tableHeader.contains("Price") && tableHeader.contains("Total")),
            () -> assertTrue(initialTotal.contains("96.45"), "Очікувався Total 96.45, отримано: " + initialTotal),
            () -> assertTrue(proceedBtn.isDisplayed())
        );

        // Крок 3: видаляємо рядок Pliers (другий рядок) і перевіряємо повідомлення та перерахунок
        rows.get(1).findElement(By.cssSelector("a.btn-danger")).click();
        WebElement deletedToast = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".toast-body")));
        assertTrue(deletedToast.getText().contains("Product deleted."));

        wait.until(d -> d.findElements(By.cssSelector("table tbody tr")).size() == 1);
        String recalculatedTotal = driver.findElement(By.cssSelector("[data-test='cart-total']")).getText().trim();
        assertTrue(recalculatedTotal.contains("48.41"),
                "Очікувався перерахований Total 48.41, отримано: " + recalculatedTotal);

        // Крок 4: видаляємо останній рядок і перевіряємо порожній кошик
        driver.findElement(By.cssSelector("table tbody tr a.btn-danger")).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("table tbody tr")));
        WebElement emptyMsg = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(text(),'The cart is empty. Nothing to display.')]")));
        assertTrue(emptyMsg.isDisplayed());
    }
}
