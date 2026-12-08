# Таблиця розподілу задач — Спринт 4

Продукт: «ШопЛайн» · Команда: С (4 особи) · Мета: автоматизація юніт-тестів JUnit 5, сценаріїв Selenium WebDriver / IDE та фіксація дефектів модуля `v1`.

| № | Задача | Артефакт / файл | Виконавець | Рецензент | Статус |
|---|---|---|---|---|---|
| 1 | Юніт-тести базових операцій і повторного додавання в кошик (BL-10, BL-20, BL-40) | `src/test/java/ua/kpi/tzyapz/shopline/CartTest.java` | Гаєвський А. | Пінчук К. | done |
| 2 | Граничні та негативні юніт-тести кошика (BL-10, BL-40) | `src/test/java/ua/kpi/tzyapz/shopline/CartBoundaryTest.java` | Пінчук К. | Сапронов А. | done |
| 3 | Юніт-тести знижки за обсяг та доставки (BL-50, BL-60) | `src/test/java/ua/kpi/tzyapz/shopline/DiscountCalculatorTest.java` | Гаєвський А. | Новосьолова О. | done |
| 4 | Граничні юніт-тести діапазонів знижок і доставки (BL-50, BL-60) | `src/test/java/ua/kpi/tzyapz/shopline/DiscountBoundaryTest.java` | Новосьолова О. | Пінчук К. | done |
| 5 | Юніт-тести правил валідації та застосування промокодів (BL-70, BL-80) | `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeValidatorTest.java` | Гаєвський А. | Сапронов А. | done |
| 6 | Граничні юніт-тести довжини, меж значень і `null`-аргументів промокодів (BL-70) | `src/test/java/ua/kpi/tzyapz/shopline/PromoCodeBoundaryTest.java` | Сапронов А. | Новосьолова О. | done |
| 7 | WebDriver UI-тести входу та валідації форми автентифікації (TC-001, TC-002, TC-036) | `src/test/java/ua/kpi/tzyapz/shopline/ui/LoginTest.java` | Сапронов А. | Новосьолова О. | done |
| 8 | WebDriver UI-тести пошуку та очищення запиту в каталозі (TC-010, TC-011) | `src/test/java/ua/kpi/tzyapz/shopline/ui/CatalogSearchTest.java` | Сапронов А. | Новосьолова О. | done |
| 9 | WebDriver UI-тести роботи з кошиком покупця (TC-022, TC-023) | `src/test/java/ua/kpi/tzyapz/shopline/ui/CartUiTest.java` | Сапронов А. | Пінчук К. | done |
| 10 | Запис і перевірка сценаріїв у Selenium IDE та експорт чернетки | `selenium-ide/shopline.side`, `selenium-ide/export/` | Сапронов А. | Пінчук К. | done |
| 11 | Складання матриці покриття вимог BL-10…BL-80 та сценаріїв UI | `docs/sprint4/coverage-matrix.md` | Гаєвський А. | Пінчук К. | done |
| 12 | Опис покрокових UI-сценаріїв, локаторів і очікувань | `docs/sprint4/ui-scenarios.md` | Гаєвський А. | Сапронов А. | done |
| 13 | Проведення прогонів Maven Surefire та оформлення протоколу | `docs/sprint4/surefire-summary.md` | Сапронов А. | Гаєвський А. | done |
| 14 | Оформлення звітів про дефекти модуля `v1` у трекері (`module`) | GitHub Issues `#17`–`#23` (`BUG-017`…`BUG-023`) | Гаєвський А., Сапронов А. | Пінчук К., Новосьолова О. | done |
| 15 | Перевірка тест-класів за чек-листом, оформлення розділу досьє та README | `docs/sprint4/code-review.md`, `docs/sprint4/README.md`, `README.md` | Новосьолова О., Пінчук К. | Гаєвський А. | done |
