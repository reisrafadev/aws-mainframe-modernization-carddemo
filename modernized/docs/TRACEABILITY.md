# COBOL → REST → React traceability

Every legacy artefact replaced by the modernized application, and where its logic now lives.
Backend paths are relative to `backend/src/main/java/com/carddemo`, frontend paths to `frontend/src`.
The original sources under `app/` are unchanged.

## Online programs (CICS)

| Tran | COBOL program | BMS map | REST endpoint(s) | Backend class | React route / screen |
|------|---------------|---------|------------------|---------------|----------------------|
| CC00 | COSGN00C | COSGN00 | `POST /api/auth/signon`, `GET /api/auth/me` | `auth/AuthService` | `/CC00` `screens/Signon.tsx` |
| CM00 | COMEN01C (+ COMEN02Y) | COMEN01 | `GET /api/menu/main`, `POST /api/menu/main/select` | `menu/MenuService` | `/CM00` `screens/MainMenu.tsx` |
| CA00 | COADM01C (+ COADM02Y) | COADM01 | `GET /api/menu/admin`, `POST /api/menu/admin/select` | `menu/MenuService` | `/CA00` `screens/AdminMenu.tsx` |
| CAVW | COACTVWC | COACTVW | `GET /api/accounts/{acct}` | `account/AccountService` | `/CAVW?acct=` `screens/AccountView.tsx` |
| CAUP | COACTUPC | COACTUP | `GET /api/accounts/{acct}`, `POST /api/accounts/{acct}/validate` (ENTER), `PUT /api/accounts/{acct}` (F5) | `account/AccountService`, `account/AccountUpdateValidator` | `/CAUP?acct=` `screens/AccountUpdate.tsx` |
| CCLI | COCRDLIC | COCRDLI | `GET /api/cards?accountId=&cardNumber=&page=` (7 rows) | `card/CardService` | `/CCLI` `screens/CardList.tsx` |
| CCDL | COCRDSLC | COCRDSL | `GET /api/cards/{card}?accountId=` | `card/CardService` | `/CCDL?acct=&card=` `screens/CardDetail.tsx` |
| CCUP | COCRDUPC | COCRDUP | `POST /api/cards/{card}/validate` (ENTER), `PUT /api/cards/{card}` (F5) | `card/CardService` | `/CCUP?acct=&card=` `screens/CardUpdate.tsx` |
| CT00 | COTRN00C | COTRN00 | `GET /api/transactions?startTransactionId=&page=` (10 rows) | `transaction/TransactionService` | `/CT00` `screens/TransactionList.tsx` |
| CT01 | COTRN01C | COTRN01 | `GET /api/transactions/{id}` | `transaction/TransactionService` | `/CT01?id=` `screens/TransactionView.tsx` |
| CT02 | COTRN02C | COTRN02 | `POST /api/transactions` | `transaction/TransactionService` | `/CT02` `screens/TransactionAdd.tsx` |
| CB00 | COBIL00C | COBIL00 | `GET /api/bill-payments/{acct}`, `POST /api/bill-payments` | `billing/BillPaymentService` | `/CB00` `screens/BillPayment.tsx` |
| CR00 | CORPT00C | CORPT00 | `POST /api/reports/transactions` (submits CBTRN03C), `GET /api/reports`, `GET /api/reports/{id}` | `report/ReportService` | `/CR00` `screens/Reports.tsx` |
| CU00 | COUSR00C | COUSR00 | `GET /api/users?startUserId=&page=` (10 rows) | `user/UserService` | `/CU00` `screens/UserList.tsx` |
| CU01 | COUSR01C | COUSR01 | `POST /api/users` | `user/UserService` | `/CU01` `screens/UserAdd.tsx` |
| CU02 | COUSR02C | COUSR02 | `GET /api/users/{id}`, `PUT /api/users/{id}` | `user/UserService` | `/CU02?id=` `screens/UserUpdate.tsx` |
| CU03 | COUSR03C | COUSR03 | `GET /api/users/{id}`, `DELETE /api/users/{id}` | `user/UserService` | `/CU03?id=` `screens/UserDelete.tsx` |
| CPVS | COPAUS0C (optional IMS/DB2 module) | COPAU00 | — (listed in menu as not installed) | `menu/MenuOption` | — |

PF keys are kept: ENTER submits, F3 returns to the calling program (COMMAREA `CDEMO-FROM-PROGRAM` → router state),
F4 clears, F5 saves/deletes, F7/F8 page, F12 cancels. Admin-only programs (COADM01C, COUSR0*) are enforced by
`security/SecurityConfig` (role `ADMIN`, user type `A`) and the frontend route guard in `routes.tsx`.

## Batch programs (JCL)

| JCL | COBOL program | Spring Batch job | Schedule property (default) | Output |
|-----|---------------|------------------|-----------------------------|--------|
| — | CBTRN01C | `transactionValidationJob` | `CRON_TRANSACTION_VALIDATION` (01:00) | validation report |
| POSTTRAN | CBTRN02C | `transactionPostingJob` | `CRON_TRANSACTION_POSTING` (01:15) | `card_transaction`, balances, `DALYREJS` report (codes 100–103) |
| TRANREPT | CBTRN03C | `transactionReportJob` (also via CR00) | `CRON_TRANSACTION_REPORT` (01:30) | TRANREPT text report, 20 lines/page |
| INTCALC | CBACT04C | `interestCalculationJob` | `CRON_INTEREST_CALCULATION` (1st of month 02:00) | interest transactions, `(TRAN-CAT-BAL × DIS-INT-RATE) / 1200` |
| CREASTMT | CBSTM03A + CBSTM03B | `statementJob` | `CRON_STATEMENTS` (1st of month 02:30) | STATEMNT text + HTML |
| READACCT / READCARD / READXREF | CBACT01C, CBACT02C, CBACT03C | `accountReportJob` | `CRON_ACCOUNT_REPORTS` | listings |
| READCUST / CUSTFILE | CBCUS01C | `customerLoadJob` | manual | customer load + listing |
| CBEXPORT / CBIMPORT | CBEXPORT, CBIMPORT | startup importer (`migration/LegacyDataImporter`) | `CARDDEMO_IMPORT_SOURCE=export` | relational tables |

Jobs are listed and launched through `GET/POST /api/batch/jobs` (admin) and the `/CBAT` screen linked from the Admin Menu.
Generated reports are stored in `batch_report` and on disk under `CARDDEMO_BATCH_OUTPUT_DIR`.

## Copybooks → tables

| Copybook | Legacy file (VSAM KSDS) | Table | Key |
|----------|-------------------------|-------|-----|
| CVCUS01Y | CUSTDATA | `customer` | `cust_id` |
| CVACT01Y | ACCTDATA | `account` | `acct_id` |
| CVACT02Y | CARDDATA (+ AIX on account) | `card` | `card_num` |
| CVACT03Y | CARDXREF (+ AIX on account) | `card_xref` | `card_num` |
| CVTRA01Y | TCATBALF | `transaction_category_balance` | (`acct_id`, `type_cd`, `cat_cd`) |
| CVTRA02Y | DISCGRP | `disclosure_group` | (`group_id`, `type_cd`, `cat_cd`) |
| CVTRA03Y | TRANTYPE | `transaction_type` | `type_cd` |
| CVTRA04Y | TRANCATG | `transaction_category` | (`type_cd`, `cat_cd`) |
| CVTRA05Y | TRANSACT | `card_transaction` | `tran_id` |
| CVTRA06Y | DALYTRAN | `daily_transaction` | `tran_id` |
| CSUSR01Y | USRSEC | `user_security` (BCrypt password) | `usr_id` |
| — (COBIL00C writes TRANSACT) | — | `bill_payment` (+ `card_transaction` row) | `payment_id` |
| CVEXPORT | EXPORT.DATA | importer only | — |

## Shared routines

| COBOL | Java | TypeScript |
|-------|------|------------|
| CSUTLDTC (CEEDAYS wrapper), CSUTLDPY/CSUTLDWY date edits | `common/DateUtil`, `common/DateEdits` | `lib/validation.ts` (`isValidDate`, `editDateParts`, `editIsoDate`) |
| CSLKPCDY (area codes, US states, state/ZIP) | `common/LookupCodes` | server-side |
| NUMVAL-C / PIC editing / LOW-VALUES handling | `common/Cobol` | `lib/format.ts` |
| COMP, COMP-3, zoned overpunch, EBCDIC CP037 | `migration/CobolCodec` | — |
| CSMSG01Y / CSMSG02Y messages | `common/BusinessException` + `ApiError` | `components/useScreenMessage.ts` |
| COCOM01Y COMMAREA | JWT claims + router state | `routes.tsx` (`useXctl`) |
