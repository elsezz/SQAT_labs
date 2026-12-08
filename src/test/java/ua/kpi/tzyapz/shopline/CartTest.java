package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Юніт-тести базових операцій кошика (BL-10, BL-20, BL-40).
 * Автор: Гаєвський Артем (ТА).
 */
@Tag("unit")
@DisplayName("Cart — додавання позицій та об'єднання однакових SKU")
class CartTest {

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    @Test
    @DisplayName("BL-10/BL-40: додавання валідного товару зберігає позицію та обчислює subtotal")
    void addItemValidStoresLineAndSubtotal() {
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 2);
        assertEquals(new BigDecimal("700.00"), cart.subtotal());
        assertEquals(2, cart.itemCount());
    }

    @Test
    @DisplayName("BL-10: верхня межа кількості 99 при додаванні приймається")
    void addItemAtUpperBoundary99Succeeds() {
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("10.00"), 99);
        assertEquals(99, cart.qtyOf("HAM-010"));
    }

    @Test
    @DisplayName("BL-10 [BUG-017]: додавання кількості 100 (>99) кидає IllegalArgumentException")
    void addItemQuantityAboveMaxThrows() {
        // Фіксує дефект BUG-017: у v1 Cart.MAX_QTY = 100 замість 99
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("10.00"), 100));
    }

    @Test
    @DisplayName("BL-40 [BUG-017]: changeQty зі значенням 100 (>99) кидає IllegalArgumentException")
    void changeQtyAboveMaxThrows() {
        // Фіксує дефект BUG-017: у v1 Cart.MAX_QTY = 100 замість 99
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("10.00"), 1);
        assertThrows(IllegalArgumentException.class, () -> cart.changeQty("HAM-010", 100));
    }

    @Test
    @DisplayName("BL-20 [BUG-018]: повторне додавання того самого SKU сумує кількість (2 + 3 = 5)")
    void reAddingSameSkuSumsQuantity() {
        // Фіксує дефект BUG-018: у v1 повторний addItem перезаписує рядок замість додавання кількості
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 2);
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 3);
        assertEquals(5, cart.qtyOf("HAM-010"));
    }

    @Test
    @DisplayName("BL-20 [BUG-018]: повторне додавання того самого SKU до межі 99 (50 + 49 = 99) дозволено")
    void reAddingSameSkuUpToMax99SumsQuantity() {
        // Фіксує дефект BUG-018: перевірка верхньої межі 99 при сумуванні кількості
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 50);
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 49);
        assertEquals(99, cart.qtyOf("HAM-010"));
    }

    @Test
    @DisplayName("BL-20 [BUG-018]: перевищення межі 99 при повторному додаванні (50 + 50 = 100) кидає виняток")
    void reAddingSameSkuAboveMax99ThrowsAndKeepsOriginalQty() {
        // Фіксує дефект BUG-018: у v1 перевірка сумарної кількості > 99 відсутня
        cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 50);
        assertThrows(IllegalArgumentException.class,
                () -> cart.addItem("HAM-010", "Молоток слюсарний", new BigDecimal("100.00"), 50));
        assertEquals(50, cart.qtyOf("HAM-010"));
    }
}
