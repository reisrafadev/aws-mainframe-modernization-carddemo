package com.carddemo.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Small helpers that reproduce COBOL field semantics (SPACES / LOW-VALUES, IS NUMERIC,
 * fixed-length PIC X padding and numeric edit pictures).
 */
public final class Cobol {

    private Cobol() {
    }

    /** {@code field = SPACES OR LOW-VALUES}. */
    public static boolean isBlank(String value) {
        if (value == null) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c != ' ' && c != '\u0000') {
                return false;
            }
        }
        return true;
    }

    public static String trim(String value) {
        return value == null ? "" : value.strip();
    }

    /** {@code PIC X(n) IS NUMERIC}: the value right-padded to {@code length} must contain only digits. */
    public static boolean isNumeric(String value, int length) {
        String padded = pad(value, length);
        if (padded.length() > length) {
            return false;
        }
        for (int i = 0; i < padded.length(); i++) {
            if (!Character.isDigit(padded.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /** {@code IS NUMERIC} for a value without a fixed length (non-empty, all digits). */
    public static boolean isNumeric(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static String pad(String value, int length) {
        String v = value == null ? "" : value;
        if (v.length() >= length) {
            return v;
        }
        return v + " ".repeat(length - v.length());
    }

    public static String zeroPad(long value, int length) {
        return String.format("%0" + length + "d", value);
    }

    /** Only letters and spaces (the INSPECT ... CONVERTING LIT-ALL-ALPHA-FROM check). */
    public static boolean isAlphaOrSpaces(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!(c == ' ' || (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'))) {
                return false;
            }
        }
        return true;
    }

    /** FUNCTION TEST-NUMVAL-C = 0: a currency-style signed numeric literal. */
    public static boolean isNumvalC(String value) {
        if (value == null) {
            return false;
        }
        String v = value.strip();
        return !v.isEmpty()
                && v.matches("^[+-]?\\s*\\$?\\s*(\\d{1,3}(,\\d{3})+|\\d+)?(\\.\\d*)?\\s*([+-]|CR|DB|cr|db)?$")
                && v.matches(".*\\d.*");
    }

    /** FUNCTION NUMVAL-C. */
    public static BigDecimal numvalC(String value) {
        String v = value.strip().toUpperCase(Locale.ROOT);
        boolean negative = v.startsWith("-") || v.endsWith("-") || v.endsWith("CR") || v.endsWith("DB");
        String digits = v.replaceAll("[^0-9.]", "");
        BigDecimal number = digits.isEmpty() || digits.equals(".") ? BigDecimal.ZERO : new BigDecimal(digits);
        return negative ? number.negate() : number;
    }

    /** PIC +99999999.99 style edit used by the online transaction screens. */
    public static String signedAmount(BigDecimal amount) {
        BigDecimal a = amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.DOWN);
        String sign = a.signum() < 0 ? "-" : "+";
        return sign + String.format("%011.2f", a.abs());
    }

    /** PIC -ZZZ,ZZZ,ZZZ.ZZ / +ZZZ,ZZZ,ZZZ.ZZ edit used by the batch reports. */
    public static String editedAmount(BigDecimal amount, boolean forcePlus) {
        BigDecimal a = amount == null ? BigDecimal.ZERO : amount.setScale(2, RoundingMode.DOWN);
        DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        String body = format.format(a.abs());
        String sign = a.signum() < 0 ? "-" : (forcePlus ? "+" : " ");
        return String.format("%15s", sign + body);
    }

    public static String fixed(String value, int length) {
        String v = value == null ? "" : value;
        return v.length() > length ? v.substring(0, length) : pad(v, length);
    }
}
