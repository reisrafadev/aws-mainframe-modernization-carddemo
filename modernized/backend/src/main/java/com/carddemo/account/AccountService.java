package com.carddemo.account;

import com.carddemo.account.AccountDtos.AccountDetails;
import com.carddemo.account.AccountDtos.AccountUpdateRequest;
import com.carddemo.account.AccountDtos.CustomerView;
import com.carddemo.account.AccountDtos.DateParts;
import com.carddemo.account.AccountDtos.PhoneParts;
import com.carddemo.account.AccountDtos.SsnParts;
import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.domain.Account;
import com.carddemo.domain.CardXref;
import com.carddemo.domain.Customer;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.CardXrefRepository;
import com.carddemo.repository.CustomerRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Ports of COACTVWC (account view) and COACTUPC (account update). */
@Service
public class AccountService {

    public static final String MSG_CHANGES_VALIDATED = "Changes validated.Press F5 to save";
    public static final String MSG_CHANGES_COMMITTED = "Changes committed to database";
    public static final String MSG_NO_CHANGES = "No change detected with respect to values fetched.";
    public static final String MSG_CHANGED_BY_OTHER = "Record changed by some one else. Please review";

    private final AccountRepository accounts;
    private final CustomerRepository customers;
    private final CardXrefRepository xrefs;
    private final AccountUpdateValidator validator;

    public AccountService(AccountRepository accounts, CustomerRepository customers, CardXrefRepository xrefs,
                          AccountUpdateValidator validator) {
        this.accounts = accounts;
        this.customers = customers;
        this.xrefs = xrefs;
        this.validator = validator;
    }

    /** COACTVWC 2000-PROCESS-INPUTS + 9000-READ-ACCT. */
    @Transactional(readOnly = true)
    public AccountDetails view(String accountIdIn) {
        long accountId = editViewAccountId(accountIdIn);
        return toDetails(load(accountId));
    }

    /** COACTUPC: edit inputs and report whether they are ready to be saved (F5). */
    @Transactional(readOnly = true)
    public void validateUpdate(String accountIdIn, AccountUpdateRequest request) {
        long accountId = editUpdateAccountId(accountIdIn);
        Loaded loaded = load(accountId);
        checkChangesAndEdit(loaded, request);
    }

    /** COACTUPC 9600-WRITE-PROCESSING. */
    @Transactional
    public AccountDetails update(String accountIdIn, AccountUpdateRequest request) {
        long accountId = editUpdateAccountId(accountIdIn);
        Loaded loaded = load(accountId);
        if (request.accountVersion() != null && request.accountVersion() != loaded.account().getVersion()
                || request.customerVersion() != null && request.customerVersion() != loaded.customer().getVersion()) {
            throw BusinessException.conflict(MSG_CHANGED_BY_OTHER);
        }
        checkChangesAndEdit(loaded, request);

        Account a = loaded.account();
        a.setActiveStatus(request.activeStatus().strip());
        a.setOpenDate(LocalDate.parse(request.openDate().iso()));
        a.setExpirationDate(LocalDate.parse(request.expirationDate().iso()));
        a.setReissueDate(LocalDate.parse(request.reissueDate().iso()));
        a.setCreditLimit(money(request.creditLimit()));
        a.setCashCreditLimit(money(request.cashCreditLimit()));
        a.setCurrBal(money(request.currentBalance()));
        a.setCurrCycCredit(money(request.currentCycleCredit()));
        a.setCurrCycDebit(money(request.currentCycleDebit()));
        a.setGroupId(blankToNull(request.groupId()));

        Customer c = loaded.customer();
        c.setFirstName(request.firstName().strip());
        c.setMiddleName(blankToNull(request.middleName()));
        c.setLastName(request.lastName().strip());
        c.setAddrLine1(request.addressLine1().strip());
        c.setAddrLine2(blankToNull(request.addressLine2()));
        c.setAddrLine3(request.city().strip());
        c.setAddrStateCd(request.state().strip().toUpperCase(Locale.ROOT));
        c.setAddrCountryCd(request.country().strip().toUpperCase(Locale.ROOT));
        if (!same(screenZip(c.getAddrZip()), request.zip())) {
            c.setAddrZip(request.zip().strip());
        }
        c.setPhoneNum1(phoneValue(request.phone1()));
        c.setPhoneNum2(phoneValue(request.phone2()));
        c.setSsn(request.ssn().joined());
        c.setGovtIssuedId(blankToNull(request.governmentId()));
        c.setDob(LocalDate.parse(request.dateOfBirth().iso()));
        c.setEftAccountId(request.eftAccountId().strip());
        c.setPriCardHolderInd(request.primaryCardHolder().strip());
        c.setFicoCreditScore(Integer.parseInt(request.ficoScore().strip()));

        accounts.saveAndFlush(a);
        customers.saveAndFlush(c);
        return toDetails(new Loaded(a, c, loaded.xref()));
    }

    private void checkChangesAndEdit(Loaded loaded, AccountUpdateRequest request) {
        if (!hasChanges(loaded, request)) {
            throw BusinessException.badRequest(MSG_NO_CHANGES);
        }
        validator.validate(request);
    }

    /** COACTVWC 2210-EDIT-ACCOUNT. */
    private long editViewAccountId(String value) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest("Account number not provided", "accountId");
        }
        String v = value.strip();
        if (v.length() > 11 || !Cobol.isNumeric(v) || Long.parseLong(v) == 0) {
            throw BusinessException.badRequest("Account number must be a non zero 11 digit number", "accountId");
        }
        return Long.parseLong(v);
    }

    /** COACTUPC 1210-EDIT-ACCOUNT. */
    private long editUpdateAccountId(String value) {
        if (Cobol.isBlank(value)) {
            throw BusinessException.badRequest("Account number not provided", "accountId");
        }
        String v = value.strip();
        if (v.length() > 11 || !Cobol.isNumeric(v) || Long.parseLong(v) == 0) {
            throw BusinessException.badRequest("Account Number if supplied must be a 11 digit Non-Zero Number",
                    "accountId");
        }
        return Long.parseLong(v);
    }

    /** 9200-GETCARDXREF-BYACCT, 9300-GETACCTDATA-BYACCT, 9400-GETCUSTDATA-BYCUST. */
    private Loaded load(long accountId) {
        CardXref xref = xrefs.findFirstByAcctIdOrderByCardNum(accountId).orElseThrow(() ->
                BusinessException.notFound("Did not find this account in account card xref file", "accountId"));
        Account account = accounts.findById(accountId).orElseThrow(() ->
                BusinessException.notFound("Did not find this account in account master file", "accountId"));
        Customer customer = customers.findById(xref.getCustId()).orElseThrow(() ->
                BusinessException.notFound("Did not find associated customer in master file", "accountId"));
        return new Loaded(account, customer, xref);
    }

    /** 1205-COMPARE-OLD-NEW: case-insensitive comparison of every editable field. */
    private boolean hasChanges(Loaded loaded, AccountUpdateRequest r) {
        Account a = loaded.account();
        Customer c = loaded.customer();
        return !(same(a.getActiveStatus(), r.activeStatus())
                && same(iso(a.getOpenDate()), r.openDate())
                && same(iso(a.getExpirationDate()), r.expirationDate())
                && same(iso(a.getReissueDate()), r.reissueDate())
                && sameMoney(a.getCreditLimit(), r.creditLimit())
                && sameMoney(a.getCashCreditLimit(), r.cashCreditLimit())
                && sameMoney(a.getCurrBal(), r.currentBalance())
                && sameMoney(a.getCurrCycCredit(), r.currentCycleCredit())
                && sameMoney(a.getCurrCycDebit(), r.currentCycleDebit())
                && same(a.getGroupId(), r.groupId())
                && same(c.getSsn(), r.ssn() == null ? null : r.ssn().joined())
                && same(iso(c.getDob()), r.dateOfBirth())
                && same(c.getFicoCreditScore() == null ? null : String.valueOf(c.getFicoCreditScore()), r.ficoScore())
                && same(c.getFirstName(), r.firstName())
                && same(c.getMiddleName(), r.middleName())
                && same(c.getLastName(), r.lastName())
                && same(c.getAddrLine1(), r.addressLine1())
                && same(c.getAddrLine2(), r.addressLine2())
                && same(c.getAddrLine3(), r.city())
                && same(c.getAddrStateCd(), r.state())
                && same(screenZip(c.getAddrZip()), r.zip())
                && same(c.getAddrCountryCd(), r.country())
                && same(PhoneParts.parse(c.getPhoneNum1()).formatted(), r.phone1() == null ? null : r.phone1().formatted())
                && same(PhoneParts.parse(c.getPhoneNum2()).formatted(), r.phone2() == null ? null : r.phone2().formatted())
                && same(c.getGovtIssuedId(), r.governmentId())
                && same(c.getEftAccountId(), r.eftAccountId())
                && same(c.getPriCardHolderInd(), r.primaryCardHolder()));
    }

    /** ACSZIPC on COACTUP is 5 characters long: only the first 5 positions of CUST-ADDR-ZIP are editable. */
    static String screenZip(String zip) {
        return zip == null || zip.length() <= 5 ? zip : zip.substring(0, 5);
    }

    private static boolean same(String stored, DateParts entered) {
        return same(stored, entered == null ? null : entered.iso());
    }

    private static boolean same(String stored, String entered) {
        String s = stored == null ? "" : stored.strip().toUpperCase(Locale.ROOT);
        String e = entered == null ? "" : entered.strip().toUpperCase(Locale.ROOT);
        return s.equals(e);
    }

    private static boolean sameMoney(BigDecimal stored, String entered) {
        if (entered == null || !Cobol.isNumvalC(entered)) {
            return false;
        }
        return Objects.equals(stored.setScale(2, RoundingMode.DOWN), money(entered));
    }

    private static BigDecimal money(String value) {
        return Cobol.numvalC(value).setScale(2, RoundingMode.DOWN);
    }

    private static String iso(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    private static String blankToNull(String value) {
        return Cobol.isBlank(value) ? null : value.strip();
    }

    private static String phoneValue(PhoneParts phone) {
        return phone == null || phone.isBlank() ? null : phone.formatted();
    }

    static AccountDetails toDetails(Loaded l) {
        Account a = l.account();
        Customer c = l.customer();
        SsnParts ssn = SsnParts.parse(c.getSsn());
        String ssnFormatted = c.getSsn() != null && c.getSsn().length() == 9
                ? ssn.part1() + "-" + ssn.part2() + "-" + ssn.part3() : c.getSsn();
        CustomerView customer = new CustomerView(c.getCustId(), c.getFirstName(), c.getMiddleName(),
                c.getLastName(), c.getAddrLine1(), c.getAddrLine2(), c.getAddrLine3(), c.getAddrStateCd(),
                c.getAddrZip(), c.getAddrCountryCd(), PhoneParts.parse(c.getPhoneNum1()),
                PhoneParts.parse(c.getPhoneNum2()), c.getPhoneNum1(), c.getPhoneNum2(), ssn, ssnFormatted,
                c.getGovtIssuedId(), iso(c.getDob()), DateParts.of(c.getDob()), c.getFicoCreditScore(),
                c.getEftAccountId(), c.getPriCardHolderInd(), c.getVersion());
        return new AccountDetails(a.getAcctId(), a.getActiveStatus(), iso(a.getOpenDate()),
                DateParts.of(a.getOpenDate()), iso(a.getExpirationDate()), DateParts.of(a.getExpirationDate()),
                iso(a.getReissueDate()), DateParts.of(a.getReissueDate()), a.getCreditLimit(),
                a.getCashCreditLimit(), a.getCurrBal(), a.getCurrCycCredit(), a.getCurrCycDebit(), a.getGroupId(),
                l.xref().getCardNum(), a.getVersion(), customer);
    }

    record Loaded(Account account, Customer customer, CardXref xref) {
    }
}
