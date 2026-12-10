# Реєстр верифікації дефектів та регресійних звітів — Спринт 5

**Продукт:** П1 «ШопЛайн» · **Команда:** С · **Дата регресійної верифікації:** 2026-12-08 (TC-028, TC-038 — 2026-12-10)

## 1. Верифікація дефектів модуля бізнес-логіки (`v1.0.0` → `v2.0.0`)

| Bug ID | Issue | Вимога SRS | Severity | Статус на `v1` | Результат перевірки на `v2.0.0` | Фінальний статус | Тест-підтвердження |
|---|---|---|---|---|---|---|---|
| **BUG-017** | `#17` | BL-10, BL-40 | Major | Open | Виправлено: `Cart.MAX_QTY` змінено на `99`, кількість `100` відхиляється | **Closed** | `CartTest#addItemQuantityAboveMaxThrows`, `#changeQtyAboveMaxThrows` |
| **BUG-018** | `#18` | BL-20 | Critical | Open | Виправлено: повторне додавання SKU сумує кількість та перевіряє межу `99` | **Closed** | `CartTest#reAddingSameSku*` |
| **BUG-019** | `#19` | BL-50 | Major | Open | Виправлено: для порогу `5000.00` грн нараховується `10%` знижки | **Closed** | `DiscountCalculatorTest#discountPercentAtBoundaries` |
| **BUG-020** | `#20` | BL-50 | Minor | Open | Не виправлено: округлення вниз (`116.66` замість `116.67` для `2333.33 * 5%`) | **Reopened** | `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` |
| **BUG-021** | `#21` | BL-70 | Major | Open | Не виправлено: промокод у день закінчення дії (`expiresOn == today`) відхиляється | **Reopened** | `PromoCodeValidatorTest#validPromoCodeOnExpirationDayIsAccepted` |
| **BUG-022** | `#22` | BL-70, BL-80 | Critical | Open | Виправлено: повторне застосування одноразового промокоду блокується | **Closed** | `PromoCodeValidatorTest#alreadyUsedSingleUsePromoCodeIsRejected` |
| **BUG-023** | `#23` | BL-70 | Minor | Open | Не виправлено: при `null`-аргументах `validate` викидає `NullPointerException` замість `IllegalArgumentException` | **Reopened** | `PromoCodeBoundaryTest#validateNull*ThrowsIllegalArgument` |
| **BUG-024** | `#24` | BL-60 | Major | — (новий у `v2`) | **Регресія `v2.0.0`:** для суми `1500.00` грн нараховується доставка `120.00` замість `0.00` | **Open (Regression)** | `DiscountCalculatorTest#shippingFeeAtBoundaries` |

## 2. Повний звіт про новий регресійний дефект `BUG-024` (Issue `#24`)

- **Заголовок:** `BUG-024: Регресія у v2.0.0 — DiscountCalculator.shippingFee нараховує доставку 120.00 грн для замовлення рівно на 1500.00 грн (BL-60)`
- **Severity:** Major · **Priority:** P2 · **Мітки:** `module`, `sprint:5`, `regression`, `severity:major`, `priority:P2`
- **Linked:** test case `DiscountCalculatorTest#shippingFeeAtBoundaries[2]` (рядок у `regression-log.xlsx`, аркуш «Журнал регресії»); requirement `BL-60`
- **Reporter:** Гаєвський А. · **Date:** 08.12.2026 · **Status:** New (regression) · **Issue:** https://github.com/elsezz/SQAT_labs/issues/24
- **Environment:** модуль `v2.0.0` (`artifactId shopline-module`, version `2.0.0`); JDK 17 (Temurin), Maven 3.9, JUnit Jupiter 5.10.2; команда `mvn clean test`
- **Вимога SRS:** `BL-60` (`SRS-1.1.md`: безкоштовна доставка `0.00` грн при сумі після знижок `>= 1500.00` грн)
- **Кроки відтворення:**
  1. Запустити `mvn test -Dtest=DiscountCalculatorTest` на версії модуля `v2.0.0`.
  2. Викликати `new DiscountCalculator().shippingFee(new BigDecimal("1500.00"))`.
- **Фактичний результат:** повертається `120.00`.
- **Очікуваний результат:** повертається `0.00`.
- **Результат того самого тесту на `v1.0.0`:** `DiscountCalculatorTest#shippingFeeAtBoundaries` — Passed (`shippingFee(1500.00)` = `0.00`); на `v2.0.0` — Failed. Звіти: `docs/sprint5/surefire-v1/`, `docs/sprint5/surefire-v2/`.
- **Тест, що виявив дефект:** `src/test/java/ua/kpi/tzyapz/shopline/DiscountCalculatorTest.java`, метод `shippingFeeAtBoundaries`.

## 3. Стан дефектів веб-застосунку demo (`BUG-001`…`BUG-016`, Спринт 3)

Публічний стенд `https://practicesoftwaretesting.com` у Спринті 5 не оновлювався розробником. Під час повторного виконання 38 кейсів Спринта 3 (`TC-001`…`TC-038`) усі 15 кейсів із дефектами `BUG-001`…`BUG-016` стабільно відтворили зафіксовані відхилення (статус `Confirmed / Open`), а 23 кейси пройшли без зауважень (`Passed`). `TC-028` (GUI-90) і `TC-038` (F-140, `BUG-003`) перевиконано 10.12.2026 після розділення `TC-028` у Спринті 3. Результат повторної перевірки кожного дефекту demo записано коментарем в issue `#1`–`#16`.
