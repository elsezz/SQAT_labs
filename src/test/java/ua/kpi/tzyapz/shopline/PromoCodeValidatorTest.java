package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести валідації та застосування промокодів (BL-70, BL-80).
 * Автор: Гаєвський Артем (ТА).
 */
@Tag("unit")
@DisplayName("PromoCodeValidator — правила валідації та розрахунку знижки")
class PromoCodeValidatorTest {

    private PromoCodeValidator validator;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        validator = new PromoCodeValidator();
        today = LocalDate.of(2026, 11, 25);
    }

    @Test
    @DisplayName("BL-70 [BUG-021]: промокод у день закінчення дії (expiresOn == today) є придатним")
    void validPromoCodeOnExpirationDayIsAccepted() {
        // Фіксує дефект BUG-021: у v1 перевірка !today.isBefore(expiresOn) відхиляє останній день
        PromoCode promo = new PromoCode(
                "TODAY10", PromoCode.Type.PERCENT, new BigDecimal("10"),
                today, false, false);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("500.00"));
        assertTrue(result.valid());
        assertEquals("", result.reason());
    }

    @Test
    @DisplayName("BL-70/BL-80 [BUG-022]: повторне використання одноразового коду відхиляється")
    void alreadyUsedSingleUsePromoCodeIsRejected() {
        // Фіксує дефект BUG-022: у v1 відсутня перевірка promo.singleUse() && promo.used()
        PromoCode promo = new PromoCode(
                "ONCE20", PromoCode.Type.PERCENT, new BigDecimal("20"),
                today.plusDays(5), true, true);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @ParameterizedTest(name = "BL-70: межі відсоткової знижки PERCENT={0} → valid={1}")
    @CsvSource({
        "0, false",
        "1, true",
        "50, true",
        "51, false"
    })
    void percentBoundaryValues(String percentValue, boolean expectedValid) {
        PromoCode promo = new PromoCode(
                "PERC10", PromoCode.Type.PERCENT, new BigDecimal(percentValue),
                today.plusDays(5), false, false);
        assertEquals(expectedValid, validator.validate(promo, today, new BigDecimal("500.00")).valid());
    }

    @Test
    @DisplayName("BL-70: нижня межа фіксованого промокоду 0.01 грн є придатною")
    void fixedAtLowerBoundaryOneCentIsValid() {
        PromoCode promo = new PromoCode(
                "CENT01", PromoCode.Type.FIXED, new BigDecimal("0.01"),
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("100.00"));
        assertTrue(result.valid());
        assertEquals("", result.reason());
    }

    @Test
    @DisplayName("BL-70: нульове значення фіксованого промокоду 0.00 грн відхиляється")
    void fixedAtZeroIsRejected() {
        PromoCode promo = new PromoCode(
                "ZERO00", PromoCode.Type.FIXED, BigDecimal.ZERO,
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("100.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: фіксований промокод, рівний сумі кошика (500.00 == 500.00), є придатним")
    void fixedEqualToSubtotalIsValid() {
        PromoCode promo = new PromoCode(
                "FULL500", PromoCode.Type.FIXED, new BigDecimal("500.00"),
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("500.00"));
        assertTrue(result.valid());
        assertEquals("", result.reason());
    }

    @Test
    @DisplayName("BL-70: фіксований промокод, більший за суму кошика (500.01 > 500.00), відхиляється")
    void fixedAboveSubtotalIsRejected() {
        PromoCode promo = new PromoCode(
                "OVER500", PromoCode.Type.FIXED, new BigDecimal("500.01"),
                today.plusDays(5), false, false);
        PromoCodeValidator.ValidationResult result = validator.validate(promo, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-80: apply для PERCENT округлює знижку до копійок (HALF_UP)")
    void applyPercentRoundsHalfUp() {
        PromoCode promo = new PromoCode(
                "SAVE10", PromoCode.Type.PERCENT, new BigDecimal("10"),
                today.plusDays(5), false, false);
        assertEquals(new BigDecimal("33.34"), validator.apply(promo, today, new BigDecimal("333.35")));
    }

    @Test
    @DisplayName("BL-80: apply для FIXED повертає фіксовану суму промокоду")
    void applyFixedReturnsExactAmount() {
        PromoCode promo = new PromoCode(
                "FIX150", PromoCode.Type.FIXED, new BigDecimal("150.00"),
                today.plusDays(5), false, false);
        assertEquals(new BigDecimal("150.00"), validator.apply(promo, today, new BigDecimal("500.00")));
    }

    @Test
    @DisplayName("BL-80: apply для непридатного промокоду кидає IllegalArgumentException")
    void applyInvalidCodeThrowsWithReason() {
        PromoCode invalid = new PromoCode(
                "BAD999", PromoCode.Type.PERCENT, new BigDecimal("60"),
                today.plusDays(5), false, false);
        assertThrows(IllegalArgumentException.class,
                () -> validator.apply(invalid, today, new BigDecimal("500.00")));
    }
}
