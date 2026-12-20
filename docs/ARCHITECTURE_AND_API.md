# SALE — سيل | Architecture, API Specification & Operations Guide

## 1. Platform Overview & Technical Decision
- **App Name**: `SALE` (English, uppercase) / `سيل` (Arabic)
- **Slogan**: «قبل ما تشتري... شوف سيل!»
- **Target Verticals (Strictly 3)**: Clothes (الملابس), Shoes (الأحذية), Beauty & Personal Care (التجميل والعناية).
- **Subscription Tiers (Strictly 3)**: Free (0 EGP), Standard (300 EGP/mo), VIP (500 EGP/mo).
- **Runtime Implementation**: Built natively in **Kotlin + Jetpack Compose (Material 3)** with **Room SQLite** & **DataStore** for zero-latency offline-first execution in the Android runtime environment (per Section 14 allowance when a dedicated mobile build environment is used). A complete **PostgreSQL + PostGIS** DDL (`docs/postgresql_schema.sql`) and REST API blueprint below accompany the app for multi-device backend deployment.

---

## 2. Project Structure
- `app/src/main/java/com/example/domain/` — Enums (gapless `AgeBracket` in months, 10 `OfferType`s, 8 `OfferStatus`es, 3 `PlanTier`s), `GeoUtils` (Haversine distance & `UrlSecurityValidator`), `StringsProvider`.
- `app/src/main/java/com/example/data/local/` — Room entities (`Entities.kt`), `SaleDao.kt`, `SaleDatabase.kt`, `DemoDataSeeder.kt` (explicitly marked demo preview data across التجمع / القاهرة الجديدة، المعادي، مصر الجديدة، مدينة نصر).
- `app/src/main/java/com/example/data/preferences/` — `UserPreferencesRepository.kt` (DataStore with delete-location and delete-account-data privacy controls).
- `app/src/main/java/com/example/data/repository/` — `SaleRepository.kt` (smart relevance ranking, auto-expiration, plan quota enforcement, analytics, moderation).
- `app/src/main/java/com/example/ui/` — `SaleViewModel.kt`, `components/SaleComponents.kt`, `navigation/SaleApp.kt`, and screens (`OnboardingFlow`, `HomeScreen`, `DiscoverScreen` + Cairo Map, `OfferDetailScreen`, `StoreDetailScreen`, `FavoritesAndAccountScreens`, `MerchantDashboardScreen`, `AdminDashboardScreen`).

---

## 3. REST API Specification (Backend Contract)
Base URL: `https://api.sale-egypt.example/v1`

### Public Shopper Endpoints (No Login Required)
- `GET /areas?active=true` — List launch districts & extensible Egypt governorates.
- `GET /categories` — Main categories (`clothes`, `shoes`, `beauty`) & dynamic subcategories.
- `GET /offers?areaId=&lat=&lng=&gender=&ageMonths=&categoryId=&subcategoryId=&channel=&minDiscount=&maxPrice=&size=&color=&q=&sort=` — Smart-ranked active published deals (expired offers auto-excluded).
- `GET /offers/{id}` — Full offer details, participating branches, store verification badge.
- `GET /stores/{id}` — Store profile, branches, active offers.
- `POST /analytics/events` — Record `VIEW`, `DIRECTION_CLICK`, `ONLINE_LINK_CLICK`, `APP_OPEN`.
- `POST /reports` — Report inaccurate/expired/misleading deals.

### Authenticated Shopper Endpoints
- `GET /favorites` / `POST /favorites/{offerId}` / `DELETE /favorites/{offerId}`
- `PATCH /users/me/preferences` / `DELETE /users/me/location` / `DELETE /users/me`

### Merchant Dashboard Endpoints (`Role: MERCHANT`)
- `POST /merchants/register` — Submit business info & commercial/tax doc references.
- `POST /merchants/me/branches` — Add physical store branches with coordinates.
- `POST /merchants/me/offers` / `PATCH /merchants/me/offers/{id}` — Create/edit/pause deals (enforces plan quota).
- `POST /merchants/me/subscription-payments` — Submit InstaPay/Vodafone Cash/Bank reference for 300/500 EGP plans.
- `GET /merchants/me/analytics` — Views, saves, direction clicks, online link clicks.

### Admin Console Endpoints (`Role: ADMIN`)
- `PATCH /admin/merchants/{id}/review` — Approve/reject merchant & verify store.
- `PATCH /admin/offers/{id}/review` — Publish/Verify/Reject/Suspend offers & toggle promoted slot.
- `POST /admin/categories/subcategories` & `POST /admin/areas` — Dynamic taxonomy & area expansion.
- `PATCH /admin/plans/{id}` & `PATCH /admin/subscription-payments/{id}` — Edit 3-tier quotas & activate paid plans.
- `PATCH /admin/reports/{id}` — Resolve report & suspend violating offers.
- `POST /admin/notifications` — Send targeted notifications strictly to opt-in users.
- `GET /admin/kpis` & `GET /admin/audit-logs` — Platform metrics & audit trail.

---

## 4. Implemented vs. External Production Setup Remaining
### Implemented & Runnable Now
- Complete 4-step Shopper Onboarding (no forced sign-in; auto GPS + manual Cairo districts; multi-select age brackets in months & years).
- Minimalist RTL Arabic + LTR English UI with bundled `Cairo` & `Plus Jakarta Sans` fonts and custom adaptive icon.
- Home feed, Discover Search + Multi-criteria Filters + Interactive Cairo Store Map, Offer Details («روح للمحل» Maps Intent, validated `https://` «اشتري من المتجر» Intent, Favorites, Share, Report), Store Profile.
- Full Merchant Dashboard (Registration, Photo Picker images, Branches, 10 Offer Types, Pause/Edit, 3 Fixed Plans, Analytics) and Admin Dashboard (KPIs, Merchant/Offer Verification, Promoted Slots, Dynamic Categories & Areas, Plan Limits & Payment Activation, Reports Moderation, Notifications, Staff & Audit Logs).
- Room SQLite + DataStore persistence + automated unit/Robolectric tests + PostgreSQL DDL.

### Remaining for Production Cloud Launch
1. Deploy a production NestJS/Laravel API connected to PostgreSQL + PostGIS (`docs/postgresql_schema.sql`) and S3/Cloud Storage for media uploads.
2. Enable Firebase Cloud Messaging (FCM) or APNs for remote background push notifications.
3. Configure production OAuth2 / OTP gateway and server-side document storage encryption.
4. Run `gradle assembleRelease` with production upload keystore to publish `.aab` on Google Play.
