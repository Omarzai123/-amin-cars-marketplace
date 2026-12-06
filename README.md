# Amin Cars Marketplace

A production-oriented, multilingual vehicle marketplace for Afghanistan (امین نو وارده موټران). Built with Spring Boot 4.2.0, Java 21, React 18, TypeScript, and MySQL.

## Overview

Amin Cars Marketplace connects buyers and sellers of vehicles across Afghanistan. The platform supports individual sellers, verified dealers, and administrators with a complete set of features for vehicle listing, search, favorites, media management, and messaging.

## Business Objectives

- Enable secure vehicle buying and selling in Afghanistan
- Support multilingual interface (English, Pashto, Dari)
- Provide dealer verification and management
- Ensure data integrity and user privacy
- Scale with production-grade infrastructure

## Main Features

### Implemented & Live-Verified
- **Vehicle Catalog**: Public make/model browsing with multilingual names
- **Vehicle Management**: Authenticated CRUD with ownership enforcement, soft delete
- **Listing Management**: Full lifecycle (draft → published → sold/archived), status transitions, duplicate, pagination, search/filter
- **Listing Media**: Image/video upload, primary cover selection, type/size/count validation, orphan cleanup
- **Favorites**: Listing-based favorites with add/remove/status
- **Dealer Profiles**: Business/individual seller verification workflow
- **Messaging**: Conversation read (write path has latent schema divergence)
- **User Authentication**: JWT registration/login, BCrypt, stateless auth
- **Rate Limiting**: Bucket4j-based auth/API/admin limits
- **Audit Logging**: All state-changing operations

### In Progress / Partially Implemented
- Messaging write (send message) — entity/schema divergence pending resolution
- Notifications API — table/service exist, no controller
- Offers, Payments, Reviews, Promotions, Transactions — database tables only

### Not Yet Implemented
- Refresh token rotation/revocation endpoints
- Email/SMS verification (abstractions ready, providers not configured)
- S3-compatible storage integration
- Production HTTPS/TLS deployment

## Technology Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 21, Spring Boot 4.2.0, Spring Security, Spring Data JPA, Hibernate 7.4.15 |
| Database | MySQL 8.0+ (InnoDB), Flyway migrations |
| Frontend | React 18.3, TypeScript 5.6, Vite 5, MUI 5, TanStack Query, Axios |
| Auth | JWT (JJWT 0.12.6), BCrypt |
| Storage | Local (dev), S3-compatible (abstraction ready) |
| SMS/Email | Twilio, Jakarta Mail (abstractions ready) |
| Testing | JUnit 5, Mockito, MockMvc, H2 (test), Vitest, Testing Library |
| Build | Maven 3.9.12, npm |
| Container | Docker multi-stage (Temurin 21) |

## System Architecture

```
┌─────────────┐     HTTPS/JSON + JWT Bearer     ┌─────────────────────────┐
│  React SPA  │ ──────────────────────────────► │  Spring Boot REST API   │
│  (Vite)     │ ◄────────────────────────────── │  (/api/v1)              │
└─────────────┘                                 └───────────┬─────────────┘
                                                             │
                    ┌────────────────────────────────────────┼────────────────────────────────────────┐
                    ▼                                        ▼                                        ▼
             ┌─────────────┐                          ┌─────────────┐                          ┌─────────────┐
             │   MySQL     │                          │  Object     │                          │  External   │
             │  (InnoDB)   │                          │  Storage    │                          │  Services   │
             │             │                          │  (Local/S3) │                          │ (Twilio,    │
             └─────────────┘                          └─────────────┘                          │  SMTP)      │
                                                                                               └─────────────┘
```

**Domain Separation**: `Vehicle` = physical car record (owner, specs, soft delete). `Listing` = sellable advertisement referencing a Vehicle, owning public visibility lifecycle and media. These are distinct aggregates.

## Backend Structure

```
src/main/java/com/amincars/
├── controller/          # REST endpoints (10 controllers)
├── service/             # Business logic (10 services)
├── repository/          # Spring Data JPA repositories
├── domain/              # JPA entities
│   ├── vehicle/         # Vehicle, Make, Model, Favorite
│   ├── listing/         # Listing, ListingMedia, ListingStatus, MediaType
│   ├── user/            # UserAccount, SellerProfile, Role, Permission
│   ├── messaging/       # Conversation, Message
│   ├── notification/    # Notification
│   ├── offer/           # OfferStatus
│   ├── payment/         # PaymentStatus, TransactionStatus
│   └── shared/          # PublicAuditedEntity
├── dto/                 # Request/Response records
├── infrastructure/
│   ├── config/          # AminCarsProperties, AppConfig
│   ├── exception/       # GlobalExceptionHandler, ApiError
│   ├── security/        # JwtAuthFilter, JwtService, SecurityConfig
│   ├── audit/           # AuditListener, AuditService
│   ├── rate/            # RateLimitFilter (Bucket4j)
│   └── storage/         # S3ObjectStorage
└── AminCarsApplication.java
```

## Frontend Structure

```
frontend/src/
├── pages/               # 10 pages (Home, Listings, ListingDetail, MyListings, Saved, Login, Register, Profile, Messaging, NotFound)
├── components/          # Reusable UI (ErrorState, LoadingState, EmptyState, ConfirmDialog, etc.)
├── services/api/        # Axios client + typed services (auth, users, catalog, vehicles, listings, favorites, dealers, messaging, media)
├── contexts/            # AuthContext, LanguageContext
├── i18n/                # en/ps/fa translations
├── routes/              # React Router configuration
├── theme/               # MUI theme
├── types/               # TypeScript interfaces (api.ts)
├── config/              # Environment config
└── test/                # Vitest + Testing Library tests
```

## Database

- **Migrations**: Flyway V1 (initial schema, 24 tables), V2 (seed roles/permissions/catalog), V5 (messaging version columns), V6 (audit_logs)
- **Key tables**: users, roles, permissions, seller_profiles, vehicles, listings, listing_media, favorites, conversations, messages, notifications, offers, payments, transactions, audit_logs
- **Constraints**: PK/FK, unique, check, indexes on all tables
- **Audit**: `PublicAuditedEntity` provides `id`, `public_id`, `created_at`, `updated_at`, `version` (optimistic locking)

## Prerequisites

- Java 21 (Eclipse Temurin recommended)
- Maven 3.9+
- Node.js 20+ and npm
- MySQL 8.0+ (or MariaDB 10.5+)
- Docker (optional, for containerized deployment)

## Installation

```bash
# Clone
git clone https://github.com/Omarzai123/Amin-Cars-Marketplace.git
cd Amin-Cars-Marketplace

# Backend dependencies
mvn -q dependency:resolve

# Frontend dependencies
cd frontend && npm ci && cd ..
```

## Backend Startup

```bash
# Configure environment (create .env or export variables)
export DB_URL=jdbc:mysql://localhost:3306/amin_cars?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your-32-char-minimum-secret
export SPRING_PROFILES_ACTIVE=dev

# Run
mvn spring-boot:run
# API at http://localhost:8080/api/v1
# Swagger at http://localhost:8080/swagger-ui.html
```

## Frontend Startup

```bash
cd frontend
npm run dev
# Vite dev server at http://localhost:5173 (proxies /api → backend)
```

## Environment Configuration

All secrets are injected via environment variables. Example `.env` (create from template):

```bash
# Database
DB_URL=jdbc:mysql://localhost:3306/amin_cars?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8
DB_USERNAME=root
DB_PASSWORD=your_secure_password

# JWT
JWT_SECRET=your-production-secret-min-32-chars
JWT_ACCESS_TTL=15m
JWT_REFRESH_TTL=14d

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:3000,http://localhost:5173

# Storage (local default)
STORAGE_PROVIDER=local
STORAGE_LOCAL_DIR=./data/media

# S3 (when STORAGE_PROVIDER=s3)
# S3_BUCKET=your-bucket
# S3_REGION=us-east-1
# S3_ACCESS_KEY=your-access-key
# S3_SECRET_KEY=your-secret-key

# SMTP (for email verification)
# MAIL_HOST=smtp.example.com
# MAIL_PORT=587
# MAIL_USERNAME=your-username
# MAIL_PASSWORD=your-password

# Twilio (for SMS verification)
# TWILIO_ACCOUNT_SID=your-sid
# TWILIO_AUTH_TOKEN=your-token
# TWILIO_FROM_NUMBER=+1xxx

# Admin bootstrap
ADMIN_BOOTSTRAP_EMAIL=admin@yourdomain.com
ADMIN_BOOTSTRAP_PASSWORD=secure-password
```

## Database Migration

Flyway runs automatically on startup:

```bash
# Manual migration
mvn flyway:migrate

# Baseline existing DB
mvn flyway:baseline
```

Test profile uses H2 in-memory (`application-test.yml`).

## Testing

### Backend
```bash
mvn -o clean test          # 62 integration/unit tests
mvn -o verify              # Full verify (tests + package)
```

### Frontend
```bash
cd frontend
npm run typecheck          # TypeScript strict check
npm run lint               # ESLint (0 errors, 3 pre-existing warnings)
npm run test               # Vitest (10 tests)
npm run build              # Production build (dist/)
```

## API Information

- Base path: `/api/v1`
- Auth: `Authorization: Bearer <JWT>`
- Pagination: `page`, `size`, `sortBy`, `sortDir`
- Errors: RFC-style `ApiError { timestamp, status, errorCode, message, path, details[] }`
- Public endpoints: `GET /public/vehicle-catalog/**`, `GET /listings`, `GET /listings/{id}`

Key endpoints:
| Module | Endpoints |
|--------|-----------|
| Auth | `POST /auth/register`, `POST /auth/login` |
| Users | `GET /users/me`, `PUT /users/me`, `GET /admin/users` |
| Vehicles | `POST/GET/PUT/DELETE /vehicles`, `GET /vehicles/my-listings` |
| Listings | `POST/GET/PUT/DELETE /listings`, `PATCH /listings/{id}/status`, `POST /listings/{id}/duplicate` |
| Media | `POST/GET/DELETE /listings/{id}/media`, `PATCH /listings/{id}/media/{mid}/primary` |
| Favorites | `GET/POST/DELETE /favorites/{listingId}`, `GET /favorites/{listingId}/status` |
| Dealers | `POST /dealers`, `GET /dealers/me`, `POST /dealers/{id}/verify` |
| Conversations | `POST/GET /conversations`, `GET/POST /conversations/{id}/messages`, `PATCH /conversations/{id}/read` |

## Security Notes

- All secrets via environment variables — **no credentials in repo**
- JWT access tokens (15m default), refresh tokens (14d default)
- BCrypt password hashing
- Method-level `@PreAuthorize` + ownership checks
- Rate limiting: auth 5/15m, API 100/1m, admin 50/1m
- Security headers, CORS, audit logging
- Production profile requires all secrets set (`fail-closed: true`)

## Current Development Status (2026-12-03)

| Module | Status |
|--------|--------|
| Vehicle Catalog | ✅ Complete & Verified |
| Vehicle CRUD | ✅ Complete & Verified |
| Listing CRUD | ✅ Complete & Verified |
| Listing Media | ✅ Complete & Verified |
| Favorites | ✅ Complete & Verified |
| Dealer Profiles | ✅ Complete & Verified |
| Messaging (read) | ✅ Complete & Verified |
| Messaging (write) | ⚠️ Schema divergence (unverified) |
| Notifications API | 🚧 Service only, no controller |
| Offers/Payments/Reviews | 📋 Tables only |
| Auth (refresh/reset) | 🚧 Endpoints missing |

**Test Results**: Backend 62/62 passed, Frontend 10/10 passed, typecheck/lint/build clean.

## Known Limitations

1. **Messaging write path**: `Message` entity uses `content`/`read_at` but DB table has `body`/no `read_at` — write operations not live-verified
2. **No refresh token endpoint**: Rotation/revocation tables exist but REST endpoints absent
3. **Email/SMS providers**: Abstractions implemented; SMTP/Twilio not configured
4. **S3 storage**: Local only in dev; S3 integration untested
5. **No Git history**: Repository initialized fresh for this publication
6. **Production deployment**: Dockerfile uses Temurin 21; Nginx/TLS/monitoring/backup not configured

## Future Roadmap

1. **Phase 1**: Resolve messaging entity/schema divergence; verify write path
2. **Phase 2**: Implement refresh token endpoints; complete auth flows
3. **Phase 3**: Configure SMTP/Twilio/S3; live integration tests
4. **Phase 4**: Production Docker compose (Nginx, TLS, Prometheus/Grafana, MySQL backup)
5. **Phase 5**: CI/CD pipeline (GitHub Actions), security scanning
6. **Phase 6**: Notifications API, Offers/Payments/Reviews controllers
7. **Phase 7**: Performance testing, load testing, production readiness audit

## License

Private repository — all rights reserved.

## Contact

Repository: https://github.com/Omarzai123/Amin-Cars-Marketplace