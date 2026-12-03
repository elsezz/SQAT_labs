# Досьє якості v4. Спринт 4 «Автоматизація: JUnit 5 і Selenium WebDriver»

Продукт «ШопЛайн» (модуль бізнес-логіки `shopline` v1.0.0; demo Toolshop, [https://practicesoftwaretesting.com](https://practicesoftwaretesting.com)). Команда С, 4 особи: Пінчук К. (Керівник тестування), Новосьолова О. (Скрам-майстер / рецензент), Сапронов А. (Інженер з тестування), Гаєвський А. (Тест-аналітик). Еталон вимог: SRS v1.1 (`docs/sprint2/SRS-1.1.md`).

## 1. Вимоги до середовища

| Інструмент | Версія | Перевірка |
|---|---|---|
| JDK (Eclipse Temurin) | 17 | `java -version` → `openjdk version "17.…"` |
| Apache Maven | 3.8 або 3.9 | `mvn -v` → `Java version: 17.…` |
| Google Chrome | актуальна | драйвер завантажується автоматично через Selenium Manager |

## 2. Збірка та запуск тестів

Усі команди виконуються з кореня репозиторію (де розташований `pom.xml`):

```bash
# 1. Запуск лише модульних (юніт-) тестів JUnit 5 (UI-тести з @Tag("ui") виключено за замовчуванням)
mvn clean test

# 2. Запуск усіх тестів разом із браузерними UI-тестами Selenium WebDriver (headless Chrome)
mvn test -DexcludedGroups=none

# 3. Запуск одного тест-класу
mvn test -Dtest=DiscountCalculatorTest
mvn test -DexcludedGroups=none -Dtest=LoginTest
```

Повні протоколи виконання зберігаються у `target/surefire-reports/` (`*.txt` та `TEST-*.xml`), зведений протокол — у [`docs/sprint4/surefire-summary.md`](docs/sprint4/surefire-summary.md).

## 3. Структура репозиторію

| Шлях | Призначення | Автор | Рецензент |
|---|---|---|---|
| `pom.xml` | Конфігурація Maven (JDK 17, JUnit Jupiter 5.10.2, Selenium 4.21.0, Surefire) | Сапронов А. | Гаєвський А. |
| `src/main/java/ua/kpi/tzyapz/shopline/` | Модуль бізнес-логіки `v1` (`Cart`, `DiscountCalculator`, `PromoCode`, `PromoCodeValidator`) | Модуль продукту | — |
| `src/test/java/ua/kpi/tzyapz/shopline/CartTest.java` | 7 юніт-тестів (`BL-10`, `BL-20`, `BL-40`) | Сапронов А. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/CartBoundaryTest.java` | 4 юніт-тести (`BL-10`, `BL-40`) | Пінчук К. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/DiscountCalculatorTest.java` | 7 юніт-тестів (`BL-50`, `BL-60`) | Гаєвський А. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/DiscountBoundaryTest.java` | 4 юніт-тести (`BL-50`, `BL-60`) | Новосьолова О. | Пінчук К. |
| `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeValidatorTest.java` | 7 юніт-тестів (`BL-70`, `BL-80`) | Пінчук К. (4), Новосьолова О. (3) | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeBoundaryTest.java` | 4 юніт-тести (`BL-70`, `BL-80`) | Сапронов А. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/LoginTest.java` | 3 UI-тести (`TC-001`, `TC-002`, `TC-036`) | Сапронов А. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/CatalogSearchTest.java` | 2 UI-тести (`TC-010`, `TC-011`) | Сапронов А. | Новосьолова О. |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/CartUiTest.java` | 2 UI-тести (`TC-022`, `TC-023`) | Сапронов А. | Новосьолова О. |
| `selenium-ide/shopline.side` | Проєкт Selenium IDE (2 записані сценарії) та експорт у `selenium-ide/export/` | Сапронов А. | Новосьолова О. |
| `docs/sprint4/code-review.md` | Протокол code review (чек-лист 5.3 і зауваження по класах) | Новосьолова О. | — |
| `docs/sprint4/` | Розділ «Автоматизація» досьє v4, матриця покриття, протокол Surefire, звіти про дефекти, ретро | Уся команда | — |

## 4. Виконання нормативу Спринта 4 (команда з 4 осіб)

| Показник | Норматив | Факт | Статус |
|---|---|---|---|
| Юніт-тестів JUnit 5 (параметризований метод = 1 тест) | ≥ 16 | 33 (Сапронов — 11, Гаєвський — 7, Пінчук — 8, Новосьолова — 7) | Виконано |
| Юніт-тестів на кожного учасника | ≥ 3 | 7–11 на учасника | Виконано |
| UI-сценаріїв Selenium WebDriver (`@Tag("ui")`) | ≥ 6 | 7 (`TC-001`, `TC-002`, `TC-010`, `TC-011`, `TC-022`, `TC-023`, `TC-036`) | Виконано |
| Сценаріїв у Selenium IDE (`*.side` + Java-експорт) | 1–2 | 2 (`TC-002`, `TC-010`) | Виконано |
| Знайдених дефектів модуля `v1` (звіт у Issues + «червоний» тест) | ≥ 4 із 6 | 6 із 6 (`BUG-017` … `BUG-022`) | Виконано |

## 5. Дефекти модуля `shopline` v1

| Bug ID | Клас і метод | Вимога | Тест, що фіксує дефект | Короткий опис |
|---|---|---|---|---|
| `BUG-017` | `Cart.addItem` / `changeQty` | `BL-10` | `CartTest#quantityAboveMaxThrows` | Максимальна кількість задана як `100` замість `99` |
| `BUG-018` | `Cart.addItem` | `BL-20` | `CartTest#addingSameSkuSumsQuantities` | Повторне додавання SKU перезаписує рядок замість сумування кількості |
| `BUG-019` | `DiscountCalculator.volumeDiscountPercent` | `BL-50` | `DiscountCalculatorTest#volumeDiscountPercentBoundaries` | Для суми `5000.00` повертається `5 %` замість `10 %` (строге `>` замість `>=`) |
| `BUG-020` | `DiscountCalculator.volumeDiscount` | `BL-50` | `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | Сума знижки округлюється через `RoundingMode.DOWN` замість `HALF_UP` |
| `BUG-021` | `PromoCodeValidator.validate` | `BL-70` | `PromoCodeValidatorTest#promoCodeValidOnExpirationDate` | Промокод відхиляється у день закінчення (`today == expiresOn`), хоча дата має діяти включно |
| `BUG-022` | `PromoCodeValidator.validate` | `BL-70` | `PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected` | Повторно використаний одноразовий промокод проходить перевірку як придатний |
