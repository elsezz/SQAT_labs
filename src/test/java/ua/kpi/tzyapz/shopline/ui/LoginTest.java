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

import static org.junit.jupiter.api.Assertions.*;

/**
 * UI-тести автентифікації покупця у demo Toolshop (сценарії TC-001, TC-002, TC-036 спринта 3).
 * Автор: Сапронов А. · Рецензент: Новосьолова О.
 * Запуск: mvn test -DexcludedGroups=none -Dtest=LoginTest
 */
@Tag("ui")
@DisplayName("UI · Вхід покупця (TC-001, TC-002, TC-036)")
class LoginTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com";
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

    /** Реєструє тестовий обліковий запис T3, щоб тести не залежали від скидання бази demo. */
    private String registerFreshCustomer() {
        String email = "t3.hanna." + System.currentTimeMillis() + "@example.com";
        driver.get(BASE_URL + "/auth/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("first_name"))).sendKeys("T3-Ганна");
        driver.findElement(By.id("last_name")).sendKeys("Прикладова");
        driver.findElement(By.id("dob")).sendKeys("1995-05-15");
        driver.findElement(By.id("street")).sendKeys("Testova St");
        driver.findElement(By.id("house_number")).sendKeys("1");
        driver.findElement(By.id("postal_code")).sendKeys("01001");
        driver.findElement(By.id("city")).sendKeys("Kyiv");
        driver.findElement(By.id("state")).sendKeys("Kyiv");
        new Select(driver.findElement(By.id("country"))).selectByValue("UA");
        driver.findElement(By.id("phone")).sendKeys("0001234567");
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector("[data-test='register-submit']")).click();
        wait.until(ExpectedConditions.urlContains("/auth/login"));
        return email;
    }

    @Test
    @DisplayName("TC-001 (F-20): вхід покупця з коректними обліковими даними відкриває My account")
    void validCustomerLoginOpensAccount() {
        String email = registerFreshCustomer();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(email);
        driver.findElement(By.id("password")).sendKeys(PASSWORD);
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();

        wait.until(ExpectedConditions.urlContains("/account"));
        String title = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='page-title']"))).getText();

        assertAll(
            () -> assertTrue(driver.getCurrentUrl().contains("/account")),
            () -> assertEquals("My account", title)
        );
    }

    @Test
    @DisplayName("TC-002 (F-20): вхід із неправильним паролем відхиляється з повідомленням про помилку")
    void invalidPasswordShowsErrorMessage() {
        driver.get(BASE_URL + "/auth/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys("t3.hanna.251126@example.com");
        driver.findElement(By.id("password")).sendKeys("Wrong-pass1!");
        driver.findElement(By.cssSelector("[data-test='login-submit']")).click();

        String errorText = wait.until(ExpectedConditions
            .visibilityOfElementLocated(By.cssSelector("[data-test='login-error']"))).getText();

        assertAll(
            () -> assertTrue(errorText.contains("Invalid email or password"), "Отримано текст: " + errorText),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login"))
        );
    }

    @Test
    @DisplayName("TC-036 (GUI-50): надсилання порожньої форми входу показує помилки під обома полями")
    void emptyLoginFormShowsValidationErrors() {
        driver.get(BASE_URL + "/auth/login");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='login-submit']"))).click();

        String emailError = wait.until(ExpectedConditions
            .visibilityOfElementLocated(By.cssSelector("[data-test='email-error']"))).getText();
        String passwordError = wait.until(ExpectedConditions
            .visibilityOfElementLocated(By.cssSelector("[data-test='password-error']"))).getText();

        assertAll(
            () -> assertFalse(emailError.isBlank()),
            () -> assertFalse(passwordError.isBlank()),
            () -> assertTrue(driver.getCurrentUrl().contains("/auth/login"))
        );
    }
}
