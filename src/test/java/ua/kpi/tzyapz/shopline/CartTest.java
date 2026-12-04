package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести модуля кошика Cart (правила BL-10, BL-20, BL-40).
 * Автор: Сапронов А. · Рецензент: Новосьолова О.
 */
@DisplayName("Cart — кошик покупця (BL-10, BL-20, BL-40)")
class CartTest {

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    @Test
    @DisplayName("BL-10/BL-40: додавання коректних товарів обчислює subtotal (HALF_UP) та itemCount")
    void addValidItemsUpdatesSubtotalAndCount() {
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 2);
        cart.addItem("PLR-020", "Плоскогубці", new BigDecimal("199.995"), 1);

        assertAll(
            () -> assertEquals(new BigDecimal("900.00"), cart.subtotal()),
            () -> assertEquals(3, cart.itemCount()),
            () -> assertEquals(2, cart.qtyOf("HAM-010"))
        );
    }

    @ParameterizedTest(name = "BL-10: невалідні параметри sku={0}, price={1}, qty={2} → IllegalArgumentException")
    @CsvSource({
        "'', 100.00, 1",
        "'   ', 100.00, 1",
        "HAM-010, 0.00, 1",
        "HAM-010, -10.00, 1",
        "HAM-010, 100.00, 0",
        "HAM-010, 100.00, -3"
    })
    void invalidInputsThrowAndKeepCartUnchanged(String sku, String price, int qty) {
        cart.addItem("BASE-01", "Базовий товар", new BigDecimal("50.00"), 1);

        assertThrows(IllegalArgumentException.class,
            () -> cart.addItem(sku, "Тестовий товар", new BigDecimal(price), qty));

        assertEquals(1, cart.itemCount());
        assertEquals(new BigDecimal("50.00"), cart.subtotal());
    }

    @Test
    @DisplayName("BL-10: кількість 100 перевищує максимум 99 в addItem і changeQty → IllegalArgumentException [BUG-017]")
    void quantityAboveMaxThrows() {
        // Фіксує дефект BUG-017: у коді MAX_QTY = 100 замість 99 за BL-10
        cart.addItem("SAW-030", "Ножівка", new BigDecimal("90.00"), 1);

        assertAll(
            () -> assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 100)),
            () -> assertThrows(IllegalArgumentException.class,
                () -> cart.changeQty("SAW-030", 100))
        );
    }

    @Test
    @DisplayName("BL-20: повторне додавання того самого SKU сумує кількість в одному рядку [BUG-018]")
    void addingSameSkuSumsQuantities() {
        // Фіксує дефект BUG-018: у коді повторний addItem перезаписує рядок замість додавання qty
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 2);
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 3);

        assertAll(
            () -> assertEquals(1, cart.items().size()),
            () -> assertEquals(5, cart.qtyOf("HAM-010")),
            () -> assertEquals(new BigDecimal("1750.00"), cart.subtotal())
        );
    }

    @Test
    @DisplayName("BL-10/BL-40: changeQty до верхньої межі 99 змінює кількість та перераховує підсумок")
    void changeQtyUpdatesLineAndSubtotal() {
        cart.addItem("PLR-020", "Плоскогубці", new BigDecimal("120.00"), 1);
        cart.changeQty("PLR-020", 99);

        assertAll(
            () -> assertEquals(99, cart.qtyOf("PLR-020")),
            () -> assertEquals(99, cart.itemCount()),
            () -> assertEquals(new BigDecimal("11880.00"), cart.subtotal())
        );
    }

    @Test
    @DisplayName("BL-40: removeItem видаляє рядок; порожній кошик повертає 0.00 і 0")
    void removeItemDeletesRowAndEmptyCartReturnsZero() {
        cart.addItem("PLR-020", "Плоскогубці", new BigDecimal("120.00"), 2);
        cart.removeItem("PLR-020");

        assertAll(
            () -> assertTrue(cart.items().isEmpty()),
            () -> assertEquals(0, cart.itemCount()),
            () -> assertEquals(new BigDecimal("0.00"), cart.subtotal())
        );
    }

    @Test
    @DisplayName("BL-40: операції з відсутнім SKU кидають NoSuchElementException")
    void missingSkuOperationsThrowNoSuchElement() {
        assertAll(
            () -> assertThrows(NoSuchElementException.class, () -> cart.removeItem("UNKNOWN")),
            () -> assertThrows(NoSuchElementException.class, () -> cart.changeQty("UNKNOWN", 2)),
            () -> assertThrows(NoSuchElementException.class, () -> cart.qtyOf("UNKNOWN"))
        );
    }
}
