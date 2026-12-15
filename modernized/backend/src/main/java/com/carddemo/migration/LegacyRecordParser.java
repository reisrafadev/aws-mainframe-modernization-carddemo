package com.carddemo.migration;

import com.carddemo.domain.Account;
import com.carddemo.domain.Card;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import com.carddemo.domain.DailyTransaction;
import com.carddemo.domain.DisclosureGroup;
import com.carddemo.domain.TransactionCategory;
import com.carddemo.domain.TransactionCategoryBalance;
import com.carddemo.domain.TransactionType;

/**
 * Parses the fixed-width text records of the CardDemo sequential / VSAM unload files
 * (app/data/ASCII, or app/data/EBCDIC decoded with code page 037). Field order and lengths
 * follow the copybooks referenced on each method.
 */
public final class LegacyRecordParser {

    /** Record lengths (LRECL) from app/catlg/LISTCAT.txt and the copybooks. */
    public static final int ACCOUNT_LRECL = 300;
    public static final int CARD_LRECL = 150;
    public static final int XREF_LRECL = 50;
    public static final int CUSTOMER_LRECL = 500;
    public static final int TRAN_LRECL = 350;
    public static final int DISCGRP_LRECL = 50;
    public static final int TCATBAL_LRECL = 50;
    public static final int TRANTYPE_LRECL = 60;
    public static final int TRANCATG_LRECL = 60;
    public static final int USRSEC_LRECL = 80;

    private LegacyRecordParser() {
    }

    /** User record before password hashing. */
    public record LegacyUser(String userId, String firstName, String lastName, String password, String userType) {
    }

    /** CVACT01Y ACCOUNT-RECORD. */
    public static Account account(String record) {
        FixedRecord r = new FixedRecord(record);
        Account a = new Account();
        a.setAcctId(r.n(11));
        a.setActiveStatus(r.x(1));
        a.setCurrBal(r.s(12, 2));
        a.setCreditLimit(r.s(12, 2));
        a.setCashCreditLimit(r.s(12, 2));
        a.setOpenDate(r.date(10));
        a.setExpirationDate(r.date(10));
        a.setReissueDate(r.date(10));
        a.setCurrCycCredit(r.s(12, 2));
        a.setCurrCycDebit(r.s(12, 2));
        a.setAddrZip(r.xTrim(10));
        a.setGroupId(r.xTrim(10));
        return a;
    }

    /** CVACT02Y CARD-RECORD. */
    public static Card card(String record) {
        FixedRecord r = new FixedRecord(record);
        Card c = new Card();
        c.setCardNum(r.x(16));
        c.setAcctId(r.n(11));
        c.setCvvCd((int) r.n(3));
        c.setEmbossedName(r.xTrim(50));
        c.setExpirationDate(r.date(10));
        c.setActiveStatus(r.x(1));
        return c;
    }

    /** CVACT03Y CARD-XREF-RECORD. */
    public static CardXref xref(String record) {
        FixedRecord r = new FixedRecord(record);
        return new CardXref(r.x(16), r.n(9), r.n(11));
    }

    /** CVCUS01Y CUSTOMER-RECORD. */
    public static Customer customer(String record) {
        FixedRecord r = new FixedRecord(record);
        Customer c = new Customer();
        c.setCustId(r.n(9));
        c.setFirstName(r.xTrim(25));
        c.setMiddleName(r.xTrim(25));
        c.setLastName(r.xTrim(25));
        c.setAddrLine1(r.xTrim(50));
        c.setAddrLine2(r.xTrim(50));
        c.setAddrLine3(r.xTrim(50));
        c.setAddrStateCd(r.xTrim(2));
        c.setAddrCountryCd(r.xTrim(3));
        c.setAddrZip(r.xTrim(10));
        c.setPhoneNum1(r.xTrim(15));
        c.setPhoneNum2(r.xTrim(15));
        c.setSsn(r.x(9).strip());
        c.setGovtIssuedId(r.xTrim(20));
        c.setDob(r.date(10));
        c.setEftAccountId(r.xTrim(10));
        c.setPriCardHolderInd(r.xTrim(1));
        c.setFicoCreditScore((int) r.n(3));
        return c;
    }

    /** CVTRA06Y DALYTRAN-RECORD (same layout as CVTRA05Y TRAN-RECORD). */
    public static DailyTransaction dailyTransaction(String record) {
        FixedRecord r = new FixedRecord(record);
        DailyTransaction t = new DailyTransaction();
        t.setTranId(r.x(16));
        t.setTranTypeCd(r.x(2));
        t.setTranCatCd((int) r.n(4));
        t.setSource(r.xTrim(10));
        t.setDescription(r.xTrim(100));
        t.setAmount(r.s(11, 2));
        t.setMerchantId(r.n(9));
        t.setMerchantName(r.xTrim(50));
        t.setMerchantCity(r.xTrim(50));
        t.setMerchantZip(r.xTrim(10));
        t.setCardNum(r.x(16));
        t.setOrigTs(r.timestamp(26));
        t.setProcTs(r.timestamp(26));
        return t;
    }

    /** CVTRA02Y DIS-GROUP-RECORD. */
    public static DisclosureGroup disclosureGroup(String record) {
        FixedRecord r = new FixedRecord(record);
        String group = r.x(10).strip();
        String type = r.x(2);
        int cat = (int) r.n(4);
        return new DisclosureGroup(group, type, cat, r.s(6, 2));
    }

    /** CVTRA01Y TRAN-CAT-BAL-RECORD. */
    public static TransactionCategoryBalance categoryBalance(String record) {
        FixedRecord r = new FixedRecord(record);
        long acct = r.n(11);
        String type = r.x(2);
        int cat = (int) r.n(4);
        return new TransactionCategoryBalance(acct, type, cat, r.s(11, 2));
    }

    /** CVTRA03Y TRAN-TYPE-RECORD. */
    public static TransactionType transactionType(String record) {
        FixedRecord r = new FixedRecord(record);
        return new TransactionType(r.x(2), r.x(50).strip());
    }

    /** CVTRA04Y TRAN-CAT-RECORD. */
    public static TransactionCategory transactionCategory(String record) {
        FixedRecord r = new FixedRecord(record);
        String type = r.x(2);
        int cat = (int) r.n(4);
        return new TransactionCategory(type, cat, r.x(50).strip());
    }

    /** CSUSR01Y SEC-USER-DATA. */
    public static LegacyUser user(String record) {
        FixedRecord r = new FixedRecord(record);
        return new LegacyUser(r.x(8).strip(), r.x(20).strip(), r.x(20).strip(), r.x(8).strip(), r.x(1).strip());
    }
}
