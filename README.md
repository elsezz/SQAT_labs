# SQAT_labs — Автоматизоване тестування модуля «ШопЛайн» (Спринт 4)

Репозиторій команди **С** (КПІ ім. Ігоря Сікорського, дисципліна «Технології забезпечення якості програмних засобів»).
Об'єкт тестування: модуль бізнес-логіки продукту **«ШопЛайн»** (`src/main/java/ua/kpi/tzyapz/shopline`) та веб-застосунок `https://practicesoftwaretesting.com`.

**Склад команди (4 особи):**
- **Новосьолова Олександра** (`elsezz`) — Скрам-майстер (СМ) / рецензент
- **Гаєвський Артем** — Тест-аналітик (ТА)
- **Пінчук Катерина** — Керівник тестування (КТ)
- **Сапронов Анатолій** — Інженер з тестування (SDET)

## 1. Вимоги до середовища та перевірка

- **Java Development Kit (JDK):** версія `17` або вище
- **Apache Maven:** версія `3.9` або вище
- **Браузер:** Google Chrome (для запуску UI-тестів Selenium WebDriver у режимі `headless`)

Команди перевірки середовища:
```bash
java -version
mvn -version
```

## 2. Збірка та запуск тестів

Усі команди виконуються з кореня репозиторію (де розташований `pom.xml`):

1. **Запуск лише юніт-тестів JUnit 5 (тег `ui` виключено за замовчуванням):**
   ```bash
   mvn clean test
   ```
   *Очікуваний результат на модулі `v1`:* `Tests run: 76, Failures: 12, Errors: 0, Skipped: 0` (12 падінь фіксують підтверджені дефекти `BUG-017`…`BUG-023`).

2. **Запуск лише WebDriver UI-тестів (`@Tag("ui")`):**
   ```bash
   mvn test -Dgroups=ui
   ```
   *Очікуваний результат:* `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0`.

3. **Повний прогін усіх юніт- та UI-тестів разом:**
   ```bash
   mvn test -DexcludedGroups=none
   ```
   *Очікуваний результат на модулі `v1`:* `Tests run: 83, Failures: 12, Errors: 0, Skipped: 0`.

## 3. Структура проєкту та авторство тест-класів

| Шлях у репозиторії | Призначення | Автор | Рецензент | Обсяг |
|---|---|---|---|---|
| `src/main/java/ua/kpi/tzyapz/shopline/` | Модуль продукту `v1` (`Cart`, `DiscountCalculator`, `PromoCode`, `PromoCodeValidator`) | Виданий модуль | — | 4 класи |
| `src/test/java/ua/kpi/tzyapz/shopline/CartTest.java` | Юніт-тести додавання позицій і повторного додавання SKU (BL-10, BL-20, BL-40) | Гаєвський А. | Пінчук К. | 7 методів (7 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/CartBoundaryTest.java` | Граничні та негативні юніт-тести кошика (BL-10, BL-40) | Пінчук К. | Сапронов А. | 10 методів (12 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/DiscountCalculatorTest.java` | Юніт-тести знижки за обсяг та доставки (BL-50, BL-60) | Гаєвський А. | Новосьолова О. | 7 методів (14 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/DiscountBoundaryTest.java` | Граничні тести рівнів знижок і порогу доставки (BL-50, BL-60) | Новосьолова О. | Пінчук К. | 6 методів (18 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeValidatorTest.java` | Юніт-тести валідації та застосування промокодів (BL-70, BL-80) | Гаєвський А. | Сапронов А. | 10 методів (13 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeBoundaryTest.java` | Граничні тести довжини, меж значень і `null`-аргументів промокодів (BL-70) | Сапронов А. | Новосьолова О. | 10 методів (12 запусків) |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/LoginTest.java` | WebDriver UI-тести входу та валідації форми (TC-001, TC-002, TC-036) | Сапронов А. | Новосьолова О. | 3 методи (3 запуски) |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/CatalogSearchTest.java` | WebDriver UI-тести пошуку та скидання фільтра (TC-010, TC-011) | Сапронов А. | Новосьолова О. | 2 методи (2 запуски) |
| `src/test/java/ua/kpi/tzyapz/shopline/ui/CartUiTest.java` | WebDriver UI-тести кошика покупця (TC-022, TC-023) | Сапронов А. | Пінчук К. | 2 методи (2 запуски) |
| `selenium-ide/shopline.side` | Проєкт Selenium IDE (сценарії `TC-002`, `TC-010`) та експорт | Сапронов А. | Пінчук К. | 2 сценарії |
| `docs/sprint4/` | Матриця покриття, UI-сценарії, протокол Surefire, code review, досьє спринта 4 | Команда С | Команда С | Документація |

## 4. Виконання нормативів та виявлені дефекти модуля `v1`

- **Юніт-тести JUnit 5:** **50 методів (76 запусків)** при нормативі ≥ 16 (від 6 до 24 методів на кожного з 4 учасників при нормативі ≥ 3).
- **UI-сценарії WebDriver:** **7 сценаріїв** (`TC-001`, `TC-002`, `TC-010`, `TC-011`, `TC-022`, `TC-023`, `TC-036`) при нормативі ≥ 6.
- **Сценарії Selenium IDE:** **2 сценарії** (`TC-002`, `TC-010`) при нормативі 1–2.
- **Дефекти модуля (GitHub Issues `#17`–`#23`, мітка `module`):**
  - `BUG-017` (`#17`, `BL-10`, `BL-40`) — `CartTest#addItemQuantityAboveMaxThrows`, `#changeQtyAboveMaxThrows`: приймається кількість `100` при максимумі `99`.
  - `BUG-018` (`#18`, `BL-20`) — `CartTest#reAddingSameSku*`: повторне додавання SKU перезаписує кількість замість сумування.
  - `BUG-019` (`#19`, `BL-50`) — `DiscountCalculatorTest#discountPercentAtBoundaries`: для `5000.00` грн повертається `5%` замість `10%`.
  - `BUG-020` (`#20`, `BL-50`) — `DiscountCalculatorTest#volumeDiscountRoundsHalfUp`: округлення `DOWN` замість `HALF_UP`.
  - `BUG-021` (`#21`, `BL-70`) — `PromoCodeValidatorTest#validPromoCodeOnExpirationDayIsAccepted`: промокод у день закінчення дії відхиляється.
  - `BUG-022` (`#22`, `BL-70`, `BL-80`) — `PromoCodeValidatorTest#alreadyUsedSingleUsePromoCodeIsRejected`: одноразовий використаний промокод приймається.
  - `BUG-023` (`#23`, `BL-70`) — `PromoCodeBoundaryTest#validateNull*ThrowsIllegalArgument`: при `null`-аргументах викидається `NullPointerException` замість `IllegalArgumentException`.
