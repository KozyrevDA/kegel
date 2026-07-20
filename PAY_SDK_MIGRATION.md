# KegelMaster: миграция RuStore BillingClient SDK → Pay SDK

Приложение: **KegelMaster** (`com.kegel.men.exercises`), консольный ID приложения RuStore: **2063631792**.

Причина: RuStore отключает старый BillingClient SDK **1 августа 2026**. После этой даты
покупки и автопродление подписок через старый SDK перестанут работать.

## Что изменено

### Зависимости
- Удалён `ru.rustore.sdk:billingclient:8.0.0`.
- Подключён `ru.rustore.sdk:pay` через BOM `ru.rustore.sdk:bom:2026.06.01` (Pay SDK **10.5.0**).
- `ru.rustore.sdk:review` переведён на версию из того же BOM (единая версия `core`).
- В `settings.gradle.kts` добавлен репозиторий
  `https://artifactory-external.vkpartner.ru/artifactory/maven-rustore-exposed`.

### AndroidManifest.xml
Pay SDK инициализируется автоматически через метаданные (вместо
`RuStoreBillingClientFactory.create(...)` в коде):

```xml
<meta-data android:name="console_app_id_value" android:value="2063631792" />
<meta-data android:name="sdk_pay_scheme_value" android:value="com.kegel.men.exercises.rustore.scheme" />
```

Intent-filter с этой схемой уже был объявлен на `MainActivity` — не менялся.

### Код (`features/billing/rustore/`)
Публичный контракт `RuStoreManager` сохранён: `MainActivity`,
`RuStoreProvider.android.kt`, вьюмодели и модель `ProductRuStore` (commonMain)
не менялись. Реализация — тот же проверенный в бою код, что и в приложении
«Похудение за 30 дней» (там миграция уже прошла живой тест: восстановление
реальной подписки старого SDK).

| Было (BillingClient 8.0.0) | Стало (Pay SDK 10.5.0) |
|---|---|
| `RuStoreBillingClientFactory.create(context, appId, scheme)` | `RuStorePayClient.instance` (инициализация из манифеста) |
| `billingClient.products.getProducts(productIds: List<String>)` | `getProductInteractor().getProducts(productsId: List<ProductId>)` |
| `billingClient.purchases.purchaseProduct(productId, quantity)` → `PaymentResult.Success/Cancelled/Failure/InvalidPaymentState` | `getPurchaseInteractor().purchase(ProductPurchaseParams(ProductId(...)))` → success / `RuStorePaymentException.ProductPurchaseCancelled` / прочие ошибки |
| Ошибки 40011/40012 = «уже куплено» | Отдельного кода нет — при ошибке покупки список покупок перепроверяется через `getPurchases()` (с задержкой 2 с), и если продукт уже активен, вызывается прежний колбэк «уже куплено» |
| `billingClient.purchases.getPurchases()` + `PurchaseState.CONFIRMED` | `getPurchases()` **плюс** `getBillingSubscriptions()` — подписки, купленные через старый BillingClient SDK, возвращаются только вторым методом (`BillingSubscription`). Премиум: `SubscriptionPurchase` со статусом `ACTIVE`, `BillingSubscription` со статусом `ACTIVE` или неистёкшей `expirationDate`, `ProductPurchase` со статусом `CONFIRMED`/`PAID` для «навсегда» |
| `billingClient.onNewIntent(intent)` | `getIntentInteractor().proceedIntent(intent)` |
| `Product.subscription.introductoryPrice*`, периоды объектами `SubscriptionPeriod(years, months, days)` | `Product.subscriptionInfo.periods` (`MainPeriod`/`TrialPeriod`/`PromoPeriod`/`GracePeriod`), длительность строкой ISO 8601 (`P1M`, `P7D`) — в `Mapper.kt` добавлен парсер |

Продукты (не менялись): `Kegel_monthly_subscription`, `Kegel_annual_subscription`,
`Kegel_forever` («навсегда» уже подключён в пейволе).

## Что проверить в консоли RuStore (важно!)

1. Продукты должны существовать и быть активны:
   - `Kegel_monthly_subscription` — тип «Подписка» (в новой модели подписок консоли);
   - `Kegel_annual_subscription` — тип «Подписка» (в новой модели подписок консоли);
   - `Kegel_forever` — тип **«Непотребляемый» (non-consumable)**.
2. **versionCode**: в этом снапшоте кода он равен 1 — перед загрузкой в консоль его
   нужно поднять выше опубликованной версии (уточнить в консоли).
3. **Keystore**: в репозитории ключа подписи нет — release надо подписывать тем же
   ключом, что и опубликованная в RuStore сборка.

## Как тестировать

1. Собрать релизную сборку с боевым keystore.
2. Опубликовать во внутреннее тестирование RuStore и установить **из RuStore**
   (покупки работают только при установке из RuStore: приложение проверяет
   `installingPackageName == "ru.vk.store"`).
3. Проверить: загрузку цен на пейволе, покупку месячной/годовой подписки и
   «навсегда», отмену покупки, восстановление премиума после переустановки.
4. Если у приложения уже есть подписчики со старого SDK — проверить восстановление
   их премиума (такие подписки приходят через `getBillingSubscriptions()`).

Логи для отладки: Logcat, фильтр `package:com.kegel.men.exercises tag:RuStoreManager`.
