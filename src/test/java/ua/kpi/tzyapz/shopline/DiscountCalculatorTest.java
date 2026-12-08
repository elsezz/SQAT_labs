package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести знижки за обсяг та вартості доставки (BL-50, BL-60).
 * Автор: Гаєвський Артем (ТА).
 */
@Tag("unit")
@DisplayName("DiscountCalculator — знижка за обсяг та доставка")
class DiscountCalculatorTest {

    private DiscountCalculator calc;

    @BeforeEach
    void setUp() {
        calc = new DiscountCalculator();
    }

    @ParameterizedTest(name = "BL-50 [BUG-019]: subtotal={0} → {1}%")
    @CsvSource({
        "1999.99, 0",
        "2000.00, 5",
        "4999.99, 5",
        "5000.00, 10",
        "9999.99, 10",
        "10000.00, 15"
    })
    void discountPercentAtBoundaries(String subtotal, int expectedPercent) {
        // Фіксує дефект BUG-019: для 5000.00 у v1 використовується строго > замість >=
        assertEquals(expectedPercent, calc.volumeDiscountPercent(new BigDecimal(subtotal)));
    }

    @Test
    @DisplayName("BL-50 [BUG-020]: сума знижки округлюється до копійок за правилом HALF_UP")
    void volumeDiscountRoundsHalfUp() {
        // Фіксує дефект BUG-020: 2333.33 * 5% = 116.6665 -> 116.67 (у v1 RoundingMode.DOWN дає 116.66)
        assertEquals(new BigDecimal("116.67"), calc.volumeDiscount(new BigDecimal("2333.33")));
    }

    @Test
    @DisplayName("BL-50: максимальний рівень 15% застосовується для суми 10000.00 грн")
    void volumeDiscountAtHighestTier() {
        assertEquals(new BigDecimal("1500.00"), calc.volumeDiscount(new BigDecimal("10000.00")));
    }

    @ParameterizedTest(name = "BL-60: доставка для суми після знижки {0} → {1}")
    @CsvSource({
        "1499.99, 120.00",
        "1500.00, 0.00",
        "1500.01, 0.00"
    })
    void shippingFeeAtBoundaries(String afterDiscount, String expectedFee) {
        assertEquals(new BigDecimal(expectedFee), calc.shippingFee(new BigDecimal(afterDiscount)));
    }

    @Test
    @DisplayName("BL-50: від'ємна сума у volumeDiscountPercent кидає IllegalArgumentException")
    void volumeDiscountPercentNegativeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.volumeDiscountPercent(new BigDecimal("-1.00")));
    }

    @Test
    @DisplayName("BL-50: від'ємна сума у volumeDiscount кидає IllegalArgumentException")
    void volumeDiscountNegativeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.volumeDiscount(new BigDecimal("-1.00")));
    }

    @Test
    @DisplayName("BL-60: від'ємна сума у shippingFee кидає IllegalArgumentException")
    void shippingFeeNegativeThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> calc.shippingFee(new BigDecimal("-1.00")));
    }
}
