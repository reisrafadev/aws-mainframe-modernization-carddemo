package com.carddemo.migration;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;

/**
 * Decoders for COBOL data representations found in the CardDemo datasets:
 * zoned decimal with trailing overpunched sign (PIC S9(n)V99 DISPLAY), packed decimal (COMP-3),
 * big-endian binary (COMP) and EBCDIC code page 037 text.
 */
public final class CobolCodec {

    public static final Charset EBCDIC = Charset.forName("IBM037");

    private CobolCodec() {
    }

    /**
     * Zoned decimal as seen after ASCII / EBCDIC-to-text conversion: the sign is overpunched on the last
     * digit ('{','A'..'I' positive 0..9, '}','J'..'R' negative 0..9). Unsigned values have a plain last digit.
     */
    public static BigDecimal zoned(String text, int scale) {
        String t = text.strip();
        if (t.isEmpty()) {
            return BigDecimal.ZERO.setScale(scale);
        }
        char last = t.charAt(t.length() - 1);
        boolean negative = false;
        char digit;
        if (last == '{') {
            digit = '0';
        } else if (last == '}') {
            digit = '0';
            negative = true;
        } else if (last >= 'A' && last <= 'I') {
            digit = (char) ('1' + (last - 'A'));
        } else if (last >= 'J' && last <= 'R') {
            digit = (char) ('1' + (last - 'J'));
            negative = true;
        } else if (last == '-' || last == '+') {
            negative = last == '-';
            t = t.substring(0, t.length() - 1);
            digit = t.charAt(t.length() - 1);
        } else {
            digit = last;
        }
        String digits = t.substring(0, t.length() - 1) + digit;
        if (digits.startsWith("-") || digits.startsWith("+")) {
            negative = digits.startsWith("-");
            digits = digits.substring(1);
        }
        BigDecimal value = new BigDecimal(new BigInteger(digits), scale);
        return negative ? value.negate() : value;
    }

    /** Unsigned numeric display field (PIC 9(n)); blank becomes zero. */
    public static long unsigned(String text) {
        String t = text.strip();
        return t.isEmpty() ? 0L : Long.parseLong(t);
    }

    /** Packed decimal (COMP-3): two digits per byte, sign in the low nibble of the last byte (C/F +, D/B -). */
    public static BigDecimal packed(byte[] data, int offset, int length, int scale) {
        StringBuilder digits = new StringBuilder(length * 2);
        for (int i = 0; i < length; i++) {
            int b = data[offset + i] & 0xFF;
            digits.append((char) ('0' + (b >> 4)));
            if (i < length - 1) {
                digits.append((char) ('0' + (b & 0x0F)));
            }
        }
        int sign = data[offset + length - 1] & 0x0F;
        BigDecimal value = new BigDecimal(new BigInteger(digits.toString()), scale);
        return sign == 0x0D || sign == 0x0B ? value.negate() : value;
    }

    /** Big-endian two's complement binary (COMP / COMP-4 / BINARY) of 2, 4 or 8 bytes. */
    public static long binary(byte[] data, int offset, int length) {
        long value = data[offset];
        for (int i = 1; i < length; i++) {
            value = (value << 8) | (data[offset + i] & 0xFF);
        }
        return value;
    }

    /** LOW-VALUES (X'00') become spaces: COBOL treats them as empty and PostgreSQL text cannot store NUL. */
    public static String ebcdic(byte[] data, int offset, int length) {
        return new String(data, offset, length, EBCDIC).replace('\u0000', ' ');
    }
}
