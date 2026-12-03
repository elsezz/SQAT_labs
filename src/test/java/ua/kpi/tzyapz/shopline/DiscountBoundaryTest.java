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

    @Test
    @DisplayName("BL-60: вартість доставки 120.00 грн до 1500 грн та 0.00 грн понад поріг")
    void shippingFeeBelowAndAboveFreeThreshold() {
        assertAll("Розрахунок вартості доставки",
            () -> assertEquals(new BigDecimal("120.00"), calculator.shippingFee(new BigDecimal("0.00"))),
            () -> assertEquals(new BigDecimal("120.00"), calculator.shippingFee(new BigDecimal("1499.99"))),
            () -> assertEquals(new BigDecimal("0.00"), calculator.shippingFee(new BigDecimal("1500.01"))),
            () -> assertEquals(new BigDecimal("0.00"), calculator.shippingFee(new BigDecimal("3500.00")))
        );
    }

    @Test
    @DisplayName("BL-50/BL-60: від'ємна або null сума → IllegalArgumentException")
    void negativeOrNullAmountsThrowException() {
        assertAll("Перевірка некоректних сум",
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.volumeDiscountPercent(new BigDecimal("-0.01"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.volumeDiscount(new BigDecimal("-10.00"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.shippingFee(new BigDecimal("-1.00"))),
            () -> assertThrows(IllegalArgumentException.class,
                () -> calculator.shippingFee(null))
        );
    }
}
