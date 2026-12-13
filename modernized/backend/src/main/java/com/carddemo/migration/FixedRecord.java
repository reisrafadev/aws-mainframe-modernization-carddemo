package com.carddemo.migration;

import com.carddemo.common.DateUtil;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Sequential cursor over a fixed-width text record, following the order of the copybook fields. */
final class FixedRecord {

    private final String text;
    private int pos;

    FixedRecord(String text) {
        this.text = text;
    }

    String x(int length) {
        int end = Math.min(pos + length, text.length());
        String value = pos >= text.length() ? "" : text.substring(pos, end);
        pos += length;
        return value;
    }

    String xTrim(int length) {
        String v = x(length).strip();
        return v.isEmpty() ? null : v;
    }

    long n(int length) {
        return CobolCodec.unsigned(x(length));
    }

    BigDecimal s(int length, int scale) {
        return CobolCodec.zoned(x(length), scale);
    }

    LocalDate date(int length) {
        String v = x(length).strip();
        if (v.isEmpty() || v.startsWith("0000")) {
            return null;
        }
        return LocalDate.parse(v);
    }

    LocalDateTime timestamp(int length) {
        return DateUtil.parseTimestamp(x(length));
    }
}
