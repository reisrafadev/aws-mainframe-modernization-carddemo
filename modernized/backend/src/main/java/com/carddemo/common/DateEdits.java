package com.carddemo.common;

import java.time.LocalDate;

/**
 * Port of the date edit paragraphs in copybook {@code app/cpy/CSUTLDPY.cpy}
 * (EDIT-DATE-CCYYMMDD, EDIT-YEAR-CCYY, EDIT-MONTH, EDIT-DAY, EDIT-DAY-MONTH-YEAR,
 * EDIT-DATE-LE and EDIT-DATE-OF-BIRTH). Each method returns the first error message
 * (the text STRINGed into WS-RETURN-MSG) or {@code null} when the date is valid.
 */
public final class DateEdits {

    private DateEdits() {
    }

    public static String editDateCcyymmdd(String name, String year, String month, String day) {
        String yearError = editYear(name, year);
        if (yearError != null) {
            return yearError;
        }
        String monthError = editMonth(name, month);
        if (monthError != null) {
            return monthError;
        }
        String dayError = editDay(name, day);
        if (dayError != null) {
            return dayError;
        }
        int y = Integer.parseInt(year.strip());
        int m = Integer.parseInt(month.strip());
        int d = Integer.parseInt(day.strip());
        boolean thirtyOneDayMonth = m == 1 || m == 3 || m == 5 || m == 7 || m == 8 || m == 10 || m == 12;
        if (!thirtyOneDayMonth && d == 31) {
            return name + ":Cannot have 31 days in this month.";
        }
        if (m == 2 && d == 30) {
            return name + ":Cannot have 30 days in this month.";
        }
        if (m == 2 && d == 29) {
            int divisor = (y % 100 == 0) ? 400 : 4;
            if (y % divisor != 0) {
                return name + ":Not a leap year.Cannot have 29 days in this month.";
            }
        }
        String ccyymmdd = String.format("%04d%02d%02d", y, m, d);
        DateUtil.Result le = DateUtil.validate(ccyymmdd, DateUtil.FORMAT_CCYYMMDD);
        if (!le.isValid()) {
            return name + " validation error Sev code: " + le.severityCode() + " Message code: " + le.messageCode();
        }
        return null;
    }

    public static String editDateOfBirth(String name, LocalDate dob, LocalDate today) {
        if (today.isAfter(dob)) {
            return null;
        }
        return name + ":cannot be in the future ";
    }

    static String editYear(String name, String year) {
        if (Cobol.isBlank(year)) {
            return name + " : Year must be supplied.";
        }
        if (!Cobol.isNumeric(year, 4)) {
            return name + " must be 4 digit number.";
        }
        int century = Integer.parseInt(year) / 100;
        if (century != 19 && century != 20) {
            return name + " : Century is not valid.";
        }
        return null;
    }

    static String editMonth(String name, String month) {
        if (Cobol.isBlank(month)) {
            return name + " : Month must be supplied.";
        }
        String m = month.strip();
        if (!Cobol.isNumeric(m) || Integer.parseInt(m) < 1 || Integer.parseInt(m) > 12) {
            return name + ": Month must be a number between 1 and 12.";
        }
        return null;
    }

    static String editDay(String name, String day) {
        if (Cobol.isBlank(day)) {
            return name + " : Day must be supplied.";
        }
        String d = day.strip();
        if (!Cobol.isNumeric(d) || Integer.parseInt(d) < 1 || Integer.parseInt(d) > 31) {
            return name + ":day must be a number between 1 and 31.";
        }
        return null;
    }
}
