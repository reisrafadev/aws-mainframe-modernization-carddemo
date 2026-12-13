package com.carddemo.batch;

import com.carddemo.domain.Account;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.DisclosureGroup;
import com.carddemo.domain.DisclosureGroupId;
import com.carddemo.domain.TransactionCategoryBalance;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.DisclosureGroupRepository;
import com.carddemo.repository.TransactionCategoryBalanceRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CBACT04C: monthly interest on each transaction category balance. */
@Service
public class InterestCalculationService {

    public static final String DEFAULT_GROUP = "DEFAULT";

    public record Result(int recordsRead, int interestTransactions, int accountsUpdated, BigDecimal totalInterest,
                         String listing) {
    }

    private final TransactionCategoryBalanceRepository balances;
    private final AccountRepository accounts;
    private final CardXrefRepository xrefs;
    private final DisclosureGroupRepository disclosureGroups;
    private final CardTransactionRepository transactions;

    public InterestCalculationService(TransactionCategoryBalanceRepository balances, AccountRepository accounts,
                                      CardXrefRepository xrefs, DisclosureGroupRepository disclosureGroups,
                                      CardTransactionRepository transactions) {
        this.balances = balances;
        this.accounts = accounts;
        this.xrefs = xrefs;
        this.disclosureGroups = disclosureGroups;
        this.transactions = transactions;
    }

    @Transactional
    public Result run(LocalDate parmDate) {
        List<TransactionCategoryBalance> rows = balances.findAllByOrderByAcctIdAscTranTypeCdAscTranCatCdAsc();
        StringBuilder listing = new StringBuilder("START OF EXECUTION OF PROGRAM CBACT04C\n");
        Long lastAcct = null;
        Account account = null;
        CardXref xref = null;
        BigDecimal totalInt = BigDecimal.ZERO;
        BigDecimal grandTotal = BigDecimal.ZERO;
        int suffix = 0;
        int written = 0;
        int updated = 0;
        LocalDateTime now = LocalDateTime.now();
        for (TransactionCategoryBalance bal : rows) {
            if (!bal.getAcctId().equals(lastAcct)) {
                if (account != null) {
                    updateAccount(account, totalInt);
                    updated++;
                }
                totalInt = BigDecimal.ZERO;
                lastAcct = bal.getAcctId();
                account = accounts.findById(lastAcct).orElse(null);
                xref = xrefs.findFirstByAcctIdOrderByCardNum(lastAcct).orElse(null);
                if (account == null) {
                    listing.append("ACCOUNT NOT FOUND: ").append(String.format("%011d", lastAcct)).append('\n');
                    continue;
                }
            }
            if (account == null) {
                continue;
            }
            BigDecimal rate = interestRate(account.getGroupId(), bal.getTranTypeCd(), bal.getTranCatCd());
            if (rate.signum() != 0) {
                // COMPUTE WS-MONTHLY-INT = (TRAN-CAT-BAL * DIS-INT-RATE) / 1200 (truncated to V99)
                BigDecimal monthly = bal.getBalance().multiply(rate).divide(BigDecimal.valueOf(1200), 2,
                        RoundingMode.DOWN);
                totalInt = totalInt.add(monthly);
                grandTotal = grandTotal.add(monthly);
                suffix++;
                writeInterestTransaction(parmDate, suffix, account, xref, monthly, now);
                written++;
                listing.append(String.format("%011d %s %04d balance=%s rate=%s interest=%s%n", account.getAcctId(),
                        bal.getTranTypeCd(), bal.getTranCatCd(), bal.getBalance(), rate, monthly));
            }
        }
        if (account != null) {
            updateAccount(account, totalInt);
            updated++;
        }
        listing.append("END OF EXECUTION OF PROGRAM CBACT04C\n");
        return new Result(rows.size(), written, updated, grandTotal, listing.toString());
    }

    /** 1200-GET-INTEREST-RATE with the DEFAULT group fallback (1200-A-GET-DEFAULT-INT-RATE). */
    private BigDecimal interestRate(String groupId, String typeCd, Integer catCd) {
        String group = groupId == null ? "" : groupId;
        return disclosureGroups.findById(new DisclosureGroupId(group, typeCd, catCd))
                .or(() -> disclosureGroups.findById(new DisclosureGroupId(DEFAULT_GROUP, typeCd, catCd)))
                .map(DisclosureGroup::getIntRate)
                .orElse(BigDecimal.ZERO);
    }

    /** 1050-UPDATE-ACCOUNT. */
    private void updateAccount(Account account, BigDecimal totalInt) {
        account.setCurrBal(account.getCurrBal().add(totalInt));
        account.setCurrCycCredit(BigDecimal.ZERO);
        account.setCurrCycDebit(BigDecimal.ZERO);
        accounts.save(account);
    }

    /** 1300-B-WRITE-TX. */
    private void writeInterestTransaction(LocalDate parmDate, int suffix, Account account, CardXref xref,
                                          BigDecimal amount, LocalDateTime now) {
        String tranId = parmDate.toString() + String.format("%06d", suffix);
        if (transactions.existsById(tranId)) {
            // CBACT04C abends on a duplicate TRANSACT key; failing here rolls back the whole run.
            throw new IllegalStateException("Interest already calculated for " + parmDate + " (transaction " + tranId + " exists)");
        }
        CardTransaction t = new CardTransaction();
        t.setTranId(tranId);
        t.setTranTypeCd("01");
        t.setTranCatCd(5);
        t.setSource("System");
        t.setDescription("Int. for a/c " + String.format("%011d", account.getAcctId()));
        t.setAmount(amount);
        t.setMerchantId(0L);
        t.setMerchantName("");
        t.setMerchantCity("");
        t.setMerchantZip("");
        t.setCardNum(xref == null ? "" : xref.getCardNum());
        t.setOrigTs(now);
        t.setProcTs(now);
        transactions.save(t);
    }
}
