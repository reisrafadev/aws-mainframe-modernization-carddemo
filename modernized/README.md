# CardDemo – modernized (Spring Boot + React)

A Java 17 / Spring Boot backend and a Vite + React + TypeScript frontend that reproduce the CardDemo
mainframe application. The COBOL, BMS, JCL and data under `../app` are only read, never modified.

```
modernized/
├── backend/            Spring Boot 3.3 (Maven, package com.carddemo)
│   ├── src/main/resources/db/migration   Flyway schema (V1__carddemo_schema.sql)
│   └── src/main/java/com/carddemo
│       ├── auth, security      COSGN00C sign-on, JWT, Spring Security
│       ├── menu                COMEN01C / COADM01C
│       ├── account, card       COACTVWC, COACTUPC, COCRDLIC, COCRDSLC, COCRDUPC
│       ├── transaction         COTRN00C – COTRN02C
│       ├── billing, report     COBIL00C, CORPT00C
│       ├── user                COUSR00C – COUSR03C
│       ├── batch               Spring Batch jobs + scheduler for CBTRN0xC, CBACT0xC, CBSTM03A/B, CBCUS01C
│       ├── migration           ASCII / EBCDIC / CBEXPORT importer (COMP, COMP-3, zoned decimal)
│       └── common              CSUTLDTC DateUtil, COBOL edits, lookup codes, error model
├── frontend/           Vite + React 18 + React Router + TanStack Query
├── docs/TRACEABILITY.md  COBOL program → endpoint → screen mapping
└── docker-compose.yml  PostgreSQL + backend + frontend
```

## Run with Docker Compose

```bash
cd modernized
docker compose up --build
```

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 (opens `/CC00`, the sign-on screen) |
| Backend API | http://localhost:8080/api |
| PostgreSQL | localhost:5432, database/user `carddemo` |

On first start the backend runs the Flyway migration, loads the legacy datasets from `../app/data` when the database is
empty and runs the CBTRN02C posting job once over the daily transactions (262 posted, 38 rejected with code 102 on the
shipped data). Users come from the USRSEC dataset; their passwords are hashed with BCrypt on import. The shipped sample
users are `ADMIN001`…`ADMIN005` (admin) and `USER0001`…`USER0005` (regular), with the password defined in that
dataset (`PASSWORD`).

Environment variables (see `backend/src/main/resources/application.yml`):

| Variable | Default | Purpose |
|----------|---------|---------|
| `CARDDEMO_IMPORT_SOURCE` | `ascii` | `ascii` (`app/data/ASCII`), `ebcdic` (`app/data/EBCDIC/*.PS`, CP037) or `export` (CBEXPORT file) |
| `CARDDEMO_IMPORT_FORCE` | `false` | Clear the business tables and reload on every start |
| `CARDDEMO_IMPORT_POST_DAILY` | `true` | Run CBTRN02C posting after an ASCII/EBCDIC load |
| `CARDDEMO_IMPORT_EXIT` | `false` | Exit after importing (one-shot migration run) |
| `JWT_SECRET` | random per start | Base64 HMAC key (≥ 256 bits); set it so tokens survive restarts |
| `JWT_EXPIRATION_MINUTES` | `60` | Token lifetime |
| `CARDDEMO_BATCH_SCHEDULING_ENABLED` | `true` | Enable the Spring Scheduler triggers |
| `CRON_*` | nightly cycle | Cron expressions per job |
| `CARDDEMO_BATCH_OUTPUT_DIR` | `./batch-output` | Report files |

## Run locally (without Docker for the apps)

Requirements: JDK 17, Maven 3.9, Node 20, PostgreSQL 16.

```bash
docker run -d --name carddemo-pg -e POSTGRES_DB=carddemo -e POSTGRES_USER=carddemo -e POSTGRES_PASSWORD=carddemo -p 5432:5432 postgres:16-alpine

cd modernized/backend
mvn spring-boot:run            # http://localhost:8080, imports ../../app/data/ASCII on first start

cd ../frontend
npm install
npm run dev                    # http://localhost:5173, proxies /api to :8080
```

### Data migration only

```bash
cd modernized/backend
mvn spring-boot:run -Dspring-boot.run.arguments="--carddemo.import.source=export --carddemo.import.force=true --carddemo.import.exit-after-import=true"
```

## Tests

```bash
cd modernized/backend && mvn test        # JUnit + MockMvc against H2, loaded from app/data
cd modernized/frontend && npm test && npm run build
```

Backend tests cover the COBOL codecs (COMP-3, binary, zoned decimal, CP037), parsing of every shipped ASCII/EBCDIC/export
dataset, CSUTLDTC date rules, sign-on messages and routing, menus, user CRUD, account/card view and update validations,
transactions, bill payment, CBTRN02C posting/rejects and report submission.

## Batch jobs

| Job | Legacy | Trigger |
|-----|--------|---------|
| `transactionValidationJob` | CBTRN01C | cron / API |
| `transactionPostingJob` | CBTRN02C (POSTTRAN) | cron / API / after import |
| `transactionReportJob` | CBTRN03C (TRANREPT) | cron / API / CR00 screen |
| `interestCalculationJob` | CBACT04C (INTCALC) | cron / API |
| `statementJob` | CBSTM03A + CBSTM03B (CREASTMT) | cron / API |
| `accountReportJob` | CBACT01C, CBACT02C, CBACT03C | cron / API |
| `customerLoadJob` | CBCUS01C | API |

Admins can launch jobs from the **Batch jobs** link on the Admin Menu (`/CBAT`) or with
`POST /api/batch/jobs/{jobName}`.

## Navigation

Each CICS transaction id is a route: `/CC00` sign-on, `/CM00` main menu, `/CA00` admin menu, `/CAVW`, `/CAUP`, `/CCLI`,
`/CCDL`, `/CCUP`, `/CT00`, `/CT01`, `/CT02`, `/CB00`, `/CR00`, `/CU00`–`/CU03`. Screens keep the BMS layout and PF keys
(ENTER, F3, F4, F5, F7, F8, F12 work on the keyboard and as buttons) and show validation messages on the ERRMSG line using
the original COBOL texts. See [docs/TRACEABILITY.md](docs/TRACEABILITY.md).
