package com.carddemo.batch;

/** Spring Batch job names and the legacy programs / JCL members they replace. */
public final class BatchJobs {

    /** CBTRN01C (POSTTRAN pre-validation). */
    public static final String TRANSACTION_VALIDATION = "transactionValidationJob";
    /** CBTRN02C (JCL POSTTRAN). */
    public static final String TRANSACTION_POSTING = "transactionPostingJob";
    /** CBTRN03C (JCL TRANREPT, submitted online by CORPT00C). */
    public static final String TRANSACTION_REPORT = "transactionReportJob";
    /** CBACT04C (JCL INTCALC). */
    public static final String INTEREST_CALCULATION = "interestCalculationJob";
    /** CBSTM03A + CBSTM03B (JCL CREASTMT). */
    public static final String STATEMENTS = "statementJob";
    /** CBACT01C, CBACT02C, CBACT03C (JCL READACCT, READCARD, READXREF). */
    public static final String ACCOUNT_REPORTS = "accountReportJob";
    /** CBCUS01C (JCL READCUST) - customer file load and listing. */
    public static final String CUSTOMER_LOAD = "customerLoadJob";

    private BatchJobs() {
    }
}
