# Матриця покриття вимог тестами — Спринт 4

Продукт: «ШопЛайн» · Команда: С · Еталон вимог: `docs/sprint2/SRS-1.1.md` (розд. 5 `BL-10`…`BL-80`)

## 1. Покриття вимог бізнес-логіки юніт-тестами (50 методів JUnit 5)

| № | Вимога SRS | Правило / клас еквівалентності | Клас та метод тесту | Автор | Рецензент | Статус на v1 | Дефект |
|---|---|---|---|---|---|---|---|
| 1 | BL-10 | Валідне додавання товару в кошик | `CartTest#addItemValidStoresLineAndSubtotal` | Гаєвський А. | Пінчук К. | passed | — |
| 2 | BL-10 | Верхня межа кількості `qty = 99` | `CartTest#addItemAtUpperBoundary99Succeeds` | Гаєвський А. | Пінчук К. | passed | — |
| 3 | BL-10 | Перевищення межі `qty = 100` у `addItem` | `CartTest#addItemQuantityAboveMaxThrows` | Гаєвський А. | Пінчук К. | **failed** | BUG-017 |
| 4 | BL-10 | Недопустима кількість `qty ∈ {-5, -1, 0}` | `CartBoundaryTest#rejectsNonPositiveQuantity` | Пінчук К. | Сапронов А. | passed | — |
| 5 | BL-10 | Нульова ціна товару `unitPrice = 0` | `CartBoundaryTest#rejectsZeroPriceThrows` | Пінчук К. | Сапронов А. | passed | — |
| 6 | BL-10 | Від'ємна ціна товару `unitPrice < 0` | `CartBoundaryTest#rejectsNegativePriceThrows` | Пінчук К. | Сапронов А. | passed | — |
| 7 | BL-10 | Порожній артикул `sku = "   "` | `CartBoundaryTest#rejectsBlankSkuThrows` | Пінчук К. | Сапронов А. | passed | — |
| 8 | BL-10, BL-40 | Округлення ціни `HALF_UP` до копійок | `CartBoundaryTest#roundsUnitPriceHalfUpAndCalculatesSubtotal` | Пінчук К. | Сапронов А. | passed | — |
| 9 | BL-20 | Повторне додавання SKU сумує кількість (`2 + 3 = 5`) | `CartTest#reAddingSameSkuSumsQuantity` | Гаєвський А. | Пінчук К. | **failed** | BUG-018 |
| 10 | BL-20 | Верхня межа `99` при повторному додаванні (`50 + 49 = 99`) | `CartTest#reAddingSameSkuUpToMax99SumsQuantity` | Гаєвський А. | Пінчук К. | **failed** | BUG-018 |
| 11 | BL-20 | Перевищення межі `99` при повторному додаванні (`50 + 50 = 100`) | `CartTest#reAddingSameSkuAboveMax99ThrowsAndKeepsOriginalQty` | Гаєвський А. | Пінчук К. | **failed** | BUG-018 |
| 12 | BL-40 | Перевищення межі `qty = 100` у `changeQty` | `CartTest#changeQtyAboveMaxThrows` | Гаєвський А. | Пінчук К. | **failed** | BUG-017 |
| 13 | BL-40 | Нижня межа `changeQty = 1` | `CartBoundaryTest#changeQtyAtLowerBoundaryOneSucceeds` | Пінчук К. | Сапронов А. | passed | — |
| 14 | BL-40 | Нижче межі `changeQty = 0` → `IllegalArgumentException` | `CartBoundaryTest#changeQtyBelowLowerBoundaryZeroThrows` | Пінчук К. | Сапронов А. | passed | — |
| 15 | BL-40 | Видалення наявного рядка обнуляє кошик | `CartBoundaryTest#removeItemDeletesRowAndResetsSubtotal` | Пінчук К. | Сапронов А. | passed | — |
| 16 | BL-40 | `removeItem` для відсутнього SKU → `NoSuchElementException` | `CartBoundaryTest#removeMissingItemThrowsNoSuchElement` | Пінчук К. | Сапронов А. | passed | — |
| 17 | BL-40 | `changeQty` для відсутнього SKU → `NoSuchElementException` | `CartBoundaryTest#changeQtyMissingItemThrowsNoSuchElement` | Пінчук К. | Сапронов А. | passed | — |
| 18 | BL-50 | Пороги знижки `1999.99 / 2000.00 / 4999.99 / 5000.00 / 9999.99 / 10000.00` | `DiscountCalculatorTest#discountPercentAtBoundaries` | Гаєвський А. | Новосьолова О. | **failed** (на `5000.00`) | BUG-019 |
| 19 | BL-50 | Округлення суми знижки до копійок `HALF_UP` | `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | Гаєвський А. | Новосьолова О. | **failed** | BUG-020 |
| 20 | BL-50 | Максимальний рівень знижки `15%` при `10000.00` | `DiscountCalculatorTest#volumeDiscountAtHighestTier` | Гаєвський А. | Новосьолова О. | passed | — |
| 21 | BL-50 | Діапазони рівнів `0%, 5%, 10%, 15%` | `DiscountBoundaryTest#volumeDiscountPercentAcrossTiers` | Новосьолова О. | Пінчук К. | passed | — |
| 22 | BL-50 | Нульова знижка для сум до `2000.00` грн | `DiscountBoundaryTest#zeroVolumeDiscountBelowMinimumThreshold` | Новосьолова О. | Пінчук К. | passed | — |
| 23 | BL-50 | Від'ємна сума у `volumeDiscountPercent` | `DiscountCalculatorTest#volumeDiscountPercentNegativeThrows` | Гаєвський А. | Новосьолова О. | passed | — |
| 24 | BL-50 | Від'ємна сума у `volumeDiscount` | `DiscountCalculatorTest#volumeDiscountNegativeThrows` | Гаєвський А. | Новосьолова О. | passed | — |
| 25 | BL-50 | `null` у `volumeDiscountPercent` | `DiscountBoundaryTest#volumeDiscountPercentNullThrows` | Новосьолова О. | Пінчук К. | passed | — |
| 26 | BL-50 | `null` у `volumeDiscount` | `DiscountBoundaryTest#volumeDiscountNullThrows` | Новосьолова О. | Пінчук К. | passed | — |
| 27 | BL-60 | Межі безкоштовної доставки `1499.99 / 1500.00 / 1500.01` | `DiscountCalculatorTest#shippingFeeAtBoundaries` | Гаєвський А. | Новосьолова О. | passed | — |
| 28 | BL-60 | Доставка у діапазонах `0.00…3500.00` | `DiscountBoundaryTest#shippingFeeBelowAndAboveFreeThreshold` | Новосьолова О. | Пінчук К. | passed | — |
| 29 | BL-60 | Від'ємна сума у `shippingFee` | `DiscountCalculatorTest#shippingFeeNegativeThrows` | Гаєвський А. | Новосьолова О. | passed | — |
| 30 | BL-60 | `null` у `shippingFee` | `DiscountBoundaryTest#shippingFeeNullThrows` | Новосьолова О. | Пінчук К. | passed | — |
| 31 | BL-70 | Промокод у день закінчення дії (`expiresOn == today`) | `PromoCodeValidatorTest#validPromoCodeOnExpirationDayIsAccepted` | Гаєвський А. | Сапронов А. | **failed** | BUG-021 |
| 32 | BL-70, BL-80 | Повторне використання одноразового коду | `PromoCodeValidatorTest#alreadyUsedSingleUsePromoCodeIsRejected` | Гаєвський А. | Сапронов А. | **failed** | BUG-022 |
| 33 | BL-70 | Межі відсоткової знижки `0, 1, 50, 51` | `PromoCodeValidatorTest#percentBoundaryValues` | Гаєвський А. | Сапронов А. | passed | — |
| 34 | BL-70 | Нижня межа фіксованого коду `0.01` грн | `PromoCodeValidatorTest#fixedAtLowerBoundaryOneCentIsValid` | Гаєвський А. | Сапронов А. | passed | — |
| 35 | BL-70 | Нульовий фіксований код `0.00` грн відхиляється | `PromoCodeValidatorTest#fixedAtZeroIsRejected` | Гаєвський А. | Сапронов А. | passed | — |
| 36 | BL-70 | Верхня межа фіксованого коду `value == subtotal` | `PromoCodeValidatorTest#fixedEqualToSubtotalIsValid` | Гаєвський А. | Сапронов А. | passed | — |
| 37 | BL-70 | Перевищення суми `value > subtotal` відхиляється | `PromoCodeValidatorTest#fixedAboveSubtotalIsRejected` | Гаєвський А. | Сапронов А. | passed | — |
| 38 | BL-70 | Мінімальна довжина коду 6 символів + порожня причина | `PromoCodeBoundaryTest#validPercentPromoCodePassesValidationWithEmptyReason` | Сапронов А. | Новосьолова О. | passed | — |
| 39 | BL-70 | Максимальна довжина коду 10 символів + порожня причина | `PromoCodeBoundaryTest#validFixedPromoCodePassesValidationWithEmptyReason` | Сапронов А. | Новосьолова О. | passed | — |
| 40 | BL-70 | Некоректна довжина коду (`5`, `11`, `0` символів) + причина відмови | `PromoCodeBoundaryTest#rejectsInvalidPromoCodeLengths` | Сапронов А. | Новосьолова О. | passed | — |
| 41 | BL-70 | Прострочена дата `today - 1 день` + причина відмови | `PromoCodeBoundaryTest#rejectsExpiredPromoCodeWithReason` | Сапронов А. | Новосьолова О. | passed | — |
| 42 | BL-70 | Відсоток нижче межі `0%` + причина відмови | `PromoCodeBoundaryTest#rejectsPercentBelowMinWithReason` | Сапронов А. | Новосьолова О. | passed | — |
| 43 | BL-70 | Відсоток вище межі `51%` + причина відмови | `PromoCodeBoundaryTest#rejectsPercentAboveMaxWithReason` | Сапронов А. | Новосьолова О. | passed | — |
| 44 | BL-70 | Фіксована знижка вище підсумку + причина відмови | `PromoCodeBoundaryTest#rejectsFixedAboveSubtotalWithReason` | Сапронов А. | Новосьолова О. | passed | — |
| 45 | BL-70 | Аргумент `promo = null` у `validate` → `IllegalArgumentException` | `PromoCodeBoundaryTest#validateNullPromoThrowsIllegalArgument` | Сапронов А. | Новосьолова О. | **failed** | BUG-023 |
| 46 | BL-70 | Аргумент `today = null` у `validate` → `IllegalArgumentException` | `PromoCodeBoundaryTest#validateNullTodayThrowsIllegalArgument` | Сапронов А. | Новосьолова О. | **failed** | BUG-023 |
| 47 | BL-70 | Аргумент `subtotal = null` у `validate` → `IllegalArgumentException` | `PromoCodeBoundaryTest#validateNullSubtotalThrowsIllegalArgument` | Сапронов А. | Новосьолова О. | **failed** | BUG-023 |
| 48 | BL-80 | Розрахунок відсоткової знижки з округленням `HALF_UP` | `PromoCodeValidatorTest#applyPercentRoundsHalfUp` | Гаєвський А. | Сапронов А. | passed | — |
| 49 | BL-80 | Розрахунок фіксованої знижки у `apply` | `PromoCodeValidatorTest#applyFixedReturnsExactAmount` | Гаєвський А. | Сапронов А. | passed | — |
| 50 | BL-80 | Виняток `IllegalArgumentException` при застосуванні невалідного коду | `PromoCodeValidatorTest#applyInvalidCodeThrowsWithReason` | Гаєвський А. | Сапронов А. | passed | — |

## 2. Покриття сценаріїв інтерфейсу WebDriver-тестами (7 методів `@Tag("ui")`)

| № | Тест-кейс С3 | Вимога SRS | Клас та метод тесту | Автор | Рецензент | Статус |
|---|---|---|---|---|---|---|
| 1 | TC-001 | F-20 | `LoginTest#validCustomerLoginOpensAccountAndSignsOut` | Сапронов А. | Новосьолова О. | passed |
| 2 | TC-002 | F-20 | `LoginTest#invalidPasswordShowsErrorMessage` | Сапронов А. | Новосьолова О. | passed |
| 3 | TC-036 | GUI-50 | `LoginTest#emptyLoginFormShowsFieldErrors` | Сапронов А. | Новосьолова О. | passed |
| 4 | TC-010 | F-60 | `CatalogSearchTest#searchWithNoMatchesShowsEmptyMessage` | Сапронов А. | Новосьолова О. | passed |
| 5 | TC-011 | F-60 | `CatalogSearchTest#clearSearchRestoresFullCatalog` | Сапронов А. | Новосьолова О. | passed |
| 6 | TC-022 | F-90 | `CartUiTest#addAndReAddProductUpdatesQuantityAndTotal` | Сапронов А. | Пінчук К. | passed |
| 7 | TC-023 | F-100, GUI-70 | `CartUiTest#cartTableRecalculatesAndDeletesItems` | Сапронов А. | Пінчук К. | passed |
