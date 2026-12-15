package com.carddemo.batch;

import com.carddemo.common.Cobol;
import com.carddemo.domain.Account;
import com.carddemo.domain.CardTransaction;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardTransactionRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.CustomerRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

/**
 * CBSTM03A (statement generation) using {@link StatementFileAccess} as the CBSTM03B file access
 * layer. Produces the plain text STMTFILE and the HTML HTMLFILE for every card cross reference.
 */
@Service
public class StatementService {

    public record Statements(String text, String html, int count) {
    }

    private final StatementFileAccess files;

    public StatementService(StatementFileAccess files) {
        this.files = files;
    }

    @Transactional(readOnly = true)
    public Statements generate() {
        StringBuilder text = new StringBuilder();
        StringBuilder html = new StringBuilder();
        int count = 0;
        for (CardXref xref : files.readXrefs()) {
            Optional<Customer> customer = files.readCustomer(xref.getCustId());
            Optional<Account> account = files.readAccount(xref.getAcctId());
            if (customer.isEmpty() || account.isEmpty()) {
                continue;
            }
            List<CardTransaction> trans = files.readTransactions(xref.getCardNum());
            writeText(text, customer.get(), account.get(), trans);
            writeHtml(html, customer.get(), account.get(), trans);
            count++;
        }
        return new Statements(text.toString(), html.toString(), count);
    }

    /** 5000-CREATE-STATEMENT + 4000-TRNXFILE-GET (text). */
    private void writeText(StringBuilder out, Customer c, Account a, List<CardTransaction> trans) {
        out.append("*".repeat(31)).append("START OF STATEMENT").append("*".repeat(31)).append('\n');
        out.append(name(c)).append('\n');
        out.append(nz(c.getAddrLine1())).append('\n');
        out.append(nz(c.getAddrLine2())).append('\n');
        out.append(address3(c)).append('\n');
        out.append("-".repeat(80)).append('\n');
        out.append(" ".repeat(33)).append("Basic Details").append('\n');
        out.append("-".repeat(80)).append('\n');
        out.append(Cobol.fixed("Account ID :", 20)).append(String.format("%011d", a.getAcctId())).append('\n');
        out.append(Cobol.fixed("Current Balance :", 20)).append(String.format("%13.2f", a.getCurrBal())).append('\n');
        out.append(Cobol.fixed("FICO Score :", 20)).append(c.getFicoCreditScore() == null ? "" : c.getFicoCreditScore())
                .append('\n');
        out.append("-".repeat(80)).append('\n');
        out.append(" ".repeat(30)).append("TRANSACTION SUMMARY ").append('\n');
        out.append("-".repeat(80)).append('\n');
        out.append(Cobol.fixed("Tran ID ", 16)).append(Cobol.fixed("Tran Details ", 51)).append(" Tran Amount")
                .append('\n');
        out.append("-".repeat(80)).append('\n');
        BigDecimal total = BigDecimal.ZERO;
        for (CardTransaction t : trans) {
            out.append(Cobol.fixed(t.getTranId(), 16)).append(' ').append(Cobol.fixed(t.getDescription(), 49))
                    .append('$').append(String.format("%12.2f", t.getAmount())).append('\n');
            total = total.add(t.getAmount());
        }
        out.append("-".repeat(80)).append('\n');
        out.append("Total EXP:").append(" ".repeat(56)).append('$').append(String.format("%12.2f", total)).append('\n');
        out.append("*".repeat(32)).append("END OF STATEMENT").append("*".repeat(32)).append('\n');
    }

    /** 5100-WRITE-HTML-HEADER, 5200-WRITE-HTML-NMADBS, 6000-WRITE-TRANS (HTML). */
    private void writeHtml(StringBuilder out, Customer c, Account a, List<CardTransaction> trans) {
        String acct = String.format("%011d", a.getAcctId());
        out.append("<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n")
                .append("<title>HTML Table Layout</title>\n</head>\n<body style=\"margin:0px;\">\n")
                .append("<table align=\"center\" frame=\"box\" style=\"width:70%; font:12px Segoe UI,sans-serif;\">\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#1d1d96b3;\">")
                .append("<h3>Statement for Account Number: ").append(acct).append("</h3></td></tr>\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#FFAF33;\">")
                .append("<p style=\"font-size:16px\">Bank of XYZ</p><p>410 Terry Ave N</p><p>Seattle WA 99999</p>")
                .append("</td></tr>\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#f2f2f2;\">")
                .append("<p style=\"font-size:16px\">").append(esc(name(c))).append("</p>")
                .append("<p>").append(esc(nz(c.getAddrLine1()))).append("</p>")
                .append("<p>").append(esc(nz(c.getAddrLine2()))).append("</p>")
                .append("<p>").append(esc(address3(c))).append("</p></td></tr>\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#33FFD1; text-align:center;\">")
                .append("<p style=\"font-size:16px\">Basic Details</p></td></tr>\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#f2f2f2;\">")
                .append("<p>Account ID         : ").append(acct).append("</p>")
                .append("<p>Current Balance    : ").append(String.format("%.2f", a.getCurrBal())).append("</p>")
                .append("<p>FICO Score         : ").append(c.getFicoCreditScore() == null ? "" : c.getFicoCreditScore())
                .append("</p></td></tr>\n")
                .append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#33FFD1; text-align:center;\">")
                .append("<p style=\"font-size:16px\">Transaction Summary</p></td></tr>\n")
                .append("<tr><td style=\"width:25%; padding:0px 5px; background-color:#33FF5E;\">")
                .append("<p style=\"font-size:16px\">Tran ID</p></td>")
                .append("<td style=\"width:55%; padding:0px 5px; background-color:#33FF5E;\">")
                .append("<p style=\"font-size:16px\">Tran Details</p></td>")
                .append("<td style=\"width:20%; padding:0px 5px; background-color:#33FF5E; text-align:right;\">")
                .append("<p style=\"font-size:16px\">Amount</p></td></tr>\n");
        for (CardTransaction t : trans) {
            out.append("<tr><td style=\"width:25%; padding:0px 5px; background-color:#f2f2f2;\"><p>")
                    .append(esc(t.getTranId())).append("</p></td>")
                    .append("<td style=\"width:55%; padding:0px 5px; background-color:#f2f2f2;\"><p>")
                    .append(esc(nz(t.getDescription()))).append("</p></td>")
                    .append("<td style=\"width:20%; padding:0px 5px; background-color:#f2f2f2; text-align:right;\"><p>")
                    .append(String.format("%.2f", t.getAmount())).append("</p></td></tr>\n");
        }
        out.append("<tr><td colspan=\"3\" style=\"padding:0px 5px; background-color:#1d1d96b3;\">")
                .append("<h3>End of Statement</h3></td></tr>\n</table>\n</body>\n</html>\n");
    }

    private static String name(Customer c) {
        return String.join(" ", nz(c.getFirstName()), nz(c.getMiddleName()), nz(c.getLastName()))
                .replaceAll("\\s+", " ").strip();
    }

    private static String address3(Customer c) {
        return String.join(" ", nz(c.getAddrLine3()), nz(c.getAddrStateCd()), nz(c.getAddrCountryCd()),
                nz(c.getAddrZip())).replaceAll("\\s+", " ").strip();
    }

    private static String nz(String v) {
        return v == null ? "" : v.strip();
    }

    private static String esc(String v) {
        return HtmlUtils.htmlEscape(v);
    }

    /**
     * CBSTM03B: the file access subroutine used by CBSTM03A (open / read / keyed read of TRNXFILE,
     * XREFFILE, CUSTFILE and ACCTFILE), here backed by the JPA repositories.
     */
    @org.springframework.stereotype.Component
    public static class StatementFileAccess {

        private final CardXrefRepository xrefs;
        private final CustomerRepository customers;
        private final AccountRepository accounts;
        private final CardTransactionRepository transactions;

        public StatementFileAccess(CardXrefRepository xrefs, CustomerRepository customers,
                                   AccountRepository accounts, CardTransactionRepository transactions) {
            this.xrefs = xrefs;
            this.customers = customers;
            this.accounts = accounts;
            this.transactions = transactions;
        }

        /** M03B-READ on XREFFILE (sequential). */
        public List<CardXref> readXrefs() {
            return xrefs.findAllByOrderByCardNum();
        }

        /** M03B-READ-K on CUSTFILE. */
        public Optional<Customer> readCustomer(Long custId) {
            return customers.findById(custId);
        }

        /** M03B-READ-K on ACCTFILE. */
        public Optional<Account> readAccount(Long acctId) {
            return accounts.findById(acctId);
        }

        /** M03B-READ on TRNXFILE (sorted by card number then transaction id). */
        public List<CardTransaction> readTransactions(String cardNum) {
            return transactions.findByCardNumOrderByTranId(cardNum);
        }
    }
}
