# Звіти про дефекти модуля `shopline` v1 (Спринт 4)

Оформлено: Інженер з тестування (Сапронов А.) · Рецензент: Скрам-майстер (Новосьолова О.).

---

## BUG-017 · `Cart.addItem`: приймає кількість 100 замість максимально допустимих 99 (`BL-10`)
* **Severity / Priority:** Major / P2
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=CartTest#quantityAboveMaxThrows`
* **Description:** За вимогою `BL-10` максимальна кількість одиниць товару в одному рядку кошика становить `99`, при спробі додати `100` одиниць метод має кидати `IllegalArgumentException`. Фіксується тестом `CartTest#quantityAboveMaxThrows`.
* **Steps to reproduce:** Викликати `new Cart().addItem("HAM-010", "Молоток слюсарний", new BigDecimal("350.00"), 100)`.
* **Actual result:** Позиція з кількістю `100` додається до кошика без винятку (`MAX_QTY = 100`).
* **Expected result:** Кидається `IllegalArgumentException`, вміст кошика не змінюється.

## BUG-018 · `Cart.addItem`: повторне додавання того самого SKU перезаписує кількість замість сумування (`BL-20`)
* **Severity / Priority:** Critical / P1
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=CartTest#addingSameSkuSumsQuantities`
* **Description:** За вимогою `BL-20` повторне додавання товару з тим самим артикулом має збільшувати кількість наявного рядка на `qty`. Фіксується тестом `CartTest#addingSameSkuSumsQuantities`.
* **Steps to reproduce:** Викликати `cart.addItem("HAM-010", "Молоток", new BigDecimal("350.00"), 2)`, а потім `cart.addItem("HAM-010", "Молоток", new BigDecimal("350.00"), 3)`.
* **Actual result:** У кошику залишається кількість `3` (`items.put` перезаписує об'єкт `CartItem`).
* **Expected result:** Кількість у рядку `"HAM-010"` дорівнює `5`, `subtotal()` становить `1750.00`.

## BUG-019 · `DiscountCalculator.volumeDiscountPercent`: для суми 5000.00 грн нараховується 5 % замість 10 % (`BL-50`)
* **Severity / Priority:** Major / P2
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=DiscountCalculatorTest#volumeDiscountPercentBoundaries`
* **Description:** За вимогою `BL-50` знижка `10 %` діє від `5000` грн включно. У коді використано строге порівняння `subtotal.compareTo(TIER_10) > 0`. Фіксується тестом `DiscountCalculatorTest#volumeDiscountPercentBoundaries`.
* **Steps to reproduce:** Викликати `new DiscountCalculator().volumeDiscountPercent(new BigDecimal("5000.00"))`.
* **Actual result:** Повертається `5`.
* **Expected result:** Повертається `10`.

## BUG-020 · `DiscountCalculator.volumeDiscount`: округлення суми знижки виконується вниз (`DOWN`) замість `HALF_UP` (`BL-50`)
* **Severity / Priority:** Minor / P3
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=DiscountCalculatorTest#volumeDiscountRoundsHalfUp`
* **Description:** За вимогою `BL-50` сума знижки має округлюватися до копійок за правилом `RoundingMode.HALF_UP`. Фіксується тестом `DiscountCalculatorTest#volumeDiscountRoundsHalfUp`.
* **Steps to reproduce:** Викликати `new DiscountCalculator().volumeDiscount(new BigDecimal("2333.33"))` (`5 % = 116.6665`).
* **Actual result:** Повертається `116.66` (`RoundingMode.DOWN`).
* **Expected result:** Повертається `116.67` (`RoundingMode.HALF_UP`).

## BUG-021 · `PromoCodeValidator.validate`: промокод відхиляється у день закінчення дії (`BL-70`)
* **Severity / Priority:** Major / P2
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=PromoCodeValidatorTest#promoCodeValidOnExpirationDate`
* **Description:** За вимогою `BL-70` дата закінчення дії `expiresOn` діє включно (`today <= expiresOn`). У коді умова `!today.isBefore(promo.expiresOn())` відхиляє промокод при `today.equals(expiresOn)`. Фіксується тестом `PromoCodeValidatorTest#promoCodeValidOnExpirationDate`.
* **Steps to reproduce:** Передати у `validate` промокод з `expiresOn = 2026-12-05` та `today = 2026-12-05`.
* **Actual result:** `ValidationResult(valid=false, reason="Термін дії промокоду минув")`.
* **Expected result:** `ValidationResult(valid=true, reason="")`.

## BUG-022 · `PromoCodeValidator.validate`: повторно використаний одноразовий промокод визнається придатним (`BL-70`, `BL-80`)
* **Severity / Priority:** Critical / P1
* **Environment:** `shopline-module` 1.0.0 (`v1`), JDK 17, запуск `mvn test -Dtest=PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected`
* **Description:** За вимогами `BL-70` та `BL-80` одноразовий промокод (`singleUse = true`), який уже використано (`used = true`), має відхилятися. У методі `validate` перевірка `promo.singleUse() && promo.used()` відсутня. Фіксується тестом `PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected`.
* **Steps to reproduce:** Передати у `validate` об'єкт `new PromoCode("ONCE2026", Type.FIXED, new BigDecimal("150.00"), LocalDate.of(2026, 12, 15), true, true)`.
* **Actual result:** `ValidationResult(valid=true, reason="")`.
* **Expected result:** `ValidationResult(valid=false, reason=...)`.
