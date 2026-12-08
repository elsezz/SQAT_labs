package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Додаткові граничні та негативні юніт-тести для DiscountCalculator (BL-50, BL-60).
 * Автор: Новосьолова Олександра (СМ / рецензент).
 */
@Tag("unit")
@DisplayName("DiscountCalculator — перевірка діапазонів знижок і доставки")
class DiscountBoundaryTest {

    private DiscountCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DiscountCalculator();
    }

    @ParameterizedTest(name = "BL-50: сума {0} грн → рівень знижки {1}%")
    @CsvSource({
        "0.00, 0",
        "1999.99, 0",
        "2000.00, 5",
        "4999.99, 5",
        "5000.01, 10",
        "9999.99, 10",
        "10000.00, 15",
        "15000.00, 15"
    })
    void volumeDiscountPercentAcrossTiers(String subtotal, int expectedPercent) {
        assertEquals(expectedPercent, calculator.volumeDiscountPercent(new BigDecimal(subtotal)));
    }

    @ParameterizedTest(name = "BL-50: для суми {0} грн знижка становить 0.00 грн")
    @ValueSource(strings = {"0.00", "500.00", "1999.99"})
    void zeroVolumeDiscountBelowMinimumThreshold(String subtotal) {
        assertEquals(new BigDecimal("0.00"), calculator.volumeDiscount(new BigDecimal(subtotal)));
    }

    @ParameterizedTest(name = "BL-60: доставка для суми {0} грн → {1} грн")
    @CsvSource({
        "0.00, 120.00",
        "1499.99, 120.00",
        "1500.01, 0.00",
        "3500.00, 0.00"
    })
    void shippingFeeBelowAndAboveFreeThreshold(String amount, String expectedFee) {
        assertEquals(new BigDecimal(expectedFee), calculator.shippingFee(new BigDecimal(amount)));
    }

    @Test
    @DisplayName("BL-50: null у volumeDiscountPercent кидає IllegalArgumentException")
    void volumeDiscountPercentNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> calculator.volumeDiscountPercent(null));
    }

    @Test
    @DisplayName("BL-50: null у volumeDiscount кидає IllegalArgumentException")
    void volumeDiscountNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> calculator.volumeDiscount(null));
    }

    @Test
    @DisplayName("BL-60: null у shippingFee кидає IllegalArgumentException")
    void shippingFeeNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> calculator.shippingFee(null));
    }
}
