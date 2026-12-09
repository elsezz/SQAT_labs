# Протокол базового прогону Maven Surefire — Модуль v1.0.0

**Дата прогону:** 2026-12-08 · **Версія модуля:** `v1.0.0` (`1.0.0`) · **Середовище:** JDK 17 (Temurin), Maven 3.9, JUnit Jupiter 5.10.2, Selenium 4.21.0

## 1. Результат виконання `mvn clean test` (модуль `v1.0.0`)

```text
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running ua.kpi.tzyapz.shopline.CartBoundaryTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running ua.kpi.tzyapz.shopline.CartTest
[ERROR] Tests run: 7, Failures: 5, Errors: 0, Skipped: 0 <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.DiscountBoundaryTest
[INFO] Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running ua.kpi.tzyapz.shopline.DiscountCalculatorTest
[ERROR] Tests run: 14, Failures: 2, Errors: 0, Skipped: 0 <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeBoundaryTest
[ERROR] Tests run: 12, Failures: 3, Errors: 0, Skipped: 0 <<< FAILURE!
[INFO] Running ua.kpi.tzyapz.shopline.PromoCodeValidatorTest
[ERROR] Tests run: 13, Failures: 2, Errors: 0, Skipped: 0 <<< FAILURE!
[INFO]
[INFO] Results:
[ERROR] Tests run: 76, Failures: 12, Errors: 0, Skipped: 0
