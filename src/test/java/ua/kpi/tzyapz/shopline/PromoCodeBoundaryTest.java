package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Додаткові граничні та негативні юніт-тести для PromoCodeValidator (BL-70, BL-80).
 * Автор: Сапронов Анатолій (Інженер з тестування / SDET).
 */
@Tag("unit")
@DisplayName("PromoCodeValidator — валідація довжини, меж значень та null-аргументів")
class PromoCodeBoundaryTest {

    private PromoCodeValidator validator;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        validator = new PromoCodeValidator();
        today = LocalDate.of(2026, 11, 25);
    }

    @Test
    @DisplayName("BL-70: коректний промокод PERCENT (довжина 6 символів) приймається з порожньою причиною")
    void validPercentPromoCodePassesValidationWithEmptyReason() {
        PromoCode percentCode = new PromoCode(
                "SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
                LocalDate.of(2026, 12, 31), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(percentCode, today, new BigDecimal("1000.00"));
        assertTrue(result.valid());
        assertEquals("", result.reason());
    }

    @Test
    @DisplayName("BL-70: коректний промокод FIXED (довжина 10 символів) приймається з порожньою причиною")
    void validFixedPromoCodePassesValidationWithEmptyReason() {
        PromoCode fixedCode = new PromoCode(
                "BONUS200OK", PromoCode.Type.FIXED, new BigDecimal("200.00"),
                LocalDate.of(2026, 12, 1), true, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(fixedCode, today, new BigDecimal("200.00"));
        assertTrue(result.valid());
        assertEquals("", result.reason());
    }

    @ParameterizedTest(name = "BL-70: некоректна довжина коду \"{0}\" відхиляється з причиною відмови")
    @ValueSource(strings = {"ABC12", "ABCDEFGHIJK", ""})
    void rejectsInvalidPromoCodeLengths(String badCode) {
        PromoCode promo = new PromoCode(
                badCode, PromoCode.Type.PERCENT, new BigDecimal("10"),
                LocalDate.of(2026, 12, 31), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(promo, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: прострочений промокод (today - 1 день) відхиляється з причиною відмови")
    void rejectsExpiredPromoCodeWithReason() {
        PromoCode expired = new PromoCode(
                "OLD100", PromoCode.Type.PERCENT, new BigDecimal("10"),
                today.minusDays(1), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(expired, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: відсоткова знижка 0% (нижче межі 1%) відхиляється з причиною відмови")
    void rejectsPercentBelowMinWithReason() {
        PromoCode zeroPercent = new PromoCode(
                "ZERO00", PromoCode.Type.PERCENT, BigDecimal.ZERO,
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(zeroPercent, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: відсоткова знижка 51% (вище межі 50%) відхиляється з причиною відмови")
    void rejectsPercentAboveMaxWithReason() {
        PromoCode tooHighPercent = new PromoCode(
                "HUGE51", PromoCode.Type.PERCENT, new BigDecimal("51"),
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(tooHighPercent, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: фіксована знижка 600.00 понад підсумок 500.00 відхиляється з причиною відмови")
    void rejectsFixedAboveSubtotalWithReason() {
        PromoCode fixedAboveSubtotal = new PromoCode(
                "BIG600", PromoCode.Type.FIXED, new BigDecimal("600.00"),
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result =
                validator.validate(fixedAboveSubtotal, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70 [BUG-023]: null у параметрі promo методу validate кидає IllegalArgumentException")
    void validateNullPromoThrowsIllegalArgument() {
        // Фіксує невідповідність BUG-023: SRS 1.1 BL-70 вимагає IllegalArgumentException, код кидає NullPointerException
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(null, today, new BigDecimal("500.00")));
    }

    @Test
    @DisplayName("BL-70 [BUG-023]: null у параметрі today методу validate кидає IllegalArgumentException")
    void validateNullTodayThrowsIllegalArgument() {
        PromoCode promo = new PromoCode(
                "SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
                today.plusDays(5), false, false);
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(promo, null, new BigDecimal("500.00")));
    }

    @Test
    @DisplayName("BL-70 [BUG-023]: null у параметрі subtotal методу validate кидає IllegalArgumentException")
    void validateNullSubtotalThrowsIllegalArgument() {
        PromoCode promo = new PromoCode(
                "SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
                today.plusDays(5), false, false);
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(promo, today, null));
    }

    @Test
    @DisplayName("BL-70 [BUG-023]: apply з null-аргументом кидає IllegalArgumentException")
    void applyNullArgumentsThrowIllegalArgument() {
        PromoCode promo = new PromoCode(
                "SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
                today.plusDays(5), false, false);
        assertThrows(IllegalArgumentException.class,
                () -> validator.apply(null, today, new BigDecimal("500.00")));
        assertThrows(IllegalArgumentException.class,
                () -> validator.apply(promo, null, new BigDecimal("500.00")));
        assertThrows(IllegalArgumentException.class,
                () -> validator.apply(promo, today, null));
    }
}
