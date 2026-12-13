package com.carddemo.account;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.math.BigDecimal;

public final class AccountDtos {

    private AccountDtos() {
    }

    /** Split date as entered on COACTUP (OPNYEAR / OPNMON / OPNDAY ...). */
    public record DateParts(String year, String month, String day) {
        public static DateParts of(java.time.LocalDate date) {
            if (date == null) {
                return new DateParts("", "", "");
            }
            return new DateParts(String.format("%04d", date.getYear()), String.format("%02d", date.getMonthValue()),
                    String.format("%02d", date.getDayOfMonth()));
        }

        public String iso() {
            return String.format("%s-%s-%s", year == null ? "" : year.strip(), pad2(month), pad2(day));
        }

        private static String pad2(String v) {
            String s = v == null ? "" : v.strip();
            return s.length() == 1 ? "0" + s : s;
        }
    }

    /** US phone number split into area code / prefix / line number (ACSPH1A / B / C). */
    public record PhoneParts(String areaCode, String prefix, String lineNumber) {
        /** Parses the stored "(999)999-9999" representation. */
        public static PhoneParts parse(String stored) {
            if (stored == null || stored.isBlank()) {
                return new PhoneParts("", "", "");
            }
            String digits = stored.replaceAll("[^0-9]", "");
            if (digits.length() < 10) {
                return new PhoneParts(digits, "", "");
            }
            return new PhoneParts(digits.substring(0, 3), digits.substring(3, 6), digits.substring(6, 10));
        }

        public String formatted() {
            return "(" + s(areaCode) + ")" + s(prefix) + "-" + s(lineNumber);
        }

        @JsonIgnore
        public boolean isBlank() {
            return s(areaCode).isEmpty() && s(prefix).isEmpty() && s(lineNumber).isEmpty();
        }

        private static String s(String v) {
            return v == null ? "" : v.strip();
        }
    }

    /** SSN split as on COACTUP (ACTSSN1 / 2 / 3). */
    public record SsnParts(String part1, String part2, String part3) {
        public static SsnParts parse(String ssn) {
            if (ssn == null || ssn.length() != 9) {
                return new SsnParts(ssn == null ? "" : ssn, "", "");
            }
            return new SsnParts(ssn.substring(0, 3), ssn.substring(3, 5), ssn.substring(5, 9));
        }

        public String joined() {
            return (part1 == null ? "" : part1.strip()) + (part2 == null ? "" : part2.strip())
                    + (part3 == null ? "" : part3.strip());
        }
    }

    public record CustomerView(Long customerId, String firstName, String middleName, String lastName,
                               String addressLine1, String addressLine2, String city, String state, String zip,
                               String country, PhoneParts phone1, PhoneParts phone2, String phone1Formatted,
                               String phone2Formatted, SsnParts ssn, String ssnFormatted, String governmentId,
                               String dateOfBirth, DateParts dateOfBirthParts, Integer ficoScore,
                               String eftAccountId, String primaryCardHolder, long version) {
    }

    /** Data shown on COACTVW / COACTUP. */
    public record AccountDetails(Long accountId, String activeStatus, String openDate, DateParts openDateParts,
                                 String expirationDate, DateParts expirationDateParts, String reissueDate,
                                 DateParts reissueDateParts, BigDecimal creditLimit, BigDecimal cashCreditLimit,
                                 BigDecimal currentBalance, BigDecimal currentCycleCredit,
                                 BigDecimal currentCycleDebit, String groupId, String cardNumber, long version,
                                 CustomerView customer) {
    }

    /** COACTUP input (all values kept as entered so the COBOL edits can be replayed). */
    public record AccountUpdateRequest(
            String activeStatus,
            DateParts openDate,
            DateParts expirationDate,
            DateParts reissueDate,
            String creditLimit,
            String cashCreditLimit,
            String currentBalance,
            String currentCycleCredit,
            String currentCycleDebit,
            String groupId,
            SsnParts ssn,
            DateParts dateOfBirth,
            String ficoScore,
            String firstName,
            String middleName,
            String lastName,
            String addressLine1,
            String addressLine2,
            String city,
            String state,
            String zip,
            String country,
            PhoneParts phone1,
            PhoneParts phone2,
            String governmentId,
            String eftAccountId,
            String primaryCardHolder,
            Long accountVersion,
            Long customerVersion) {
    }
}
