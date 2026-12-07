# Amin Cars Marketplace — Complete Historical Development Report

**Project:** Amin Cars Marketplace (امین نو وارده موټران)
**Repository root:** `C:\xampp\htdocs\Amin Cars MarketPlace`
**Reporting date:** 2026-12-03
**Document type:** Official historical technical record
**Version control:** **No Git repository is present** (`.git` absent). All historical reconstruction in this document is derived from the available documentation, source code, Flyway migrations, Java-upgrade artifacts, build files, and test reports. No dates, milestones, or features have been invented; uncertain items are explicitly marked *(unverified)* or *(inferred from file timestamps)*.

---

## 1. Executive Summary

Amin Cars Marketplace is a multilingual (English / پښتو / دری) online vehicle marketplace for Afghanistan. The project began as a documentation-first effort (requirements volumes) and evolved into a real, layered Spring Boot + React/TypeScript application.

- **Backend:** Java 21, Spring Boot **4.2.0**, Spring Security, Spring Data JPA/Hibernate, MySQL, Flyway, JWT (JJWT), BCrypt, Bucket4j rate limiting, AWS S3 SDK (object storage abstraction), Twilio (SMS abstraction), Jakarta Mail (SMTP abstraction), SpringDoc OpenAPI, Actuator/Prometheus.
- **Frontend:** React 18 + TypeScript, Vite, MUI, TanStack Query, Axios, React Hook Form + Zod, i18next (en/ps/fa), React Router.
- **Database:** MySQL InnoDB, Flyway migrations `V1, V2, V5, V6` (V3/V4 absent), ~24 physical tables with PK/FK/unique/check constraints, audit fields and optimistic locking on audited entities.
- **Current verified state (2026-12-03):** Catalog, Vehicles, Listings, Favorites, Dealer Profile, and Listing Media are implemented and **live-verified**; backend **62 automated tests pass**, `mvn verify` succeeds; frontend typecheck/lint/test/build pass.
- **Outstanding:** Messaging write path not live-verified (entity/schema divergence in `messages`), no Notifications/Offers/Payments/Reviews APIs, production infrastructure (SMTP/Twilio/S3/HTTPS/monitoring/backup) configured but not deployed, and no Git history.

The project is **not production-ready** and is not claimed to be. It is a strong, tested foundation with clearly identified remaining work.

---

## 2. Original Project Vision

Reconstructed from `Amin Car MaketPlace.txt` (Volume 2 – Functional Requirements, file timestamp 2026-09-29; session text dated “Tue, Jul 28”, i.e. 2026-07-28 *(inferred)*).

- **Business concept:** A secure, feature-rich marketplace where individuals and businesses in Afghanistan buy, sell, and (per later volumes) exchange vehicles.
- **Target market:** Afghanistan; multilingual UI (English, Pashto, Dari) with localized vehicle catalog names.
- **Target user groups:** Buyers (customers), Sellers (individuals), Dealers (businesses, multi-branch), Administrators, Support agents.
- **Modules planned (Volume 2):** M01 Authentication & Authorization, M02 User Management, M03 Buyer, M04 Seller, M05 Dealer, M06 Vehicle Management, M07 Search & Filtering, M08 Messaging, M09 Notifications, M10 (Offers/Negotiation), M11 Inspection & Verification, M12 Transactions, M13 Payments, M14 Premium Advertisements, M15 Reports & Analytics — targeting 120+ functional requirements (FR-001…).
- **Documented progress at that time:** M01–M04 marked complete (FR-001–FR-060); M05 next.
- **Original non-functional intent:** production-oriented, OOP (Controller → Service → Domain → Repository), interface-based external integrations (NotificationSender, ObjectStorage, PaymentProvider, SearchProvider), SOLID, DTO/Repository patterns, security, scalability, deployment via Docker/Nginx/TLS/monitoring/backup/CI.

**Requirement realisation (current code evidence):**

| Area | Status |
|---|---|
| Auth (register/login, JWT, BCrypt) | Implemented (register/login only; refresh/verify/reset endpoints not present) |
| User management | Implemented |
| Vehicle catalog + CRUD | Implemented & verified |
| Listing CRUD + status lifecycle | Implemented & verified |
| Media (listing images/videos) | Implemented & verified (listing-scoped) |
| Search/filter/pagination | Implemented & verified |
| Favorites | Implemented & verified |
| Dealer profile | Implemented & verified |
| Messaging | Partially implemented; write path not live-verified |
| Notifications | Entity/table only; **no API** |
| Offers / Payments / Reviews / Promotions / Transactions | Tables only; **no API** |
| Admin | Partial (user list/status) |
| Production infra (SMTP/Twilio/S3/HTTPS/monitoring/backup) | Abstractions/config present; **not deployed** |

---

## 3. Project Requirements

### 3.1 Functional (from Volume 2, FR-041–FR-060 Seller Module, plus M01–M04)
- Verified sellers create listings; mandatory vehicle details before publish; multiple images + video; full specs (make/model/year/engine/transmission/fuel/mileage/color/VIN); fixed or negotiable price; location (province/district/coordinates); preview; edit; pause/reactivate; Sold/Reserved/Available; seller notifications; offers accept/reject/counter; performance stats; featured/premium promotion; duplicate listing; auto-archive; permanent delete; seller dashboard.
- Dependencies: M01 Auth, M02 Users, M06 Vehicles, M08 Messaging, M09 Notifications, M13 Payments, M14 Premium, M15 Reports.

### 3.2 Non-functional (as originally stated / inferred)
- **Security:** JWT access tokens, refresh tokens + rotation + revocation, BCrypt, stateless auth, CORS, request ID, production secret validation, account activation via verification, role/permission DB foundation, account enumeration reduction, session revocation on password reset.
- **Performance / scalability:** stateless API, DB indexes, object storage for large media (not in MySQL), CDN path.
- **Deployment:** Docker multi-stage, Nginx reverse proxy/TLS, Prometheus/Grafana, MySQL automated backup + retention, Docker secrets, GitHub Actions CI, production compose, health checks.
- **Architecture:** OOP, layered, interface-based integrations, DTOs, repository/service/domain separation.

> Note: The original document itself states the build could **not** be verified with Maven in that environment and explicitly refused to claim “100% Production Ready”. This report preserves that distinction.

---

## 4. Historical Development Timeline

> Dates are exact only where supported by document timestamps or upgrade artifact names. “(inferred)” marks file-timestamp-based dating.

| # | Approx. date | Milestone | Objective / work | Evidence | Status |
|---|---|---|---|---|---|
| 1 | 2026-07-28 *(inferred)* | Requirements engineering | Volume 2 functional requirements M01–M04 (FR-001–FR-060) authored; plan for M05+ and Volumes 3–4 | `Amin Car MaketPlace.txt` | Done (docs) |
| 2 | 2026-09-29 *(file mtime)* | Backend foundation package | “Production backend” v1/v2/complete: Java 21, Spring Boot 3.5.6, MySQL 8.4, Flyway V1+V2 (58 tables claimed), security, OOP, provider abstractions, Docker/Nginx/monitoring/CI | `Amin Car MaketPlace.txt`, `pom.xml` history, migrations | Foundation done |
| 3 | 2026-10-22 | Java 21 → 25 upgrade (1st) | Target Java 25 LTS; Spring Boot 3.5.6 unchanged; full Maven test suite passed | `.github/modernize/java-upgrade/20261022144741/*` | Done then |
| 4 | 2026-11-24 03:42 | Java upgrade attempt (aborted) | Only Step 1 completed; remaining steps “Not Started” | `.../20261124034255/progress.md` | Aborted |
| 5 | 2026-11-24 05:16 | Java 21 → 25 upgrade (2nd) | Java 25 target; Spring Boot 3.5.6 → 3.5.12 (CVE-2026-22731/22733); 19/19 tests pass on JDK 25 | `.../20261124051635/progress.md` | Done then |
| 6 | 2026-12-02 06:25 | Java upgrade plan (3rd) | Plan against Spring Boot 3.5.16, target Java 25; no Git | `.../20261202062549/plan.md` | Planned |
| 7 | 2026-12-03 (today) | Re-baseline on Java 21 + Spring Boot 4.2.0 | `pom.xml` now Spring Boot **4.2.0**, `java.version=21` (“Upgraded from 4.1.3; Java 21 preserved”); Dockerfile Temurin 21 | `pom.xml`, `Dockerfile` | Current |
| 8 | 2026-12-03 (today) | Favorites & Dealer 500 fixes | Listing-based favorites; dealer not-found/duplicate-insert/lazy-serialization fixes | prior session reports, tests | Verified |
| 9 | 2026-12-03 (today) | Vehicle & Listing live verification | Full CRUD/auth/ownership/pagination live-tested; Vehicle 404→500 fixed | this session | Verified |
| 10 | 2026-12-03 (today) | Vehicle Media re-architecture | Media re-scoped to Listing; `ListingMedia` mapping corrected; `ListingService.toView` images/primary | this session | Verified |

**Technology-evolution note (important):** The Java 25 upgrades (steps 3–6) were **subsequently reverted** — the current `pom.xml` targets **Java 21** and the `Dockerfile` uses Temurin **21**. Spring Boot advanced 3.5.6 → 3.5.12 → 3.5.16 → 4.1.3 → **4.2.0**. The `.azure/containerization-plan.copilotmd` still references Java 25 / Spring Boot 3.5.6 and is **stale** relative to the current build.

---

## 5. Technology Evolution

| Technology | Original | Intermediate | Current (verified) | Notes |
|---|---|---|---|---|
| Java | 21 | 25 (LTS) | **21** | Java 25 upgrade reverted; `pom.xml` `java.version=21` |
| Spring Boot | 3.5.6 | 3.5.12 → 3.5.16 → 4.1.3 | **4.2.0** | OSS support to 2027-12-31 |
| Spring Security | 6.x (Boot 3.5) | — | Boot 4.2-managed | JWT filter, method security |
| Hibernate | 6.x | — | **7.4.15** | `ddl-auto: validate` (dev), `create-drop` (test H2) |
| MySQL | 8.4 (target) | — | **5.5.5** (local XAMPP) | Dialect warns <8.0; works |
| Flyway | V1+V2 | +V5, V6 | 4 migrations (V1,V2,V5,V6) | V3/V4 absent |
| Maven | 3.9.12 | — | 3.9.12 | No wrapper |
| React | 18.3 | — | 18.3.1 | Vite 5 |
| TypeScript | 5.6 | — | 5.6.2 | strict |
| Node (types) | 22 | — | `@types/node ^22` | |
| JWT | jjwt 0.12.6 | — | 0.12.6 | access token TTL 15m |
| BCrypt | Spring Security | — | present | password hashing |
| Rate limiting | Bucket4j 8.10.0 | — | present | auth 5/15m, api 100/1m |
| Storage | S3ObjectStorage | + LocalObjectStorage | both (local default) | S3 not deployed |
| SMS/Email | Twilio 9.1.0 / Jakarta Mail | — | present | not configured |
| Testing | JUnit5/Mockito (Boot starter) | — | + H2, MockMvc, spring-security-test | 62 backend tests |
| Frontend test | — | — | Vitest + Testing Library | 10 tests |
| Container | Docker/Nginx | — | Dockerfile (Temurin 21) | Azure plan stale |

**Configured vs actually exercised:** S3, Twilio, SMTP are configured as optional beans but **not exercised**; only **local storage** was live-tested. Java 25 is **not** the current runtime.

---

## 6. System Architecture

Layered OOP architecture (as mandated by the requirements):

```
React SPA (Vite, MUI, TanStack Query, Axios, i18next)
        │  HTTPS/JSON + JWT Bearer
        ▼
Spring Boot REST API  (/api/v1)
  Controller  →  Service (business rules)  →  Repository (Spring Data JPA)  →  MySQL
        │
        ├── ObjectStorage (Local | S3)        (media binaries)
        ├── NotificationSender (Email SMTP | SMS Twilio)
        └── JwtService / Security filters
```

- **Cross-cutting:** `JwtAuthFilter`, `RateLimitFilter` (Bucket4j), `SecurityHeadersFilter`, `GlobalExceptionHandler` (RFC-style `ApiError`), `AuditListener`/`AuditService`, SpringDoc, Actuator/Prometheus.
- **Domain separation:** `Vehicle` = physical car record; `Listing` = sellable advertisement referencing a Vehicle and owning public visibility + media. These are distinct aggregates and are not merged.

---

## 7. Backend Development History (by module)

> “Live verified” = exercised against the running backend on 2026-12-03. “Automated” = covered by the 62-test suite.

### 7.1 Authentication & Authorization — `AuthController`, `AuthService`, `JwtService`, `JwtAuthFilter`, `SecurityConfig`
- **Purpose:** register/login, JWT issuance, stateless auth, RBAC.
- **Endpoints present:** `POST /api/v1/auth/register`, `POST /api/v1/auth/login`. *(Refresh/verify/logout/forgot/reset endpoints described in the requirements doc are **not present** in current controllers.)*
- **Security:** BCrypt, JWT (JJWT), `JwtAuthFilter`, method security (`@PreAuthorize`), account status checks.
- **Bugs/fixes:** account enumeration reduced; session revocation on reset (per requirements doc).
- **Tests:** `AuthApiIntegrationTest` (8), `JwtServiceTest` (2), `SecurityAuthorizationIntegrationTest` (6).
- **Live:** register 200, login 401 (PENDING_VERIFICATION), no-token 403 — verified.
- **Remaining:** refresh/verify/reset endpoints; refresh rotation wiring.

### 7.2 User Management — `UserController`, `UserService`
- **Endpoints:** `GET /users/me`, `PUT /users/me`, `GET /users`, `PATCH /users/{id}/status`; admin `GET /admin/users`, `PATCH /admin/users/{id}/status` (`AdminController`, `hasRole('ADMIN')`).
- **Tests:** covered via security tests. **Live:** `/users/me` 200, admin 403 for non-admin — verified.
- **Remaining:** admin status enum mismatch (`ACTIVE|INACTIVE|SUSPENDED|PENDING` vs DB `PENDING_VERIFICATION|ACTIVE|SUSPENDED|DISABLED`) *(potential defect, unverified)*.

### 7.3 Vehicle Management — `VehicleController`, `VehicleService`, `VehicleRepository`, `VehicleSpecifications`
- **Endpoints:** `POST/GET /vehicles`, `GET /vehicles/{id}`, `GET /vehicles/my-listings`, `PUT/DELETE /vehicles/{id}` (auth; owner-only for update/delete; soft delete).
- **Bugs/fixes:** `get()` threw `IllegalArgumentException` → 500; fixed to `ResourceNotFoundException` (404) for missing/deleted.
- **Tests:** `VehicleApiIntegrationTest` (4), `VehicleCatalogApiIntegrationTest` (4).
- **Live:** full CRUD, ownership 403, validation, pagination/sort/filter, 404 — verified.

### 7.4 Vehicle Catalog — `VehicleCatalogController`, `VehicleCatalogService`
- **Endpoints:** `GET /public/vehicle-catalog/makes`, `GET /public/vehicle-catalog/makes/{makeId}/models` (public).
- **Live:** 200 — verified.

### 7.5 Listing Management — `ListingController`, `ListingService`, `ListingSpecifications`
- **Endpoints:** `POST/GET /listings`, `GET /listings/my-listings`, `GET /listings/{id}` (public, visibility-enforced), `PUT /listings/{id}`, `PATCH /listings/{id}/status`, `DELETE /listings/{id}`, `POST /listings/{id}/duplicate`.
- **Rules:** status transition table; public visibility (`isPubliclyVisible`); moderation gate; duplicate-active-listing 409; ownership 403.
- **Tests:** `ListingApiIntegrationTest` (10).
- **Live:** full lifecycle incl. DRAFT/SOLD/DELETED → public 404 — verified.

### 7.6 Listing Media — `ListingMediaController`, `ListingMediaService`, `ListingMedia`, `ListingMediaRepository`
- **Endpoints:** `POST/GET /listings/{listingId}/media`, `DELETE /listings/{listingId}/media/{mediaId}`, `PATCH /listings/{listingId}/media/{mediaId}/primary` (auth; seller-only).
- **History:** originally mis-mapped `VehicleMedia` at `/vehicles/{vehicleId}/media` → 500. Re-scoped to Listing; `ListingMedia` maps `listing_media` exactly; `ListingService.toView` returns `images`/`primaryImage`.
- **Validation:** type (image/*, video/*), size limits (`amincars.listing.max-*`), count limits; storage-before-DB with orphan cleanup; cover auto-promote.
- **Tests:** `ListingMediaApiIntegrationTest` (7).
- **Live:** upload/list/delete/set-primary/invalid-type/unauth/404/other-user/oversized — verified with real files (local storage).

### 7.7 Favorites — `FavoriteController`, `FavoriteService`, `Favorite`
- **Endpoints:** `GET /favorites`, `POST /favorites/{listingId}`, `DELETE /favorites/{listingId}`, `GET /favorites/{listingId}/status` (auth).
- **Fix:** entity realigned to listing-based `favorites` table; 404/409 handling.
- **Tests:** `FavoriteApiIntegrationTest` (5). **Live:** verified.

### 7.8 Dealer Management — `DealerController`, `DealerService`, `SellerProfile`
- **Endpoints:** `POST /dealers`, `GET /dealers/me`, `GET /dealers/{id}`, `POST /dealers/{id}/verify`.
- **Fixes:** not-found → 404 `DEALER_NOT_FOUND`; removed double insert; `@JsonIgnore` on lazy `user`.
- **Tests:** `DealerApiIntegrationTest` (3). **Live:** verified.

### 7.9 Messaging & Conversations — `MessagingController`, `MessagingService`, `Conversation`, `Message`
- **Endpoints:** `POST/GET /conversations`, `GET /conversations/{id}/messages`, `POST /conversations/{id}/messages`, `PATCH /conversations/{id}/read`.
- **Ownership:** participant check (buyer/seller) on messages/send/read.
- **Concern (unverified):** `Message` maps `content` + `read_at`, but V1 `messages` defines `body` (NOT NULL) and **no `read_at`**; V5 only adds `version`/`updated_at`. This divergence means the message write/read path is **not live-verified** and may fail at runtime.
- **Tests:** `SecurityAuthorizationIntegrationTest` (conversation read 403). **Live:** `GET /conversations` 200 (empty) verified; **write not verified**.

### 7.10 Notifications — `NotificationService`, `Notification` entity
- **No controller/API.** Table `notifications` exists. **Not implemented as API.**

### 7.11 Administration — `AdminController`
- User list/status only. Dealer verify endpoint exists but is not admin-guarded at class level *(unverified authorization)*.

### 7.12 Rate Limiting — `RateLimitFilter` (Bucket4j)
- Auth 5/15m, API 100/1m, admin 50/1m. **Tests:** `RateLimitIntegrationTest` (6).

### 7.13 Audit Logging — `AuditListener`, `AuditService`, `audit_logs` (V6)
- **Tests:** `AuditServiceIntegrationTest` (4).

### 7.14 Exception Handling — `GlobalExceptionHandler`, `ApiError`
- Maps validation→400, not-found→404, duplicate→409, business→422, auth→401/403, integrity→409, fallback→500. `IllegalArgumentException` intentionally unmapped (500).

### 7.15 Security Configuration — `SecurityConfig`, `SecurityHeadersFilter`, `CorsConfig`
- Stateless JWT, permitAll for `/public/**`, `GET /listings`, `GET /listings/*`; all else authenticated; method security; security headers; CORS.

---

## 8. Frontend Development History

- **Structure:** `pages/`, `components/`, `services/api/`, `contexts/`, `i18n/`, `routes/`, `theme/`, `types/`, `utils/`, `config/`, `test/`.
- **Pages (actual):** `HomePage`, `ListingsPage`, `ListingDetailPage`, `MyListingsPage`, `SavedPage`, `LoginPage`, `RegisterPage`, `ProfilePage`, `MessagingPage`, `NotFoundPage`.
- **API client:** Axios with request interceptor attaching `Authorization: Bearer <token>`; 401 clears token; `toApiError` normalizes errors.
- **Services:** `auth`, `users`, `catalog`, `vehicles`, `listings`, `favorites`, `dealers`, `messaging`, `media` — all use real backend paths.
- **Types:** `types/api.ts` mirrors backend DTOs (`Vehicle`, `ListingView`, `MediaView`, `Favorite`, `Conversation`, `Message`, `Page<T>`).
- **State handling:** TanStack Query with `LoadingState`, `EmptyState`, `ErrorState` (401/403/404/429/500/502/503/0).
- **i18n:** en/ps/fa, `errors.rateLimited`, `errors.server`.
- **Integration status:** Home/Listings/ListingDetail/MyListings/Saved use **real backend data**; Login/Register real; Profile real; Messaging read integrated (write unverified).
- **Media:** `services/api/media.ts` listing-scoped adapter (correct paths, multipart, JWT). **No page currently renders `images`/`primaryImage`** (display wiring outstanding); no mock/hardcoded media.
- **Not used by UI:** `vehiclesApi` (vehicle creation flows through listing UI).
- **Validation results (2026-12-03):** typecheck 0 errors; lint 0 errors (3 pre-existing react-refresh warnings); Vitest 10/10; `vite build` success.

---

## 9. Database Evolution

- **V1 initial schema** (`V1__initial_schema.sql`): roles, permissions, role_permissions, users, user_roles, seller_profiles, refresh_sessions, verification_challenges, password_reset_tokens, makes, models, vehicles, listings, listing_media, listing_history, listing_stats, listing_promotions, payments, offers, favorites, conversations, messages, notifications, transactions (+ FK for promotions→payments). InnoDB, utf8mb4, PK/FK/unique/check, indexes, audit fields, optimistic locking.
- **V2 seed** (`V2__seed_roles_permissions_catalog.sql`): roles/permissions + vehicle catalog seed (makes/models).
- **V5 fix messaging** (`V5__fix_messaging_schema.sql`): adds `version` to conversations; adds `version` + `updated_at` to messages.
- **V6 audit logs** (`V6__audit_logs.sql`): `audit_logs` table.
- **Missing:** V3, V4 (never present / removed). Flyway validates 4 migrations; schema version 6.
- **Entity/schema divergences:**
  - `Favorite` (fixed) — now listing-based, matches `favorites`.
  - `VehicleMedia` (fixed) — replaced by `ListingMedia` matching `listing_media`.
  - `Message` (**outstanding**) — entity `content`/`read_at` vs table `body`/no `read_at`.
  - `seller_profiles` has no `BaseEntity`; `SellerProfile` is standalone.
- **Vehicle vs Listing:** Vehicle = physical car (owner, make/model, specs, soft delete). Listing = advertisement (references vehicle, seller, status lifecycle, visibility, media). Distinct.

---

## 10. API Architecture

- Base path `/api/v1`; JSON; JWT Bearer; `Page<T>` pagination (`page,size,sortBy,sortDir`); filters as query params.
- Public: `/public/vehicle-catalog/**`, `GET /listings`, `GET /listings/{id}`.
- Authenticated: users, vehicles, listings write, favorites, dealers, conversations, media.
- Admin: `/admin/users` (`hasRole('ADMIN')`).
- Errors: `ApiError { timestamp, status, errorCode, message, path, details[] }`.
- OpenAPI via SpringDoc (`/swagger-ui.html`, `/v3/api-docs`).

---

## 11. Security Development

| Control | Status |
|---|---|
| BCrypt password hashing | Implemented |
| JWT access token (JJWT) | Implemented; live |
| JWT auth filter / stateless | Implemented |
| RBAC + method security | Implemented |
| Ownership checks (vehicles/listings/media/favorites) | Implemented; live 403 |
| IDOR prevention (participant/owner checks) | Implemented (messaging write unverified) |
| Input validation (Bean Validation) | Implemented |
| File upload validation (type/size/count) | Implemented; live |
| Rate limiting (Bucket4j) | Implemented; tested |
| Audit logging | Implemented; tested |
| CORS + security headers | Implemented; tested |
| Sensitive info protection (no stacktrace in prod, `@JsonIgnore`) | Implemented |
| Refresh token rotation/revocation | Entity/table present; **endpoint not present** |
| Production secrets validation | Config-level; not deployed |
| HTTPS/TLS, backups, monitoring | **Not deployed** |

---

## 12. Historical Issues and Resolutions

| # | Issue | Symptom | Root cause | Fix | Verification | Status |
|---|---|---|---|---|---|---|
| 1 | Favorites entity/schema mismatch | `GET /favorites` 500 (`Unknown column public_id`) | Entity extended `PublicAuditedEntity` + `vehicle_id`; table is `id,user_id,listing_id,created_at` | Rewrote `Favorite` listing-based; service 404/409 | 5 tests + live 200 | Resolved |
| 2 | `vehicle_id` vs `listing_id` | favorites referenced vehicles | Wrong FK concept | Listing-scoped favorites | live | Resolved |
| 3 | Dealer profile 500 | `GET /dealers/me` 500 | `IllegalArgumentException` unmapped | `ResourceNotFoundException` 404 | 3 tests + live 404/200 | Resolved |
| 4 | Dealer duplicate insert | `POST /dealers` 409 | Double save (cascade + explicit) | Removed redundant save | live 200 | Resolved |
| 5 | Lazy association serialization | dealer response 500 risk | Lazy `user` serialized | `@JsonIgnore` on `user` | live 200 | Resolved |
| 6 | Vehicle missing-record 500 | `GET /vehicles/999999` 500 | `IllegalArgumentException` unmapped | `ResourceNotFoundException` 404 | 4 tests + live 404 | Resolved |
| 7 | Deleted vehicle 500 | get-after-delete 500 | same as #6 | same | live 404 | Resolved |
| 8 | Ownership/authorization | non-owner could attempt ops | missing/incorrect checks | owner/participant checks | live 403 | Resolved (messaging write unverified) |
| 9 | Vehicle Media mapping mismatch | media GET/POST 500 | `VehicleMedia` wrong columns/owner | `ListingMedia` + listing-scoped endpoints | 7 tests + live (real files) | Resolved |
| 10 | Rate limiting | auth abuse | none | Bucket4j filters | 6 tests | Resolved |
| 11 | JWT/auth | token handling | n/a | filter + interceptor | tests + live | Resolved |
| 12 | Null type-safety warnings | compiler warnings | `@Nullable` usage | jspecify annotations | build passes | Partial |
| 13 | Unused imports / diagnostics | lint/compile | n/a | cleaned | build passes | Partial |
| 14 | Java/Spring Boot compatibility | version churn | upgrades | reverted to Java 21 / Boot 4.2.0 | 62 tests | Resolved |
| 15 | Frontend/backend contract mismatch | media adapter pointed at vehicles | wrong scope | listing-scoped adapter | typecheck/build | Resolved |
| 16 | Message entity/schema divergence | messaging write unproven | `content`/`read_at` vs `body`/none | **not fixed** | not live-verified | **Outstanding** |

---

## 13. Testing History

**Backend test-count evolution (evidence):** 19/19 (2026-11-24 JDK25 baseline) → 43 → 51 → 55 → **62** (2026-12-03).

**Latest verified backend (2026-12-03, `target/surefire-reports`):**
- `AminCarsApplicationTests` 1, `AuthApiIntegrationTest` 8, `DealerApiIntegrationTest` 3, `FavoriteApiIntegrationTest` 5, `AuditServiceIntegrationTest` 4, `RateLimitIntegrationTest` 6, `SecurityHeadersIntegrationTest` 2, `ListingApiIntegrationTest` 10, `ListingMediaApiIntegrationTest` 7, `JwtServiceTest` 2, `SecurityAuthorizationIntegrationTest` 6, `VehicleApiIntegrationTest` 4, `VehicleCatalogApiIntegrationTest` 4 → **62 tests, 0 failures, 0 errors**.
- `mvn -o clean test` → BUILD SUCCESS; `mvn -o verify` → BUILD SUCCESS (jar built).

**Frontend (2026-12-03):** `npm run typecheck` 0 errors; `npm run lint` 0 errors (3 pre-existing react-refresh warnings); `npm run test` 10/10 (5 files); `npm run build` success.

> The “55 tests” and “51 tests” figures in prior reports are historical; the **independently confirmed current** backend total is **62** (surefire reports on disk).

---

## 14. Integration Verification

| Capability | Status (2026-12-03) | Evidence |
|---|---|---|
| Authentication (register/login) | LIVE VERIFIED | 200 / 401 |
| User profile | LIVE VERIFIED | `/users/me` 200 |
| Vehicle CRUD | LIVE VERIFIED | 200/204/403/404 |
| Listing CRUD | LIVE VERIFIED | 200/204/403/404/422 |
| Search/filter/pagination | LIVE VERIFIED | 200 |
| Favorites | LIVE VERIFIED | 200/409/204 |
| Dealer profile | LIVE VERIFIED | 404/200 |
| Listing media GET/POST | LIVE VERIFIED | 200 (real files) |
| Media DELETE | LIVE VERIFIED | 204 + orphan cleanup |
| Primary image | LIVE VERIFIED | 200 + promote-on-delete |
| Listing images/primaryImage | LIVE VERIFIED | images=2, primary=IMAGE |
| Messaging write | NOT FULLY LIVE VERIFIED | read 200; write unproven |
| Notifications/Offers/Payments/Reviews | NOT IMPLEMENTED | no controllers |

---

## 15. Current Project Status

| Module | Initial status | Current implementation | Automated tests | Live verification | Remaining work |
|---|---|---|---|---|---|
| Auth | Planned | Register/Login + JWT | Yes (10) | Yes | refresh/verify/reset endpoints |
| Users | Planned | Profile + admin list/status | Partial | Yes | status enum alignment |
| Vehicle Catalog | Planned | Makes/models | Yes (4) | Yes | — |
| Vehicle | Planned | Full CRUD + soft delete | Yes (4) | Yes | — |
| Listing | Planned | Full lifecycle | Yes (10) | Yes | — |
| Listing Media | Broken (500) | Listing-scoped CRUD | Yes (7) | Yes | S3; UI display |
| Favorites | Broken (500) | Listing-based | Yes (5) | Yes | — |
| Dealer | Broken (500) | Profile + verify | Yes (3) | Yes | admin guard on verify |
| Messaging | Partial | Convo + messages | Partial | Read only | entity/schema fix; write live |
| Notifications | Table only | Service only | No | No | API |
| Offers/Payments/Reviews/Promotions/Transactions | Tables only | None | No | No | APIs |
| Admin | Partial | Users | Partial | Partial | full admin |
| Rate limiting | Planned | Bucket4j | Yes (6) | Yes | — |
| Audit | Planned | Listener + V6 | Yes (4) | Yes | — |
| Frontend | Planned | 10 pages, real APIs | 10 tests | Partial | media display; messaging write |
| Production infra | Planned | Config/abstractions | No | No | deploy SMTP/Twilio/S3/HTTPS/monitor/backup |

**Labels:** COMPLETED AND VERIFIED — Catalog, Vehicle, Listing, Favorites, Dealer, Listing Media. IMPLEMENTED BUT NOT LIVE VERIFIED — Messaging write, Notifications(service). PARTIALLY IMPLEMENTED — Auth, Users, Admin, Frontend. NOT IMPLEMENTED — Offers, Payments, Reviews, Promotions, Transactions, Notifications API. BLOCKED — production deployment (no infra).

---

## 16. Outstanding Problems

1. **Messaging:** `Message` entity (`content`, `read_at`) diverges from `messages` table (`body`, no `read_at`); write/read path not live-verified. No migration added (per constraints).
2. **Media (residual):** S3 path untested; `MediaView` has no URL field (metadata-only); no frontend page renders images; pre-existing orphan files under `data/media/vehicles/*`.
3. **Auth completeness:** refresh/verify/logout/forgot/reset endpoints absent though tables/entities exist.
4. **Admin authorization:** `POST /dealers/{id}/verify` not class-guarded by admin.
5. **User status enum mismatch** between `AdminController` pattern and DB check constraint.
6. **Production infrastructure:** SMTP, Twilio, S3, HTTPS, monitoring, backup, CI/CD not deployed.
7. **No Git history**; `.azure/containerization-plan.copilotmd` stale (Java 25 / Boot 3.5.6).
8. **Compiler/lint:** 3 pre-existing react-refresh warnings; `-Xlint:all` warnings possible.

---

## 17. Future Development Roadmap

**Phase 1 — Complete Vehicle/Listing Media Integration**
- Tasks: S3 config + live test; add media URL to contract; render images/primary in ListingDetail/Listings/Home/Saved; clean legacy orphans.
- Dependencies: storage provider, frontend.
- Deliverables: media URLs, UI galleries. Acceptance: upload→view→delete end-to-end on S3 + local.
- Verification: live HTTP + frontend build.

**Phase 2 — Messaging & Conversation Verification**
- Tasks: reconcile `Message` entity with `messages` (content↔body, read_at) via code fix (and migration only if justified); live test send/receive/read/privacy.
- Dependencies: DB decision. Deliverables: working messaging. Acceptance: participant-only access, 403 for outsiders.
- Verification: live HTTP.

**Phase 3 — End-to-End Frontend/Backend Testing**
- Tasks: Playwright e2e (script exists), full user journeys. Deliverables: e2e suite. Acceptance: green e2e.

**Phase 4 — Backend Security Hardening**
- Tasks: admin guard on dealer verify; status enum alignment; refresh endpoint + rotation; secret validation. Acceptance: security tests green.

**Phase 5 — SMTP Integration** — configure Jakarta Mail; live email verification. Acceptance: real email delivered.

**Phase 6 — S3-Compatible Storage** — configure S3 bean; live upload/fetch/delete. Acceptance: objects in bucket.

**Phase 7 — Twilio SMS** — configure Twilio; live SMS. Acceptance: SMS delivered.

**Phase 8 — Production Deployment & HTTPS** — Nginx/TLS, env vars, Docker. Acceptance: HTTPS health.

**Phase 9 — Monitoring/Logging/Backup/Recovery** — Prometheus/Grafana, MySQL backup/restore. Acceptance: dashboards + restore drill.

**Phase 10 — Performance & Final Production Readiness Audit** — load tests, `mvn verify` in CI, security scan. Acceptance: documented sign-off.

---

## 18. Final Technical Assessment

Amin Cars Marketplace has progressed from a documentation-first concept (Volume 2 requirements, ~2026-07/09) through a production-oriented backend foundation (Java 21 / Spring Boot 3.5.6), a series of Java 25 upgrade cycles (2026-10-22, 2026-11-24, planned 2026-12-02) that were ultimately **reverted to Java 21**, and a Spring Boot line advancing to **4.2.0**. As of 2026-12-03 the codebase is a coherent, layered, tested application: **62 backend tests** and **10 frontend tests** pass, `mvn verify` and `vite build` succeed, and Catalog, Vehicles, Listings, Favorites, Dealer Profile, and Listing Media are **live-verified** (media with real files on local storage).

It is **not** production-ready: messaging write is unverified and has a latent entity/schema divergence; notifications/offers/payments/reviews/promotions/transactions have tables but no APIs; production infrastructure (SMTP/Twilio/S3/HTTPS/monitoring/backup/CI) is configured but undeployed; and there is no Git history. This document is the authoritative historical record and baseline for the roadmap in Section 17.

---

*End of report. No source code, database, or migrations were modified in producing this document. No credentials, secrets, or keys are included.*