# Специфікація UI-сценаріїв для Selenium WebDriver (Спринт 4)

Складено: Тест-аналітик (Гаєвський А.) за результатами тест-кейсів Спринта 3 високого пріоритету (`High`). Базовий URL: `https://practicesoftwaretesting.com`.

| Тест-кейс | Клас і метод | Основні локатори (DevTools) | Явне очікування (`WebDriverWait`) | Перевірка (`Assertions`) |
|---|---|---|---|---|
| `TC-001` | `LoginTest#validCustomerLoginOpensAccount` | `By.id("email")`, `By.id("password")`, `[data-test='login-submit']`, `[data-test='page-title']` | `urlContains("/account")`, `visibilityOfElementLocated([data-test='page-title'])` | `assertAll`: URL містить `/account`, заголовок дорівнює `"My account"` |
| `TC-002` | `LoginTest#invalidPasswordShowsErrorMessage` | `By.id("email")`, `By.id("password")`, `[data-test='login-submit']`, `[data-test='login-error']` | `visibilityOfElementLocated([data-test='login-error'])` | `assertAll`: текст містить `"Invalid email or password"`, URL залишається `/auth/login` |
| `TC-036` | `LoginTest#emptyLoginFormShowsValidationErrors` | `[data-test='login-submit']`, `[data-test='email-error']`, `[data-test='password-error']` | `visibilityOfElementLocated([data-test='email-error'])` | `assertAll`: обидва повідомлення про обов'язковість непорожні |
| `TC-010` | `CatalogSearchTest#searchWithNoMatchesShowsEmptyMessage` | `[data-test='search-query']`, `[data-test='search-submit']`, `[data-test='no-results']` | `visibilityOfElementLocated([data-test='no-results'])` | `assertAll`: текст `"There are no products found."`, список карток порожній |
| `TC-011` | `CatalogSearchTest#clearSearchButtonRestoresFullCatalog` | `[data-test='search-query']`, `[data-test='search-reset']`, `[data-test='product-name']` | Умова-лямбда: зникнення `[data-test='search-caption']` і `size() > 1` для карток | `assertAll`: поле пошуку порожнє, каталог відновлено (`> 1` товару) |
| `TC-022` | `CartUiTest#addProductTwiceSumsQuantityInCart` | `xpath=//h5[normalize-space()='Pliers']`, `[data-test='quantity']`, `[data-test='add-to-cart']`, `[data-test='cart-quantity']` | Очікування тексту `"2"`, а після другого кліку — `"4"` на бейджі кошика | `assertAll`: лічильник кошика `"4"`, значення поля кількості в кошику `"4"` |
| `TC-023` | `CartUiTest#removeAllItemsShowsEmptyCartMessage` | `[data-test='nav-cart']`, `a.btn.btn-danger`, `By.tagName("app-cart")` | Умова-лямбда: текст `app-cart` містить `"The cart is empty"` | `assertTrue`: відображено повідомлення про порожній кошик |
