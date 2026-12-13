package com.carddemo.batch;

import com.carddemo.domain.Account;
import com.carddemo.domain.Card;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.CustomerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Sequential file listings of CBACT01C (accounts), CBACT02C (cards), CBACT03C (xref) and CBCUS01C (customers). */
@Service
public class ListingService {

    private static final String SEPARATOR = "-------------------------------------------------\n";

    private final AccountRepository accounts;
    private final CardRepository cards;
    private final CardXrefRepository xrefs;
    private final CustomerRepository customers;

    public ListingService(AccountRepository accounts, CardRepository cards, CardXrefRepository xrefs,
                          CustomerRepository customers) {
        this.accounts = accounts;
        this.cards = cards;
        this.xrefs = xrefs;
        this.customers = customers;
    }

    /** CBACT01C 1100-DISPLAY-ACCT-RECORD. */
    @Transactional(readOnly = true)
    public String accounts() {
        StringBuilder out = new StringBuilder("START OF EXECUTION OF PROGRAM CBACT01C\n");
        for (Account a : accounts.findAll(Sort.by("acctId"))) {
            out.append("ACCT-ID                 :").append(String.format("%011d", a.getAcctId())).append('\n')
                    .append("ACCT-ACTIVE-STATUS      :").append(a.getActiveStatus()).append('\n')
                    .append("ACCT-CURR-BAL           :").append(a.getCurrBal()).append('\n')
                    .append("ACCT-CREDIT-LIMIT       :").append(a.getCreditLimit()).append('\n')
                    .append("ACCT-CASH-CREDIT-LIMIT  :").append(a.getCashCreditLimit()).append('\n')
                    .append("ACCT-OPEN-DATE          :").append(nz(a.getOpenDate())).append('\n')
                    .append("ACCT-EXPIRAION-DATE     :").append(nz(a.getExpirationDate())).append('\n')
                    .append("ACCT-REISSUE-DATE       :").append(nz(a.getReissueDate())).append('\n')
                    .append("ACCT-CURR-CYC-CREDIT    :").append(a.getCurrCycCredit()).append('\n')
                    .append("ACCT-CURR-CYC-DEBIT     :").append(a.getCurrCycDebit()).append('\n')
                    .append("ACCT-GROUP-ID           :").append(nz(a.getGroupId())).append('\n')
                    .append(SEPARATOR);
        }
        return out.append("END OF EXECUTION OF PROGRAM CBACT01C\n").toString();
    }

    /** CBACT02C: DISPLAY CARD-RECORD. */
    @Transactional(readOnly = true)
    public String cards() {
        StringBuilder out = new StringBuilder("START OF EXECUTION OF PROGRAM CBACT02C\n");
        for (Card c : cards.findAll(Sort.by("cardNum"))) {
            out.append(String.format("%-16s%011d%03d%-50s%-10s%s%n", c.getCardNum(), c.getAcctId(),
                    c.getCvvCd() == null ? 0 : c.getCvvCd(), nz(c.getEmbossedName()), nz(c.getExpirationDate()),
                    nz(c.getActiveStatus())));
        }
        return out.append("END OF EXECUTION OF PROGRAM CBACT02C\n").toString();
    }

    /** CBACT03C: DISPLAY CARD-XREF-RECORD. */
    @Transactional(readOnly = true)
    public String xrefs() {
        StringBuilder out = new StringBuilder("START OF EXECUTION OF PROGRAM CBACT03C\n");
        for (CardXref x : xrefs.findAllByOrderByCardNum()) {
            out.append(String.format("%-16s%09d%011d%n", x.getCardNum(), x.getCustId(), x.getAcctId()));
        }
        return out.append("END OF EXECUTION OF PROGRAM CBACT03C\n").toString();
    }

    /** CBCUS01C: DISPLAY CUSTOMER-RECORD. */
    @Transactional(readOnly = true)
    public String customers() {
        StringBuilder out = new StringBuilder("START OF EXECUTION OF PROGRAM CBCUS01C\n");
        for (Customer c : customers.findAll(Sort.by("custId"))) {
            out.append(String.format("%09d%-25s%-25s%-25s%-50s%-50s%-50s%-2s%-3s%-10s%-15s%-15s%-9s%-20s%-10s%-10s%-1s%03d%n",
                    c.getCustId(), nz(c.getFirstName()), nz(c.getMiddleName()), nz(c.getLastName()),
                    nz(c.getAddrLine1()), nz(c.getAddrLine2()), nz(c.getAddrLine3()), nz(c.getAddrStateCd()),
                    nz(c.getAddrCountryCd()), nz(c.getAddrZip()), nz(c.getPhoneNum1()), nz(c.getPhoneNum2()),
                    nz(c.getSsn()), nz(c.getGovtIssuedId()), nz(c.getDob()), nz(c.getEftAccountId()),
                    nz(c.getPriCardHolderInd()), c.getFicoCreditScore() == null ? 0 : c.getFicoCreditScore()));
        }
        return out.append("END OF EXECUTION OF PROGRAM CBCUS01C\n").toString();
    }

    private static String nz(Object v) {
        return v == null ? "" : v.toString();
    }
}
