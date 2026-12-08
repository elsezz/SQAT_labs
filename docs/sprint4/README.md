# Розділ «Автоматизація» досьє продукту — Спринт 4

**Продукт:** П1 «ШопЛайн» (`https://practicesoftwaretesting.com`) · **Модуль бізнес-логіки:** `v1` (`1.0.0`) · **Команда:** С (4 особи)

## 1. Виконання нормативів спринта 4 («План — Факт»)

| Показник | Норматив команди (4 особи) | Факт | Статус |
|---|---|---|---|
| Юніт-тести JUnit 5 (методи / запуски) | ≥ 16 методів | **50 методів** (76 запусків) | Виконано |
| Мінімум юніт-тестів на одного учасника | ≥ 3 методи на особу | Від **6 до 24** методів | Виконано |
| WebDriver UI-сценарії (`@Tag("ui")`) | ≥ 6 сценаріїв (за кейсами С3) | **7 сценаріїв** (7 запусків) | Виконано |
| Сценарії Selenium IDE | 1–2 сценарії | **2 сценарії** (`TC-002`, `TC-010`) | Виконано |
| Звіти про дефекти модуля (мітка `module`) | ≥ 4 дефекти | **7 дефектів** (`BUG-017`…`BUG-023`) | Виконано |
| Протокол відтворення Аудитора-опонента | Не вимагається (для складу 4) | — | N/A |

### Розподіл юніт-тестів за учасниками та класами

| Учасник команди | Роль | Класи тестів | Методи | Запуски |
|---|---|---|---|---|
| Гаєвський Артем | Тест-аналітик (ТА) | `CartTest` (7), `DiscountCalculatorTest` (7), `PromoCodeValidatorTest` (10) | **24** | 34 |
| Пінчук Катерина | Керівник тестування (КТ) | `CartBoundaryTest` (10) | **10** | 12 |
| Сапронов Анатолій | Інженер з тестування (SDET) | `PromoCodeBoundaryTest` (10) | **10** | 12 |
| Новосьолова Олександра | Скрам-майстер (СМ) / рецензент | `DiscountBoundaryTest` (6) | **6** | 18 |
| **Разом (юніт-тести)** | — | **6 класів** | **50** | **76** |

## 2. Навігація за артефактами автоматизації

- **Матриця покриття вимог (`BL-10`…`BL-80` та UI-кейси С3):** [`coverage-matrix.md`](coverage-matrix.md)
- **Специфікація WebDriver UI-сценаріїв:** [`ui-scenarios.md`](ui-scenarios.md)
- **Протокол запусків Maven Surefire:** [`surefire-summary.md`](surefire-summary.md)
- **Протокол code review автотестів:** [`code-review.md`](code-review.md)
- **Таблиця розподілу задач:** [`task-board.md`](task-board.md)
- **Проєкт Selenium IDE та експорт:** `../../selenium-ide/shopline.side`, `../../selenium-ide/export/`

## 3. Зведений підсумок прогону тестів (`surefire-summary.md`)

- **`mvn clean test` (юніт-тести за замовчуванням):** `Tests run: 76, Failures: 12, Errors: 0, Skipped: 0` (64 passed, 12 failed).
- **`mvn test -DexcludedGroups=none` (разом із WebDriver UI):** `Tests run: 83, Failures: 12, Errors: 0, Skipped: 0` (71 passed, 12 failed; усі 7 UI-тестів проходять успішно).

## 4. Перелік виявлених дефектів модуля `v1`

| ID дефекту | Issue | Вимога SRS | Тест-метод, що фіксує дефект | Severity | Короткий опис невідповідності |
|---|---|---|---|---|---|
| **BUG-017** | `#17` | BL-10, BL-40 | `CartTest#addItemQuantityAboveMaxThrows`, `#changeQtyAboveMaxThrows` | Major | `Cart.MAX_QTY = 100` замість `99`: кількість `100` приймається без винятку |
| **BUG-018** | `#18` | BL-20 | `CartTest#reAddingSameSkuSumsQuantity`, `#reAddingSameSkuUpToMax99SumsQuantity`, `#reAddingSameSkuAboveMax99ThrowsAndKeepsOriginalQty` | Major | Повторний `addItem` того самого SKU перезаписує кількість замість сумування та не перевіряє межу `99` |
| **BUG-019** | `#19` | BL-50 | `DiscountCalculatorTest#discountPercentAtBoundaries` | Major | Для межі `5000.00` грн повертається `5%` замість `10%` (умова `>` замість `>=`) |
| **BUG-020** | `#20` | BL-50 | `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | Minor | Сума знижки округлюється вниз (`RoundingMode.DOWN`) замість математичного `HALF_UP` |
| **BUG-021** | `#21` | BL-70 | `PromoCodeValidatorTest#validPromoCodeOnExpirationDayIsAccepted` | Major | Промокод у день закінчення дії (`expiresOn == today`) помилково відхиляється |
| **BUG-022** | `#22` | BL-70, BL-80 | `PromoCodeValidatorTest#alreadyUsedSingleUsePromoCodeIsRejected` | Major | Повторне застосування одноразового промокоду (`singleUse=true, used=true`) не блокується |
| **BUG-023** | `#23` | BL-70 | `PromoCodeBoundaryTest#validateNullPromoThrowsIllegalArgument`, `#validateNullTodayThrowsIllegalArgument`, `#validateNullSubtotalThrowsIllegalArgument` | Minor | `PromoCodeValidator.validate` при `null`-аргументах кидає `NullPointerException` замість `IllegalArgumentException` |

## 5. Висновок про стан модуля `v1` та рекомендація щодо релізу

Модуль бізнес-логіки `shopline-module` версії `v1` (`1.0.0`) **не готовий до випуску в промислову експлуатацію** без виправлення виявлених дефектів. Критичними блокерами релізу є некоректне об'єднання позицій у кошику (`BUG-018`), перевищення максимальної кількості `99` (`BUG-017`), хибний розрахунок знижки на порозі `5000.00` грн (`BUG-019`), відхилення чинних промокодів у день завершення (`BUG-021`) та відсутність контролю повторного використання одноразових кодів (`BUG-022`). Після виправлення дефектів `BUG-017`…`BUG-023` у версії `v2` необхідно виконати повний регресійний прогін усіх 76 юніт-запусків до досягнення результату `Failures: 0`.
