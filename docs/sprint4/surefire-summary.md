# Протокол запуску тестів Surefire (Спринт 4)

* **Дата прогону:** 05.12.2026
* **Середовище:** Eclipse Temurin JDK 17.0.21.1, Apache Maven 3.9.9, Google Chrome (headless), Windows 11 x64, кодування UTF-8
* **Версія модуля:** `shopline-module` 1.0.0 (`v1`)
* **Звіти:** `target/surefire-reports/` (`*.txt`, `TEST-*.xml`)

Нижче наведено вивід Maven без стек-трейсів assertion-помилок.

## 1. Модульні тести: `mvn clean test`

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ua.kpi.tzyapz.shopline.CartBoundaryTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.185 s -- in ua.kpi.tzyapz.shopline.CartBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.CartTest
[ERROR] Tests run: 12, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.135 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.CartTest
[ERROR] ua.kpi.tzyapz.shopline.CartTest.addingSameSkuSumsQuantities -- Time elapsed: 0.018 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.CartTest.quantityAboveMaxThrows -- Time elapsed: 0.007 s <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.DiscountBoundaryTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.051 s -- in ua.kpi.tzyapz.shopline.DiscountBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] Tests run: 15, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.067 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] ua.kpi.tzyapz.shopline.DiscountCalculatorTest.volumeDiscountPercentBoundaries(String, int)[6] -- Time elapsed: 0.003 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.DiscountCalculatorTest.volumeDiscountRoundsHalfUp -- Time elapsed: 0.002 s <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeBoundaryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.047 s -- in ua.kpi.tzyapz.shopline.PromoCodeBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] Tests run: 10, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.045 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] ua.kpi.tzyapz.shopline.PromoCodeValidatorTest.promoCodeValidOnExpirationDate -- Time elapsed: 0.002 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.PromoCodeValidatorTest.usedSingleUsePromoCodeIsRejected -- Time elapsed: 0.002 s <<< FAILURE!
[INFO]
[INFO] Results:
[INFO]
[ERROR] Failures:
[ERROR]   CartTest.addingSameSkuSumsQuantities:81 Multiple Failures (2 failures)
    org.opentest4j.AssertionFailedError: expected: <5> but was: <3>
    org.opentest4j.AssertionFailedError: expected: <1750.00> but was: <1050.00>
[ERROR]   CartTest.quantityAboveMaxThrows:66 Multiple Failures (2 failures)
    org.opentest4j.AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
    org.opentest4j.AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
[ERROR]   DiscountCalculatorTest.volumeDiscountPercentBoundaries:41 expected: <10> but was: <5>
[ERROR]   DiscountCalculatorTest.volumeDiscountRoundsHalfUp:55 expected: <116.67> but was: <116.66>
[ERROR]   PromoCodeValidatorTest.promoCodeValidOnExpirationDate:61 Промокод має бути придатним у день закінчення: Термін дії промокоду минув ==> expected: <true> but was: <false>
[ERROR]   PromoCodeValidatorTest.usedSingleUsePromoCodeIsRejected:84 Повторно використаний одноразовий промокод має бути відхилений ==> expected: <false> but was: <true>
[INFO]
[ERROR] Tests run: 64, Failures: 6, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  9.018 s
[INFO] Finished at: 2026-12-05T02:19:44+02:00
```

Усі 6 падінь є очікуваними та підтверджують закладені дефекти модуля `v1`:

| Тест-метод | Bug ID | Вимога |
|---|---|---|
| `CartTest#quantityAboveMaxThrows` | `BUG-017` | `BL-10` |
| `CartTest#addingSameSkuSumsQuantities` | `BUG-018` | `BL-20` |
| `DiscountCalculatorTest#volumeDiscountPercentBoundaries` (набір `[6]`: `5000.00 → 10`) | `BUG-019` | `BL-50` |
| `DiscountCalculatorTest#volumeDiscountRoundsHalfUp` | `BUG-020` | `BL-50` |
| `PromoCodeValidatorTest#promoCodeValidOnExpirationDate` | `BUG-021` | `BL-70` |
| `PromoCodeValidatorTest#usedSingleUsePromoCodeIsRejected` | `BUG-022` | `BL-70` |

Surefire рахує кожен рядок `@ParameterizedTest` окремим запуском, тому 33 тест-методи дають 64 запуски.

## 2. Повний прогін разом з UI-тестами: `mvn test -DexcludedGroups=none`

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ua.kpi.tzyapz.shopline.CartBoundaryTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.182 s -- in ua.kpi.tzyapz.shopline.CartBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.CartTest
[ERROR] Tests run: 12, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.102 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.CartTest
[ERROR] ua.kpi.tzyapz.shopline.CartTest.addingSameSkuSumsQuantities -- Time elapsed: 0.014 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.CartTest.quantityAboveMaxThrows -- Time elapsed: 0.005 s <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.DiscountBoundaryTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in ua.kpi.tzyapz.shopline.DiscountBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] Tests run: 15, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.040 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] ua.kpi.tzyapz.shopline.DiscountCalculatorTest.volumeDiscountPercentBoundaries(String, int)[6] -- Time elapsed: 0.003 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.DiscountCalculatorTest.volumeDiscountRoundsHalfUp -- Time elapsed: 0.001 s <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeBoundaryTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in ua.kpi.tzyapz.shopline.PromoCodeBoundaryTest
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] Tests run: 10, Failures: 2, Errors: 0, Skipped: 0, Time elapsed: 0.038 s <<< FAILURE! -- in ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] ua.kpi.tzyapz.shopline.PromoCodeValidatorTest.promoCodeValidOnExpirationDate -- Time elapsed: 0.004 s <<< FAILURE!
[ERROR] ua.kpi.tzyapz.shopline.PromoCodeValidatorTest.usedSingleUsePromoCodeIsRejected -- Time elapsed: 0.003 s <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.ui.CartUiTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 14.15 s -- in ua.kpi.tzyapz.shopline.ui.CartUiTest
[INFO] Running ua.kpi.tzyapz.shopline.ui.CatalogSearchTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 7.467 s -- in ua.kpi.tzyapz.shopline.ui.CatalogSearchTest
[INFO] Running ua.kpi.tzyapz.shopline.ui.LoginTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 14.39 s -- in ua.kpi.tzyapz.shopline.ui.LoginTest
[INFO]
[INFO] Results:
[INFO]
[ERROR] Failures:
[ERROR]   CartTest.addingSameSkuSumsQuantities:81 Multiple Failures (2 failures)
    org.opentest4j.AssertionFailedError: expected: <5> but was: <3>
    org.opentest4j.AssertionFailedError: expected: <1750.00> but was: <1050.00>
[ERROR]   CartTest.quantityAboveMaxThrows:66 Multiple Failures (2 failures)
    org.opentest4j.AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
    org.opentest4j.AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
[ERROR]   DiscountCalculatorTest.volumeDiscountPercentBoundaries:41 expected: <10> but was: <5>
[ERROR]   DiscountCalculatorTest.volumeDiscountRoundsHalfUp:55 expected: <116.67> but was: <116.66>
[ERROR]   PromoCodeValidatorTest.promoCodeValidOnExpirationDate:61 Промокод має бути придатним у день закінчення: Термін дії промокоду минув ==> expected: <true> but was: <false>
[ERROR]   PromoCodeValidatorTest.usedSingleUsePromoCodeIsRejected:84 Повторно використаний одноразовий промокод має бути відхилений ==> expected: <false> but was: <true>
[INFO]
[ERROR] Tests run: 71, Failures: 6, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  41.139 s
[INFO] Finished at: 2026-12-05T02:20:28+02:00
```

Усі 7 UI-сценаріїв (`TC-001`, `TC-002`, `TC-036`, `TC-010`, `TC-011`, `TC-022`, `TC-023`) пройшли; 6 падінь — ті самі дефекти модуля `v1`, що й у розділі 1.
