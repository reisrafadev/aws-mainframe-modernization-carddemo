package com.carddemo.batch;

import com.carddemo.common.Cobol;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.TransactionCategory;
import com.carddemo.domain.TransactionCategoryId;
import com.carddemo.domain.TransactionType;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.TransactionCategoryRepository;
import com.carddemo.repository.TransactionTypeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CBTRN03C: daily transaction detail report (TRANREPT) using the record layouts of CVTRA07Y.cpy,
 * page size 20, account totals on card change, page totals and a grand total.
 */
@Service
public class TransactionReportService {

    public static final int PAGE_SIZE = 20;

    private final CardTransactionRepository transactions;
    private final CardXrefRepository xrefs;
    private final TransactionTypeRepository types;
    private final TransactionCategoryRepository categories;

    public TransactionReportService(CardTransactionRepository transactions, CardXrefRepository xrefs,
                                    TransactionTypeRepository types, TransactionCategoryRepository categories) {
        this.transactions = transactions;
        this.xrefs = xrefs;
        this.types = types;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public String generate(LocalDate start, LocalDate end) {
        List<CardTransaction> rows = transactions.findForReport(start.atStartOfDay(), end.plusDays(1).atStartOfDay());
        Writer w = new Writer(start, end);
        String currentCard = null;
        CardXref xref = null;
        for (CardTransaction t : rows) {
            if (!t.getCardNum().equals(currentCard)) {
                if (currentCard != null) {
                    w.accountTotals();
                }
                currentCard = t.getCardNum();
                xref = xrefs.findById(currentCard).orElse(null);
            }
            String typeDesc = types.findById(t.getTranTypeCd()).map(TransactionType::getDescription).orElse("");
            String catDesc = categories.findById(new TransactionCategoryId(t.getTranTypeCd(), t.getTranCatCd()))
                    .map(TransactionCategory::getDescription).orElse("");
            w.detail(t, xref, typeDesc, catDesc);
        }
        w.finish();
        return w.out.toString();
    }

    private static final class Writer {
        private final StringBuilder out = new StringBuilder();
        private final LocalDate start;
        private final LocalDate end;
        private boolean firstTime = true;
        private int lineCounter;
        private BigDecimal pageTotal = BigDecimal.ZERO;
        private BigDecimal accountTotal = BigDecimal.ZERO;
        private BigDecimal grandTotal = BigDecimal.ZERO;

        Writer(LocalDate start, LocalDate end) {
            this.start = start;
            this.end = end;
        }

        /** 1100-WRITE-TRANSACTION-REPORT. */
        void detail(CardTransaction t, CardXref xref, String typeDesc, String catDesc) {
            if (firstTime) {
                firstTime = false;
                headers();
            }
            if (lineCounter % PAGE_SIZE == 0) {
                pageTotals();
                headers();
            }
            pageTotal = pageTotal.add(t.getAmount());
            accountTotal = accountTotal.add(t.getAmount());
            String acct = xref == null ? "" : String.format("%011d", xref.getAcctId());
            line(Cobol.fixed(t.getTranId(), 16) + " " + Cobol.fixed(acct, 11) + " " + Cobol.fixed(t.getTranTypeCd(), 2)
                    + "-" + Cobol.fixed(typeDesc, 15) + " " + String.format("%04d", t.getTranCatCd()) + "-"
                    + Cobol.fixed(catDesc, 29) + " " + Cobol.fixed(t.getSource(), 10) + "    "
                    + Cobol.editedAmount(t.getAmount(), false) + "  ");
        }

        void pageTotals() {
            line(Cobol.fixed("Page Total", 11) + ".".repeat(86) + Cobol.editedAmount(pageTotal, true));
            grandTotal = grandTotal.add(pageTotal);
            pageTotal = BigDecimal.ZERO;
            lineCounter++;
            line("-".repeat(133));
            lineCounter++;
        }

        void accountTotals() {
            line(Cobol.fixed("Account Total", 13) + ".".repeat(84) + Cobol.editedAmount(accountTotal, true));
            accountTotal = BigDecimal.ZERO;
            lineCounter++;
            line("-".repeat(133));
            lineCounter++;
        }

        void headers() {
            line(Cobol.fixed("DALYREPT", 38) + Cobol.fixed("Daily Transaction Report", 41) + "Date Range: "
                    + start + " to " + end);
            lineCounter++;
            line("");
            lineCounter++;
            line(Cobol.fixed("Transaction ID", 17) + Cobol.fixed("Account ID", 12)
                    + Cobol.fixed("Transaction Type", 19) + Cobol.fixed("Tran Category", 35)
                    + Cobol.fixed("Tran Source", 14) + " " + Cobol.fixed("        Amount", 16));
            lineCounter++;
            line("-".repeat(133));
            lineCounter++;
        }

        /** End of file: page totals and grand total. */
        void finish() {
            if (firstTime) {
                headers();
            }
            pageTotals();
            line(Cobol.fixed("Grand Total", 11) + ".".repeat(86) + Cobol.editedAmount(grandTotal, true));
        }

        private void line(String text) {
            out.append(text.stripTrailing()).append('\n');
        }
    }
}
