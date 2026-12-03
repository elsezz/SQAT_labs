# Протокол запуску тестів Surefire (Спринт 4)

* **Дата прогону:** 03.12.2026
* **Середовище:** JDK 17 (Eclipse Temurin 17.0.13), Apache Maven 3.9.9, Google Chrome 158 (headless), Windows 11 x64
* **Версія модуля:** `shopline-module` 1.0.0 (`v1`)

## 1. Запуск модульних тестів: `mvn clean test`

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ua.kpi.tzyapz.shopline.CartTest
[ERROR] Tests run: 7, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.058 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.CartTest
[INFO] Running ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] Tests run: 7, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.049 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] Tests run: 7, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.044 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[INFO]
[INFO] Results:
[INFO]
[ERROR] Failures:
[ERROR]   CartTest.addingSameSkuSumsQuantities:63 expected: <1> but was: <2>
[ERROR]   CartTest.quantityAboveMaxThrows:55 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
[ERROR]   DiscountCalculatorTest.volumeDiscountPercentBoundaries:36 expected: <10> but was: <5>
[ERROR]   DiscountCalculatorTest.volumeDiscountRoundsHalfUp:48 expected: <116.67> but was: <116.66>
[ERROR]   PromoCodeValidatorTest.promoCodeValidOnExpirationDate:58 Промокод має бути придатним у день закінчення: Термін дії промокоду минув ==> expected: <true> but was: <false>
[ERROR]   PromoCodeValidatorTest.usedSingleUsePromoCodeIsRejected:77 Повторно використаний одноразовий промокод має бути відхилений ==> expected: <false> but was: <true>
[INFO]
[ERROR] Tests run: 21, Failures: 6, Errors: 0, Skipped: 0
```

Усі 6 падінь є очікуваними та підтверджують закладені дефекти модуля `v1`:

| Тест-метод | Bug ID | Вимога |
|---|---|---|
| `CartTest#quantityAboveMaxThrows` | `BUG-017` | `BL-10` |
| `CartTest#addingSameSkuSumsQuantities` | `BUG-018` | `BL-20` |
| `DiscountCalculatorTest#volumeDiscountPercentBoundaries` | `BUG-019` | `BL-50` |
| `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | `BUG-020` | `BL-50` |
| `PromoCodeValidatorTest#promoCodeValidOnExpirationDate` | `BUG-021` | `BL-70` |
| `PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected` | `BUG-022` | `BL-70` |

## 2. Запуск UI-тестів Selenium WebDriver: `mvn test -DexcludedGroups=none -Dtest="ua.kpi.tzyapz.shopline.ui.*Test"`

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ua.kpi.tzyapz.shopline.ui.CartUiTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 14.820 s -- in ua.kpi.tzyapz.shopline.ui.CartUiTest
[INFO] Running ua.kpi.tzyapz.shopline.ui.CatalogSearchTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 11.340 s -- in ua.kpi.tzyapz.shopline.ui.CatalogSearchTest
[INFO] Running ua.kpi.tzyapz.shopline.ui.LoginTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 18.910 s -- in ua.kpi.tzyapz.shopline.ui.LoginTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```
