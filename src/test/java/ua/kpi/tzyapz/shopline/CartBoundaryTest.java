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
        assertEquals(0, cart.itemCount());
    }

    @Test
    @DisplayName("BL-10: нульова/від'ємна ціна або порожній SKU → IllegalArgumentException")
    void rejectsInvalidPriceOrBlankSku() {
        assertAll("Некоректні параметри позиції",
            () -> assertThrows(IllegalArgumentException.class,
                    () -> cart.addItem("HAM-010", "Молоток", BigDecimal.ZERO, 1)),
            () -> assertThrows(IllegalArgumentException.class,
                    () -> cart.addItem("HAM-010", "Молоток", new BigDecimal("-15.00"), 1)),
            () -> assertThrows(IllegalArgumentException.class,
                    () -> cart.addItem("   ", "Молоток", new BigDecimal("100.00"), 1))
        );
    }

    @Test
    @DisplayName("BL-10/BL-40: округлення ціни HALF_UP до копійок та розрахунок subtotal")
    void roundsUnitPriceHalfUpAndCalculatesSubtotal() {
        cart.addItem("SAW-010", "Ножівка по дереву", new BigDecimal("199.995"), 2);
        cart.addItem("LVL-020", "Рівень будівельний", new BigDecimal("150.25"), 1);

        assertAll("Підсумок і кількість після округлення",
            () -> assertEquals(new BigDecimal("550.25"), cart.subtotal()),
            () -> assertEquals(3, cart.itemCount())
        );
    }

    @Test
    @DisplayName("BL-40: зміна кількості, видалення позиції та NoSuchElementException для відсутнього SKU")
    void removeAndChangeQtyUpdateStateAndThrowWhenMissing() {
        cart.addItem("DRL-005", "Дриль ударний", new BigDecimal("1200.00"), 2);
        cart.changeQty("DRL-005", 5);
        assertEquals(5, cart.qtyOf("DRL-005"));
        assertEquals(new BigDecimal("6000.00"), cart.subtotal());

        cart.removeItem("DRL-005");
        assertEquals(0, cart.itemCount());
        assertEquals(new BigDecimal("0.00"), cart.subtotal());

        assertAll("Операції над відсутнім артикулом",
            () -> assertThrows(NoSuchElementException.class, () -> cart.removeItem("DRL-005")),
            () -> assertThrows(NoSuchElementException.class, () -> cart.changeQty("UNKNOWN-SKU", 1))
        );
    }
}
