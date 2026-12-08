package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WebDriver UI-тести автентифікації (TC-001, TC-002, TC-036 зі спринта 3).
 * Автор: Сапронов Анатолій (SDET).
 */
@Tag("ui")
@DisplayName("ШопЛайн UI: реєстрація, вхід та валідація форми логіну")
class LoginTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com/";
    private static final String PASSWORD = "Passw0rd!T3";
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

    private String registerFreshCustomer() {
        String email = "t3.hanna." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        driver.get(BASE_URL + "auth/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first_name"))).sendKeys("T3-Ганна");
        driver.findElement(By.id("last_name")).sendKeys("Прикладова");
        driver.findElement(By.id("dob")).sendKeys("1995-05-15");
        new Select(driver.findElement(By.id("country"))).selectByValue("UA");
        driver.findElement(By.id("postal_code")).sendKeys("01001");
        driver.findElement(By.id("house_number")).sendKeys("1");
        driver.findElement(By.id("street")).clear();
        driver.findElement(By.id("street")).sendKeys("Testova St 1");
        driver.findElement(By.id("city")).clear();
        driver.findElement(By.id("city")).sendKeys("Kyiv");
        driver.findElement(By.id("state")).clear();
        driver.findElement(By.id("state")).sendKeys("Kyiv");
        driver.findElement(By.id("phone")).sendKeys("0001234567");
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector("[data-test='register-submit']")).click();
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        return email;
    }

    @Test
    @DisplayName("TC-001: успішний вхід покупця відкриває кабінет, показує ім'я в меню та дозволяє вийти")
    void validCustomerLoginOpensAccountAndSignsOut() {
        String email = registerFreshCustomer();

        driver.get(BASE_URL);
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='nav-sign-in']"))).click();
        wait.until(ExpectedConditions.urlContains("/auth/login"));

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();

        wait.until(ExpectedConditions.urlContains("/account"));
        String pageTitle = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='page-title']"))).getText();
        String userMenuText = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='nav-menu']"))).getText();

        assertAll("Крок 4: перехід у кабінет і відображення імені користувача в меню",
            () -> assertTrue(driver.getCurrentUrl().contains("/account")),
            () -> assertEquals("My account", pageTitle),
            () -> assertTrue(userMenuText.contains("T3-Ганна Прикладова"),
                    "Очікувалось ім'я користувача в меню, отримано: " + userMenuText)
        );

        // Крок 5: вихід із системи через меню користувача
        driver.findElement(By.cssSelector("[data-test='nav-menu']")).click();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='nav-sign-out']"))).click();
        String signInText = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='nav-sign-in']"))).getText();
        assertEquals("Sign in", signInText);
    }

    @Test
    @DisplayName("TC-002: вхід із невірним паролем показує помилку та не створює сеанс")
    void invalidPasswordShowsErrorMessage() {
        String existingEmail = registerFreshCustomer();

        driver.get(BASE_URL + "auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(existingEmail);
        driver.findElement(By.id("password")).sendKeys("Wrong-pass1!");
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();

        String errorText = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='login-error']"))).getText();
        String signInText = driver.findElement(By.cssSelector("[data-test='nav-sign-in']")).getText();

        assertAll("Крок 3: помилка входу та відсутність сеансу",
            () -> assertTrue(errorText.contains("Invalid email or password"), "Текст помилки: " + errorText),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login")),
            () -> assertEquals("Sign in", signInText)
        );
    }

    @Test
    @DisplayName("TC-036: порожня форма входу показує повідомлення про обов'язковість під полями")
    void emptyLoginFormShowsFieldErrors() {
        driver.get(BASE_URL + "auth/login");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='login-submit']"))).click();

        String emailError = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='email-error']"))).getText();
        String passwordError = wait.until(ExpectedConditions
                .visibilityOfElementLocated(By.cssSelector("[data-test='password-error']"))).getText();

        assertAll("Помилки валідації порожніх полів форми входу",
            () -> assertFalse(emailError.isBlank(), "Очікувалась помилка під полем Email"),
            () -> assertFalse(passwordError.isBlank(), "Очікувалась помилка під полем Password"),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login"))
        );
    }
}
