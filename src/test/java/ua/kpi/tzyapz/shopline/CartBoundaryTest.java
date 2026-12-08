package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Додаткові граничні та негативні юніт-тести для Cart (BL-10, BL-40).
 * Автор: Пінчук Катерина (КТ).
 */
@Tag("unit")
@DisplayName("Cart — граничні значення та обробка винятків")
class CartBoundaryTest {

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    @ParameterizedTest(name = "BL-10: некоректна кількість qty={0} → IllegalArgumentException")
    @ValueSource(ints = {-5, -1, 0})
    void rejectsNonPositiveQuantity(int invalidQty) {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("250.00"), invalidQty));
    }

    @Test
    @DisplayName("BL-10: нульова ціна товару кидає IllegalArgumentException")
    void rejectsZeroPriceThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток", BigDecimal.ZERO, 1));
    }

    @Test
    @DisplayName("BL-10: від'ємна ціна товару кидає IllegalArgumentException")
    void rejectsNegativePriceThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток", new BigDecimal("-15.00"), 1));
    }

    @Test
    @DisplayName("BL-10: порожній артикул SKU кидає IllegalArgumentException")
    void rejectsBlankSkuThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("   ", "Молоток", new BigDecimal("100.00"), 1));
    }

    @Test
    @DisplayName("BL-10/BL-40: округлення ціни HALF_UP до копійок та розрахунок subtotal")
    void roundsUnitPriceHalfUpAndCalculatesSubtotal() {
        cart.addItem("SAW-010", "Ножівка по дереву", new BigDecimal("199.995"), 2);
        cart.addItem("LVL-020", "Рівень будівельний", new BigDecimal("150.25"), 1);
        assertEquals(new BigDecimal("550.25"), cart.subtotal());
    }

    @Test
    @DisplayName("BL-40: нижня межа changeQty = 1 приймається і оновлює кількість")
    void changeQtyAtLowerBoundaryOneSucceeds() {
        cart.addItem("DRL-005", "Дриль ударний", new BigDecimal("1200.00"), 4);
        cart.changeQty("DRL-005", 1);
        assertEquals(1, cart.qtyOf("DRL-005"));
    }

    @Test
    @DisplayName("BL-40: значення changeQty = 0 нижче межі кидає IllegalArgumentException")
    void changeQtyBelowLowerBoundaryZeroThrows() {
        cart.addItem("DRL-005", "Дриль ударний", new BigDecimal("1200.00"), 2);
        assertThrows(IllegalArgumentException.class, () -> cart.changeQty("DRL-005", 0));
    }

    @Test
    @DisplayName("BL-40: видалення наявної позиції обнуляє кількість та subtotal")
    void removeItemDeletesRowAndResetsSubtotal() {
        cart.addItem("DRL-005", "Дриль ударний", new BigDecimal("1200.00"), 2);
        cart.removeItem("DRL-005");
        assertEquals(0, cart.itemCount());
        assertEquals(new BigDecimal("0.00"), cart.subtotal());
    }

    @Test
    @DisplayName("BL-40: видалення відсутнього SKU кидає NoSuchElementException")
    void removeMissingItemThrowsNoSuchElement() {
        assertThrows(NoSuchElementException.class, () -> cart.removeItem("UNKNOWN-SKU"));
    }

    @Test
    @DisplayName("BL-40: зміна кількості для відсутнього SKU кидає NoSuchElementException")
    void changeQtyMissingItemThrowsNoSuchElement() {
        assertThrows(NoSuchElementException.class, () -> cart.changeQty("UNKNOWN-SKU", 1));
    }
}
