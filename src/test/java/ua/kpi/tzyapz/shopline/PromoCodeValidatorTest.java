package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести валідатора промокодів PromoCodeValidator (правила BL-70, BL-80).
 * Автори: Пінчук К. (тести 1–4), Новосьолова О. (тести 5–7).
 */
@DisplayName("PromoCodeValidator — перевірка та застосування промокодів (BL-70, BL-80)")
class PromoCodeValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);
    private PromoCodeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PromoCodeValidator();
    }

    @ParameterizedTest(name = "BL-70: некоректний формат коду «{0}» відхиляється")
    @ValueSource(strings = {"ABC12", "ABCDEFGHIJK", "save10", "SAVE-10"})
    void invalidCodeFormatsAreRejected(String badCode) {
        PromoCode promo = new PromoCode(badCode, PromoCode.Type.PERCENT, new BigDecimal("10"),
            TODAY.plusDays(5), false, false);

        PromoCodeValidator.ValidationResult result = validator.validate(promo, TODAY, new BigDecimal("1000.00"));

        assertFalse(result.valid());
        assertFalse(result.reason().isBlank());
    }

    @Test
    @DisplayName("BL-70: промокод придатний до дати закінчення")
    void promoCodeValidBeforeExpirationDate() {
        PromoCode promo = new PromoCode("SHOP2026", PromoCode.Type.PERCENT, new BigDecimal("10"),
            TODAY.plusDays(1), false, false);

        PromoCodeValidator.ValidationResult result = validator.validate(promo, TODAY, new BigDecimal("1000.00"));

        assertTrue(result.valid());
    }

    @Test
    @DisplayName("BL-70: промокод діє у день закінчення включно (today == expiresOn) [BUG-021]")
    void promoCodeValidOnExpirationDate() {
        // Фіксує дефект BUG-021: у коді використано !today.isBefore(expiresOn), що відхиляє останній день
        PromoCode promo = new PromoCode("LASTDAY1", PromoCode.Type.PERCENT, new BigDecimal("10"),
            TODAY, false, false);

        PromoCodeValidator.ValidationResult result = validator.validate(promo, TODAY, new BigDecimal("1000.00"));

        assertTrue(result.valid(), "Промокод має бути придатним у день закінчення: " + result.reason());
    }

    @Test
    @DisplayName("BL-70: прострочений промокод (today > expiresOn) відхиляється")
    void expiredPromoCodeIsRejected() {
        PromoCode promo = new PromoCode("EXPIRED1", PromoCode.Type.PERCENT, new BigDecimal("10"),
            TODAY.minusDays(1), false, false);

        PromoCodeValidator.ValidationResult result = validator.validate(promo, TODAY, new BigDecimal("1000.00"));

        assertFalse(result.valid());
    }

    @Test
    @DisplayName("BL-70/BL-80: використаний одноразовий промокод відхиляється [BUG-022]")
    void usedSingleUsePromoCodeIsRejected() {
        // Фіксує дефект BUG-022: у коді прапорці singleUse та used не перевіряються
        PromoCode promo = new PromoCode("ONCE2026", PromoCode.Type.FIXED, new BigDecimal("150.00"),
            TODAY.plusDays(10), true, true);

        PromoCodeValidator.ValidationResult result = validator.validate(promo, TODAY, new BigDecimal("1000.00"));

        assertFalse(result.valid(), "Повторно використаний одноразовий промокод має бути відхилений");
    }

    @Test
    @DisplayName("BL-70: граничні значення знижки для PERCENT (1..50) та FIXED (0 < x <= subtotal)")
    void percentAndFixedBoundaryValues() {
        BigDecimal subtotal = new BigDecimal("500.00");

        PromoCode minPercent = new PromoCode("PERC01", PromoCode.Type.PERCENT, new BigDecimal("1"), TODAY.plusDays(1), false, false);
        PromoCode maxPercent = new PromoCode("PERC50", PromoCode.Type.PERCENT, new BigDecimal("50"), TODAY.plusDays(1), false, false);
        PromoCode overPercent = new PromoCode("PERC51", PromoCode.Type.PERCENT, new BigDecimal("51"), TODAY.plusDays(1), false, false);
        PromoCode equalFixed = new PromoCode("FIX500", PromoCode.Type.FIXED, new BigDecimal("500.00"), TODAY.plusDays(1), false, false);
        PromoCode overFixed = new PromoCode("FIX501", PromoCode.Type.FIXED, new BigDecimal("500.01"), TODAY.plusDays(1), false, false);

        assertAll(
            () -> assertTrue(validator.validate(minPercent, TODAY, subtotal).valid()),
            () -> assertTrue(validator.validate(maxPercent, TODAY, subtotal).valid()),
            () -> assertFalse(validator.validate(overPercent, TODAY, subtotal).valid()),
            () -> assertTrue(validator.validate(equalFixed, TODAY, subtotal).valid()),
            () -> assertFalse(validator.validate(overFixed, TODAY, subtotal).valid())
        );
    }

    @Test
    @DisplayName("BL-80: apply обчислює знижку HALF_UP і кидає IllegalArgumentException для невалідного коду")
    void applyCalculatesDiscountAndThrowsForInvalidCode() {
        PromoCode percentPromo = new PromoCode("SALE15", PromoCode.Type.PERCENT, new BigDecimal("15"),
            TODAY.plusDays(3), false, false);
        PromoCode fixedPromo = new PromoCode("BONUS120", PromoCode.Type.FIXED, new BigDecimal("120.00"),
            TODAY.plusDays(3), false, false);
        PromoCode invalidPromo = new PromoCode("BAD", PromoCode.Type.PERCENT, new BigDecimal("10"),
            TODAY.plusDays(3), false, false);

        assertAll(
            () -> assertEquals(new BigDecimal("50.00"), validator.apply(percentPromo, TODAY, new BigDecimal("333.33"))),
            () -> assertEquals(new BigDecimal("120.00"), validator.apply(fixedPromo, TODAY, new BigDecimal("333.33"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> validator.apply(invalidPromo, TODAY, new BigDecimal("333.33")))
        );
    }
}
