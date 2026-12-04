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
@DisplayName("PromoCodeValidator — валідація формату, значень та розрахунок знижки")
class PromoCodeBoundaryTest {

    private PromoCodeValidator validator;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        validator = new PromoCodeValidator();
        today = LocalDate.of(2026, 11, 25);
    }

    @Test
    @DisplayName("BL-70: коректні промокоди PERCENT (6 символів) і FIXED (10 символів) проходять валідацію")
    void validPercentAndFixedPromoCodesPassValidation() {
        PromoCode percentCode = new PromoCode(
            "SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
            LocalDate.of(2026, 12, 31), false, false);
        PromoCode fixedCode = new PromoCode(
            "BONUS200OK", PromoCode.Type.FIXED, new BigDecimal("200.00"),
            LocalDate.of(2026, 12, 1), true, false);

        assertAll("Валідація придатних промокодів",
            () -> assertTrue(validator.validate(percentCode, today, new BigDecimal("1000.00")).valid()),
            () -> assertTrue(validator.validate(fixedCode, today, new BigDecimal("200.00")).valid())
        );
    }

    @ParameterizedTest(name = "BL-70: некоректний формат коду \"{0}\" відхиляється")
    @ValueSource(strings = {"ABC12", "ABCDEFGHIJK", "sale10", "SALE-10", ""})
    void rejectsInvalidPromoCodeFormats(String badCode) {
        PromoCode promo = new PromoCode(
            badCode, PromoCode.Type.PERCENT, new BigDecimal("10"),
            LocalDate.of(2026, 12, 31), false, false);

        PromoCodeValidator.ValidationResult result =
            validator.validate(promo, today, new BigDecimal("500.00"));
        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: прострочений код або значення поза допустимими межами відхиляються")
    void rejectsExpiredDateAndOutOfRangeDiscountValues() {
        PromoCode expired = new PromoCode(
            "OLD100", PromoCode.Type.PERCENT, new BigDecimal("10"),
            today.minusDays(1), false, false);
        PromoCode zeroPercent = new PromoCode(
            "ZERO00", PromoCode.Type.PERCENT, BigDecimal.ZERO,
            today.plusDays(5), false, false);
        PromoCode tooHighPercent = new PromoCode(
            "HUGE51", PromoCode.Type.PERCENT, new BigDecimal("51"),
            today.plusDays(5), false, false);
        PromoCode fixedAboveSubtotal = new PromoCode(
            "BIG600", PromoCode.Type.FIXED, new BigDecimal("600.00"),
            today.plusDays(5), false, false);

        assertAll("Відхилення непридатних параметрів",
            () -> assertFalse(validator.validate(expired, today, new BigDecimal("500.00")).valid()),
            () -> assertFalse(validator.validate(zeroPercent, today, new BigDecimal("500.00")).valid()),
            () -> assertFalse(validator.validate(tooHighPercent, today, new BigDecimal("500.00")).valid()),
            () -> assertFalse(validator.validate(fixedAboveSubtotal, today, new BigDecimal("500.00")).valid())
        );
    }

    @Test
    @DisplayName("BL-80: apply обчислює знижку HALF_UP і кидає IllegalArgumentException для невалідного коду")
    void applyCalculatesDiscountAndThrowsForInvalidCode() {
        PromoCode percentCode = new PromoCode(
            "TOOL10", PromoCode.Type.PERCENT, new BigDecimal("10"),
            today.plusDays(10), false, false);
        PromoCode fixedCode = new PromoCode(
            "FIX150", PromoCode.Type.FIXED, new BigDecimal("150.00"),
            today.plusDays(10), false, false);
        PromoCode invalidCode = new PromoCode(
            "BAD999", PromoCode.Type.PERCENT, new BigDecimal("60"),
            today.plusDays(10), false, false);

        assertAll("Розрахунок суми знижки за промокодом",
            () -> assertEquals(new BigDecimal("33.34"),
                validator.apply(percentCode, today, new BigDecimal("333.35"))),
            () -> assertEquals(new BigDecimal("150.00"),
                validator.apply(fixedCode, today, new BigDecimal("500.00"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> validator.apply(invalidCode, today, new BigDecimal("500.00")))
        );
    }
}
