package com.carddemo.migration;

import com.carddemo.common.DateUtil;
import com.carddemo.domain.Account;
import com.carddemo.domain.Card;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import java.time.LocalDate;

/**
 * Parser for the 500 byte EBCDIC export records written by CBEXPORT and read by CBIMPORT
 * (copybook CVEXPORT.cpy). Text fields are code page 037, numeric fields are DISPLAY, COMP or COMP-3
 * as declared in the copybook.
 */
public final class ExportRecordParser {

    public static final int LRECL = 500;
    private static final int DATA = 40;

    private ExportRecordParser() {
    }

    /** Header fields EXPORT-REC-TYPE / TIMESTAMP / SEQUENCE-NUM (COMP) / BRANCH-ID / REGION-CODE. */
    public record Header(char type, String timestamp, long sequence, String branch, String region) {
    }

    public static Header header(byte[] r) {
        return new Header(CobolCodec.ebcdic(r, 0, 1).charAt(0), CobolCodec.ebcdic(r, 1, 26),
                CobolCodec.binary(r, 27, 4), CobolCodec.ebcdic(r, 31, 4), CobolCodec.ebcdic(r, 35, 5));
    }

    /** Record type 'C' - EXPORT-CUSTOMER-DATA. */
    public static Customer customer(byte[] r) {
        Cursor c = new Cursor(r);
        Customer cu = new Customer();
        cu.setCustId(c.comp(4));
        cu.setFirstName(c.text(25));
        cu.setMiddleName(c.text(25));
        cu.setLastName(c.text(25));
        cu.setAddrLine1(c.text(50));
        cu.setAddrLine2(c.text(50));
        cu.setAddrLine3(c.text(50));
        cu.setAddrStateCd(c.text(2));
        cu.setAddrCountryCd(c.text(3));
        cu.setAddrZip(c.text(10));
        cu.setPhoneNum1(c.text(15));
        cu.setPhoneNum2(c.text(15));
        cu.setSsn(c.raw(9).strip());
        cu.setGovtIssuedId(c.text(20));
        cu.setDob(c.date(10));
        cu.setEftAccountId(c.text(10));
        cu.setPriCardHolderInd(c.text(1));
        cu.setFicoCreditScore(c.comp3(2, 0).intValue());
        return cu;
    }

    /** Record type 'A' - EXPORT-ACCOUNT-DATA. */
    public static Account account(byte[] r) {
        Cursor c = new Cursor(r);
        Account a = new Account();
        a.setAcctId(CobolCodec.unsigned(c.raw(11)));
        a.setActiveStatus(c.raw(1));
        a.setCurrBal(c.comp3(7, 2));
        a.setCreditLimit(CobolCodec.zoned(c.raw(12), 2));
        a.setCashCreditLimit(c.comp3(7, 2));
        a.setOpenDate(c.date(10));
        a.setExpirationDate(c.date(10));
        a.setReissueDate(c.date(10));
        a.setCurrCycCredit(CobolCodec.zoned(c.raw(12), 2));
        a.setCurrCycDebit(java.math.BigDecimal.valueOf(c.comp(8), 2));
        a.setAddrZip(c.text(10));
        a.setGroupId(c.text(10));
        return a;
    }

    /** Record type 'T' - EXPORT-TRANSACTION-DATA. */
    public static CardTransaction transaction(byte[] r) {
        Cursor c = new Cursor(r);
        CardTransaction t = new CardTransaction();
        t.setTranId(c.raw(16));
        t.setTranTypeCd(c.raw(2));
        t.setTranCatCd((int) CobolCodec.unsigned(c.raw(4)));
        t.setSource(c.text(10));
        t.setDescription(c.text(100));
        t.setAmount(c.comp3(6, 2));
        t.setMerchantId(c.comp(4));
        t.setMerchantName(c.text(50));
        t.setMerchantCity(c.text(50));
        t.setMerchantZip(c.text(10));
        t.setCardNum(c.raw(16));
        t.setOrigTs(DateUtil.parseTimestamp(c.raw(26)));
        t.setProcTs(DateUtil.parseTimestamp(c.raw(26)));
        return t;
    }

    /** Record type 'X' - EXPORT-CARD-XREF-DATA. */
    public static CardXref xref(byte[] r) {
        Cursor c = new Cursor(r);
        String card = c.raw(16);
        long cust = CobolCodec.unsigned(c.raw(9));
        return new CardXref(card, cust, c.comp(8));
    }

    /** Record type 'D' - EXPORT-CARD-DATA. */
    public static Card card(byte[] r) {
        Cursor c = new Cursor(r);
        Card card = new Card();
        card.setCardNum(c.raw(16));
        card.setAcctId(c.comp(8));
        card.setCvvCd((int) c.comp(2));
        card.setEmbossedName(c.text(50));
        card.setExpirationDate(c.date(10));
        card.setActiveStatus(c.raw(1));
        return card;
    }

    private static final class Cursor {
        private final byte[] record;
        private int pos = DATA;

        Cursor(byte[] record) {
            this.record = record;
        }

        String raw(int length) {
            String v = CobolCodec.ebcdic(record, pos, length);
            pos += length;
            return v;
        }

        String text(int length) {
            String v = raw(length).strip();
            return v.isEmpty() ? null : v;
        }

        long comp(int length) {
            long v = CobolCodec.binary(record, pos, length);
            pos += length;
            return v;
        }

        java.math.BigDecimal comp3(int length, int scale) {
            java.math.BigDecimal v = CobolCodec.packed(record, pos, length, scale);
            pos += length;
            return v;
        }

        LocalDate date(int length) {
            String v = raw(length).strip();
            return v.isEmpty() || v.startsWith("0000") ? null : LocalDate.parse(v);
        }
    }
}
