package com.carddemo.migration;

import com.carddemo.auth.AuthService;
import com.carddemo.domain.Account;
import com.carddemo.domain.Card;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import com.carddemo.domain.DailyTransaction;
import com.carddemo.domain.UserSecurity;
import com.carddemo.migration.LegacyRecordParser.LegacyUser;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.CustomerRepository;
import com.carddemo.repository.DailyTransactionRepository;
import com.carddemo.repository.DisclosureGroupRepository;
import com.carddemo.repository.TransactionCategoryBalanceRepository;
import com.carddemo.repository.TransactionCategoryRepository;
import com.carddemo.repository.TransactionTypeRepository;
import com.carddemo.repository.UserSecurityRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads the legacy CardDemo datasets into PostgreSQL. Three sources are supported:
 * <ul>
 *   <li>{@code ascii}: the line sequential unloads in app/data/ASCII</li>
 *   <li>{@code ebcdic}: the fixed-block EBCDIC (cp037) unloads in app/data/EBCDIC</li>
 *   <li>{@code export}: the CBEXPORT multi-record file (CVEXPORT.cpy, COMP / COMP-3 fields) as read by CBIMPORT,
 *       combined with the reference files (types, categories, disclosure groups, balances) from app/data/ASCII</li>
 * </ul>
 * Security users always come from the USRSEC unload; passwords are stored BCrypt-hashed.
 */
@Service
public class LegacyDataImporter {

    private static final Logger log = LoggerFactory.getLogger(LegacyDataImporter.class);

    private final JdbcTemplate jdbc;
    private final CustomerRepository customers;
    private final AccountRepository accounts;
    private final CardRepository cards;
    private final CardXrefRepository xrefs;
    private final TransactionTypeRepository types;
    private final TransactionCategoryRepository categories;
    private final TransactionCategoryBalanceRepository balances;
    private final DisclosureGroupRepository disclosureGroups;
    private final DailyTransactionRepository dailyTransactions;
    private final com.carddemo.repository.CardTransactionRepository transactions;
    private final UserSecurityRepository users;
    private final PasswordEncoder passwordEncoder;

    public LegacyDataImporter(JdbcTemplate jdbc, CustomerRepository customers, AccountRepository accounts,
                              CardRepository cards, CardXrefRepository xrefs, TransactionTypeRepository types,
                              TransactionCategoryRepository categories, TransactionCategoryBalanceRepository balances,
                              DisclosureGroupRepository disclosureGroups, DailyTransactionRepository dailyTransactions,
                              com.carddemo.repository.CardTransactionRepository transactions,
                              UserSecurityRepository users, PasswordEncoder passwordEncoder) {
        this.jdbc = jdbc;
        this.customers = customers;
        this.accounts = accounts;
        this.cards = cards;
        this.xrefs = xrefs;
        this.types = types;
        this.categories = categories;
        this.balances = balances;
        this.disclosureGroups = disclosureGroups;
        this.dailyTransactions = dailyTransactions;
        this.transactions = transactions;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isEmpty() {
        return accounts.count() == 0 && users.count() == 0;
    }

    /** Removes all business data (keeps Spring Batch metadata). */
    @Transactional
    public void clear() {
        for (String table : List.of("bill_payment", "batch_report", "card_transaction", "daily_transaction",
                "transaction_category_balance", "disclosure_group", "transaction_category", "transaction_type",
                "card_xref", "card", "account", "customer", "user_security")) {
            jdbc.update("DELETE FROM " + table);
        }
    }

    @Transactional
    public Map<String, Integer> importAscii(Path dir, Path usrsecFile) {
        return importText(dir, StandardCharsets.US_ASCII, usrsecFile, Map.of(
                "trantype", "trantype.txt", "trancatg", "trancatg.txt", "custdata", "custdata.txt",
                "acctdata", "acctdata.txt", "carddata", "carddata.txt", "cardxref", "cardxref.txt",
                "discgrp", "discgrp.txt", "tcatbal", "tcatbal.txt", "dailytran", "dailytran.txt"), false);
    }

    @Transactional
    public Map<String, Integer> importEbcdic(Path dir, Path usrsecFile) {
        return importText(dir, CobolCodec.EBCDIC, usrsecFile, Map.of(
                "trantype", "AWS.M2.CARDDEMO.TRANTYPE.PS", "trancatg", "AWS.M2.CARDDEMO.TRANCATG.PS",
                "custdata", "AWS.M2.CARDDEMO.CUSTDATA.PS", "acctdata", "AWS.M2.CARDDEMO.ACCTDATA.PS",
                "carddata", "AWS.M2.CARDDEMO.CARDDATA.PS", "cardxref", "AWS.M2.CARDDEMO.CARDXREF.PS",
                "discgrp", "AWS.M2.CARDDEMO.DISCGRP.PS", "tcatbal", "AWS.M2.CARDDEMO.TCATBALF.PS",
                "dailytran", "AWS.M2.CARDDEMO.DALYTRAN.PS"), true);
    }

    /** CBIMPORT equivalent: splits the export file by EXPORT-REC-TYPE and loads each entity. */
    @Transactional
    public Map<String, Integer> importExport(Path exportFile, Path asciiDir, Path usrsecFile) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        loadReference(asciiDir, StandardCharsets.US_ASCII, false, counts, Map.of(
                "trantype", "trantype.txt", "trancatg", "trancatg.txt", "discgrp", "discgrp.txt"));
        byte[] data = read(exportFile);
        List<Customer> custs = new ArrayList<>();
        List<Account> accts = new ArrayList<>();
        List<CardXref> xs = new ArrayList<>();
        List<Card> cs = new ArrayList<>();
        List<CardTransaction> ts = new ArrayList<>();
        int unknown = 0;
        for (int off = 0; off + ExportRecordParser.LRECL <= data.length; off += ExportRecordParser.LRECL) {
            byte[] rec = java.util.Arrays.copyOfRange(data, off, off + ExportRecordParser.LRECL);
            switch (ExportRecordParser.header(rec).type()) {
                case 'C' -> custs.add(ExportRecordParser.customer(rec));
                case 'A' -> accts.add(ExportRecordParser.account(rec));
                case 'X' -> xs.add(ExportRecordParser.xref(rec));
                case 'D' -> cs.add(ExportRecordParser.card(rec));
                case 'T' -> ts.add(ExportRecordParser.transaction(rec));
                default -> unknown++;
            }
        }
        customers.saveAll(custs);
        accounts.saveAll(accts);
        cards.saveAll(cs);
        xrefs.saveAll(xs);
        transactions.saveAll(ts);
        counts.put("customer", custs.size());
        counts.put("account", accts.size());
        counts.put("card", cs.size());
        counts.put("card_xref", xs.size());
        counts.put("card_transaction", ts.size());
        counts.put("export_unknown", unknown);
        loadReference(asciiDir, StandardCharsets.US_ASCII, false, counts, Map.of("tcatbal", "tcatbal.txt"));
        counts.put("user_security", importUsers(usrsecFile));
        log.info("Export import finished: {}", counts);
        return counts;
    }

    private Map<String, Integer> importText(Path dir, Charset charset, Path usrsecFile, Map<String, String> files,
                                            boolean fixedBlock) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        loadReference(dir, charset, fixedBlock, counts, files);
        counts.put("user_security", importUsers(usrsecFile));
        log.info("Import from {} finished: {}", dir, counts);
        return counts;
    }

    /** Loads the files present in {@code files} in referential order. */
    private void loadReference(Path dir, Charset charset, boolean fixedBlock, Map<String, Integer> counts,
                               Map<String, String> files) {
        load(files, "trantype", dir, charset, fixedBlock, LegacyRecordParser.TRANTYPE_LRECL,
                LegacyRecordParser::transactionType, types::saveAll, "transaction_type", counts);
        load(files, "trancatg", dir, charset, fixedBlock, LegacyRecordParser.TRANCATG_LRECL,
                LegacyRecordParser::transactionCategory, categories::saveAll, "transaction_category", counts);
        load(files, "custdata", dir, charset, fixedBlock, LegacyRecordParser.CUSTOMER_LRECL,
                LegacyRecordParser::customer, customers::saveAll, "customer", counts);
        load(files, "acctdata", dir, charset, fixedBlock, LegacyRecordParser.ACCOUNT_LRECL,
                LegacyRecordParser::account, accounts::saveAll, "account", counts);
        load(files, "carddata", dir, charset, fixedBlock, LegacyRecordParser.CARD_LRECL,
                LegacyRecordParser::card, cards::saveAll, "card", counts);
        load(files, "cardxref", dir, charset, fixedBlock, LegacyRecordParser.XREF_LRECL,
                LegacyRecordParser::xref, xrefs::saveAll, "card_xref", counts);
        load(files, "discgrp", dir, charset, fixedBlock, LegacyRecordParser.DISCGRP_LRECL,
                LegacyRecordParser::disclosureGroup, disclosureGroups::saveAll, "disclosure_group", counts);
        load(files, "tcatbal", dir, charset, fixedBlock, LegacyRecordParser.TCATBAL_LRECL,
                LegacyRecordParser::categoryBalance, balances::saveAll, "transaction_category_balance", counts);
        load(files, "dailytran", dir, charset, fixedBlock, LegacyRecordParser.TRAN_LRECL,
                (String r) -> {
                    DailyTransaction d = LegacyRecordParser.dailyTransaction(r);
                    d.setStatus(DailyTransaction.STATUS_PENDING);
                    return d;
                }, dailyTransactions::saveAll, "daily_transaction", counts);
    }

    private <T> void load(Map<String, String> files, String key, Path dir, Charset charset, boolean fixedBlock,
                          int lrecl, Function<String, T> parser, Function<List<T>, ?> saver, String table,
                          Map<String, Integer> counts) {
        String name = files.get(key);
        if (name == null) {
            return;
        }
        Path file = dir.resolve(name);
        List<T> rows = new ArrayList<>();
        for (String record : records(file, charset, fixedBlock, lrecl)) {
            if (!record.isBlank()) {
                rows.add(parser.apply(record));
            }
        }
        saver.apply(rows);
        counts.put(table, rows.size());
    }

    /** USRSEC (CSUSR01Y, LRECL 80, EBCDIC). Passwords are upper-cased as compared by COSGN00C, then hashed. */
    private int importUsers(Path usrsecFile) {
        if (usrsecFile == null || !Files.exists(usrsecFile)) {
            log.warn("USRSEC file {} not found, no users imported", usrsecFile);
            return 0;
        }
        List<UserSecurity> rows = new ArrayList<>();
        for (String record : records(usrsecFile, CobolCodec.EBCDIC, true, LegacyRecordParser.USRSEC_LRECL)) {
            LegacyUser u = LegacyRecordParser.user(record);
            if (u.userId().isEmpty()) {
                continue;
            }
            UserSecurity user = new UserSecurity();
            user.setUsrId(u.userId());
            user.setFirstName(u.firstName());
            user.setLastName(u.lastName());
            user.setUsrType(u.userType());
            user.setPasswordHash(passwordEncoder.encode(AuthService.normalizePassword(u.password())));
            rows.add(user);
        }
        users.saveAll(rows);
        return rows.size();
    }

    /** Line sequential files are split on new lines; fixed-block files on the record length. */
    static List<String> records(Path file, Charset charset, boolean fixedBlock, int lrecl) {
        byte[] data = read(file);
        List<String> out = new ArrayList<>();
        if (fixedBlock) {
            for (int off = 0; off + lrecl <= data.length; off += lrecl) {
                out.add(new String(data, off, lrecl, charset));
            }
        } else {
            for (String line : new String(data, charset).split("\\r?\\n")) {
                out.add(line);
            }
        }
        return out;
    }

    private static byte[] read(Path file) {
        try {
            return Files.readAllBytes(file);
        } catch (IOException ex) {
            throw new UncheckedIOException("Unable to read legacy dataset " + file, ex);
        }
    }
}
