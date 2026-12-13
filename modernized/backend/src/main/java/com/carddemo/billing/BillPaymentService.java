package com.carddemo.billing;

import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.domain.Account;
import com.carddemo.domain.BillPayment;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.BillPaymentRepository;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.transaction.TransactionService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Port of COBIL00C: pay the full current balance of an account. */
@Service
public class BillPaymentService {

    public record BalanceView(Long accountId, BigDecimal currentBalance, String currentBalanceFormatted) {
    }

    public record PaymentResult(Long accountId, String transactionId, BigDecimal amount, BigDecimal newBalance) {
    }

    private final AccountRepository accounts;
    private final CardXrefRepository xrefs;
    private final CardTransactionRepository transactions;
    private final BillPaymentRepository payments;
    private final TransactionService transactionService;
    private final Clock clock;

    @Autowired
    public BillPaymentService(AccountRepository accounts, CardXrefRepository xrefs,
                              CardTransactionRepository transactions, BillPaymentRepository payments,
                              TransactionService transactionService) {
        this(accounts, xrefs, transactions, payments, transactionService, Clock.systemDefaultZone());
    }

    BillPaymentService(AccountRepository accounts, CardXrefRepository xrefs, CardTransactionRepository transactions,
                       BillPaymentRepository payments, TransactionService transactionService, Clock clock) {
        this.accounts = accounts;
        this.xrefs = xrefs;
        this.transactions = transactions;
        this.payments = payments;
        this.transactionService = transactionService;
        this.clock = clock;
    }

    /** READ-ACCTDAT-FILE: show the current balance for the entered account. */
    @Transactional(readOnly = true)
    public BalanceView balance(String accountId) {
        Account account = loadAccount(accountId);
        return new BalanceView(account.getAcctId(), account.getCurrBal(), formatBalance(account.getCurrBal()));
    }

    /** PROCESS-ENTER-KEY with CONFIRMI = 'Y'. Returns {@code null} when the user answered 'N'. */
    @Transactional
    public PaymentResult pay(String accountId, String confirmIn, String userId) {
        Account account = loadAccount(accountId);
        if (account.getCurrBal().signum() <= 0) {
            throw BusinessException.badRequest("You have nothing to pay...", "accountId");
        }
        String confirm = confirmIn == null ? "" : confirmIn.strip().toUpperCase(Locale.ROOT);
        switch (confirm) {
            case "Y" -> { }
            case "N" -> {
                return null;
            }
            case "" -> throw BusinessException.badRequest("Confirm to make a bill payment...", "confirm");
            default -> throw BusinessException.badRequest("Invalid value. Valid values are (Y/N)...", "confirm");
        }
        CardXref xref = xrefs.findFirstByAcctIdOrderByCardNum(account.getAcctId())
                .orElseThrow(() -> BusinessException.notFound("Account ID NOT found...", "accountId"));

        LocalDateTime now = LocalDateTime.now(clock);
        BigDecimal amount = account.getCurrBal();
        CardTransaction t = new CardTransaction();
        t.setTranId(transactionService.nextTransactionId());
        t.setTranTypeCd("02");
        t.setTranCatCd(2);
        t.setSource("POS TERM");
        t.setDescription("BILL PAYMENT - ONLINE");
        t.setAmount(amount);
        t.setCardNum(xref.getCardNum());
        t.setMerchantId(999999999L);
        t.setMerchantName("BILL PAYMENT");
        t.setMerchantCity("N/A");
        t.setMerchantZip("N/A");
        t.setOrigTs(now);
        t.setProcTs(now);
        transactions.saveAndFlush(t);

        // COMPUTE ACCT-CURR-BAL = ACCT-CURR-BAL - TRAN-AMT
        account.setCurrBal(account.getCurrBal().subtract(amount));
        accounts.saveAndFlush(account);

        BillPayment payment = new BillPayment();
        payment.setAcctId(account.getAcctId());
        payment.setCardNum(xref.getCardNum());
        payment.setTranId(t.getTranId());
        payment.setAmount(amount);
        payment.setPaymentTs(now);
        payment.setUsrId(userId);
        payments.save(payment);
        return new PaymentResult(account.getAcctId(), t.getTranId(), amount, account.getCurrBal());
    }

    private Account loadAccount(String accountId) {
        if (Cobol.isBlank(accountId)) {
            throw BusinessException.badRequest("Acct ID can NOT be empty...", "accountId");
        }
        String v = accountId.strip();
        if (!Cobol.isNumeric(v) || v.length() > 11) {
            throw BusinessException.notFound("Account ID NOT found...", "accountId");
        }
        return accounts.findById(Long.parseLong(v))
                .orElseThrow(() -> BusinessException.notFound("Account ID NOT found...", "accountId"));
    }

    /** WS-CURR-BAL PIC +9999999999.99. */
    static String formatBalance(BigDecimal balance) {
        String sign = balance.signum() < 0 ? "-" : "+";
        return sign + String.format("%013.2f", balance.abs());
    }
}
