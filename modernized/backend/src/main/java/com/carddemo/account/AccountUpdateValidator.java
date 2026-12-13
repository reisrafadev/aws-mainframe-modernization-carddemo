package com.carddemo.account;

import com.carddemo.account.AccountDtos.AccountUpdateRequest;
import com.carddemo.account.AccountDtos.DateParts;
import com.carddemo.account.AccountDtos.PhoneParts;
import com.carddemo.common.BusinessException;
import com.carddemo.common.Cobol;
import com.carddemo.common.DateEdits;
import com.carddemo.common.LookupCodes;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Port of COACTUPC 1200-EDIT-MAP-INPUTS and the 12xx edit paragraphs. The first failing edit
 * produces the screen message, exactly as WS-RETURN-MSG is only set while WS-RETURN-MSG-OFF.
 */
@Component
public class AccountUpdateValidator {

    private final Clock clock;

    public AccountUpdateValidator() {
        this(Clock.systemDefaultZone());
    }

    AccountUpdateValidator(Clock clock) {
        this.clock = clock;
    }

    public void validate(AccountUpdateRequest r) {
        yesNo("Account Status", r.activeStatus(), "activeStatus");
        date("Open Date", r.openDate(), "openDate");
        signed9v2("Credit Limit", r.creditLimit(), "creditLimit");
        date("Expiry Date", r.expirationDate(), "expirationDate");
        signed9v2("Cash Credit Limit", r.cashCreditLimit(), "cashCreditLimit");
        date("Reissue Date", r.reissueDate(), "reissueDate");
        signed9v2("Current Balance", r.currentBalance(), "currentBalance");
        signed9v2("Current Cycle Credit Limit", r.currentCycleCredit(), "currentCycleCredit");
        signed9v2("Current Cycle Debit Limit", r.currentCycleDebit(), "currentCycleDebit");
        ssn(r);
        date("Date of Birth", r.dateOfBirth(), "dateOfBirth");
        String dobFuture = DateEdits.editDateOfBirth("Date of Birth", LocalDate.parse(r.dateOfBirth().iso()),
                LocalDate.now(clock));
        fail(dobFuture, "dateOfBirth");
        numRequired("FICO Score", r.ficoScore(), 3, "ficoScore");
        int fico = Integer.parseInt(r.ficoScore().strip());
        if (fico < 300 || fico > 850) {
            fail("FICO Score: should be between 300 and 850", "ficoScore");
        }
        alphaRequired("First Name", r.firstName(), 25, "firstName");
        alphaOptional("Middle Name", r.middleName(), "middleName");
        alphaRequired("Last Name", r.lastName(), 25, "lastName");
        mandatory("Address Line 1", r.addressLine1(), "addressLine1");
        alphaRequired("State", r.state(), 2, "state");
        if (!LookupCodes.VALID_US_STATE_CODES.contains(r.state().strip().toUpperCase(Locale.ROOT))) {
            fail("State: is not a valid state code", "state");
        }
        numRequired("Zip", r.zip(), 5, "zip");
        alphaRequired("City", r.city(), 50, "city");
        alphaRequired("Country", r.country(), 3, "country");
        phone("Phone Number 1", r.phone1(), "phone1");
        phone("Phone Number 2", r.phone2(), "phone2");
        numRequired("EFT Account Id", r.eftAccountId(), 10, "eftAccountId");
        yesNo("Primary Card Holder", r.primaryCardHolder(), "primaryCardHolder");
        String stateZip = r.state().strip().toUpperCase(Locale.ROOT) + r.zip().strip().substring(0, 2);
        if (!LookupCodes.VALID_US_STATE_ZIP_CD2_COMBOS.contains(stateZip)) {
            fail("Invalid zip code for state", "zip");
        }
    }

    /** 1220-EDIT-YESNO. */
    static void yesNo(String name, String value, String field) {
        if (Cobol.isBlank(value) || "0".equals(value.strip())) {
            fail(name + " must be supplied.", field);
        }
        String v = value.strip();
        if (!v.equals("Y") && !v.equals("N")) {
            fail(name + " must be Y or N.", field);
        }
    }

    /** 1215-EDIT-MANDATORY. */
    static void mandatory(String name, String value, String field) {
        if (Cobol.isBlank(value)) {
            fail(name + " must be supplied.", field);
        }
    }

    /** 1225-EDIT-ALPHA-REQD. */
    static void alphaRequired(String name, String value, int length, String field) {
        if (Cobol.isBlank(value)) {
            fail(name + " must be supplied.", field);
        }
        if (value.length() > length || !Cobol.isAlphaOrSpaces(value)) {
            fail(name + " can have alphabets only.", field);
        }
    }

    /** 1235-EDIT-ALPHA-OPT. */
    static void alphaOptional(String name, String value, String field) {
        if (!Cobol.isBlank(value) && !Cobol.isAlphaOrSpaces(value)) {
            fail(name + " can have alphabets only.", field);
        }
    }

    /** 1245-EDIT-NUM-REQD. */
    static void numRequired(String name, String value, int length, String field) {
        if (Cobol.isBlank(value)) {
            fail(name + " must be supplied.", field);
        }
        if (!Cobol.isNumeric(value, length) || value.length() != length) {
            fail(name + " must be all numeric.", field);
        }
        if (Long.parseLong(value) == 0) {
            fail(name + " must not be zero.", field);
        }
    }

    /** 1250-EDIT-SIGNED-9V2. */
    static void signed9v2(String name, String value, String field) {
        if (Cobol.isBlank(value)) {
            fail(name + " must be supplied.", field);
        }
        if (!Cobol.isNumvalC(value)) {
            fail(name + " is not valid", field);
        }
    }

    /** EDIT-DATE-CCYYMMDD (CSUTLDPY.cpy). */
    static void date(String name, DateParts date, String field) {
        DateParts d = date == null ? new DateParts("", "", "") : date;
        fail(DateEdits.editDateCcyymmdd(name, d.year(), d.month(), d.day()), field);
    }

    /** 1265-EDIT-US-SSN. */
    static void ssn(AccountUpdateRequest r) {
        AccountDtos.SsnParts s = r.ssn() == null ? new AccountDtos.SsnParts("", "", "") : r.ssn();
        numRequired("SSN: First 3 chars", s.part1(), 3, "ssn");
        int part1 = Integer.parseInt(s.part1());
        if (part1 == 0 || part1 == 666 || (part1 >= 900 && part1 <= 999)) {
            fail("SSN: First 3 chars: should not be 000, 666, or between 900 and 999", "ssn");
        }
        numRequired("SSN 4th & 5th chars", s.part2(), 2, "ssn");
        numRequired("SSN Last 4 chars", s.part3(), 4, "ssn");
    }

    /** 1260-EDIT-US-PHONE-NUM. A completely blank phone number is accepted. */
    static void phone(String name, PhoneParts phone, String field) {
        if (phone == null || phone.isBlank()) {
            return;
        }
        String area = phone.areaCode();
        if (Cobol.isBlank(area)) {
            fail(name + ": Area code must be supplied.", field);
        }
        if (!Cobol.isNumeric(area, 3) || area.length() != 3) {
            fail(name + ": Area code must be A 3 digit number.", field);
        }
        if (Integer.parseInt(area) == 0) {
            fail(name + ": Area code cannot be zero", field);
        }
        if (!LookupCodes.VALID_GENERAL_PURPOSE_AREA_CODES.contains(area)) {
            fail(name + ": Not valid North America general purpose area code", field);
        }
        String prefix = phone.prefix();
        if (Cobol.isBlank(prefix)) {
            fail(name + ": Prefix code must be supplied.", field);
        }
        if (!Cobol.isNumeric(prefix, 3) || prefix.length() != 3) {
            fail(name + ": Prefix code must be A 3 digit number.", field);
        }
        if (Integer.parseInt(prefix) == 0) {
            fail(name + ": Prefix code cannot be zero", field);
        }
        String line = phone.lineNumber();
        if (Cobol.isBlank(line)) {
            fail(name + ": Line number code must be supplied.", field);
        }
        if (!Cobol.isNumeric(line, 4) || line.length() != 4) {
            fail(name + ": Line number code must be A 4 digit number.", field);
        }
        if (Integer.parseInt(line) == 0) {
            fail(name + ": Line number code cannot be zero", field);
        }
    }

    private static void fail(String message, String field) {
        if (message != null) {
            throw BusinessException.badRequest(message, field);
        }
    }
}
