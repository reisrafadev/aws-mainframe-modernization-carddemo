package com.carddemo.migration;

import static org.assertj.core.api.Assertions.assertThat;

import com.carddemo.domain.Account;
import com.carddemo.domain.Card;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.Customer;
import com.carddemo.domain.DailyTransaction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Parses the real CardDemo datasets shipped in app/data. */
class LegacyDatasetParsingTest {

    static final Path DATA = Path.of("../../app/data");

    private static List<String> ascii(String file) throws Exception {
        return Files.readAllLines(DATA.resolve("ASCII").resolve(file), StandardCharsets.US_ASCII);
    }

    @Test
    void parsesAsciiAccount() throws Exception {
        Account a = LegacyRecordParser.account(ascii("acctdata.txt").get(0));
        assertThat(a.getAcctId()).isEqualTo(1L);
        assertThat(a.getActiveStatus()).isEqualTo("Y");
        assertThat(a.getCurrBal()).isEqualByComparingTo("194.00");
        assertThat(a.getCreditLimit()).isEqualByComparingTo("2020.00");
        assertThat(a.getCashCreditLimit()).isEqualByComparingTo("1020.00");
        assertThat(a.getOpenDate()).hasToString("2014-11-20");
        // The shipped data carries the group code in the ACCT-ADDR-ZIP positions; ACCT-GROUP-ID is blank.
        assertThat(a.getAddrZip()).isEqualTo("A000000000");
        assertThat(a.getGroupId()).isNull();
    }

    @Test
    void parsesAsciiCustomerCardAndTransaction() throws Exception {
        Customer c = LegacyRecordParser.customer(ascii("custdata.txt").get(0));
        assertThat(c.getCustId()).isEqualTo(1L);
        assertThat(c.getFirstName()).isEqualTo("Immanuel");
        assertThat(c.getAddrStateCd()).isEqualTo("NC");
        assertThat(c.getSsn()).hasSize(9);
        assertThat(c.getFicoCreditScore()).isEqualTo(274);

        Card card = LegacyRecordParser.card(ascii("carddata.txt").get(0));
        assertThat(card.getCardNum()).hasSize(16).containsOnlyDigits();
        assertThat(card.getActiveStatus()).isIn("Y", "N");

        DailyTransaction t = LegacyRecordParser.dailyTransaction(ascii("dailytran.txt").get(0));
        assertThat(t.getTranId()).isEqualTo("0000000000683580");
        assertThat(t.getTranTypeCd()).isEqualTo("01");
        assertThat(t.getAmount()).isEqualByComparingTo("504.77");
        assertThat(t.getOrigTs()).isNotNull();
    }

    @Test
    void parsesReferenceFiles() throws Exception {
        assertThat(ascii("trantype.txt")).hasSize(7);
        assertThat(LegacyRecordParser.transactionType(ascii("trantype.txt").get(0)).getDescription())
                .isEqualTo("Purchase");
        assertThat(LegacyRecordParser.disclosureGroup(ascii("discgrp.txt").get(0)).getIntRate())
                .isEqualByComparingTo("15.00");
    }

    @Test
    void ebcdicFixedBlockMatchesAscii() throws Exception {
        List<String> ebcdic = LegacyDataImporter.records(DATA.resolve("EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS"),
                CobolCodec.EBCDIC, true, LegacyRecordParser.ACCOUNT_LRECL);
        Account fromEbcdic = LegacyRecordParser.account(ebcdic.get(0));
        Account fromAscii = LegacyRecordParser.account(ascii("acctdata.txt").get(0));
        assertThat(fromEbcdic.getAcctId()).isEqualTo(fromAscii.getAcctId());
        assertThat(fromEbcdic.getCurrBal()).isEqualByComparingTo(fromAscii.getCurrBal());
        assertThat(fromEbcdic.getCreditLimit()).isEqualByComparingTo(fromAscii.getCreditLimit());
    }

    @Test
    void parsesUsrsec() {
        List<String> users = LegacyDataImporter.records(DATA.resolve("EBCDIC/AWS.M2.CARDDEMO.USRSEC.PS"),
                CobolCodec.EBCDIC, true, LegacyRecordParser.USRSEC_LRECL);
        LegacyRecordParser.LegacyUser admin = LegacyRecordParser.user(users.get(0));
        assertThat(admin.userId()).isEqualTo("ADMIN001");
        assertThat(admin.password()).isEqualTo("PASSWORD");
        assertThat(admin.userType()).isEqualTo("A");
    }

    @Test
    void parsesCbexportFileWithCompAndComp3Fields() throws Exception {
        byte[] data = Files.readAllBytes(DATA.resolve("EBCDIC/AWS.M2.CARDDEMO.EXPORT.DATA.PS"));
        Map<Character, Integer> types = new HashMap<>();
        Account firstAccount = null;
        Card firstCard = null;
        CardTransaction firstTran = null;
        for (int off = 0; off + 500 <= data.length; off += 500) {
            byte[] rec = java.util.Arrays.copyOfRange(data, off, off + 500);
            ExportRecordParser.Header h = ExportRecordParser.header(rec);
            types.merge(h.type(), 1, Integer::sum);
            if (h.type() == 'A' && firstAccount == null) {
                firstAccount = ExportRecordParser.account(rec);
            } else if (h.type() == 'D' && firstCard == null) {
                firstCard = ExportRecordParser.card(rec);
            } else if (h.type() == 'T' && firstTran == null) {
                firstTran = ExportRecordParser.transaction(rec);
            }
        }
        assertThat(types).containsEntry('C', 50).containsEntry('A', 50).containsEntry('X', 50)
                .containsEntry('T', 300).containsEntry('D', 50);
        assertThat(firstAccount.getAcctId()).isEqualTo(1L);
        assertThat(firstAccount.getCreditLimit()).isEqualByComparingTo("2020.00");
        assertThat(firstAccount.getCashCreditLimit()).isEqualByComparingTo("1020.00");
        assertThat(firstCard.getAcctId()).isEqualTo(50L);
        assertThat(firstCard.getCvvCd()).isEqualTo(747);
        assertThat(firstTran.getTranId()).isEqualTo("0000000000683580");
        assertThat(firstTran.getAmount()).isEqualByComparingTo("504.77");
        assertThat(firstTran.getMerchantId()).isEqualTo(800000000L);
    }
}
