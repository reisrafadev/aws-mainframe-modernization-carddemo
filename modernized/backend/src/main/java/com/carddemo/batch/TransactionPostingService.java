package com.carddemo.batch;

import com.carddemo.domain.Account;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.DailyTransaction;
import com.carddemo.domain.TransactionCategoryBalance;
import com.carddemo.domain.TransactionCategoryBalanceId;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.DailyTransactionRepository;
import com.carddemo.repository.TransactionCategoryBalanceRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.stereotype.Service;

/** Business logic of CBTRN01C (validation listing) and CBTRN02C (posting of the daily transactions). */
@Service
public class TransactionPostingService {

    public record Validation(int reason, String description, CardXref xref, Account account) {
        public boolean isValid() {
            return reason == 0;
        }
    }

    private final CardXrefRepository xrefs;
    private final AccountRepository accounts;
    private final TransactionCategoryBalanceRepository balances;
    private final CardTransactionRepository transactions;
    private final DailyTransactionRepository dailyTransactions;

    public TransactionPostingService(CardXrefRepository xrefs, AccountRepository accounts,
                                     TransactionCategoryBalanceRepository balances,
                                     CardTransactionRepository transactions,
                                     DailyTransactionRepository dailyTransactions) {
        this.xrefs = xrefs;
        this.accounts = accounts;
        this.balances = balances;
        this.transactions = transactions;
        this.dailyTransactions = dailyTransactions;
    }

    /** CBTRN02C 1500-VALIDATE-TRAN (1500-A-LOOKUP-XREF, 1500-B-LOOKUP-ACCT). */
    public Validation validate(DailyTransaction d) {
        Optional<CardXref> xref = xrefs.findById(d.getCardNum());
        if (xref.isEmpty()) {
            return new Validation(100, "INVALID CARD NUMBER FOUND", null, null);
        }
        Optional<Account> account = accounts.findById(xref.get().getAcctId());
        if (account.isEmpty()) {
            return new Validation(101, "ACCOUNT RECORD NOT FOUND", xref.get(), null);
        }
        Account a = account.get();
        int reason = 0;
        String description = null;
        BigDecimal tempBal = a.getCurrCycCredit().subtract(a.getCurrCycDebit()).add(d.getAmount());
        if (a.getCreditLimit().compareTo(tempBal) < 0) {
            reason = 102;
            description = "OVERLIMIT TRANSACTION";
        }
        // ACCT-EXPIRAION-DATE >= DALYTRAN-ORIG-TS(1:10); a later failure overrides the previous one.
        LocalDate origDate = d.getOrigTs() == null ? null : d.getOrigTs().toLocalDate();
        if (a.getExpirationDate() != null && origDate != null && a.getExpirationDate().isBefore(origDate)) {
            reason = 103;
            description = "TRANSACTION RECEIVED AFTER ACCT EXPIRATION";
        }
        return new Validation(reason, description, xref.get(), a);
    }

    /** CBTRN02C main loop body for one DALYTRAN record. */
    public Validation process(DailyTransaction d, LocalDateTime now) {
        Validation v = validate(d);
        if (v.isValid()) {
            post(d, v, now);
            d.setStatus(DailyTransaction.STATUS_POSTED);
            d.setRejectCode(null);
            d.setRejectReason(null);
        } else {
            // 2500-WRITE-REJECT-REC: the DALYREJS record becomes a status on the staging row.
            d.setStatus(DailyTransaction.STATUS_REJECTED);
            d.setRejectCode(v.reason());
            d.setRejectReason(v.description());
        }
        d.setProcessedAt(now);
        dailyTransactions.save(d);
        return v;
    }

    /** 2000-POST-TRANSACTION: 2700-UPDATE-TCATBAL, 2800-UPDATE-ACCOUNT-REC, 2900-WRITE-TRANSACTION-FILE. */
    private void post(DailyTransaction d, Validation v, LocalDateTime now) {
        Long acctId = v.xref().getAcctId();
        TransactionCategoryBalance bal = balances
                .findById(new TransactionCategoryBalanceId(acctId, d.getTranTypeCd(), d.getTranCatCd()))
                .orElseGet(() -> new TransactionCategoryBalance(acctId, d.getTranTypeCd(), d.getTranCatCd(),
                        BigDecimal.ZERO));
        bal.setBalance(bal.getBalance().add(d.getAmount()));
        balances.save(bal);

        Account a = v.account();
        a.setCurrBal(a.getCurrBal().add(d.getAmount()));
        if (d.getAmount().signum() >= 0) {
            a.setCurrCycCredit(a.getCurrCycCredit().add(d.getAmount()));
        } else {
            a.setCurrCycDebit(a.getCurrCycDebit().add(d.getAmount()));
        }
        accounts.save(a);

        CardTransaction t = new CardTransaction();
        t.setTranId(d.getTranId());
        t.setTranTypeCd(d.getTranTypeCd());
        t.setTranCatCd(d.getTranCatCd());
        t.setSource(d.getSource());
        t.setDescription(d.getDescription());
        t.setAmount(d.getAmount());
        t.setMerchantId(d.getMerchantId());
        t.setMerchantName(d.getMerchantName());
        t.setMerchantCity(d.getMerchantCity());
        t.setMerchantZip(d.getMerchantZip());
        t.setCardNum(d.getCardNum());
        t.setOrigTs(d.getOrigTs());
        t.setProcTs(now);
        transactions.save(t);
    }

    /** CBTRN01C: lookup only, producing the SYSOUT style listing. */
    public String validationListing(Iterable<DailyTransaction> pending) {
        StringBuilder out = new StringBuilder("START OF EXECUTION OF PROGRAM CBTRN01C\n");
        for (DailyTransaction d : pending) {
            out.append(String.format("%-16s %-16s %15s%n", d.getTranId(), d.getCardNum(), d.getAmount()));
            Optional<CardXref> xref = xrefs.findById(d.getCardNum());
            if (xref.isEmpty()) {
                out.append("CARD NUMBER ").append(d.getCardNum())
                        .append(" COULD NOT BE VERIFIED. SKIPPING TRANSACTION ID-").append(d.getTranId()).append('\n');
                continue;
            }
            out.append("SUCCESSFUL READ OF XREF\n")
                    .append("CARD NUMBER: ").append(xref.get().getCardNum()).append('\n')
                    .append("ACCOUNT ID : ").append(String.format("%011d", xref.get().getAcctId())).append('\n')
                    .append("CUSTOMER ID: ").append(String.format("%09d", xref.get().getCustId())).append('\n');
            if (accounts.existsById(xref.get().getAcctId())) {
                out.append("SUCCESSFUL READ OF ACCOUNT FILE\n");
            } else {
                out.append("ACCOUNT ").append(String.format("%011d", xref.get().getAcctId())).append(" NOT FOUND\n");
            }
        }
        out.append("END OF EXECUTION OF PROGRAM CBTRN01C\n");
        return out.toString();
    }
}
