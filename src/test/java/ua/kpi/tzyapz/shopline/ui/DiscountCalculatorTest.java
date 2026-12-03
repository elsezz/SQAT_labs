package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести калькулятора знижок та доставки DiscountCalculator (правила BL-50, BL-60).
 * Автор: Гаєвський А. · Рецензент: Новосьолова О.
 */
@DisplayName("DiscountCalculator — знижка за обсяг та доставка (BL-50, BL-60)")
class DiscountCalculatorTest {

    private DiscountCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DiscountCalculator();
    }

    @ParameterizedTest(name = "BL-50: subtotal={0} → знижка {1}%")
    @CsvSource({
        "0.00, 0",
        "1999.99, 0",
        "2000.00, 5",
        "2000.01, 5",
        "4999.99, 5",
        "5000.00, 10",
        "9999.99, 10",
        "10000.00, 15",
        "10000.01, 15"
    })
    void volumeDiscountPercentBoundaries(String subtotal, int expectedPercent) {
        // Фіксує дефект BUG-019 на наборі 5000.00: у коді використано строго > 5000 замість >= 5000
        assertEquals(expectedPercent, calculator.volumeDiscountPercent(new BigDecimal(subtotal)));
    }

    @Test
    @DisplayName("BL-50: для суми менше 2000 грн знижка дорівнює 0.00")
    void noDiscountBelowTwoThousand() {
        assertEquals(new BigDecimal("0.00"), calculator.volumeDiscount(new BigDecimal("1999.99")));
    }

    @Test
    @DisplayName("BL-50: сума знижки округлюється до копійок за правилом HALF_UP [BUG-020]")
    void volumeDiscountRoundsHalfUp() {
        // 2333.33 * 5% = 116.6665 → HALF_UP має дати 116.67
        // Фіксує дефект BUG-020: у коді використано RoundingMode.DOWN (повертає 116.66)
        assertEquals(new BigDecimal("116.67"), calculator.volumeDiscount(new BigDecimal("2333.33")));
    }

    @Test
    @DisplayName("BL-50: застосовується лише один найвищий рівень знижки (15 % від 10000 грн)")
    void onlyHighestDiscountTierApplies() {
        assertEquals(new BigDecimal("1500.00"), calculator.volumeDiscount(new BigDecimal("10000.00")));
    }

    @Test
    @DisplayName("BL-60: доставка безкоштовна від 1500.00 грн після знижки, інакше 120.00 грн")
    void shippingFeeAtFreeShippingThreshold() {
        assertAll(
            () -> assertEquals(new BigDecimal("120.00"), calculator.shippingFee(new BigDecimal("1499.99"))),
            () -> assertEquals(new BigDecimal("0.00"), calculator.shippingFee(new BigDecimal("1500.00"))),
            () -> assertEquals(new BigDecimal("0.00"), calculator.shippingFee(new BigDecimal("1500.01")))
        );
    }

    @Test
    @DisplayName("BL-60: для нульової суми після знижки доставка становить 120.00 грн")
    void zeroSubtotalAfterDiscountRequiresPaidShipping() {
        assertEquals(new BigDecimal("120.00"), calculator.shippingFee(new BigDecimal("0.00")));
    }

    @Test
    @DisplayName("BL-50/BL-60: від'ємні або null суми кидають IllegalArgumentException")
    void negativeAmountsThrowIllegalArgument() {
        assertAll(
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.volumeDiscount(new BigDecimal("-0.01"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.shippingFee(new BigDecimal("-1.00"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.shippingFee(null))
        );
    }
}
