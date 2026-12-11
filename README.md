# Команда С — автотести продукту «ШопЛайн»

Дисципліна «Технології забезпечення якості програмних засобів», командний формат, група ФБ-45.  
Продукт: П1 «ШопЛайн» (slug `shopline`). Demo-застосунок: https://practicesoftwaretesting.com  
Посилання на Досьє якості (папка команди): https://github.com/elsezz/SQAT_labs/tree/main/docs

## Склад команди і ролі у спринтах 4–5

| ПІБ | GitHub | Роль С4 | Роль С5 |
|-----|--------|---------|---------|
| Новосьолова Олександра | @elsezz | Скрам-майстер / рецензент | Керівник тестування |
| Пінчук Катерина | @anthro69 | Керівник тестування | Тест-аналітик |
| Сапронов Анатолій | @anatolijsapronov299-jpg | Інженер з тестування | Скрам-майстер / рецензент |
| Гаєвський Артем | @Fanaiz778 | Тест-аналітик | Інженер з тестування |

## Вимоги до середовища

- JDK 17 (Temurin), Maven 3.9, Chrome (драйвер встановлює Selenium Manager)
- JUnit 5 (Jupiter 5.10.2), Selenium 4 (selenium-java 4.21.0) — підтягуються з `pom.xml`

## Як зібрати і запустити

```
git clone https://github.com/elsezz/SQAT_labs.git
cd SQAT_labs
mvn clean test                     # юніт-тести модуля (76 запусків), UI-тести виключено тегом ui
mvn test -Dgroups=ui               # лише WebDriver-сценарії (7 тестів, Chrome headless)
mvn test -DexcludedGroups=none     # усі тести разом (83 запуски)
```

Звіти Surefire: `target/surefire-reports/`. Модуль бізнес-логіки: версія v1 (спринт 4) / v2 (спринт 5) — див. розділ «Версії».

## Структура

```
src/main/java/ua/kpi/tzyapz/shopline/      модуль бізнес-логіки (v2.0.0; v1.0.0 — тег v1-sprint4)
src/test/java/ua/kpi/tzyapz/shopline/      юніт-тести JUnit 5: 6 класів, 50 методів
src/test/java/ua/kpi/tzyapz/shopline/ui/   WebDriver-сценарії: LoginTest, CatalogSearchTest, CartUiTest
selenium-ide/                              записи Selenium IDE (.side) та експорт
docs/                                      Досьє якості: спринти 1–5, журнал регресії, матриця, звіт
```

## Що покрито

Повна матриця «тест → вимога → автор» — `docs/sprint4/coverage-matrix.md` (50 юніт-методів і 7 UI-тестів); зведення:

| Тест | Вимога SRS | Тест-кейс | Автор |
|------|-----------|-----------|-------|
| `CartTest` (7 методів) | BL-10, BL-20, BL-40 | — | @Fanaiz778 |
| `CartBoundaryTest` (10 методів, 12 запусків) | BL-10, BL-40 | — | @anthro69 |
| `DiscountCalculatorTest` (7 методів, 14 запусків) | BL-50, BL-60 | — | @Fanaiz778 |
| `DiscountBoundaryTest` (6 методів, 18 запусків) | BL-50, BL-60 | — | @elsezz |
| `PromoCodeValidatorTest` (10 методів, 13 запусків) | BL-70, BL-80 | — | @Fanaiz778 |
| `PromoCodeBoundaryTest` (10 методів, 12 запусків) | BL-70 | — | @anatolijsapronov299-jpg |
| `LoginTest.validCustomerLoginOpensAccountAndSignsOut` | F-20 | TC-001 | @anatolijsapronov299-jpg |
| `LoginTest.invalidPasswordShowsErrorMessage` | F-20 | TC-002 | @anatolijsapronov299-jpg |
| `LoginTest.emptyLoginFormShowsFieldErrors` | GUI-50 | TC-036 | @anatolijsapronov299-jpg |
| `CatalogSearchTest.searchWithNoMatchesShowsEmptyMessage` | F-60 | TC-010 | @anatolijsapronov299-jpg |
| `CatalogSearchTest.clearSearchRestoresFullCatalog` | F-60 | TC-011 | @anatolijsapronov299-jpg |
| `CartUiTest.addAndReAddProductUpdatesQuantityAndTotal` | F-90 | TC-022 | @anatolijsapronov299-jpg |
| `CartUiTest.cartTableRecalculatesAndDeletesItems` | F-100, GUI-70 | TC-023 | @anatolijsapronov299-jpg |

## Дефекти

Реєстр — у GitHub Issues цього репозиторію: https://github.com/elsezz/SQAT_labs/issues (мітки `severity:*`, `priority:*`, `status:*`; 24 дефекти `BUG-001`…`BUG-024`).
Шаблон звіту: `.github/ISSUE_TEMPLATE/bug_report.md`.

## Версії

- v1 — спринт 4: тег `v1-sprint4`, результат `mvn test`: 64 passed / 12 failed (дефекти `BUG-017`…`BUG-023`); `mvn test -DexcludedGroups=none`: 83 запуски, 12 failures, 2 errors (`CartUiTest`, TimeoutException на `.toast-body`); звіти — `docs/sprint5/surefire-v1/`
- v2 — спринт 5: тег `v2-sprint5`, результат `mvn test`: 70 passed / 6 failed (Reopened `BUG-020`, `BUG-021`, `BUG-023`; регресія `BUG-024`); `mvn test -DexcludedGroups=none`: 83 запуски, 6 failures, 2 errors (ті самі 2 UI-тести `CartUiTest`); звіти — `docs/sprint5/surefire-v2/`, журнал регресії — `docs/sprint5/regression-log.xlsx`

Підсумок спринту 5 — `docs/sprint5/quality-report.pdf`: регресія 121 перевірки, pass rate 82,4 % (98 / 119; 2 UI-тести Blocked), покриття вимог 82,9 %, рішення **NO-GO**.
