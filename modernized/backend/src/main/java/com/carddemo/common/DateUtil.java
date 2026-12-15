package com.carddemo.common;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Port of {@code app/cbl/CSUTLDTC.cbl}, which wraps the LE service CEEDAYS to validate a date
 * string against a picture mask and returns a severity / message number / result text.
 * <p>
 * Supported masks are the ones used by CardDemo: {@code YYYY-MM-DD}, {@code YYYYMMDD},
 * {@code MM/DD/YYYY} and {@code MM/DD/YY}. Feedback codes follow CEEDAYS
 * (e.g. 2513 = outside the Lilian range 1582-10-15..9999-12-31).
 */
public final class DateUtil {

    public static final String FORMAT_ISO = "YYYY-MM-DD";
    public static final String FORMAT_CCYYMMDD = "YYYYMMDD";
    public static final DateTimeFormatter TIMESTAMP_26 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
    public static final DateTimeFormatter MM_DD_YY = DateTimeFormatter.ofPattern("MM/dd/yy");

    public static final int MSG_VALID = 0;
    public static final int MSG_INSUFFICIENT_DATA = 2507;
    public static final int MSG_BAD_DATE_VALUE = 2508;
    public static final int MSG_INVALID_ERA = 2509;
    public static final int MSG_UNSUPPORTED_RANGE = 2513;
    public static final int MSG_INVALID_MONTH = 2517;
    public static final int MSG_BAD_PIC_STRING = 2518;
    public static final int MSG_NON_NUMERIC_DATA = 2520;
    public static final int MSG_YEAR_IN_ERA_ZERO = 2521;

    private static final LocalDate LILIAN_START = LocalDate.of(1582, 10, 15);
    private static final LocalDate LILIAN_END = LocalDate.of(9999, 12, 31);

    private DateUtil() {
    }

    /** Result of CSUTLDTC: {@code LS-RESULT} = severity, message number, result text, Lilian day. */
    public record Result(int severity, int messageNumber, String resultText, String date, String mask, Long lilian) {

        public boolean isValid() {
            return severity == 0;
        }

        /** The check used by COTRN02C / CORPT00C: severity 0, or message 2513 tolerated. */
        public boolean isAcceptable() {
            return severity == 0 || messageNumber == MSG_UNSUPPORTED_RANGE;
        }

        public String severityCode() {
            return String.format("%04d", severity);
        }

        public String messageCode() {
            return String.format("%04d", messageNumber);
        }
    }

    public static Result validate(String date, String mask) {
        String m = mask == null ? "" : mask.strip().toUpperCase(Locale.ROOT);
        String d = date == null ? "" : date.strip();
        int yPos = m.indexOf("YYYY");
        boolean twoDigitYear = false;
        if (yPos < 0) {
            yPos = m.indexOf("YY");
            twoDigitYear = true;
        }
        int mPos = m.indexOf("MM");
        int dPos = m.indexOf("DD");
        if (m.isEmpty() || yPos < 0 || mPos < 0 || dPos < 0) {
            return result(3, MSG_BAD_PIC_STRING, "Bad Pic String ", d, m, null);
        }
        if (d.isEmpty() || d.length() < m.length()) {
            return result(3, MSG_INSUFFICIENT_DATA, "Insufficient", d, m, null);
        }
        for (int i = 0; i < m.length(); i++) {
            char mc = m.charAt(i);
            char dc = d.charAt(i);
            boolean placeholder = mc == 'Y' || mc == 'M' || mc == 'D';
            if (placeholder && !Character.isDigit(dc)) {
                return result(3, MSG_NON_NUMERIC_DATA, "Nonnumeric data", d, m, null);
            }
            if (!placeholder && mc != dc) {
                return result(3, MSG_BAD_DATE_VALUE, "Datevalue error", d, m, null);
            }
        }
        int year = Integer.parseInt(d.substring(yPos, yPos + (twoDigitYear ? 2 : 4)));
        if (twoDigitYear) {
            year += year < 50 ? 2000 : 1900;
        }
        int month = Integer.parseInt(d.substring(mPos, mPos + 2));
        int day = Integer.parseInt(d.substring(dPos, dPos + 2));
        if (year == 0) {
            return result(3, MSG_YEAR_IN_ERA_ZERO, "YearInEra is 0 ", d, m, null);
        }
        if (month < 1 || month > 12) {
            return result(3, MSG_INVALID_MONTH, "Invalid month ", d, m, null);
        }
        LocalDate parsed;
        try {
            parsed = LocalDate.of(year, month, day);
        } catch (DateTimeException ex) {
            return result(3, MSG_BAD_DATE_VALUE, "Datevalue error", d, m, null);
        }
        if (parsed.isBefore(LILIAN_START) || parsed.isAfter(LILIAN_END)) {
            return result(3, MSG_UNSUPPORTED_RANGE, "Unsupp. Range ", d, m, null);
        }
        long lilian = java.time.temporal.ChronoUnit.DAYS.between(LILIAN_START, parsed) + 1;
        return result(0, MSG_VALID, "Date is valid", d, m, lilian);
    }

    public static boolean isValidIsoDate(String date) {
        return validate(date, FORMAT_ISO).isValid();
    }

    public static LocalDate parseIso(String date) {
        return LocalDate.parse(date.strip());
    }

    public static String formatIso(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    public static String formatTimestamp(LocalDateTime ts) {
        return ts == null ? "" : TIMESTAMP_26.format(ts);
    }

    /** Parses a DB2-style 26 character timestamp, or a bare YYYY-MM-DD date. */
    public static LocalDateTime parseTimestamp(String value) {
        if (Cobol.isBlank(value)) {
            return null;
        }
        String v = value.strip();
        if (v.length() == 10) {
            return LocalDate.parse(v).atStartOfDay();
        }
        if (v.length() > 26) {
            v = v.substring(0, 26);
        }
        if (v.length() == 19) {
            v = v + ".000000";
        }
        return LocalDateTime.parse(v.replace('T', ' '), TIMESTAMP_26);
    }

    private static Result result(int severity, int msgNo, String text, String date, String mask, Long lilian) {
        return new Result(severity, msgNo, text, date, mask, lilian);
    }
}
