# Khmer Culture API

A Java 17 and Spring Boot REST API for Khmer cultural heritage records. It
stores festivals, food, crafts, dance, music, sites, customs, and other records
in PostgreSQL.

## Run locally

Install Java 17+ and PostgreSQL 18 (Maven is not needed; the wrapper downloads it). Create the database once, using your own
password:

```sql
CREATE ROLE khmer_culture LOGIN PASSWORD 'your-password';
CREATE DATABASE khmer_culture OWNER khmer_culture;
```

Put the password in `admin.local.properties` in the project directory (ignored by git), or set
`DATABASE_PASSWORD`:

```properties
spring.datasource.password=your-password
```

Then run:

```bash
./mvnw spring-boot:run
```

On Windows, use `.\mvnw` instead of `./mvnw`.

The API listens at `http://localhost:8080` and creates its tables on startup.

Run the tests with the command below. They start their own temporary PostgreSQL, so they need no
database setup:

```bash
./mvnw test
```

## Project structure

```text
src/main/java/com/khmerculture/api
├── KhmerCultureApplication.java   Entry point
├── common/                        Shared by all features
│   ├── ApiError.java              JSON body for every error response
│   ├── GlobalExceptionHandler.java Maps exceptions to HTTP status + ApiError
│   ├── NotFoundException.java     Thrown for missing resources (404)
│   └── PageResponse.java          Paged list response
├── config/                        CORS settings
├── health/                        GET /health
└── record/                        Cultural heritage records
    ├── controller/                HTTP routes; no business logic
    ├── dto/                       Request bodies and their validation
    ├── model/                     Category, CultureRecord, search criteria
    ├── repository/                SQL for the records table
    ├── service/                   Business rules (not-found, paging)
    └── seed/                      Loads sample data into an empty database
```

A request flows **controller → service → repository**. Controllers only map
HTTP to service calls, services hold the rules, and repositories hold the SQL.
Tests mirror the same packages under `src/test/java`.

## Configuration

| Variable | Default | Purpose |
| --- | --- | --- |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/khmer_culture` | JDBC URL for the PostgreSQL database |
| `DATABASE_USERNAME` | `khmer_culture` | Database user |
| `DATABASE_PASSWORD` | (empty) | Database password |
| `CORS_ORIGINS` | `http://localhost:3000,http://localhost:5173` | Comma-separated frontend origins |
| `SEED_SAMPLE_DATA` | `true` | Add sample records when the database is empty |

## Sample data

On startup, if the database has no records, the API adds 18 sample records
from [`sample-records.json`](src/main/resources/sample-records.json). They
cover every category, for example Khmer New Year, Fish Amok, Hol silk, Apsara
dance, Chapei Dang Veng, and Angkor Wat, and their tags include the Khmer name.
A database that already has records is left unchanged. To start with an empty
database instead, set `SEED_SAMPLE_DATA=false`. To reload the samples, stop the
API, run `TRUNCATE records RESTART IDENTITY;` in the database, and start it again.

## Routes

| Method | Route | Description |
| --- | --- | --- |
| GET | `/health` | Health check |
| GET | `/api/v1/records` | List/search; supports `q`, `category`, `province`, `limit`, `offset` |
| GET | `/api/v1/records/random` | One random record; optional `category` |
| GET | `/api/v1/records/{id}` | Get one record |
| POST | `/api/v1/records` | Create a record |
| PUT | `/api/v1/records/{id}` | Replace a record |
| DELETE | `/api/v1/records/{id}` | Delete a record |
| GET | `/api/v1/categories` | Every category with its record count |
| GET | `/api/v1/provinces` | Provinces in use with record counts, most first |
| GET | `/api/v1/tags` | Tags in use with record counts, most first |

| GET | `/api/v1/items` | All cultural items for the apps; supports `q`, `category`, `featured` |
| GET | `/api/v1/items/{id}` | One item, e.g. `angkor_wat` (id ignores case) |
| GET | `/api/v1/items/categories` | The 10 item categories with English/Khmer names and counts |

The three browse routes return a list of `{ "name": "...", "count": 3 }`.

### Items for the apps

The Android app (`khmer_calture`) and Flutter app (`khmer_calture_flutter`) have no content of
their own: they load all 43 items from `/api/v1/items` at startup, in the JSON shape of
[`culture-items.json`](src/main/resources/culture-items.json). That file fills the `items` table
the first time the API starts; after that the database is the source. Categories are
`ARCHITECTURE`, `DANCE`, `FINE_ARTS`, `CLOTHING`, `FESTIVALS`, `CUISINE`, `INSTRUMENTS`,
`MARTIAL_ARTS`, `LITERATURE` and `BELIEFS`.
`/records/random` returns `404` when no record matches.

Categories: `festival`, `food`, `craft`, `dance`, `music`, `site`, `custom`,
and `other`.

Example create request:

```json
{
  "title": "Khmer New Year",
  "category": "festival",
  "description": "A traditional celebration marking the Khmer New Year.",
  "province": "Phnom Penh",
  "tags": ["new year", "tradition"]
}
```

`title` and `category` are required; `description`, `province`, and `tags` are
optional. A successful create returns `201 Created` with the stored record
(including `id`, `createdAt`, and `updatedAt`) and a `Location` header.

### Listing and search

- `q` matches title, description, province, and tags (substring match).
- `category` filters by exact category; `province` matches ignoring case.
- `limit` defaults to 20 (1–100); `offset` defaults to 0.

```json
{ "items": [ ... ], "total": 42, "limit": 20, "offset": 0 }
```

### Errors

Errors return JSON with a message and any details, for example a `400`:

```json
{ "error": "Validation failed", "details": ["title: must not be blank"] }
```
