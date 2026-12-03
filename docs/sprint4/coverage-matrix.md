# Матриця покриття автотестами (Спринт 4)

## 1. Юніт-тести бізнес-логіки модуля (`BL-10` … `BL-80`)

| Вимога SRS | Правило перевірки | Клас і тест-метод | Автор | Рецензент | Статус на `v1` |
|---|---|---|---|---|---|
| `BL-10`, `BL-40` | Додавання валідних позицій, обчислення `subtotal` (HALF_UP) і `itemCount` | `CartTest#addValidItemsUpdatesSubtotalAndCount` | Сапронов А. | Гаєвський А. | Passed |
| `BL-10` | Порожній SKU, ціна `<= 0`, кількість `<= 0` → `IllegalArgumentException` | `CartTest#invalidInputsThrowAndKeepCartUnchanged` | Сапронов А. | Гаєвський А. | Passed |
| `BL-10` | Межа кількості: `qty = 100` (> 99) → `IllegalArgumentException` | `CartTest#quantityAboveMaxThrows` | Сапронов А. | Гаєвський А. | **Failed (`BUG-017`)** |
| `BL-20` | Повторне додавання SKU сумує кількість в одному рядку | `CartTest#addingSameSkuSumsQuantities` | Сапронов А. | Гаєвський А. | **Failed (`BUG-018`)** |
| `BL-40` | `changeQty` оновлює кількість наявного рядка та підсумок | `CartTest#changeQtyUpdatesLineAndSubtotal` | Сапронов А. | Гаєвський А. | Passed |
| `BL-40` | `removeItem` видаляє рядок; порожній кошик повертає `0.00` і `0` | `CartTest#removeItemDeletesRowAndEmptyCartReturnsZero` | Сапронов А. | Гаєвський А. | Passed |
| `BL-40` | Відсутній SKU у `removeItem` / `changeQty` / `qtyOf` → `NoSuchElementException` | `CartTest#missingSkuOperationsThrowNoSuchElement` | Сапронов А. | Гаєвський А. | Passed |
| `BL-50` | Пороги знижки за обсяг: `0`, `1999.99`, `2000.00`, `4999.99`, `5000.00`, `9999.99`, `10000.00` | `DiscountCalculatorTest#volumeDiscountPercentBoundaries` | Гаєвський А. | Сапронов А. | **Failed (`BUG-019`)** |
| `BL-50` | Сума `< 2000` грн → знижка `0.00` | `DiscountCalculatorTest#noDiscountBelowTwoThousand` | Гаєвський А. | Сапронов А. | Passed |
| `BL-50` | Округлення суми знижки до копійок за правилом `HALF_UP` | `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | Гаєвський А. | Сапронов А. | **Failed (`BUG-020`)** |
| `BL-50` | Застосовується лише найвищий рівень знижки (`15 %` для `10000.00`) | `DiscountCalculatorTest#onlyHighestDiscountTierApplies` | Гаєвський А. | Сапронов А. | Passed |
| `BL-60` | Межа безкоштовної доставки `1500.00` грн (`1499.99` → `120.00`, `1500.00` → `0.00`) | `DiscountCalculatorTest#shippingFeeAtFreeShippingThreshold` | Гаєвський А. | Сапронов А. | Passed |
| `BL-60` | Нульова сума після знижки → доставка `120.00` грн | `DiscountCalculatorTest#zeroSubtotalAfterDiscountRequiresPaidShipping` | Гаєвський А. | Сапронов А. | Passed |
| `BL-50`, `BL-60` | Від'ємні та `null` суми → `IllegalArgumentException` | `DiscountCalculatorTest#negativeAmountsThrowIllegalArgument` | Гаєвський А. | Сапронов А. | Passed |
| `BL-70` | Невалідний формат промокоду (довжина `< 6` або `> 10`, малі літери, спецсимволи) | `PromoCodeValidatorTest#invalidCodeFormatsAreRejected` | Пінчук К. | Новосьолова О. | Passed |
| `BL-70` | Промокод придатний до дати закінчення (`today < expiresOn`) | `PromoCodeValidatorTest#promoCodeValidBeforeExpirationDate` | Пінчук К. | Новосьолова О. | Passed |
| `BL-70` | Промокод придатний у день закінчення включно (`today == expiresOn`) | `PromoCodeValidatorTest#promoCodeValidOnExpirationDate` | Пінчук К. | Новосьолова О. | **Failed (`BUG-021`)** |
| `BL-70` | Прострочений промокод (`today > expiresOn`) відхиляється | `PromoCodeValidatorTest#expiredPromoCodeIsRejected` | Пінчук К. | Новосьолова О. | Passed |
| `BL-70`, `BL-80` | Повторно використаний одноразовий промокод відхиляється | `PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected` | Новосьолова О. | Пінчук К. | **Failed (`BUG-022`)** |
| `BL-70` | Межі значення знижки для `PERCENT` (`1..50`) і `FIXED` (`0 < x <= subtotal`) | `PromoCodeValidatorTest#percentAndFixedBoundaryValues` | Новосьолова О. | Пінчук К. | Passed |
| `BL-80` | Розрахунок суми знижки (`HALF_UP`) та виняток для непридатного коду | `PromoCodeValidatorTest#applyCalculatesDiscountAndThrowsForInvalidCode` | Новосьолова О. | Пінчук К. | Passed |

## 2. UI-сценарії Selenium WebDriver (`@Tag("ui")`)

| Тест-кейс Спринта 3 | Вимога SRS | Клас і тест-метод | Автор | Рецензент | Статус |
|---|---|---|---|---|---|
| `TC-001` | `F-20` | `LoginTest#validCustomerLoginOpensAccount` | Сапронов А. | Новосьолова О. | Passed |
| `TC-002` | `F-20` | `LoginTest#invalidPasswordShowsErrorMessage` | Сапронов А. | Новосьолова О. | Passed |
| `TC-036` | `GUI-50` | `LoginTest#emptyLoginFormShowsValidationErrors` | Сапронов А. | Новосьолова О. | Passed |
| `TC-010` | `F-60` | `CatalogSearchTest#searchWithNoMatchesShowsEmptyMessage` | Сапронов А. | Новосьолова О. | Passed |
| `TC-011` | `F-60` | `CatalogSearchTest#clearSearchButtonRestoresFullCatalog` | Сапронов А. | Новосьолова О. | Passed |
| `TC-022` | `F-90` | `CartUiTest#addProductTwiceSumsQuantityInCart` | Сапронов А. | Новосьолова О. | Passed |
| `TC-023` | `F-100`, `GUI-70` | `CartUiTest#removeAllItemsShowsEmptyCartMessage` | Сапронов А. | Новосьолова О. | Passed |
