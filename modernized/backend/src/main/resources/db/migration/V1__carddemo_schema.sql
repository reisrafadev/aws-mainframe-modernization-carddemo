-- CardDemo relational schema derived from the VSAM copybooks in app/cpy.
-- Each table notes the source copybook / VSAM cluster (see app/catlg/LISTCAT.txt).

-- CVCUS01Y.cpy  CUSTOMER-RECORD  (AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS, key CUST-ID)
CREATE TABLE customer (
    cust_id                  BIGINT       NOT NULL PRIMARY KEY,
    first_name               VARCHAR(25)  NOT NULL,
    middle_name              VARCHAR(25),
    last_name                VARCHAR(25)  NOT NULL,
    addr_line_1              VARCHAR(50),
    addr_line_2              VARCHAR(50),
    addr_line_3              VARCHAR(50),
    addr_state_cd            VARCHAR(2),
    addr_country_cd          VARCHAR(3),
    addr_zip                 VARCHAR(10),
    phone_num_1              VARCHAR(15),
    phone_num_2              VARCHAR(15),
    ssn                      VARCHAR(9),
    govt_issued_id           VARCHAR(20),
    dob                      DATE,
    eft_account_id           VARCHAR(10),
    pri_card_holder_ind      VARCHAR(1),
    fico_credit_score        INTEGER,
    version                  BIGINT       NOT NULL DEFAULT 0
);

-- CVACT01Y.cpy  ACCOUNT-RECORD  (ACCTDATA.VSAM.KSDS, key ACCT-ID)
CREATE TABLE account (
    acct_id                  BIGINT        NOT NULL PRIMARY KEY,
    active_status            VARCHAR(1)       NOT NULL,
    curr_bal                 NUMERIC(12,2) NOT NULL DEFAULT 0,
    credit_limit             NUMERIC(12,2) NOT NULL DEFAULT 0,
    cash_credit_limit        NUMERIC(12,2) NOT NULL DEFAULT 0,
    open_date                DATE,
    expiration_date          DATE,
    reissue_date             DATE,
    curr_cyc_credit          NUMERIC(12,2) NOT NULL DEFAULT 0,
    curr_cyc_debit           NUMERIC(12,2) NOT NULL DEFAULT 0,
    addr_zip                 VARCHAR(10),
    group_id                 VARCHAR(10),
    version                  BIGINT        NOT NULL DEFAULT 0
);

-- CVACT02Y.cpy  CARD-RECORD  (CARDDATA.VSAM.KSDS, key CARD-NUM, AIX CARD-ACCT-ID)
CREATE TABLE card (
    card_num                 VARCHAR(16)   NOT NULL PRIMARY KEY,
    acct_id                  BIGINT        NOT NULL REFERENCES account (acct_id),
    cvv_cd                   INTEGER,
    embossed_name            VARCHAR(50),
    expiration_date          DATE,
    active_status            VARCHAR(1)       NOT NULL,
    version                  BIGINT        NOT NULL DEFAULT 0
);
CREATE INDEX ix_card_acct ON card (acct_id);

-- CVACT03Y.cpy  CARD-XREF-RECORD  (CARDXREF.VSAM.KSDS, key XREF-CARD-NUM, AIX XREF-ACCT-ID)
CREATE TABLE card_xref (
    card_num                 VARCHAR(16)   NOT NULL PRIMARY KEY,
    cust_id                  BIGINT        NOT NULL REFERENCES customer (cust_id),
    acct_id                  BIGINT        NOT NULL REFERENCES account (acct_id)
);
CREATE INDEX ix_card_xref_acct ON card_xref (acct_id);

-- CVTRA03Y.cpy  TRAN-TYPE-RECORD  (TRANTYPE.VSAM.KSDS)
CREATE TABLE transaction_type (
    tran_type_cd             VARCHAR(2)    NOT NULL PRIMARY KEY,
    description              VARCHAR(50)   NOT NULL
);

-- CVTRA04Y.cpy  TRAN-CAT-RECORD  (TRANCATG.VSAM.KSDS, key TYPE + CAT)
CREATE TABLE transaction_category (
    tran_type_cd             VARCHAR(2)    NOT NULL REFERENCES transaction_type (tran_type_cd),
    tran_cat_cd              INTEGER       NOT NULL,
    description              VARCHAR(50)   NOT NULL,
    PRIMARY KEY (tran_type_cd, tran_cat_cd)
);

-- CVTRA01Y.cpy  TRAN-CAT-BAL-RECORD  (TCATBALF.VSAM.KSDS, key ACCT + TYPE + CAT)
CREATE TABLE transaction_category_balance (
    acct_id                  BIGINT        NOT NULL REFERENCES account (acct_id),
    tran_type_cd             VARCHAR(2)    NOT NULL,
    tran_cat_cd              INTEGER       NOT NULL,
    balance                  NUMERIC(11,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (acct_id, tran_type_cd, tran_cat_cd)
);

-- CVTRA02Y.cpy  DIS-GROUP-RECORD  (DISCGRP.VSAM.KSDS, key GROUP + TYPE + CAT)
CREATE TABLE disclosure_group (
    acct_group_id            VARCHAR(10)   NOT NULL,
    tran_type_cd             VARCHAR(2)    NOT NULL,
    tran_cat_cd              INTEGER       NOT NULL,
    int_rate                 NUMERIC(6,2)  NOT NULL DEFAULT 0,
    PRIMARY KEY (acct_group_id, tran_type_cd, tran_cat_cd)
);

-- CVTRA05Y.cpy  TRAN-RECORD  (TRANSACT.VSAM.KSDS, key TRAN-ID)
CREATE TABLE card_transaction (
    tran_id                  VARCHAR(16)   NOT NULL PRIMARY KEY,
    tran_type_cd             VARCHAR(2)    NOT NULL,
    tran_cat_cd              INTEGER       NOT NULL,
    source                   VARCHAR(10),
    description              VARCHAR(100),
    amount                   NUMERIC(11,2) NOT NULL,
    merchant_id              BIGINT,
    merchant_name            VARCHAR(50),
    merchant_city            VARCHAR(50),
    merchant_zip             VARCHAR(10),
    card_num                 VARCHAR(16)   NOT NULL,
    orig_ts                  TIMESTAMP,
    proc_ts                  TIMESTAMP
);
CREATE INDEX ix_card_transaction_card ON card_transaction (card_num);
CREATE INDEX ix_card_transaction_proc_ts ON card_transaction (proc_ts);

-- CVTRA06Y.cpy  DALYTRAN-RECORD  (DALYTRAN.PS sequential input of CBTRN01C/CBTRN02C).
-- status/reject columns replace the DALYREJS reject file written by CBTRN02C.
CREATE TABLE daily_transaction (
    tran_id                  VARCHAR(16)   NOT NULL PRIMARY KEY,
    tran_type_cd             VARCHAR(2)    NOT NULL,
    tran_cat_cd              INTEGER       NOT NULL,
    source                   VARCHAR(10),
    description              VARCHAR(100),
    amount                   NUMERIC(11,2) NOT NULL,
    merchant_id              BIGINT,
    merchant_name            VARCHAR(50),
    merchant_city            VARCHAR(50),
    merchant_zip             VARCHAR(10),
    card_num                 VARCHAR(16)   NOT NULL,
    orig_ts                  TIMESTAMP,
    proc_ts                  TIMESTAMP,
    status                   VARCHAR(10)   NOT NULL DEFAULT 'PENDING',
    reject_code              INTEGER,
    reject_reason            VARCHAR(100),
    processed_at             TIMESTAMP
);
CREATE INDEX ix_daily_transaction_status ON daily_transaction (status);

-- CSUSR01Y.cpy  SEC-USER-DATA  (USRSEC.VSAM.KSDS, key SEC-USR-ID). Passwords are stored BCrypt-hashed.
CREATE TABLE user_security (
    usr_id                   VARCHAR(8)    NOT NULL PRIMARY KEY,
    first_name               VARCHAR(20)   NOT NULL,
    last_name                VARCHAR(20)   NOT NULL,
    password_hash            VARCHAR(100)  NOT NULL,
    usr_type                 VARCHAR(1)       NOT NULL,
    CONSTRAINT ck_user_security_type CHECK (usr_type IN ('A', 'U'))
);

-- Bill payments made through COBIL00C. The legacy program only writes a TRAN-RECORD
-- (type 02 / category 2); this table keeps an explicit, queryable payment ledger.
CREATE TABLE bill_payment (
    payment_id               BIGINT        GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    acct_id                  BIGINT        NOT NULL REFERENCES account (acct_id),
    card_num                 VARCHAR(16)   NOT NULL,
    tran_id                  VARCHAR(16)   NOT NULL REFERENCES card_transaction (tran_id),
    amount                   NUMERIC(12,2) NOT NULL,
    payment_ts               TIMESTAMP     NOT NULL,
    usr_id                   VARCHAR(8)
);
CREATE INDEX ix_bill_payment_acct ON bill_payment (acct_id);

-- Output of batch jobs / report requests (replaces the GDG report datasets).
CREATE TABLE batch_report (
    report_id                BIGINT        GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    job_name                 VARCHAR(60)   NOT NULL,
    report_name              VARCHAR(60)   NOT NULL,
    file_name                VARCHAR(200)  NOT NULL,
    content_type             VARCHAR(40)   NOT NULL,
    content                  TEXT          NOT NULL,
    job_execution_id         BIGINT,
    requested_by             VARCHAR(8),
    created_at               TIMESTAMP     NOT NULL
);
